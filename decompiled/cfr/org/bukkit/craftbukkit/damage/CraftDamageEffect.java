/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.damage;

import net.minecraft.world.damagesource.DamageEffects;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.damage.DamageEffect;

public class CraftDamageEffect
implements DamageEffect {
    private final DamageEffects damageEffects;
    private static transient /* synthetic */ String ZIUVURbHtS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftDamageEffect(DamageEffects damageEffects) {
        this.damageEffects = damageEffects;
    }

    public DamageEffects getHandle() {
        return this.damageEffects;
    }

    @Override
    public Sound getSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().sound());
    }

    public static DamageEffect getById(String id) {
        for (DamageEffects damageEffects : DamageEffects.values()) {
            if (!damageEffects.getSerializedName().equalsIgnoreCase(id)) continue;
            return CraftDamageEffect.toBukkit(damageEffects);
        }
        return null;
    }

    public static DamageEffect toBukkit(DamageEffects damageEffects) {
        return new CraftDamageEffect(damageEffects);
    }
}

