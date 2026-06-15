package com.lpt.repository;

import com.lpt.model.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProgressRepository extends JpaRepository<Progress, Long> {
    List<Progress> findByUserId(Long userId);
    List<Progress> findByCourseId(Long courseId);

    @Query("SELECT AVG(p.score) FROM Progress p WHERE p.user.id = ?1")
    Double findAvgScoreByUserId(Long userId);

    @Query("SELECT COUNT(p) FROM Progress p WHERE p.user.id = ?1 AND p.status = 'COMPLETED'")
    Long countCompletedByUserId(Long userId);
}