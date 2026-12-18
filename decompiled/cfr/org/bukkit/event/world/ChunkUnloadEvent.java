/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.world;

import org.bukkit.Chunk;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.ChunkEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class ChunkUnloadEvent
extends ChunkEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private boolean saveChunk;
    private static transient /* synthetic */ String UlKPHUIuUC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ChunkUnloadEvent(@NotNull Chunk chunk) {
        this(chunk, true);
    }

    @ApiStatus.Internal
    public ChunkUnloadEvent(@NotNull Chunk chunk, boolean save) {
        super(chunk);
        this.saveChunk = save;
    }

    public boolean isSaveChunk() {
        return this.saveChunk;
    }

    public void setSaveChunk(boolean saveChunk) {
        this.saveChunk = saveChunk;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

