/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument.position;

import io.papermc.paper.math.FinePosition;
import io.papermc.paper.math.Position;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface ColumnFinePosition {
    public double x();

    public double z();

    default public FinePosition toPosition(double y) {
        return Position.fine(this.x(), y, this.z());
    }
}

