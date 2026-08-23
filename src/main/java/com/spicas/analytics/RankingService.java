package com.spicas.analytics;

import com.spicas.model.Ranking;
import com.spicas.model.Student;
import com.spicas.model.PerformanceScore;
import com.spicas.repository.AnalyticsRepository;

import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;

/**
 * Computes and updates class/department rankings based on performance scores.
 */
public class RankingService {

    private final AnalyticsRepository analyticsRepository;

    public RankingService(AnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }

    /**
     * Recalculate rankings for all students in a class.
     * Sorted by overall performance score DESC.
     */
    public void recalculateClassRankings(int classId, List<Student> classStudents,
                                          List<PerformanceScore> scores) {
        // Sort by overall score descending
        classStudents.sort((a, b) -> {
            double sa = getScore(scores, a.getId());
            double sb = getScore(scores, b.getId());
            return Double.compare(sb, sa);
        });

        // Get existing rankings to compute rank change
        List<Ranking> existing = analyticsRepository.findClassRankings(classId);

        for (int i = 0; i < classStudents.size(); i++) {
            Student s = classStudents.get(i);
            int newRank = i + 1;

            Ranking r = new Ranking();
            r.setStudentId(s.getId());
            r.setRankInClass(newRank);
            r.setPerformanceScore(getScore(scores, s.getId()));

            // Find previous rank
            int prevRank = getPrevRank(existing, s.getId());
            r.setPrevRank(prevRank > 0 ? prevRank : newRank);
            r.setRankChange(prevRank > 0 ? prevRank - newRank : 0);

            analyticsRepository.saveOrUpdateRanking(r);
        }
    }

    public List<Ranking> getClassRankings(int classId) {
        return analyticsRepository.findClassRankings(classId);
    }

    private double getScore(List<PerformanceScore> scores, int studentId) {
        return scores.stream()
                .filter(ps -> ps.getStudentId() == studentId)
                .findFirst()
                .map(PerformanceScore::getOverallScore)
                .orElse(0.0);
    }

    private int getPrevRank(List<Ranking> existing, int studentId) {
        return existing.stream()
                .filter(r -> r.getStudentId() == studentId)
                .findFirst()
                .map(Ranking::getRankInClass)
                .orElse(0);
    }
}
