package com.manoj.tasksmr.controller;

import com.manoj.tasksmr.model.Approver;
import com.manoj.tasksmr.repository.ApproverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import java.util.List;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Maintains the approvers who can be assigned to MRs (TU step). */
@Controller
@RequiredArgsConstructor
@RequestMapping("/approvers")
public class ApproverController {

    private final ApproverRepository approverRepository;

    @GetMapping
    public String list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            Model model) {
        String needle = q == null ? "" : q.trim().toLowerCase();
        List<Approver> approvers = approverRepository.findAllByOrderByNameAsc().stream()
                .filter(a -> needle.isEmpty()
                        || a.getName().toLowerCase().contains(needle)
                        || a.getUserName().toLowerCase().contains(needle))
                .filter(a -> "active".equals(status) ? Boolean.TRUE.equals(a.getActive())
                        : "inactive".equals(status) ? !Boolean.TRUE.equals(a.getActive())
                        : true)
                .toList();
        model.addAttribute("approvers", approvers);
        model.addAttribute("totalApprovers", approverRepository.count());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("status", status == null ? "" : status);
        return "approvers/list";
    }

    /** Adds a new approver (no id) or updates an existing one (id present). */
    @PostMapping("/save")
    public String save(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam String userName,
            @RequestParam(required = false) String active,
            RedirectAttributes ra) {

        Approver approver = id != null
                ? approverRepository.findById(id).orElse(new Approver())
                : new Approver();
        approver.setName(name.trim());
        approver.setUserName(userName.trim());
        approver.setActive(active != null);
        approverRepository.save(approver);

        ra.addFlashAttribute("successMessage", id != null ? "Approver updated." : "Approver added.");
        return "redirect:/approvers";
    }

    /** Flips an approver between active and inactive without opening the edit form. */
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        approverRepository.findById(id).ifPresent(a -> {
            a.setActive(!Boolean.TRUE.equals(a.getActive()));
            approverRepository.save(a);
        });
        ra.addFlashAttribute("successMessage", "Approver status changed.");
        return "redirect:/approvers";
    }
}
