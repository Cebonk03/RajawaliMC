/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block.bed;

import io.papermc.paper.block.bed.BedEnterAction;
import io.papermc.paper.block.bed.BedEnterProblem;
import io.papermc.paper.block.bed.BedRuleResult;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public record BedEnterActionImpl(BedRuleResult canSleep, BedRuleResult canSetSpawn, @Nullable BedEnterProblem problem, @Nullable Component errorMessage) implements BedEnterAction
{
    private static transient /* synthetic */ String xWoMwSWpnD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

