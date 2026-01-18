package com.sql.executor.export.repository;

import com.sql.executor.export.entity.ExportTask;
import com.sql.executor.export.enums.TaskStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExportTaskRepository extends JpaRepository<ExportTask, Long> {

    Optional<ExportTask> findByTaskId(String taskId);

    List<ExportTask> findByCreatedByOrderByCreatedTimeDesc(String createdBy, Pageable pageable);

    Long countByCreatedBy(String createdBy);

    Long countByCreatedByAndStatus(String createdBy, TaskStatus status);

    Long countByCreatedByAndCreatedTimeAfter(String createdBy, Timestamp time);

    @Modifying
    @Query("DELETE FROM ExportTask et WHERE et.createdTime < :cutoffDate")
    int deleteOldTasks(@Param("cutoffDate") Timestamp cutoffDate);
}
