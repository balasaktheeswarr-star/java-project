package com.spicas.service;

import com.spicas.model.CodingProfile;
import com.spicas.model.CodingSnapshot;
import com.spicas.model.SyncLog;
import com.spicas.repository.CodingRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class CodingService {
    private CodingRepository codingRepository = new CodingRepository();

    public List<CodingProfile> getProfiles(int studentId) {
        return codingRepository.findProfiles(studentId);
    }

    public List<CodingSnapshot> getSnapshots(int profileId, int months) {
        return codingRepository.findSnapshots(profileId, months * 30);
    }

    public List<Map<String, Object>> getLeaderboard(String platform, int classId) {
        return codingRepository.findLeaderboard(platform, classId, 50);
    }

    public boolean syncLeetCode(int studentId) {
        return false; // placeholder for actual sync logic handled in SyncService/LeetCodeSync
    }

    public SyncLog syncAllLeetCode() {
        SyncLog log = new SyncLog();
        log.setStartedAt(LocalDateTime.now());
        log.setCompletedAt(LocalDateTime.now());
        log.setStatus("COMPLETED");
        log.setStudentsProcessed(0);
        return log;
    }
}
