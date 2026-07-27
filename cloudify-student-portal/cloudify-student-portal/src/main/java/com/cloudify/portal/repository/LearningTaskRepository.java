package com.cloudify.portal.repository;

import com.cloudify.portal.model.AppUser;
import com.cloudify.portal.model.LearningTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LearningTaskRepository extends JpaRepository<LearningTask, Long> {
    List<LearningTask> findByUserOrderByCreatedAtDesc(AppUser user);
    Optional<LearningTask> findByIdAndUser(Long id, AppUser user);
    long countByUserAndCompleted(AppUser user, boolean completed);
}
