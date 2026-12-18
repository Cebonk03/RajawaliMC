// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.block.banner.PatternType;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class BannerPatternTagKeys
{
    public static final TagKey<PatternType> NO_ITEM_REQUIRED;
    public static final TagKey<PatternType> PATTERN_ITEM_BORDURE_INDENTED;
    public static final TagKey<PatternType> PATTERN_ITEM_CREEPER;
    public static final TagKey<PatternType> PATTERN_ITEM_FIELD_MASONED;
    public static final TagKey<PatternType> PATTERN_ITEM_FLOW;
    public static final TagKey<PatternType> PATTERN_ITEM_FLOWER;
    public static final TagKey<PatternType> PATTERN_ITEM_GLOBE;
    public static final TagKey<PatternType> PATTERN_ITEM_GUSTER;
    public static final TagKey<PatternType> PATTERN_ITEM_MOJANG;
    public static final TagKey<PatternType> PATTERN_ITEM_PIGLIN;
    public static final TagKey<PatternType> PATTERN_ITEM_SKULL;
    
    private BannerPatternTagKeys() {
    }
    
    public static TagKey<PatternType> create(final Key key) {
        return TagKey.create(RegistryKey.BANNER_PATTERN, key);
    }
    
    static {
        NO_ITEM_REQUIRED = create(Key.key("no_item_required"));
        PATTERN_ITEM_BORDURE_INDENTED = create(Key.key("pattern_item/bordure_indented"));
        PATTERN_ITEM_CREEPER = create(Key.key("pattern_item/creeper"));
        PATTERN_ITEM_FIELD_MASONED = create(Key.key("pattern_item/field_masoned"));
        PATTERN_ITEM_FLOW = create(Key.key("pattern_item/flow"));
        PATTERN_ITEM_FLOWER = create(Key.key("pattern_item/flower"));
        PATTERN_ITEM_GLOBE = create(Key.key("pattern_item/globe"));
        PATTERN_ITEM_GUSTER = create(Key.key("pattern_item/guster"));
        PATTERN_ITEM_MOJANG = create(Key.key("pattern_item/mojang"));
        PATTERN_ITEM_PIGLIN = create(Key.key("pattern_item/piglin"));
        PATTERN_ITEM_SKULL = create(Key.key("pattern_item/skull"));
    }
}
