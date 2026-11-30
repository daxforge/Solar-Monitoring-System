package com.solar.dao;

import com.solar.enums.RecommendationStatus;
import com.solar.model.Recommendation;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for explainable homeowner energy recommendations.
 */
public interface RecommendationDao {
    List<Recommendation> findByUserId(Long userId, RecommendationStatus statusFilter);
    List<Recommendation> findActiveByUserId(Long userId, int limit);
    Optional<Recommendation> findById(Long id);
    Optional<Recommendation> findOpenByRule(Long userId, String ruleKey);
    boolean create(Recommendation recommendation);
    boolean updateStatus(Long id, RecommendationStatus status);
    boolean dismissAllForUser(Long userId);
    int countActiveByUserId(Long userId);
}
