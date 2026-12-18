/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.damagesource;

import io.papermc.paper.world.damagesource.CombatEntry;
import io.papermc.paper.world.damagesource.FallLocationType;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface CombatTracker {
    public LivingEntity getEntity();

    public List<CombatEntry> getCombatEntries();

    public void setCombatEntries(List<CombatEntry> var1);

    public @Nullable CombatEntry computeMostSignificantFall();

    public boolean isInCombat();

    public boolean isTakingDamage();

    public int getCombatDuration();

    public void addCombatEntry(CombatEntry var1);

    public Component getDeathMessage();

    public void resetCombatState();

    public @Nullable FallLocationType calculateFallLocationType();
}

