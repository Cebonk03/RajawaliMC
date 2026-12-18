// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.bed;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface BedEnterProblem
{
    public static final BedEnterProblem TOO_FAR_AWAY = BedEnterActionBridge.instance().createTooFarAwayProblem();
    public static final BedEnterProblem OBSTRUCTED = BedEnterActionBridge.instance().createObstructedProblem();
    public static final BedEnterProblem NOT_SAFE = BedEnterActionBridge.instance().createNotSafeProblem();
    public static final BedEnterProblem EXPLOSION = BedEnterActionBridge.instance().createExplosionProblem();
    public static final BedEnterProblem OTHER = BedEnterActionBridge.instance().createOtherProblem();
    
    Component errorMessage();
}
