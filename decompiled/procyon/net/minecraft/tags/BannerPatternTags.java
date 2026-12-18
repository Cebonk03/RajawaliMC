// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BannerPattern;

public class BannerPatternTags
{
    public static final TagKey<BannerPattern> NO_ITEM_REQUIRED;
    public static final TagKey<BannerPattern> PATTERN_ITEM_FLOWER;
    public static final TagKey<BannerPattern> PATTERN_ITEM_CREEPER;
    public static final TagKey<BannerPattern> PATTERN_ITEM_SKULL;
    public static final TagKey<BannerPattern> PATTERN_ITEM_MOJANG;
    public static final TagKey<BannerPattern> PATTERN_ITEM_GLOBE;
    public static final TagKey<BannerPattern> PATTERN_ITEM_PIGLIN;
    public static final TagKey<BannerPattern> PATTERN_ITEM_FLOW;
    public static final TagKey<BannerPattern> PATTERN_ITEM_GUSTER;
    public static final TagKey<BannerPattern> PATTERN_ITEM_FIELD_MASONED;
    public static final TagKey<BannerPattern> PATTERN_ITEM_BORDURE_INDENTED;
    
    private BannerPatternTags() {
    }
    
    private static TagKey<BannerPattern> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<BannerPattern>>)Registries.BANNER_PATTERN, Identifier.withDefaultNamespace(name));
    }
    
    static {
        NO_ITEM_REQUIRED = create("no_item_required");
        PATTERN_ITEM_FLOWER = create("pattern_item/flower");
        PATTERN_ITEM_CREEPER = create("pattern_item/creeper");
        PATTERN_ITEM_SKULL = create("pattern_item/skull");
        PATTERN_ITEM_MOJANG = create("pattern_item/mojang");
        PATTERN_ITEM_GLOBE = create("pattern_item/globe");
        PATTERN_ITEM_PIGLIN = create("pattern_item/piglin");
        PATTERN_ITEM_FLOW = create("pattern_item/flow");
        PATTERN_ITEM_GUSTER = create("pattern_item/guster");
        PATTERN_ITEM_FIELD_MASONED = create("pattern_item/field_masoned");
        PATTERN_ITEM_BORDURE_INDENTED = create("pattern_item/bordure_indented");
    }
}
