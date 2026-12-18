/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block.bed;

import io.papermc.paper.block.bed.BedRuleResultImpl;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public sealed interface BedRuleResult
permits BedRuleResultImpl {
    public static final BedRuleResult ALLOWED = new BedRuleResultImpl(true);
    public static final BedRuleResult TOO_MUCH_LIGHT = new BedRuleResultImpl(false);
    public static final BedRuleResult NEVER = new BedRuleResultImpl(false);

    public boolean success();
}

