package com.abodebase.api.content.service.block;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.ImageBlockRequest;
import com.abodebase.api.content.dto.ImageBlockResponse;
import com.abodebase.api.content.dto.ImageResponse;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.entity.ImageBlock;
import com.abodebase.api.content.repository.ImageRepository;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
public class ImageBlockHandler extends TypedBlockHandler<ImageBlock, ImageBlockRequest> {

    private final ImageRepository imageRepository;

    public ImageBlockHandler(ImageRepository imageRepository) {
        super(ImageBlock.class, ImageBlockRequest.class);
        this.imageRepository = imageRepository;
    }

    @Override
    public BlockType type() {
        return BlockType.IMAGE;
    }

    @Override
    protected ImageBlock newBlock() {
        return new ImageBlock();
    }

    // Never called: an image block always needs its lesson (the other fill).
    @Override
    protected void fill(ImageBlock block, ImageBlockRequest request) {
        throw new UnsupportedOperationException("An image block needs its lesson's document.");
    }

    // The image must be one uploaded to this lesson, so one lesson can't show
    // (or later delete) another's. The description and caption are kept as
    // written.
    @Override
    protected void fill(ImageBlock block, ImageBlockRequest request, UUID documentId) {
        Image image = null;
        if (request.getImageId() != null) {
            image = imageRepository.findByIdAndDocumentId(request.getImageId(), documentId)
                .orElseThrow(() -> new BadRequestException("Image not found."));
        }
        block.setImage(image);
        block.setDescription(blankToNull(request.getDescription()));
        block.setCaption(blankToNull(request.getCaption()));
    }

    @Override
    protected BlockResponse describe(ImageBlock block) {
        Image image = block.getImage();
        return new ImageBlockResponse(
            block.getId(),
            block.getDisplayOrder(),
            image == null
                ? null
                : new ImageResponse(image.getId(), image.getUrl(), image.getWidth(), image.getHeight()),
            block.getDescription(),
            block.getCaption()
        );
    }

    // Only called once problem() finds nothing, so the image is there.
    @Override
    protected PublishedBlock publish(ImageBlock block) {
        Image image = block.getImage();
        return new PublishedBlock.Image(
            block.getId(),
            image.getId(),
            image.getUrl(),
            image.getWidth(),
            image.getHeight(),
            block.getDescription(),
            block.getCaption()
        );
    }

    // Read inside "Fix N things before publishing: ...", so it names the
    // missing part. A description is required for screen readers (ADR-0007).
    @Override
    protected String problem(ImageBlock block) {
        if (block.getImage() == null) {
            return "an image block with no image";
        }
        if (block.getDescription() == null) {
            return "an image with no description";
        }
        return null;
    }

    @Override
    protected Set<Image> images(ImageBlock block) {
        return block.getImage() == null ? Set.of() : Set.of(block.getImage());
    }
}
