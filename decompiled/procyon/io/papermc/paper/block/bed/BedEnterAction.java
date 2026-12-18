// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.bed;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
@ApiStatus.Experimental
public interface BedEnterAction
{
    BedRuleResult canSleep();
    
    BedRuleResult canSetSpawn();
    
    BedEnterProblem problem();
    
    Component errorMessage();
}
