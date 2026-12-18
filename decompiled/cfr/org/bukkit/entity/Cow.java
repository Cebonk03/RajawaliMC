/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.AbstractCow;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Cow
extends AbstractCow {
    public Variant getVariant();

    public void setVariant(Variant var1);

    public static interface Variant
    extends Keyed {
        public static final Variant COLD = Variant.getVariant("cold");
        public static final Variant TEMPERATE = Variant.getVariant("temperate");
        public static final Variant WARM = Variant.getVariant("warm");

        private static Variant getVariant(String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.COW_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
    }
}

