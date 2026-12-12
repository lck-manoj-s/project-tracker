package com.manoj.tasksmr.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One approver's approval on one MR. Unique per (approver, MR). */
@Entity
@Table(name = "approval_status",
       uniqueConstraints = @UniqueConstraint(columnNames = {"approver_id", "mr_serial_number"}))
@Getter
@Setter
@NoArgsConstructor
public class ApprovalStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "approver_id", nullable = false)
    private Approver approver;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "mr_serial_number", nullable = false)
    private MergeRequest mr;

    @Column(name = "approved", nullable = false)
    private Boolean approved = false;
}
