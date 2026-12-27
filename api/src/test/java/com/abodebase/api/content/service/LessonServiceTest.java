package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.AdminLessonResponse;
import com.abodebase.api.content.dto.LessonCountsResponse;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.PageResponse;
import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.repository.LessonRepository;
import com.abodebase.api.content.repository.TopicRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks the admin's lesson rules against a real MySQL database. Each test
 * runs in a transaction that is rolled back, so nothing is left behind.
 *
 * Tests Include:
 * Create
 * Topics
 * Publishing
 * Editing A Published Lesson
 * Editing The Web Address
 * Unknown Lesson
 * Listing
 */
@SpringBootTest
@Transactional
class LessonServiceTest {

    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private TopicRepository topicRepository;

    // ============================================
    // Create
    // ============================================

    @Test
    void createsALessonAsADraftWithItsOwnDocument() {
        AdminLessonResponse created = lessonService.createLesson(
            request("  Hashing passwords  ", "hashing-passwords", "Store a hash.", Area.BACK_END)
        );

        assertThat(created.getId()).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Hashing passwords");
        assertThat(created.getStatus()).isEqualTo(LessonStatus.DRAFT);
        assertThat(created.getPublishedAt()).isNull();
        assertThat(lessonRepository.findById(created.getId()).orElseThrow().getDocument())
            .isNotNull();
    }

    @Test
    void aDraftCanBeSavedWithoutSummaryOrArea() {
        AdminLessonResponse created = lessonService.createLesson(
            request("Just a title", "just-a-title", "   ", null)
        );

        // A summary of only spaces is stored as empty, not as written.
        assertThat(created.getSummary()).isNull();
        assertThat(created.getArea()).isNull();
    }

    @Test
    void createRefusesAWebAddressAlreadyUsed() {
        lessonService.createLesson(request("First", "same-slug", null, null));

        assertThatThrownBy(() -> lessonService.createLesson(request("Second", "same-slug", null, null)))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Another lesson already uses this web address.");
    }

    // ============================================
    // Topics
    // ============================================

    @Test
    void topicsAreReusedWhateverTheirCase() {
        LessonRequest first = request("First", "first", null, null);
        first.setTopics(List.of("JavaScript"));
        lessonService.createLesson(first);

        LessonRequest second = request("Second", "second", null, null);
        second.setTopics(List.of("javascript"));
        AdminLessonResponse created = lessonService.createLesson(second);

        // The existing spelling is kept, and only one topic exists (ADR-0016).
        assertThat(created.getTopics()).containsExactly("JavaScript");
        assertThat(topicRepository.findAll())
            .filteredOn(topic -> topic.getSlug().equals("javascript"))
            .hasSize(1);
    }

    @Test
    void theSameTopicTwiceInOneRequestBecomesOne() {
        LessonRequest request = request("Lesson", "lesson", null, null);
        request.setTopics(List.of("Spring  Boot", "spring boot", "MySQL"));

        AdminLessonResponse created = lessonService.createLesson(request);

        assertThat(created.getTopics()).containsExactly("MySQL", "Spring Boot");
    }

    @Test
    void aTopicWithNoLettersOrNumbersIsRefused() {
        LessonRequest request = request("Lesson", "lesson", null, null);
        request.setTopics(List.of("..."));

        assertThatThrownBy(() -> lessonService.createLesson(request))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("\"...\" can't be used as a language or tool.");
    }

    // ============================================
    // Publishing
    // ============================================

    @Test
    void publishingNeedsASummaryAndAnArea() {
        UUID id = lessonService.createLesson(request("Draft", "draft", null, null)).getId();

        assertThatThrownBy(() -> lessonService.changeStatus(id, LessonStatus.PUBLISHED))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Add an \"In short\" sentence and an area before publishing.");
    }

    @Test
    void publishingNamesOnlyWhatIsMissing() {
        UUID id = lessonService.createLesson(request("Draft", "draft", "Has a summary.", null)).getId();

        assertThatThrownBy(() -> lessonService.changeStatus(id, LessonStatus.PUBLISHED))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Add an area before publishing.");
    }

    @Test
    void theFirstPublishDateIsKeptWhenPublishedAgain() {
        UUID id = readyLesson("ready-lesson");

        LocalDateTime firstPublished = lessonService.changeStatus(id, LessonStatus.PUBLISHED).getPublishedAt();
        lessonService.changeStatus(id, LessonStatus.DRAFT);
        AdminLessonResponse republished = lessonService.changeStatus(id, LessonStatus.PUBLISHED);

        assertThat(firstPublished).isNotNull();
        assertThat(republished.getStatus()).isEqualTo(LessonStatus.PUBLISHED);
        assertThat(republished.getPublishedAt()).isEqualTo(firstPublished);
    }

    @Test
    void aLessonCanBeArchived() {
        UUID id = lessonService.createLesson(request("Old", "old", null, null)).getId();

        AdminLessonResponse archived = lessonService.changeStatus(id, LessonStatus.ARCHIVED);

        assertThat(archived.getStatus()).isEqualTo(LessonStatus.ARCHIVED);
    }

    // ============================================
    // Editing A Published Lesson
    // ============================================

    @Test
    void aPublishedWebAddressCannotChange() {
        UUID id = readyLesson("locked-slug");
        lessonService.changeStatus(id, LessonStatus.PUBLISHED);

        LessonRequest edit = request("Ready", "new-slug", "Ready to read.", Area.BACK_END);

        assertThatThrownBy(() -> lessonService.updateLesson(id, edit))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("The web address can't change while the lesson is published. Unpublish it first.");
    }

    @Test
    void aPublishedLessonCannotLoseItsSummary() {
        UUID id = readyLesson("keeps-summary");
        lessonService.changeStatus(id, LessonStatus.PUBLISHED);

        LessonRequest edit = request("Ready", "keeps-summary", "", Area.BACK_END);

        assertThatThrownBy(() -> lessonService.updateLesson(id, edit))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Add an \"In short\" sentence before publishing.");
    }

    @Test
    void aPublishedLessonCanBeEditedOtherwise() {
        UUID id = readyLesson("edit-me");
        lessonService.changeStatus(id, LessonStatus.PUBLISHED);

        AdminLessonResponse edited = lessonService.updateLesson(
            id,
            request("A better title", "edit-me", "A better summary.", Area.SECURITY)
        );

        assertThat(edited.getTitle()).isEqualTo("A better title");
        assertThat(edited.getArea()).isEqualTo(Area.SECURITY);
        assertThat(edited.getStatus()).isEqualTo(LessonStatus.PUBLISHED);
    }

    // ============================================
    // Editing The Web Address
    // ============================================

    @Test
    void aDraftCanKeepOrChangeItsOwnWebAddress() {
        UUID id = lessonService.createLesson(request("Draft", "draft-slug", null, null)).getId();

        assertThat(lessonService.updateLesson(id, request("Draft", "draft-slug", null, null)).getSlug())
            .isEqualTo("draft-slug");
        assertThat(lessonService.updateLesson(id, request("Draft", "renamed", null, null)).getSlug())
            .isEqualTo("renamed");
    }

    @Test
    void editingCannotTakeAnotherLessonsWebAddress() {
        lessonService.createLesson(request("Taken", "taken", null, null));
        UUID id = lessonService.createLesson(request("Mine", "mine", null, null)).getId();

        assertThatThrownBy(() -> lessonService.updateLesson(id, request("Mine", "taken", null, null)))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Another lesson already uses this web address.");
    }

    // ============================================
    // Unknown Lesson
    // ============================================

    @Test
    void anUnknownLessonIsRefused() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> lessonService.getLesson(unknown))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Lesson not found.");
        assertThatThrownBy(() -> lessonService.changeStatus(unknown, LessonStatus.PUBLISHED))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Lesson not found.");
    }

    // ============================================
    // Listing
    // ============================================

    @Test
    void lessonsAreListedOnePageAtATime() {
        lessonService.createLesson(request("One", "one", null, null));
        lessonService.createLesson(request("Two", "two", null, null));
        lessonService.createLesson(request("Three", "three", null, null));

        PageResponse<AdminLessonResponse> firstPage = lessonService.listLessons(0, 2, null, null);

        assertThat(firstPage.getItems()).hasSize(2);
        assertThat(firstPage.getPage()).isZero();
        assertThat(firstPage.getSize()).isEqualTo(2);
        assertThat(firstPage.getTotalItems()).isGreaterThanOrEqualTo(3);
        assertThat(firstPage.getTotalPages()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void oneLessonCanBeRead() {
        UUID id = lessonService.createLesson(request("Read me", "read-me", null, null)).getId();

        assertThat(lessonService.getLesson(id).getTitle()).isEqualTo("Read me");
    }

    @Test
    void theListCanShowOneStatus() {
        lessonService.createLesson(request("Still a draft", "status-draft", null, null));
        UUID published = readyLesson("status-published");
        lessonService.changeStatus(published, LessonStatus.PUBLISHED);

        PageResponse<AdminLessonResponse> list =
            lessonService.listLessons(0, 50, LessonStatus.PUBLISHED, null);

        assertThat(list.getItems())
            .extracting(AdminLessonResponse::getStatus)
            .containsOnly(LessonStatus.PUBLISHED);
        assertThat(list.getItems())
            .extracting(AdminLessonResponse::getSlug)
            .contains("status-published")
            .doesNotContain("status-draft");
    }

    @Test
    void titleSearchIgnoresCase() {
        lessonService.createLesson(request("How to center a div", "center-a-div", null, null));

        assertThat(lessonService.listLessons(0, 50, null, "DIV").getItems())
            .extracting(AdminLessonResponse::getSlug)
            .contains("center-a-div");
    }

    @Test
    void symbolsInTheSearchAreMatchedLiterally() {
        lessonService.createLesson(request("100% CSS", "hundred-percent", null, null));
        lessonService.createLesson(request("1000 tips", "thousand-tips", null, null));
        lessonService.createLesson(request("my_var explained", "underscore-var", null, null));
        lessonService.createLesson(request("myxvar explained", "letter-var", null, null));

        // Unescaped, % would also match "1000 tips" and _ would also match "myxvar".
        assertThat(lessonService.listLessons(0, 50, null, "100%").getItems())
            .extracting(AdminLessonResponse::getSlug)
            .contains("hundred-percent")
            .doesNotContain("thousand-tips");
        assertThat(lessonService.listLessons(0, 50, null, "my_var").getItems())
            .extracting(AdminLessonResponse::getSlug)
            .contains("underscore-var")
            .doesNotContain("letter-var");
    }

    @Test
    void aBlankSearchListsEverything() {
        lessonService.createLesson(request("First", "blank-first", null, null));
        lessonService.createLesson(request("Second", "blank-second", null, null));

        long everything = lessonService.listLessons(0, 1, null, null).getTotalItems();

        assertThat(lessonService.listLessons(0, 1, null, "   ").getTotalItems())
            .isEqualTo(everything);
    }

    @Test
    void countsLessonsInEachStatus() {
        // Compared with the counts before, so other lessons in the database don't matter.
        LessonCountsResponse before = lessonService.countLessons();

        lessonService.createLesson(request("Counted draft", "counted-draft", null, null));
        UUID published = readyLesson("counted-published");
        lessonService.changeStatus(published, LessonStatus.PUBLISHED);

        LessonCountsResponse after = lessonService.countLessons();

        assertThat(after.getDraft()).isEqualTo(before.getDraft() + 1);
        assertThat(after.getPublished()).isEqualTo(before.getPublished() + 1);
        assertThat(after.getArchived()).isEqualTo(before.getArchived());
        assertThat(after.getAll()).isEqualTo(before.getAll() + 2);
    }

    // ============================================
    // Helpers
    // ============================================

    private LessonRequest request(String title, String slug, String summary, Area area) {
        LessonRequest request = new LessonRequest();
        request.setTitle(title);
        request.setSlug(slug);
        request.setSummary(summary);
        request.setArea(area);
        return request;
    }

    // A draft with everything publishing needs.
    private UUID readyLesson(String slug) {
        return lessonService.createLesson(
            request("Ready", slug, "Ready to read.", Area.BACK_END)
        ).getId();
    }
}
