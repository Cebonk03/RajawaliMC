/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import net.minecraft.world.level.entity.Visibility;

public enum FullChunkStatus {
    INACCESSIBLE(Visibility.HIDDEN, false, true, false, false, false),
    FULL(Visibility.TRACKED, true, true, true, false, false),
    BLOCK_TICKING(Visibility.TRACKED, true, true, true, true, false),
    ENTITY_TICKING(Visibility.TICKING, true, true, true, true, true);

    public final int ordinal = this.ordinal();
    public final Visibility visibility;
    public final boolean isAccessible;
    public final boolean isOrAfterInaccessible;
    public final boolean isOrAfterFull;
    public final boolean isOrAfterBlockTicking;
    public final boolean isOrAfterEntityTicking;

    private FullChunkStatus(Visibility visibility, boolean isAccessible, boolean isOrAfterInaccessible, boolean isOrAfterFull, boolean isOrAfterBlockTicking, boolean isOrAfterEntityTicking) {
        this.visibility = visibility;
        this.isAccessible = isAccessible;
        this.isOrAfterInaccessible = isOrAfterInaccessible;
        this.isOrAfterFull = isOrAfterFull;
        this.isOrAfterBlockTicking = isOrAfterBlockTicking;
        this.isOrAfterEntityTicking = isOrAfterEntityTicking;
    }

    public boolean isOrAfter(FullChunkStatus status) {
        return this.ordinal >= status.ordinal;
    }
}

