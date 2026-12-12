package com.manoj.tasksmr.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * One-off backfill for the TU feature: MRs already at GTM or later passed TU before approvals
 * existed, so they are marked TU done. Idempotent — only flips rows that are still not done,
 * and a GTM-or-later MR can't be un-done by the normal flow, so repeated runs change nothing.
 */
@Component
@RequiredArgsConstructor
public class TuBackfill implements ApplicationRunner {

    private final JdbcTemplate jdbc;

    @Override
    public void run(ApplicationArguments args) {
        jdbc.update("UPDATE merge_requests SET tu_done = TRUE "
                + "WHERE tu_done = FALSE AND status IN ('GTM', 'RTM', 'MERGED')");
    }
}
