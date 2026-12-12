package com.manoj.tasksmr.repository;

import com.manoj.tasksmr.model.Approver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApproverRepository extends JpaRepository<Approver, Long> {
    List<Approver> findByActiveTrueOrderByNameAsc();
    List<Approver> findAllByOrderByNameAsc();
}
