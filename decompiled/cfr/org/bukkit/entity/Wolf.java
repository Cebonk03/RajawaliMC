/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.entity.CollarColorable;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.DyeColor;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Sittable;
import org.bukkit.entity.Tameable;
import org.jetbrains.annotations.NotNull;

public interface Wolf
extends Tameable,
Sittable,
CollarColorable {
    public boolean isAngry();

    public void setAngry(boolean var1);

    @Override
    @NotNull
    public DyeColor getCollarColor();

    @Override
    public void setCollarColor(@NotNull DyeColor var1);

    public boolean isWet();

    public float getTailAngle();

    public boolean isInterested();

    public void setInterested(boolean var1);

    @NotNull
    public Variant getVariant();

    public void setVariant(@NotNull Variant var1);

    @NotNull
    public SoundVariant getSoundVariant();

    public void setSoundVariant(@NotNull SoundVariant var1);

    public static interface SoundVariant
    extends Keyed {
        public static final SoundVariant ANGRY = SoundVariant.getSoundVariant("angry");
        public static final SoundVariant BIG = SoundVariant.getSoundVariant("big");
        public static final SoundVariant CLASSIC = SoundVariant.getSoundVariant("classic");
        public static final SoundVariant CUTE = SoundVariant.getSoundVariant("cute");
        public static final SoundVariant GRUMPY = SoundVariant.getSoundVariant("grumpy");
        public static final SoundVariant PUGLIN = SoundVariant.getSoundVariant("puglin");
        public static final SoundVariant SAD = SoundVariant.getSoundVariant("sad");

        @NotNull
        private static SoundVariant getSoundVariant(@NotNull String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.WOLF_SOUND_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
    }

    public static interface Variant
    extends Keyed {
        public static final Variant ASHEN = Variant.getVariant("ashen");
        public static final Variant BLACK = Variant.getVariant("black");
        public static final Variant CHESTNUT = Variant.getVariant("chestnut");
        public static final Variant PALE = Variant.getVariant("pale");
        public static final Variant RUSTY = Variant.getVariant("rusty");
        public static final Variant SNOWY = Variant.getVariant("snowy");
        public static final Variant SPOTTED = Variant.getVariant("spotted");
        public static final Variant STRIPED = Variant.getVariant("striped");
        public static final Variant WOODS = Variant.getVariant("woods");

        @NotNull
        private static Variant getVariant(@NotNull String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.WOLF_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
    }
}

