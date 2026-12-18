// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.potion;

import com.google.common.base.Preconditions;
import org.bukkit.potion.PotionEffectTypeCategory;
import net.minecraft.world.effect.MobEffectCategory;

public final class CraftPotionEffectTypeCategory
{
    public static PotionEffectTypeCategory minecraftToBukkit(final MobEffectCategory minecraft) {
        Preconditions.checkArgument(minecraft != null);
        return PotionEffectTypeCategory.valueOf(minecraft.name());
    }
    
    public static MobEffectCategory bukkitToMinecraft(final PotionEffectTypeCategory bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return MobEffectCategory.valueOf(bukkit.name());
    }
}
