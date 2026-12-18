// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.banner;

import com.google.common.collect.Lists;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import java.util.Locale;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.jetbrains.annotations.Contract;
import java.util.Iterator;
import org.bukkit.Registry;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;
import org.bukkit.util.OldEnum;

public interface PatternType extends OldEnum<PatternType>, Keyed
{
    public static final PatternType BASE = getType("base");
    public static final PatternType BORDER = getType("border");
    public static final PatternType BRICKS = getType("bricks");
    public static final PatternType CIRCLE = getType("circle");
    public static final PatternType CREEPER = getType("creeper");
    public static final PatternType CROSS = getType("cross");
    public static final PatternType CURLY_BORDER = getType("curly_border");
    public static final PatternType DIAGONAL_LEFT = getType("diagonal_left");
    public static final PatternType DIAGONAL_RIGHT = getType("diagonal_right");
    public static final PatternType DIAGONAL_UP_LEFT = getType("diagonal_up_left");
    public static final PatternType DIAGONAL_UP_RIGHT = getType("diagonal_up_right");
    public static final PatternType FLOW = getType("flow");
    public static final PatternType FLOWER = getType("flower");
    public static final PatternType GLOBE = getType("globe");
    public static final PatternType GRADIENT = getType("gradient");
    public static final PatternType GRADIENT_UP = getType("gradient_up");
    public static final PatternType GUSTER = getType("guster");
    public static final PatternType HALF_HORIZONTAL = getType("half_horizontal");
    public static final PatternType HALF_HORIZONTAL_BOTTOM = getType("half_horizontal_bottom");
    public static final PatternType HALF_VERTICAL = getType("half_vertical");
    public static final PatternType HALF_VERTICAL_RIGHT = getType("half_vertical_right");
    public static final PatternType MOJANG = getType("mojang");
    public static final PatternType PIGLIN = getType("piglin");
    public static final PatternType RHOMBUS = getType("rhombus");
    public static final PatternType SKULL = getType("skull");
    public static final PatternType SMALL_STRIPES = getType("small_stripes");
    public static final PatternType SQUARE_BOTTOM_LEFT = getType("square_bottom_left");
    public static final PatternType SQUARE_BOTTOM_RIGHT = getType("square_bottom_right");
    public static final PatternType SQUARE_TOP_LEFT = getType("square_top_left");
    public static final PatternType SQUARE_TOP_RIGHT = getType("square_top_right");
    public static final PatternType STRAIGHT_CROSS = getType("straight_cross");
    public static final PatternType STRIPE_BOTTOM = getType("stripe_bottom");
    public static final PatternType STRIPE_CENTER = getType("stripe_center");
    public static final PatternType STRIPE_DOWNLEFT = getType("stripe_downleft");
    public static final PatternType STRIPE_DOWNRIGHT = getType("stripe_downright");
    public static final PatternType STRIPE_LEFT = getType("stripe_left");
    public static final PatternType STRIPE_MIDDLE = getType("stripe_middle");
    public static final PatternType STRIPE_RIGHT = getType("stripe_right");
    public static final PatternType STRIPE_TOP = getType("stripe_top");
    public static final PatternType TRIANGLE_BOTTOM = getType("triangle_bottom");
    public static final PatternType TRIANGLE_TOP = getType("triangle_top");
    public static final PatternType TRIANGLES_BOTTOM = getType("triangles_bottom");
    public static final PatternType TRIANGLES_TOP = getType("triangles_top");
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    default Key key() {
        return super.key();
    }
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    @NotNull
    NamespacedKey getKey();
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @NotNull
    String getIdentifier();
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @Contract("null -> null")
    @Nullable
    default PatternType getByIdentifier(@Nullable final String identifier) {
        if (identifier == null) {
            return null;
        }
        for (final PatternType type : Registry.BANNER_PATTERN) {
            if (identifier.equals(type.getIdentifier())) {
                return type;
            }
        }
        return null;
    }
    
    @NotNull
    default PatternType getType(@NotNull final String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.BANNER_PATTERN).getOrThrow(NamespacedKey.minecraft(key));
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    default PatternType valueOf(@NotNull final String name) {
        final PatternType type = Registry.BANNER_PATTERN.get(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
        Preconditions.checkArgument(type != null, "No pattern type found with the name %s", name);
        return type;
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    default PatternType[] values() {
        return Lists.newArrayList((Iterable<?>)Registry.BANNER_PATTERN).toArray(new PatternType[0]);
    }
}
