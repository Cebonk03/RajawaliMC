/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block.bed;

import io.papermc.paper.block.bed.BedEnterProblem;
import io.papermc.paper.block.bed.BedRuleResult;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface BedEnterAction {
    public BedRuleResult canSleep();

    public BedRuleResult canSetSpawn();

    public @Nullable BedEnterProblem problem();

    public @Nullable Component errorMessage();
}

