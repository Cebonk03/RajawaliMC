/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.damagesource;

import io.papermc.paper.world.damagesource.CombatEntry;
import io.papermc.paper.world.damagesource.FallLocationType;
import io.papermc.paper.world.damagesource.PaperCombatTrackerWrapper;
import net.minecraft.Optionull;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import org.bukkit.damage.DamageSource;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record PaperCombatEntryWrapper(net.minecraft.world.damagesource.CombatEntry handle) implements CombatEntry
{
    private static transient /* synthetic */ String PGFOXCZiAL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public DamageSource getDamageSource() {
        return new CraftDamageSource(this.handle.source());
    }

    @Override
    public float getDamage() {
        return this.handle.damage();
    }

    @Override
    public @Nullable FallLocationType getFallLocationType() {
        return Optionull.map(this.handle.fallLocation(), PaperCombatTrackerWrapper::minecraftToPaper);
    }

    @Override
    public float getFallDistance() {
        return this.handle.fallDistance();
    }
}

