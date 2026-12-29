package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockType;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Every BlockHandler, by type. Spring passes in each handler bean; a block
 * type without one, or with two, stops the API from starting, so a new type
 * can never be half added.
 */
@Component
public class BlockHandlers {

    private final Map<BlockType, BlockHandler> handlers = new EnumMap<>(BlockType.class);

    public BlockHandlers(List<BlockHandler> handlerList) {
        for (BlockHandler handler : handlerList) {
            if (handlers.put(handler.type(), handler) != null) {
                throw new IllegalStateException("Two handlers for block type " + handler.type());
            }
        }
        for (BlockType type : BlockType.values()) {
            if (!handlers.containsKey(type)) {
                throw new IllegalStateException("No handler for block type " + type);
            }
        }
    }

    public BlockHandler forType(BlockType type) {
        return handlers.get(type);
    }
}
