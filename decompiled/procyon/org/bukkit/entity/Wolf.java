// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.bukkit.Keyed;
import org.jetbrains.annotations.NotNull;
import org.bukkit.DyeColor;
import io.papermc.paper.entity.CollarColorable;

public interface Wolf extends Tameable, Sittable, CollarColorable
{
    boolean isAngry();
    
    void setAngry(final boolean p0);
    
    @NotNull
    DyeColor getCollarColor();
    
    void setCollarColor(@NotNull final DyeColor p0);
    
    boolean isWet();
    
    float getTailAngle();
    
    boolean isInterested();
    
    void setInterested(final boolean p0);
    
    @NotNull
    Variant getVariant();
    
    void setVariant(@NotNull final Variant p0);
    
    @NotNull
    SoundVariant getSoundVariant();
    
    void setSoundVariant(@NotNull final SoundVariant p0);
    
    public interface Variant extends Keyed
    {
        public static final Variant ASHEN = getVariant("ashen");
        public static final Variant BLACK = getVariant("black");
        public static final Variant CHESTNUT = getVariant("chestnut");
        public static final Variant PALE = getVariant("pale");
        public static final Variant RUSTY = getVariant("rusty");
        public static final Variant SNOWY = getVariant("snowy");
        public static final Variant SPOTTED = getVariant("spotted");
        public static final Variant STRIPED = getVariant("striped");
        public static final Variant WOODS = getVariant("woods");
        
        @NotNull
        default Variant getVariant(@NotNull final String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.WOLF_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
    }
    
    public interface SoundVariant extends Keyed
    {
        public static final SoundVariant ANGRY = getSoundVariant("angry");
        public static final SoundVariant BIG = getSoundVariant("big");
        public static final SoundVariant CLASSIC = getSoundVariant("classic");
        public static final SoundVariant CUTE = getSoundVariant("cute");
        public static final SoundVariant GRUMPY = getSoundVariant("grumpy");
        public static final SoundVariant PUGLIN = getSoundVariant("puglin");
        public static final SoundVariant SAD = getSoundVariant("sad");
        
        @NotNull
        default SoundVariant getSoundVariant(@NotNull final String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.WOLF_SOUND_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
    }
}
