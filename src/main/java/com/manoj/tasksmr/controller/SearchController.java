package com.manoj.tasksmr.controller;

import com.manoj.tasksmr.model.Approver;
import com.manoj.tasksmr.model.MergeRequest;
import com.manoj.tasksmr.model.Task;
import com.manoj.tasksmr.repository.ApproverRepository;
import com.manoj.tasksmr.service.MrService;
import com.manoj.tasksmr.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Backs the global navbar search box. Searches across ALL tasks and MRs regardless of
 * status/merge state (unlike the list pages, which default to hiding completed/merged
 * items) — reuses the existing unfiltered {@link TaskService#getAllTasks()} and
 * {@link MrService#getAllMrs()} accessors and matches in memory, which is fine at this
 * app's scale.
 */
@RestController
@RequiredArgsConstructor
public class SearchController {

    /**
     * Each type gets its own cap. A single shared cap let a broad query fill up with tasks
     * before any MR or approver was reached, so those matches never showed.
     */
    private static final int MAX_PER_TYPE = 10;

    private final TaskService taskService;
    private final MrService   mrService;
    private final ApproverRepository approverRepository;

    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam(required = false) String q) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> results = new ArrayList<>();
        response.put("results", results);

        if (q == null || q.isBlank()) {
            return response;
        }
        String needle = q.trim().toLowerCase();

        // Exact matches (task #, MR number, approver user name) come before partial matches
        // within each type, so typing a full number or user name puts that item first.
        List<Map<String, Object>> tasks = taskService.getAllTasks().stream()
                .filter(t -> matchesTask(t, needle))
                .sorted((a, b) -> Boolean.compare(!exactTask(b, needle), !exactTask(a, needle)))
                .limit(MAX_PER_TYPE)
                .map(this::taskResult)
                .toList();

        List<Map<String, Object>> mrs = mrService.getAllMrs().stream()
                .filter(mr -> matchesMr(mr, needle))
                .sorted((a, b) -> Boolean.compare(!exactMr(b, needle), !exactMr(a, needle)))
                .limit(MAX_PER_TYPE)
                .map(this::mrResult)
                .toList();

        List<Map<String, Object>> approvers = approverRepository.findAllByOrderByNameAsc().stream()
                .filter(a -> matchesApprover(a, needle))
                .limit(MAX_PER_TYPE)
                .map(this::approverResult)
                .toList();

        results.addAll(tasks);
        results.addAll(mrs);
        results.addAll(approvers);
        return response;
    }

    private boolean exactTask(Task t, String needle) {
        return t.getTaskId() != null && String.valueOf(t.getTaskId()).equals(needle);
    }

    private boolean exactMr(MergeRequest mr, String needle) {
        return needle.equalsIgnoreCase(mr.getMrNumber()) || needle.equalsIgnoreCase(mr.getName());
    }

    private boolean matchesApprover(Approver a, String needle) {
        return containsIgnoreCase(a.getName(), needle) || containsIgnoreCase(a.getUserName(), needle);
    }

    private Map<String, Object> approverResult(Approver a) {
        Map<String, Object> m = new HashMap<>();
        m.put("type",     "approver");
        m.put("id",       a.getId());
        m.put("label",    "Approver — " + a.getName());
        m.put("sublabel", a.getUserName() + (Boolean.TRUE.equals(a.getActive()) ? "" : " · Inactive"));
        m.put("url",      "/approvers?q=" + java.net.URLEncoder.encode(a.getUserName(), java.nio.charset.StandardCharsets.UTF_8));
        return m;
    }

    private boolean matchesTask(Task t, String needle) {
        return (t.getTaskId() != null && String.valueOf(t.getTaskId()).contains(needle))
                || containsIgnoreCase(t.getDescription(), needle);
    }

    private boolean matchesMr(MergeRequest mr, String needle) {
        return containsIgnoreCase(mr.getMrNumber(), needle)
                || containsIgnoreCase(mr.getName(), needle)
                || containsIgnoreCase(mr.getMr(), needle);
    }

    private boolean containsIgnoreCase(String haystack, String needle) {
        return haystack != null && haystack.toLowerCase().contains(needle);
    }

    private Map<String, Object> taskResult(Task t) {
        Map<String, Object> m = new HashMap<>();
        m.put("type",     "task");
        m.put("id",       t.getTaskId());
        m.put("label",    "Task #" + t.getTaskId() + " — " + truncate(t.getDescription(), 70));
        m.put("sublabel", t.getStatus() != null ? t.getStatus().getDisplayName() : "");
        m.put("url",      "/tasks/edit/" + t.getTaskId());
        return m;
    }

    private Map<String, Object> mrResult(MergeRequest mr) {
        Map<String, Object> m = new HashMap<>();
        String label = "MR " + mr.getMrNumber();
        if (mr.getName() != null && !mr.getName().isBlank()) {
            label += " — " + truncate(mr.getName(), 60);
        }
        String sublabel = (mr.getProduct() != null ? mr.getProduct().getDisplayName() : "")
                + (mr.getStatus() != null ? " · " + mr.getStatus().getDisplayName() : "");

        m.put("type",     "mr");
        m.put("id",       mr.getMrSerialNumber());
        m.put("label",    label);
        m.put("sublabel", sublabel);
        m.put("url",      "/mrs/edit/" + mr.getMrSerialNumber());
        return m;
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "…" : s;
    }
}
