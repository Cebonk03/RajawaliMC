// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Entity;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;

@Deprecated(since = "1.19.4")
public class BellRingEvent extends org.bukkit.event.block.BellRingEvent
{
    @ApiStatus.Internal
    public BellRingEvent(@NotNull final Block block, @NotNull final BlockFace direction, @Nullable final Entity entity) {
        super(block, direction, entity);
    }
}
