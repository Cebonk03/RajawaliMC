// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.damage;

import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import net.minecraft.world.damagesource.DamageEffects;
import org.bukkit.damage.DamageEffect;

public class CraftDamageEffect implements DamageEffect
{
    private final DamageEffects damageEffects;
    
    public CraftDamageEffect(final DamageEffects damageEffects) {
        this.damageEffects = damageEffects;
    }
    
    public DamageEffects getHandle() {
        return this.damageEffects;
    }
    
    @Override
    public Sound getSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().sound());
    }
    
    public static DamageEffect getById(final String id) {
        for (final DamageEffects damageEffects : DamageEffects.values()) {
            if (damageEffects.getSerializedName().equalsIgnoreCase(id)) {
                return toBukkit(damageEffects);
            }
        }
        return null;
    }
    
    public static DamageEffect toBukkit(final DamageEffects damageEffects) {
        return new CraftDamageEffect(damageEffects);
    }
}
