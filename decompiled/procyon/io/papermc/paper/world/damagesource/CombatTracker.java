// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.damagesource;

import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface CombatTracker
{
    LivingEntity getEntity();
    
    List<CombatEntry> getCombatEntries();
    
    void setCombatEntries(final List<CombatEntry> p0);
    
    CombatEntry computeMostSignificantFall();
    
    boolean isInCombat();
    
    boolean isTakingDamage();
    
    int getCombatDuration();
    
    void addCombatEntry(final CombatEntry p0);
    
    Component getDeathMessage();
    
    void resetCombatState();
    
    FallLocationType calculateFallLocationType();
}
