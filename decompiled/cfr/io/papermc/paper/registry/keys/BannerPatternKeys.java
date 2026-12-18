/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.block.banner.PatternType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class BannerPatternKeys {
    public static final TypedKey<PatternType> BASE = BannerPatternKeys.create(Key.key("base"));
    public static final TypedKey<PatternType> BORDER = BannerPatternKeys.create(Key.key("border"));
    public static final TypedKey<PatternType> BRICKS = BannerPatternKeys.create(Key.key("bricks"));
    public static final TypedKey<PatternType> CIRCLE = BannerPatternKeys.create(Key.key("circle"));
    public static final TypedKey<PatternType> CREEPER = BannerPatternKeys.create(Key.key("creeper"));
    public static final TypedKey<PatternType> CROSS = BannerPatternKeys.create(Key.key("cross"));
    public static final TypedKey<PatternType> CURLY_BORDER = BannerPatternKeys.create(Key.key("curly_border"));
    public static final TypedKey<PatternType> DIAGONAL_LEFT = BannerPatternKeys.create(Key.key("diagonal_left"));
    public static final TypedKey<PatternType> DIAGONAL_RIGHT = BannerPatternKeys.create(Key.key("diagonal_right"));
    public static final TypedKey<PatternType> DIAGONAL_UP_LEFT = BannerPatternKeys.create(Key.key("diagonal_up_left"));
    public static final TypedKey<PatternType> DIAGONAL_UP_RIGHT = BannerPatternKeys.create(Key.key("diagonal_up_right"));
    public static final TypedKey<PatternType> FLOW = BannerPatternKeys.create(Key.key("flow"));
    public static final TypedKey<PatternType> FLOWER = BannerPatternKeys.create(Key.key("flower"));
    public static final TypedKey<PatternType> GLOBE = BannerPatternKeys.create(Key.key("globe"));
    public static final TypedKey<PatternType> GRADIENT = BannerPatternKeys.create(Key.key("gradient"));
    public static final TypedKey<PatternType> GRADIENT_UP = BannerPatternKeys.create(Key.key("gradient_up"));
    public static final TypedKey<PatternType> GUSTER = BannerPatternKeys.create(Key.key("guster"));
    public static final TypedKey<PatternType> HALF_HORIZONTAL = BannerPatternKeys.create(Key.key("half_horizontal"));
    public static final TypedKey<PatternType> HALF_HORIZONTAL_BOTTOM = BannerPatternKeys.create(Key.key("half_horizontal_bottom"));
    public static final TypedKey<PatternType> HALF_VERTICAL = BannerPatternKeys.create(Key.key("half_vertical"));
    public static final TypedKey<PatternType> HALF_VERTICAL_RIGHT = BannerPatternKeys.create(Key.key("half_vertical_right"));
    public static final TypedKey<PatternType> MOJANG = BannerPatternKeys.create(Key.key("mojang"));
    public static final TypedKey<PatternType> PIGLIN = BannerPatternKeys.create(Key.key("piglin"));
    public static final TypedKey<PatternType> RHOMBUS = BannerPatternKeys.create(Key.key("rhombus"));
    public static final TypedKey<PatternType> SKULL = BannerPatternKeys.create(Key.key("skull"));
    public static final TypedKey<PatternType> SMALL_STRIPES = BannerPatternKeys.create(Key.key("small_stripes"));
    public static final TypedKey<PatternType> SQUARE_BOTTOM_LEFT = BannerPatternKeys.create(Key.key("square_bottom_left"));
    public static final TypedKey<PatternType> SQUARE_BOTTOM_RIGHT = BannerPatternKeys.create(Key.key("square_bottom_right"));
    public static final TypedKey<PatternType> SQUARE_TOP_LEFT = BannerPatternKeys.create(Key.key("square_top_left"));
    public static final TypedKey<PatternType> SQUARE_TOP_RIGHT = BannerPatternKeys.create(Key.key("square_top_right"));
    public static final TypedKey<PatternType> STRAIGHT_CROSS = BannerPatternKeys.create(Key.key("straight_cross"));
    public static final TypedKey<PatternType> STRIPE_BOTTOM = BannerPatternKeys.create(Key.key("stripe_bottom"));
    public static final TypedKey<PatternType> STRIPE_CENTER = BannerPatternKeys.create(Key.key("stripe_center"));
    public static final TypedKey<PatternType> STRIPE_DOWNLEFT = BannerPatternKeys.create(Key.key("stripe_downleft"));
    public static final TypedKey<PatternType> STRIPE_DOWNRIGHT = BannerPatternKeys.create(Key.key("stripe_downright"));
    public static final TypedKey<PatternType> STRIPE_LEFT = BannerPatternKeys.create(Key.key("stripe_left"));
    public static final TypedKey<PatternType> STRIPE_MIDDLE = BannerPatternKeys.create(Key.key("stripe_middle"));
    public static final TypedKey<PatternType> STRIPE_RIGHT = BannerPatternKeys.create(Key.key("stripe_right"));
    public static final TypedKey<PatternType> STRIPE_TOP = BannerPatternKeys.create(Key.key("stripe_top"));
    public static final TypedKey<PatternType> TRIANGLE_BOTTOM = BannerPatternKeys.create(Key.key("triangle_bottom"));
    public static final TypedKey<PatternType> TRIANGLE_TOP = BannerPatternKeys.create(Key.key("triangle_top"));
    public static final TypedKey<PatternType> TRIANGLES_BOTTOM = BannerPatternKeys.create(Key.key("triangles_bottom"));
    public static final TypedKey<PatternType> TRIANGLES_TOP = BannerPatternKeys.create(Key.key("triangles_top"));
    private static transient /* synthetic */ String gENPxUxEVI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BannerPatternKeys() {
    }

    public static TypedKey<PatternType> create(Key key) {
        return TypedKey.create(RegistryKey.BANNER_PATTERN, key);
    }
}

