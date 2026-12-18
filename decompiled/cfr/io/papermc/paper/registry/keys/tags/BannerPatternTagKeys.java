/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.block.banner.PatternType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class BannerPatternTagKeys {
    public static final TagKey<PatternType> NO_ITEM_REQUIRED = BannerPatternTagKeys.create(Key.key("no_item_required"));
    public static final TagKey<PatternType> PATTERN_ITEM_BORDURE_INDENTED = BannerPatternTagKeys.create(Key.key("pattern_item/bordure_indented"));
    public static final TagKey<PatternType> PATTERN_ITEM_CREEPER = BannerPatternTagKeys.create(Key.key("pattern_item/creeper"));
    public static final TagKey<PatternType> PATTERN_ITEM_FIELD_MASONED = BannerPatternTagKeys.create(Key.key("pattern_item/field_masoned"));
    public static final TagKey<PatternType> PATTERN_ITEM_FLOW = BannerPatternTagKeys.create(Key.key("pattern_item/flow"));
    public static final TagKey<PatternType> PATTERN_ITEM_FLOWER = BannerPatternTagKeys.create(Key.key("pattern_item/flower"));
    public static final TagKey<PatternType> PATTERN_ITEM_GLOBE = BannerPatternTagKeys.create(Key.key("pattern_item/globe"));
    public static final TagKey<PatternType> PATTERN_ITEM_GUSTER = BannerPatternTagKeys.create(Key.key("pattern_item/guster"));
    public static final TagKey<PatternType> PATTERN_ITEM_MOJANG = BannerPatternTagKeys.create(Key.key("pattern_item/mojang"));
    public static final TagKey<PatternType> PATTERN_ITEM_PIGLIN = BannerPatternTagKeys.create(Key.key("pattern_item/piglin"));
    public static final TagKey<PatternType> PATTERN_ITEM_SKULL = BannerPatternTagKeys.create(Key.key("pattern_item/skull"));
    private static transient /* synthetic */ String WWBFeGTHvV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BannerPatternTagKeys() {
    }

    public static TagKey<PatternType> create(Key key) {
        return TagKey.create(RegistryKey.BANNER_PATTERN, key);
    }
}

