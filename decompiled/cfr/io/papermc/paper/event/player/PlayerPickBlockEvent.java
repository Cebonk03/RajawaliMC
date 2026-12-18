/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.player;

import io.papermc.paper.event.player.PlayerPickItemEvent;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerPickBlockEvent
extends PlayerPickItemEvent {
    private final Block block;
    private static transient /* synthetic */ String bvvavpZbqc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerPickBlockEvent(Player player, Block block, boolean includeData, int targetSlot, int sourceSlot) {
        super(player, includeData, targetSlot, sourceSlot);
        this.block = block;
    }

    public Block getBlock() {
        return this.block;
    }
}

