package com.manoj.tasksmr.repository;

import com.manoj.tasksmr.model.ApprovalStatus;
import com.manoj.tasksmr.model.MergeRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalStatusRepository extends JpaRepository<ApprovalStatus, Long> {
    List<ApprovalStatus> findByMr(MergeRequest mr);
}
