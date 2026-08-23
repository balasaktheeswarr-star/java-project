package com.spicas.sync;

import com.spicas.model.CodingProfile;
import com.spicas.model.CodingSnapshot;
import com.spicas.model.Student;
import com.spicas.repository.CodingRepository;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;

/**
 * LeetCode public GraphQL API sync service.
 * Fetches read-only public data — no student account modifications.
 */
public class LeetCodeSync {

    private static final String LC_GRAPHQL = "https://leetcode.com/graphql";
    private static final long   DELAY_MS   = 1500L; // rate-limit protection

    private final CodingRepository codingRepository;
    private final HttpClient       httpClient;

    public LeetCodeSync(CodingRepository codingRepository) {
        this.codingRepository = codingRepository;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Sync a single student's LeetCode profile.
     * @return true if successful, false if username invalid or API error
     */
    public boolean syncStudent(Student student, CodingProfile profile) {
        if (profile == null || profile.getUsername() == null || profile.getUsername().isEmpty()) {
            return false;
        }
        String username = profile.getUsername();

        try {
            String query = buildGraphQLQuery(username);
            String requestBody = "{\"query\":\"" + escapeJson(query) + "\",\"variables\":{}}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(LC_GRAPHQL))
                    .header("Content-Type", "application/json")
                    .header("Referer", "https://leetcode.com")
                    .header("User-Agent", "Mozilla/5.0 (SPICAS Academic System)")
                    .header("Origin", "https://leetcode.com")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(15))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("[LC-Sync] HTTP " + response.statusCode() + " for " + username);
                return false;
            }

            String body = response.body();
            return parseAndSave(profile, body);

        } catch (IOException | InterruptedException e) {
            System.err.println("[LC-Sync] Error syncing " + username + ": " + e.getMessage());
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /** Parse GraphQL response and update profile + save snapshot */
    private boolean parseAndSave(CodingProfile profile, String json) {
        try {
            // Parse submitStats
            int totalSolved  = parseIntField(json, "\"count\"", "ALL");
            int easySolved   = parseIntField(json, "\"count\"", "Easy");
            int mediumSolved = parseIntField(json, "\"count\"", "Medium");
            int hardSolved   = parseIntField(json, "\"count\"", "Hard");

            // Parse contest ranking
            double rating         = parseDoubleField(json, "rating");
            int    globalRanking  = parseIntNearKey(json, "globalRanking");
            int    attended       = parseIntNearKey(json, "attendedContestsCount");

            // Fallback: if totalSolved = 0 and we got data, compute from parts
            if (totalSolved == 0 && (easySolved + mediumSolved + hardSolved) > 0) {
                totalSolved = easySolved + mediumSolved + hardSolved;
            }

            // Only update if we got meaningful data
            if (totalSolved == 0 && rating == 0) {
                System.err.println("[LC-Sync] No data for " + profile.getUsername());
                return false;
            }

            // Update profile
            profile.setProblemsSolved(totalSolved);
            profile.setEasySolved(easySolved);
            profile.setMediumSolved(mediumSolved);
            profile.setHardSolved(hardSolved);
            if (rating > 0) profile.setRating((int) rating);
            if (rating > profile.getMaxRating()) profile.setMaxRating((int) rating);
            if (globalRanking > 0) profile.setGlobalRank(globalRanking);
            profile.setContestsAttended(attended);
            profile.setLastSynced(LocalDateTime.now());

            codingRepository.updateProfile(profile);

            // Save weekly snapshot (key = Monday of current week)
            CodingSnapshot snap = new CodingSnapshot();
            snap.setProfileId(profile.getId());
            snap.setSnapshotDate(getMondayOfWeek());
            snap.setProblemsSolved(totalSolved);
            snap.setEasySolved(easySolved);
            snap.setMediumSolved(mediumSolved);
            snap.setHardSolved(hardSolved);
            snap.setRating((int) rating);
            snap.setGlobalRank(globalRanking);

            codingRepository.saveSnapshot(snap);

            System.out.println("[LC-Sync] ✓ " + profile.getUsername()
                    + " | Solved: " + totalSolved + " | Rating: " + (int) rating);
            return true;

        } catch (Exception e) {
            System.err.println("[LC-Sync] Parse error: " + e.getMessage());
            return false;
        }
    }

    public static void delay() {
        try { Thread.sleep(DELAY_MS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // ── GraphQL Query Builder ───────────────────────────────────

    private String buildGraphQLQuery(String username) {
        return "query($username: String!) { " +
               "  matchedUser(username: $username) { " +
               "    submitStats { " +
               "      acSubmissionNum { difficulty count } " +
               "    } " +
               "    userContestRanking { " +
               "      rating globalRanking attendedContestsCount " +
               "    } " +
               "  } " +
               "}";
    }

    // Build with variables (used when query has $username variable)
    private String buildRequestBody(String username) {
        String query = "query userProfile($username: String!) { " +
                "matchedUser(username: $username) { " +
                "submitStats { acSubmissionNum { difficulty count } } " +
                "userContestRanking { rating globalRanking attendedContestsCount } " +
                "} }";
        return "{\"query\":\"" + escapeJson(query) + "\"," +
               "\"variables\":{\"username\":\"" + escapeJson(username) + "\"}}";
    }

    // ── JSON Parsing Helpers ────────────────────────────────────

    /**
     * Parse count for a specific difficulty from acSubmissionNum array.
     * Looks for {"difficulty":"<level>","count":<n>}
     */
    private int parseIntField(String json, String field, String difficulty) {
        String marker = "\"difficulty\":\"" + difficulty + "\"";
        int idx = json.indexOf(marker);
        if (idx < 0) return 0;
        String sub = json.substring(idx);
        int countIdx = sub.indexOf("\"count\":");
        if (countIdx < 0) return 0;
        int start = countIdx + 8;
        int end = start;
        while (end < sub.length() && (Character.isDigit(sub.charAt(end)))) end++;
        try { return Integer.parseInt(sub.substring(start, end)); } catch (NumberFormatException e) { return 0; }
    }

    private double parseDoubleField(String json, String key) {
        String marker = "\"" + key + "\":";
        int idx = json.indexOf(marker);
        if (idx < 0) return 0.0;
        int start = idx + marker.length();
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.')) end++;
        try { return Double.parseDouble(json.substring(start, end)); } catch (NumberFormatException e) { return 0.0; }
    }

    private int parseIntNearKey(String json, String key) {
        String marker = "\"" + key + "\":";
        int idx = json.indexOf(marker);
        if (idx < 0) return 0;
        int start = idx + marker.length();
        // skip null
        if (json.startsWith("null", start)) return 0;
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        try { return Integer.parseInt(json.substring(start, end)); } catch (NumberFormatException e) { return 0; }
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private LocalDate getMondayOfWeek() {
        LocalDate today = LocalDate.now();
        return today.minusDays(today.getDayOfWeek().getValue() - 1);
    }
}
