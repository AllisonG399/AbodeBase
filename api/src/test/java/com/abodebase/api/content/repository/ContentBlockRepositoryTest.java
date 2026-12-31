package com.abodebase.api.content.repository;

import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.CodeLanguage;
import com.abodebase.api.content.dto.ImageFormat;
import com.abodebase.api.content.entity.CodeBlock;
import com.abodebase.api.content.entity.ContentBlock;
import com.abodebase.api.content.entity.ContentDocument;
import com.abodebase.api.content.entity.ContentSection;
import com.abodebase.api.content.entity.HeadingBlock;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.entity.ImageBlock;
import com.abodebase.api.content.entity.KeyWordBlock;
import com.abodebase.api.content.entity.TextBlock;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that every block type saves into its own table and loads back as
 * its own class (joined inheritance, ADR-0004).
 *
 * Tests Include:
 * Each Type Loads As Its Own Class
 * Block Type Names Match The Migration
 * Deleting A Section Deletes Its Blocks
 */
@SpringBootTest
@Transactional
class ContentBlockRepositoryTest {

    @Autowired
    private ContentBlockRepository blockRepository;

    @Autowired
    private ContentSectionRepository sectionRepository;

    @Autowired
    private ContentDocumentRepository documentRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Each Type Loads As Its Own Class
    // ============================================

    @Test
    void eachBlockLoadsAsItsOwnClassWithItsData() {
        ContentSection section = saveSection();

        // Saved out of order, so the order must come from the query.
        Image image = saveImage(section);
        saveImageBlock(section, 4, image);
        saveKeyWord(section, 3);
        saveCode(section, 2);
        saveText(section, 1);
        saveHeading(section, 0);

        entityManager.flush();
        entityManager.clear();

        List<ContentBlock> blocks =
            blockRepository.findBySectionIdOrderByDisplayOrderAsc(section.getId());

        assertThat(blocks)
            .extracting(ContentBlock::getType)
            .containsExactly(
                BlockType.HEADING,
                BlockType.TEXT,
                BlockType.CODE,
                BlockType.KEY_WORD,
                BlockType.IMAGE
            );

        assertThat(blocks.get(0)).isInstanceOf(HeadingBlock.class);
        assertThat(((HeadingBlock) blocks.get(0)).getText()).isEqualTo("Why hash passwords");

        assertThat(blocks.get(1)).isInstanceOf(TextBlock.class);
        assertThat(((TextBlock) blocks.get(1)).getMarkdown())
            .isEqualTo("Use a **slow** hash such as `BCrypt`.");

        assertThat(blocks.get(2)).isInstanceOf(CodeBlock.class);
        CodeBlock code = (CodeBlock) blocks.get(2);
        assertThat(code.getLanguage()).isEqualTo(CodeLanguage.JAVA);
        assertThat(code.getCode()).isEqualTo("encoder.encode(password);");

        assertThat(blocks.get(3)).isInstanceOf(KeyWordBlock.class);
        KeyWordBlock keyWord = (KeyWordBlock) blocks.get(3);
        assertThat(keyWord.getTerm()).isEqualTo("Salt");
        assertThat(keyWord.getDefinition())
            .isEqualTo("Random data added to a password before hashing.");

        assertThat(blocks.get(4)).isInstanceOf(ImageBlock.class);
        ImageBlock imageBlock = (ImageBlock) blocks.get(4);
        assertThat(imageBlock.getImage().getId()).isEqualTo(image.getId());
        assertThat(imageBlock.getImage().getWidth()).isEqualTo(1600);
        assertThat(imageBlock.getDescription()).isEqualTo("A password and its salt going into a hash.");
        assertThat(imageBlock.getCaption()).isNull();

        assertThat(code.getId()).isNotNull();
        assertThat(code.getCreatedAt()).isNotNull();
    }

    // ============================================
    // Block Type Names Match The Migration
    // ============================================

    @Test
    void storesTheTypeNamesTheMigrationAllows() {
        ContentSection section = saveSection();
        saveHeading(section, 0);
        saveText(section, 1);
        saveCode(section, 2);
        saveKeyWord(section, 3);
        saveImageBlock(section, 4, null);

        entityManager.flush();

        // Read the column itself, since Hibernate writes it without a field.
        // The names must match ck_content_blocks_type in V6__.
        List<?> rows = entityManager
            .createNativeQuery(
                "SELECT block_type FROM content_blocks WHERE section_id = :sectionId ORDER BY display_order")
            .setParameter("sectionId", section.getId())
            .getResultList();
        List<String> types = rows.stream().map(Object::toString).toList();

        assertThat(types).containsExactly("HEADING", "TEXT", "CODE", "KEY_WORD", "IMAGE");
    }

    // ============================================
    // Deleting A Section Deletes Its Blocks
    // ============================================

    @Test
    void deletingASectionDeletesItsBlocksAndTheirTypeRows() {
        ContentSection section = saveSection();
        HeadingBlock heading = saveHeading(section, 0);
        TextBlock text = saveText(section, 1);
        CodeBlock code = saveCode(section, 2);
        KeyWordBlock keyWord = saveKeyWord(section, 3);
        Image image = saveImage(section);
        ImageBlock imageBlock = saveImageBlock(section, 4, image);

        entityManager.flush();
        entityManager.clear();

        // The database's ON DELETE CASCADE removes the blocks, and from them
        // the rows in each type's table.
        sectionRepository.deleteById(section.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(blockRepository.findBySectionIdOrderByDisplayOrderAsc(section.getId())).isEmpty();
        assertThat(countRows("heading_blocks", heading.getId())).isZero();
        assertThat(countRows("text_blocks", text.getId())).isZero();
        assertThat(countRows("code_blocks", code.getId())).isZero();
        assertThat(countRows("key_word_blocks", keyWord.getId())).isZero();
        assertThat(countRows("image_blocks", imageBlock.getId())).isZero();
        // The image outlives its block: the API decides when it is no longer used.
        assertThat(imageRepository.findById(image.getId())).isPresent();
    }

    // ============================================
    // Helpers
    // ============================================

    private ContentSection saveSection() {
        ContentSection section = new ContentSection();
        section.setDocument(documentRepository.save(new ContentDocument()));
        section.setTitle("Hash before you save");
        section.setDisplayOrder(0);
        return sectionRepository.save(section);
    }

    private HeadingBlock saveHeading(ContentSection section, int displayOrder) {
        HeadingBlock block = new HeadingBlock();
        block.setSection(section);
        block.setDisplayOrder(displayOrder);
        block.setText("Why hash passwords");
        return blockRepository.save(block);
    }

    private TextBlock saveText(ContentSection section, int displayOrder) {
        TextBlock block = new TextBlock();
        block.setSection(section);
        block.setDisplayOrder(displayOrder);
        block.setMarkdown("Use a **slow** hash such as `BCrypt`.");
        return blockRepository.save(block);
    }

    private CodeBlock saveCode(ContentSection section, int displayOrder) {
        CodeBlock block = new CodeBlock();
        block.setSection(section);
        block.setDisplayOrder(displayOrder);
        block.setLanguage(CodeLanguage.JAVA);
        block.setCode("encoder.encode(password);");
        return blockRepository.save(block);
    }

    private KeyWordBlock saveKeyWord(ContentSection section, int displayOrder) {
        KeyWordBlock block = new KeyWordBlock();
        block.setSection(section);
        block.setDisplayOrder(displayOrder);
        block.setTerm("Salt");
        block.setDefinition("Random data added to a password before hashing.");
        return blockRepository.save(block);
    }

    private Image saveImage(ContentSection section) {
        return imageRepository.save(new Image(
            section.getDocument().getId(),
            "test/block-" + UUID.randomUUID(),
            "https://res.cloudinary.com/demo/image/upload/salt.webp",
            1600,
            900,
            245_000,
            ImageFormat.WEBP
        ));
    }

    private ImageBlock saveImageBlock(ContentSection section, int displayOrder, Image image) {
        ImageBlock block = new ImageBlock();
        block.setSection(section);
        block.setDisplayOrder(displayOrder);
        block.setImage(image);
        block.setDescription("A password and its salt going into a hash.");
        return blockRepository.save(block);
    }

    // The table names are fixed in this file, never typed by a user.
    private long countRows(String table, UUID blockId) {
        Number count = (Number) entityManager
            .createNativeQuery("SELECT COUNT(*) FROM " + table + " WHERE block_id = :blockId")
            .setParameter("blockId", blockId)
            .getSingleResult();
        return count.longValue();
    }
}
