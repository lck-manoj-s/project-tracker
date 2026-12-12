package com.manoj.tasksmr.service;

import com.manoj.tasksmr.dto.MrFilterDTO;
import com.manoj.tasksmr.enums.DeploymentStatus;
import com.manoj.tasksmr.enums.MrStatus;
import com.manoj.tasksmr.model.ApprovalStatus;
import com.manoj.tasksmr.model.Approver;
import com.manoj.tasksmr.model.MergeRequest;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface MrService {
    List<MergeRequest> getAllMrs();
    List<MergeRequest> getFilteredMrs(MrFilterDTO filter);
    Page<MergeRequest> getFilteredMrsPaged(MrFilterDTO filter, int page, int size);
    Optional<MergeRequest> getMrById(Long id);
    MergeRequest saveMr(MergeRequest mr);
    void deleteMr(Long id);
    /** Returns an existing MR with this URL (if any) so the caller can detect duplicate URLs. */
    Optional<MergeRequest> findByUrl(String mrUrl);

    /**
     * Sets the MR's current pipeline stage (clicking a pipeline step in the UI jumps directly
     * to that stage — forward or backward) and records the transition in mr_status_history
     * so per-stage durations can be reconstructed later. No-op (no history row) if the
     * requested status equals the current one. Returns the MR's status after the update.
     */
    MrStatus updateStatus(Long mrId, MrStatus newStatus);

    /**
     * Sets the MR's current deployment stage (clicking a deployment step in the UI jumps
     * directly to that stage — forward or backward). No history tracking, unlike
     * {@link #updateStatus}. Returns the MR's deployment status after the update.
     */
    DeploymentStatus updateDeploymentStatus(Long mrId, DeploymentStatus newStatus);

    /** Approvals recorded for an MR (one row per assigned approver). */
    List<ApprovalStatus> getApprovals(MergeRequest mr);

    /**
     * Makes the MR's approver set match {@code approverIds}: adds new approvers (not yet
     * approved), removes unselected ones, keeps existing approval flags, then recomputes
     * {@code tuDone}. The MR must already be saved.
     */
    void syncApprovers(MergeRequest mr, List<Long> approverIds);

    /** Ticks or unticks one approver on an MR and recomputes {@code tuDone}. */
    MergeRequest setApproval(Long mrId, Long approverId, boolean approved);

    /** All approvers, active first, for the MR picker and the Approvers page. */
    List<Approver> getAllApprovers();
}
