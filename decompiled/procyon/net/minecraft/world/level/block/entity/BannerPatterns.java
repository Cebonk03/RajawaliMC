// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class BannerPatterns
{
    public static final ResourceKey<BannerPattern> BASE;
    public static final ResourceKey<BannerPattern> SQUARE_BOTTOM_LEFT;
    public static final ResourceKey<BannerPattern> SQUARE_BOTTOM_RIGHT;
    public static final ResourceKey<BannerPattern> SQUARE_TOP_LEFT;
    public static final ResourceKey<BannerPattern> SQUARE_TOP_RIGHT;
    public static final ResourceKey<BannerPattern> STRIPE_BOTTOM;
    public static final ResourceKey<BannerPattern> STRIPE_TOP;
    public static final ResourceKey<BannerPattern> STRIPE_LEFT;
    public static final ResourceKey<BannerPattern> STRIPE_RIGHT;
    public static final ResourceKey<BannerPattern> STRIPE_CENTER;
    public static final ResourceKey<BannerPattern> STRIPE_MIDDLE;
    public static final ResourceKey<BannerPattern> STRIPE_DOWNRIGHT;
    public static final ResourceKey<BannerPattern> STRIPE_DOWNLEFT;
    public static final ResourceKey<BannerPattern> STRIPE_SMALL;
    public static final ResourceKey<BannerPattern> CROSS;
    public static final ResourceKey<BannerPattern> STRAIGHT_CROSS;
    public static final ResourceKey<BannerPattern> TRIANGLE_BOTTOM;
    public static final ResourceKey<BannerPattern> TRIANGLE_TOP;
    public static final ResourceKey<BannerPattern> TRIANGLES_BOTTOM;
    public static final ResourceKey<BannerPattern> TRIANGLES_TOP;
    public static final ResourceKey<BannerPattern> DIAGONAL_LEFT;
    public static final ResourceKey<BannerPattern> DIAGONAL_RIGHT;
    public static final ResourceKey<BannerPattern> DIAGONAL_LEFT_MIRROR;
    public static final ResourceKey<BannerPattern> DIAGONAL_RIGHT_MIRROR;
    public static final ResourceKey<BannerPattern> CIRCLE_MIDDLE;
    public static final ResourceKey<BannerPattern> RHOMBUS_MIDDLE;
    public static final ResourceKey<BannerPattern> HALF_VERTICAL;
    public static final ResourceKey<BannerPattern> HALF_HORIZONTAL;
    public static final ResourceKey<BannerPattern> HALF_VERTICAL_MIRROR;
    public static final ResourceKey<BannerPattern> HALF_HORIZONTAL_MIRROR;
    public static final ResourceKey<BannerPattern> BORDER;
    public static final ResourceKey<BannerPattern> CURLY_BORDER;
    public static final ResourceKey<BannerPattern> GRADIENT;
    public static final ResourceKey<BannerPattern> GRADIENT_UP;
    public static final ResourceKey<BannerPattern> BRICKS;
    public static final ResourceKey<BannerPattern> GLOBE;
    public static final ResourceKey<BannerPattern> CREEPER;
    public static final ResourceKey<BannerPattern> SKULL;
    public static final ResourceKey<BannerPattern> FLOWER;
    public static final ResourceKey<BannerPattern> MOJANG;
    public static final ResourceKey<BannerPattern> PIGLIN;
    public static final ResourceKey<BannerPattern> FLOW;
    public static final ResourceKey<BannerPattern> GUSTER;
    
    private static ResourceKey<BannerPattern> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<BannerPattern>>)Registries.BANNER_PATTERN, Identifier.withDefaultNamespace(name));
    }
    
    public static void bootstrap(final BootstrapContext<BannerPattern> context) {
        register(context, BannerPatterns.BASE);
        register(context, BannerPatterns.SQUARE_BOTTOM_LEFT);
        register(context, BannerPatterns.SQUARE_BOTTOM_RIGHT);
        register(context, BannerPatterns.SQUARE_TOP_LEFT);
        register(context, BannerPatterns.SQUARE_TOP_RIGHT);
        register(context, BannerPatterns.STRIPE_BOTTOM);
        register(context, BannerPatterns.STRIPE_TOP);
        register(context, BannerPatterns.STRIPE_LEFT);
        register(context, BannerPatterns.STRIPE_RIGHT);
        register(context, BannerPatterns.STRIPE_CENTER);
        register(context, BannerPatterns.STRIPE_MIDDLE);
        register(context, BannerPatterns.STRIPE_DOWNRIGHT);
        register(context, BannerPatterns.STRIPE_DOWNLEFT);
        register(context, BannerPatterns.STRIPE_SMALL);
        register(context, BannerPatterns.CROSS);
        register(context, BannerPatterns.STRAIGHT_CROSS);
        register(context, BannerPatterns.TRIANGLE_BOTTOM);
        register(context, BannerPatterns.TRIANGLE_TOP);
        register(context, BannerPatterns.TRIANGLES_BOTTOM);
        register(context, BannerPatterns.TRIANGLES_TOP);
        register(context, BannerPatterns.DIAGONAL_LEFT);
        register(context, BannerPatterns.DIAGONAL_RIGHT);
        register(context, BannerPatterns.DIAGONAL_LEFT_MIRROR);
        register(context, BannerPatterns.DIAGONAL_RIGHT_MIRROR);
        register(context, BannerPatterns.CIRCLE_MIDDLE);
        register(context, BannerPatterns.RHOMBUS_MIDDLE);
        register(context, BannerPatterns.HALF_VERTICAL);
        register(context, BannerPatterns.HALF_HORIZONTAL);
        register(context, BannerPatterns.HALF_VERTICAL_MIRROR);
        register(context, BannerPatterns.HALF_HORIZONTAL_MIRROR);
        register(context, BannerPatterns.BORDER);
        register(context, BannerPatterns.GRADIENT);
        register(context, BannerPatterns.GRADIENT_UP);
        register(context, BannerPatterns.BRICKS);
        register(context, BannerPatterns.CURLY_BORDER);
        register(context, BannerPatterns.GLOBE);
        register(context, BannerPatterns.CREEPER);
        register(context, BannerPatterns.SKULL);
        register(context, BannerPatterns.FLOWER);
        register(context, BannerPatterns.MOJANG);
        register(context, BannerPatterns.PIGLIN);
        register(context, BannerPatterns.FLOW);
        register(context, BannerPatterns.GUSTER);
    }
    
    public static void register(final BootstrapContext<BannerPattern> context, final ResourceKey<BannerPattern> resourceKey) {
        context.register(resourceKey, new BannerPattern(resourceKey.identifier(), "block.minecraft.banner." + resourceKey.identifier().toShortLanguageKey()));
    }
    
    static {
        BASE = create("base");
        SQUARE_BOTTOM_LEFT = create("square_bottom_left");
        SQUARE_BOTTOM_RIGHT = create("square_bottom_right");
        SQUARE_TOP_LEFT = create("square_top_left");
        SQUARE_TOP_RIGHT = create("square_top_right");
        STRIPE_BOTTOM = create("stripe_bottom");
        STRIPE_TOP = create("stripe_top");
        STRIPE_LEFT = create("stripe_left");
        STRIPE_RIGHT = create("stripe_right");
        STRIPE_CENTER = create("stripe_center");
        STRIPE_MIDDLE = create("stripe_middle");
        STRIPE_DOWNRIGHT = create("stripe_downright");
        STRIPE_DOWNLEFT = create("stripe_downleft");
        STRIPE_SMALL = create("small_stripes");
        CROSS = create("cross");
        STRAIGHT_CROSS = create("straight_cross");
        TRIANGLE_BOTTOM = create("triangle_bottom");
        TRIANGLE_TOP = create("triangle_top");
        TRIANGLES_BOTTOM = create("triangles_bottom");
        TRIANGLES_TOP = create("triangles_top");
        DIAGONAL_LEFT = create("diagonal_left");
        DIAGONAL_RIGHT = create("diagonal_up_right");
        DIAGONAL_LEFT_MIRROR = create("diagonal_up_left");
        DIAGONAL_RIGHT_MIRROR = create("diagonal_right");
        CIRCLE_MIDDLE = create("circle");
        RHOMBUS_MIDDLE = create("rhombus");
        HALF_VERTICAL = create("half_vertical");
        HALF_HORIZONTAL = create("half_horizontal");
        HALF_VERTICAL_MIRROR = create("half_vertical_right");
        HALF_HORIZONTAL_MIRROR = create("half_horizontal_bottom");
        BORDER = create("border");
        CURLY_BORDER = create("curly_border");
        GRADIENT = create("gradient");
        GRADIENT_UP = create("gradient_up");
        BRICKS = create("bricks");
        GLOBE = create("globe");
        CREEPER = create("creeper");
        SKULL = create("skull");
        FLOWER = create("flower");
        MOJANG = create("mojang");
        PIGLIN = create("piglin");
        FLOW = create("flow");
        GUSTER = create("guster");
    }
}
