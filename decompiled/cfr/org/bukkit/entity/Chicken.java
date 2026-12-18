/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Animals;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Chicken
extends Animals {
    public Variant getVariant();

    public void setVariant(Variant var1);

    public boolean isChickenJockey();

    public void setIsChickenJockey(boolean var1);

    public int getEggLayTime();

    public void setEggLayTime(int var1);

    public static interface Variant
    extends Keyed {
        public static final Variant COLD = Variant.getVariant("cold");
        public static final Variant TEMPERATE = Variant.getVariant("temperate");
        public static final Variant WARM = Variant.getVariant("warm");

        private static Variant getVariant(String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.CHICKEN_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
    }
}

