// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import com.google.common.collect.Lists;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import java.util.Locale;
import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.bukkit.Keyed;
import org.bukkit.util.OldEnum;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Frog extends Animals
{
    @Nullable
    Entity getTongueTarget();
    
    void setTongueTarget(@Nullable final Entity p0);
    
    @NotNull
    Variant getVariant();
    
    void setVariant(@NotNull final Variant p0);
    
    public interface Variant extends OldEnum<Variant>, Keyed
    {
        public static final Variant COLD = getVariant("cold");
        public static final Variant TEMPERATE = getVariant("temperate");
        public static final Variant WARM = getVariant("warm");
        
        @NotNull
        default Variant getVariant(@NotNull final String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.FROG_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Variant valueOf(@NotNull final String name) {
            final Variant variant = RegistryAccess.registryAccess().getRegistry(RegistryKey.FROG_VARIANT).get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
            Preconditions.checkArgument(variant != null, "No frog variant found with the name %s", name);
            return variant;
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Variant[] values() {
            return Lists.newArrayList((Iterable<?>)RegistryAccess.registryAccess().getRegistry(RegistryKey.FROG_VARIANT)).toArray(new Variant[0]);
        }
    }
}
