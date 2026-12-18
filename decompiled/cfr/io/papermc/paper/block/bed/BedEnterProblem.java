/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block.bed;

import io.papermc.paper.block.bed.BedEnterActionBridge;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface BedEnterProblem {
    public static final BedEnterProblem TOO_FAR_AWAY = BedEnterActionBridge.instance().createTooFarAwayProblem();
    public static final BedEnterProblem OBSTRUCTED = BedEnterActionBridge.instance().createObstructedProblem();
    public static final BedEnterProblem NOT_SAFE = BedEnterActionBridge.instance().createNotSafeProblem();
    public static final BedEnterProblem EXPLOSION = BedEnterActionBridge.instance().createExplosionProblem();
    public static final BedEnterProblem OTHER = BedEnterActionBridge.instance().createOtherProblem();

    public @Nullable Component errorMessage();
}

