/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.potion;

import com.google.common.base.Preconditions;
import net.minecraft.world.effect.MobEffectCategory;
import org.bukkit.potion.PotionEffectTypeCategory;

public final class CraftPotionEffectTypeCategory {
    private static transient /* synthetic */ String TnpqGCFvXj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static PotionEffectTypeCategory minecraftToBukkit(MobEffectCategory minecraft) {
        Preconditions.checkArgument(minecraft != null);
        return PotionEffectTypeCategory.valueOf(minecraft.name());
    }

    public static MobEffectCategory bukkitToMinecraft(PotionEffectTypeCategory bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return MobEffectCategory.valueOf(bukkit.name());
    }
}

