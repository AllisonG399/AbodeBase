package com.abodebase.api.auth.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.config.ScheduledTaskHolder;
import org.springframework.scheduling.config.Task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests Include:
 * Cleanup Is Scheduled Daily at 3 a.m.
 */
@SpringBootTest(
    properties = "abodebase.deletion-cleanup.cron=0 0 3 * * *"
)
class UserDeletionCleanupScheduleTest {

    private static final String CLEANUP_METHOD =
        "UserDeletionCleanupService.deleteExpiredAccounts";

    @Autowired
    private ScheduledTaskHolder scheduledTaskHolder;


    // ============================================
    // Cleanup Is Scheduled Daily at 3 a.m.
    // ============================================

    @Test
    void cleanupIsScheduledDailyAtThreeAm() {

        Optional<Task> cleanupTask =
            scheduledTaskHolder.getScheduledTasks()
                .stream()
                .map(ScheduledTask::getTask)
                .filter(task -> task.toString().endsWith(CLEANUP_METHOD))
                .findFirst();

        assertTrue(
            cleanupTask.isPresent()
        );

        CronTask cronTask =
            assertInstanceOf(
                CronTask.class,
                cleanupTask.get()
            );

        assertEquals(
            "0 0 3 * * *",
            cronTask.getExpression()
        );
    }

}