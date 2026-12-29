package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.SectionOrderRequest;
import com.abodebase.api.content.dto.SectionRequest;
import com.abodebase.api.content.dto.SectionResponse;
import com.abodebase.api.content.entity.ContentSection;
import com.abodebase.api.content.entity.HeadingBlock;
import com.abodebase.api.content.repository.ContentBlockRepository;
import com.abodebase.api.content.repository.ContentSectionRepository;
import com.abodebase.api.content.repository.LessonRepository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks the admin's section rules against a real MySQL database. Each test
 * runs in a transaction that is rolled back, so nothing is left behind.
 *
 * Tests Include:
 * Add
 * Rename
 * Reorder
 * Delete
 */
@SpringBootTest
@Transactional
class SectionServiceTest {

    private static final String ORDER_MISMATCH =
        "The sections have changed since this page loaded. Reload it and try again.";

    @Autowired
    private SectionService sectionService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ContentSectionRepository sectionRepository;

    @Autowired
    private ContentBlockRepository blockRepository;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Add
    // ============================================

    @Test
    void addsEachSectionAtTheEnd() {
        UUID lessonId = lesson("adds-at-the-end");

        SectionResponse first = sectionService.addSection(lessonId, title("  Why hash  "));
        SectionResponse second = sectionService.addSection(lessonId, title("How to hash"));
        SectionResponse third = sectionService.addSection(lessonId, title("Check a password"));

        assertThat(first.getTitle()).isEqualTo("Why hash");
        assertThat(first.getDisplayOrder()).isZero();
        assertThat(second.getDisplayOrder()).isEqualTo(1);
        assertThat(third.getDisplayOrder()).isEqualTo(2);
        assertThat(titlesInOrder(lessonId))
            .containsExactly("Why hash", "How to hash", "Check a password");
    }

    @Test
    void aBlankTitleIsStoredAsNoTitle() {
        UUID lessonId = lesson("blank-section-title");

        SectionResponse blank = sectionService.addSection(lessonId, title("   "));
        SectionResponse missing = sectionService.addSection(lessonId, title(null));

        assertThat(blank.getTitle()).isNull();
        assertThat(missing.getTitle()).isNull();
    }

    @Test
    void addRefusesAnUnknownLesson() {
        assertThatThrownBy(() -> sectionService.addSection(UUID.randomUUID(), title("Lost")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Lesson not found.");
    }

    @Test
    void addRefusesMoreThan200Sections() {
        UUID lessonId = lesson("too-many-sections");
        for (int i = 0; i < 200; i++) {
            sectionService.addSection(lessonId, title(null));
        }

        assertThatThrownBy(() -> sectionService.addSection(lessonId, title("One more")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("A lesson can have at most 200 sections.");
    }

    // ============================================
    // Rename
    // ============================================

    @Test
    void renamesASection() {
        UUID lessonId = lesson("renames-a-section");
        UUID sectionId = sectionService.addSection(lessonId, title("Old")).getId();

        SectionResponse renamed =
            sectionService.renameSection(lessonId, sectionId, title("  New  "));
        entityManager.flush();
        entityManager.clear();

        assertThat(renamed.getTitle()).isEqualTo("New");
        assertThat(sectionRepository.findById(sectionId).orElseThrow().getTitle())
            .isEqualTo("New");
    }

    @Test
    void renameRefusesASectionFromAnotherLesson() {
        UUID lessonId = lesson("rename-mine");
        UUID otherLessonId = lesson("rename-theirs");
        UUID otherSectionId = sectionService.addSection(otherLessonId, title("Theirs")).getId();

        assertThatThrownBy(() -> sectionService.renameSection(lessonId, otherSectionId, title("Mine")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Section not found.");
    }

    @Test
    void renameRefusesAnUnknownSection() {
        UUID lessonId = lesson("rename-unknown");

        assertThatThrownBy(() -> sectionService.renameSection(lessonId, UUID.randomUUID(), title("Lost")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Section not found.");
    }

    // ============================================
    // Reorder
    // ============================================

    @Test
    void savesANewOrder() {
        UUID lessonId = lesson("saves-new-order");
        UUID a = sectionService.addSection(lessonId, title("A")).getId();
        UUID b = sectionService.addSection(lessonId, title("B")).getId();
        UUID c = sectionService.addSection(lessonId, title("C")).getId();

        List<SectionResponse> result = sectionService.reorderSections(lessonId, order(c, a, b));
        entityManager.flush();
        entityManager.clear();

        assertThat(result).extracting(SectionResponse::getTitle).containsExactly("C", "A", "B");
        assertThat(result).extracting(SectionResponse::getDisplayOrder).containsExactly(0, 1, 2);
        assertThat(titlesInOrder(lessonId)).containsExactly("C", "A", "B");
    }

    @Test
    void reorderRefusesAMissingSection() {
        UUID lessonId = lesson("reorder-missing");
        UUID a = sectionService.addSection(lessonId, title("A")).getId();
        sectionService.addSection(lessonId, title("B"));

        assertOrderRefused(lessonId, order(a));
    }

    @Test
    void reorderRefusesARepeatedSection() {
        UUID lessonId = lesson("reorder-repeated");
        UUID a = sectionService.addSection(lessonId, title("A")).getId();
        UUID b = sectionService.addSection(lessonId, title("B")).getId();

        // The same two IDs, but A twice: the sets match, the sizes do not.
        assertOrderRefused(lessonId, order(a, a, b));
    }

    @Test
    void reorderRefusesAnUnknownSection() {
        UUID lessonId = lesson("reorder-unknown");
        UUID a = sectionService.addSection(lessonId, title("A")).getId();
        sectionService.addSection(lessonId, title("B"));

        assertOrderRefused(lessonId, order(a, UUID.randomUUID()));
    }

    @Test
    void reorderRefusesASectionFromAnotherLesson() {
        UUID lessonId = lesson("reorder-mine");
        UUID otherLessonId = lesson("reorder-theirs");
        UUID a = sectionService.addSection(lessonId, title("A")).getId();
        sectionService.addSection(lessonId, title("B"));
        UUID theirs = sectionService.addSection(otherLessonId, title("Theirs")).getId();

        assertOrderRefused(lessonId, order(a, theirs));
    }

    @Test
    void refusedOrderLeavesTheSectionsAsTheyWere() {
        UUID lessonId = lesson("reorder-unchanged");
        UUID a = sectionService.addSection(lessonId, title("A")).getId();
        UUID b = sectionService.addSection(lessonId, title("B")).getId();

        assertOrderRefused(lessonId, order(b, a, a));
        entityManager.flush();
        entityManager.clear();

        assertThat(titlesInOrder(lessonId)).containsExactly("A", "B");
    }

    // ============================================
    // Delete
    // ============================================

    @Test
    void deletingASectionClosesTheGap() {
        UUID lessonId = lesson("delete-closes-gap");
        sectionService.addSection(lessonId, title("A"));
        UUID b = sectionService.addSection(lessonId, title("B")).getId();
        sectionService.addSection(lessonId, title("C"));
        sectionService.addSection(lessonId, title("D"));

        sectionService.deleteSection(lessonId, b);
        entityManager.flush();
        entityManager.clear();

        List<ContentSection> left = sections(lessonId);
        assertThat(left).extracting(ContentSection::getTitle).containsExactly("A", "C", "D");
        assertThat(left).extracting(ContentSection::getDisplayOrder).containsExactly(0, 1, 2);

        // The next section goes straight after the last one, with no gap.
        assertThat(sectionService.addSection(lessonId, title("E")).getDisplayOrder())
            .isEqualTo(3);
    }

    @Test
    void deletingASectionDeletesItsBlocks() {
        UUID lessonId = lesson("delete-with-blocks");
        UUID sectionId = sectionService.addSection(lessonId, title("A")).getId();

        HeadingBlock heading = new HeadingBlock();
        heading.setSection(sectionRepository.findById(sectionId).orElseThrow());
        heading.setDisplayOrder(0);
        heading.setText("Why hash passwords");
        UUID blockId = blockRepository.save(heading).getId();
        entityManager.flush();
        entityManager.clear();

        sectionService.deleteSection(lessonId, sectionId);
        entityManager.flush();
        entityManager.clear();

        assertThat(sectionRepository.findById(sectionId)).isEmpty();
        assertThat(blockRepository.findById(blockId)).isEmpty();
    }

    @Test
    void deleteRefusesASectionFromAnotherLesson() {
        UUID lessonId = lesson("delete-mine");
        UUID otherLessonId = lesson("delete-theirs");
        UUID theirs = sectionService.addSection(otherLessonId, title("Theirs")).getId();

        assertThatThrownBy(() -> sectionService.deleteSection(lessonId, theirs))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Section not found.");
        assertThat(sectionRepository.findById(theirs)).isPresent();
    }

    // ============================================
    // Helpers
    // ============================================

    private UUID lesson(String slug) {
        LessonRequest request = new LessonRequest();
        request.setTitle("Sections test");
        request.setSlug("section-test-" + slug);
        return lessonService.createLesson(request).getId();
    }

    private SectionRequest title(String title) {
        SectionRequest request = new SectionRequest();
        request.setTitle(title);
        return request;
    }

    private SectionOrderRequest order(UUID... sectionIds) {
        SectionOrderRequest request = new SectionOrderRequest();
        request.setSectionIds(List.of(sectionIds));
        return request;
    }

    private List<ContentSection> sections(UUID lessonId) {
        UUID documentId =
            lessonRepository.findById(lessonId).orElseThrow().getDocument().getId();
        return sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(documentId);
    }

    private List<String> titlesInOrder(UUID lessonId) {
        return sections(lessonId).stream().map(ContentSection::getTitle).toList();
    }

    private void assertOrderRefused(UUID lessonId, SectionOrderRequest request) {
        assertThatThrownBy(() -> sectionService.reorderSections(lessonId, request))
            .isInstanceOf(BadRequestException.class)
            .hasMessage(ORDER_MISMATCH);
    }
}
