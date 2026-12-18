// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.block.banner.PatternType;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class BannerPatternKeys
{
    public static final TypedKey<PatternType> BASE;
    public static final TypedKey<PatternType> BORDER;
    public static final TypedKey<PatternType> BRICKS;
    public static final TypedKey<PatternType> CIRCLE;
    public static final TypedKey<PatternType> CREEPER;
    public static final TypedKey<PatternType> CROSS;
    public static final TypedKey<PatternType> CURLY_BORDER;
    public static final TypedKey<PatternType> DIAGONAL_LEFT;
    public static final TypedKey<PatternType> DIAGONAL_RIGHT;
    public static final TypedKey<PatternType> DIAGONAL_UP_LEFT;
    public static final TypedKey<PatternType> DIAGONAL_UP_RIGHT;
    public static final TypedKey<PatternType> FLOW;
    public static final TypedKey<PatternType> FLOWER;
    public static final TypedKey<PatternType> GLOBE;
    public static final TypedKey<PatternType> GRADIENT;
    public static final TypedKey<PatternType> GRADIENT_UP;
    public static final TypedKey<PatternType> GUSTER;
    public static final TypedKey<PatternType> HALF_HORIZONTAL;
    public static final TypedKey<PatternType> HALF_HORIZONTAL_BOTTOM;
    public static final TypedKey<PatternType> HALF_VERTICAL;
    public static final TypedKey<PatternType> HALF_VERTICAL_RIGHT;
    public static final TypedKey<PatternType> MOJANG;
    public static final TypedKey<PatternType> PIGLIN;
    public static final TypedKey<PatternType> RHOMBUS;
    public static final TypedKey<PatternType> SKULL;
    public static final TypedKey<PatternType> SMALL_STRIPES;
    public static final TypedKey<PatternType> SQUARE_BOTTOM_LEFT;
    public static final TypedKey<PatternType> SQUARE_BOTTOM_RIGHT;
    public static final TypedKey<PatternType> SQUARE_TOP_LEFT;
    public static final TypedKey<PatternType> SQUARE_TOP_RIGHT;
    public static final TypedKey<PatternType> STRAIGHT_CROSS;
    public static final TypedKey<PatternType> STRIPE_BOTTOM;
    public static final TypedKey<PatternType> STRIPE_CENTER;
    public static final TypedKey<PatternType> STRIPE_DOWNLEFT;
    public static final TypedKey<PatternType> STRIPE_DOWNRIGHT;
    public static final TypedKey<PatternType> STRIPE_LEFT;
    public static final TypedKey<PatternType> STRIPE_MIDDLE;
    public static final TypedKey<PatternType> STRIPE_RIGHT;
    public static final TypedKey<PatternType> STRIPE_TOP;
    public static final TypedKey<PatternType> TRIANGLE_BOTTOM;
    public static final TypedKey<PatternType> TRIANGLE_TOP;
    public static final TypedKey<PatternType> TRIANGLES_BOTTOM;
    public static final TypedKey<PatternType> TRIANGLES_TOP;
    
    private BannerPatternKeys() {
    }
    
    public static TypedKey<PatternType> create(final Key key) {
        return TypedKey.create(RegistryKey.BANNER_PATTERN, key);
    }
    
    static {
        BASE = create(Key.key("base"));
        BORDER = create(Key.key("border"));
        BRICKS = create(Key.key("bricks"));
        CIRCLE = create(Key.key("circle"));
        CREEPER = create(Key.key("creeper"));
        CROSS = create(Key.key("cross"));
        CURLY_BORDER = create(Key.key("curly_border"));
        DIAGONAL_LEFT = create(Key.key("diagonal_left"));
        DIAGONAL_RIGHT = create(Key.key("diagonal_right"));
        DIAGONAL_UP_LEFT = create(Key.key("diagonal_up_left"));
        DIAGONAL_UP_RIGHT = create(Key.key("diagonal_up_right"));
        FLOW = create(Key.key("flow"));
        FLOWER = create(Key.key("flower"));
        GLOBE = create(Key.key("globe"));
        GRADIENT = create(Key.key("gradient"));
        GRADIENT_UP = create(Key.key("gradient_up"));
        GUSTER = create(Key.key("guster"));
        HALF_HORIZONTAL = create(Key.key("half_horizontal"));
        HALF_HORIZONTAL_BOTTOM = create(Key.key("half_horizontal_bottom"));
        HALF_VERTICAL = create(Key.key("half_vertical"));
        HALF_VERTICAL_RIGHT = create(Key.key("half_vertical_right"));
        MOJANG = create(Key.key("mojang"));
        PIGLIN = create(Key.key("piglin"));
        RHOMBUS = create(Key.key("rhombus"));
        SKULL = create(Key.key("skull"));
        SMALL_STRIPES = create(Key.key("small_stripes"));
        SQUARE_BOTTOM_LEFT = create(Key.key("square_bottom_left"));
        SQUARE_BOTTOM_RIGHT = create(Key.key("square_bottom_right"));
        SQUARE_TOP_LEFT = create(Key.key("square_top_left"));
        SQUARE_TOP_RIGHT = create(Key.key("square_top_right"));
        STRAIGHT_CROSS = create(Key.key("straight_cross"));
        STRIPE_BOTTOM = create(Key.key("stripe_bottom"));
        STRIPE_CENTER = create(Key.key("stripe_center"));
        STRIPE_DOWNLEFT = create(Key.key("stripe_downleft"));
        STRIPE_DOWNRIGHT = create(Key.key("stripe_downright"));
        STRIPE_LEFT = create(Key.key("stripe_left"));
        STRIPE_MIDDLE = create(Key.key("stripe_middle"));
        STRIPE_RIGHT = create(Key.key("stripe_right"));
        STRIPE_TOP = create(Key.key("stripe_top"));
        TRIANGLE_BOTTOM = create(Key.key("triangle_bottom"));
        TRIANGLE_TOP = create(Key.key("triangle_top"));
        TRIANGLES_BOTTOM = create(Key.key("triangles_bottom"));
        TRIANGLES_TOP = create(Key.key("triangles_top"));
    }
}
