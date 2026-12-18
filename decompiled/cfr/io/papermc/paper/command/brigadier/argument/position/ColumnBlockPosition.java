/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument.position;

import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.Position;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface ColumnBlockPosition {
    public int blockX();

    public int blockZ();

    default public BlockPosition toPosition(int y) {
        return Position.block(this.blockX(), y, this.blockZ());
    }
}

