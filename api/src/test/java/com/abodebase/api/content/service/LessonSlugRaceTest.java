package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.repository.LessonRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;

/**
 * Two saves with the same web address at the same moment can both pass the
 * "is it taken?" check. Here the check is made to answer "no", as it would for
 * the second of them, so only the database's unique key is left to refuse it.
 * That must be the usual 400 message, not a 500. Each test is rolled back.
 *
 * Its own class, because the spy changes the repository for every test in it.
 */
@SpringBootTest
@Transactional
class LessonSlugRaceTest {

    @Autowired
    private LessonService lessonService;

    @MockitoSpyBean
    private LessonRepository lessonRepository;

    @Test
    void aSecondLessonWithTheSameWebAddressIsRefusedByTheDatabase() {
        lessonService.createLesson(request("First", "race-slug"));
        doReturn(false).when(lessonRepository).existsBySlug(anyString());

        assertThatThrownBy(() -> lessonService.createLesson(request("Second", "race-slug")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Another lesson already uses this web address.");
    }

    @Test
    void editingIntoATakenWebAddressIsRefusedByTheDatabase() {
        lessonService.createLesson(request("Taken", "race-taken"));
        UUID other = lessonService.createLesson(request("Other", "race-other")).getId();
        doReturn(false).when(lessonRepository).existsBySlugAndIdNot(anyString(), any(UUID.class));

        assertThatThrownBy(() -> lessonService.updateLesson(other, request("Other", "race-taken")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Another lesson already uses this web address.");
    }

    // ============================================
    // Helpers
    // ============================================

    private LessonRequest request(String title, String slug) {
        LessonRequest request = new LessonRequest();
        request.setTitle(title);
        request.setSlug(slug);
        return request;
    }
}
