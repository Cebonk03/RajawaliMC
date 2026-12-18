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
import org.bukkit.DyeColor;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.entity.CollarColorable;

public interface Cat extends Tameable, Sittable, CollarColorable
{
    @NotNull
    Type getCatType();
    
    void setCatType(@NotNull final Type p0);
    
    @NotNull
    DyeColor getCollarColor();
    
    void setCollarColor(@NotNull final DyeColor p0);
    
    void setLyingDown(final boolean p0);
    
    boolean isLyingDown();
    
    void setHeadUp(final boolean p0);
    
    boolean isHeadUp();
    
    public interface Type extends OldEnum<Type>, Keyed
    {
        public static final Type ALL_BLACK = getType("all_black");
        public static final Type BLACK = getType("black");
        public static final Type BRITISH_SHORTHAIR = getType("british_shorthair");
        public static final Type CALICO = getType("calico");
        public static final Type JELLIE = getType("jellie");
        public static final Type PERSIAN = getType("persian");
        public static final Type RAGDOLL = getType("ragdoll");
        public static final Type RED = getType("red");
        public static final Type SIAMESE = getType("siamese");
        public static final Type TABBY = getType("tabby");
        public static final Type WHITE = getType("white");
        
        @NotNull
        default Type getType(@NotNull final String key) {
            return RegistryAccess.registryAccess().getRegistry(RegistryKey.CAT_VARIANT).getOrThrow(NamespacedKey.minecraft(key));
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Type valueOf(@NotNull final String name) {
            final Type type = RegistryAccess.registryAccess().getRegistry(RegistryKey.CAT_VARIANT).get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
            Preconditions.checkArgument(type != null, "No cat type found with the name %s", name);
            return type;
        }
        
        @Deprecated(since = "1.21", forRemoval = true)
        @NotNull
        @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
        default Type[] values() {
            return Lists.newArrayList((Iterable<?>)RegistryAccess.registryAccess().getRegistry(RegistryKey.CAT_VARIANT)).toArray(new Type[0]);
        }
    }
}
