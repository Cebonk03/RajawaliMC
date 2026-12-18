/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.map.MapCursor;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class MapDecorationTypeKeys {
    public static final TypedKey<MapCursor.Type> BANNER_BLACK = MapDecorationTypeKeys.create(Key.key("banner_black"));
    public static final TypedKey<MapCursor.Type> BANNER_BLUE = MapDecorationTypeKeys.create(Key.key("banner_blue"));
    public static final TypedKey<MapCursor.Type> BANNER_BROWN = MapDecorationTypeKeys.create(Key.key("banner_brown"));
    public static final TypedKey<MapCursor.Type> BANNER_CYAN = MapDecorationTypeKeys.create(Key.key("banner_cyan"));
    public static final TypedKey<MapCursor.Type> BANNER_GRAY = MapDecorationTypeKeys.create(Key.key("banner_gray"));
    public static final TypedKey<MapCursor.Type> BANNER_GREEN = MapDecorationTypeKeys.create(Key.key("banner_green"));
    public static final TypedKey<MapCursor.Type> BANNER_LIGHT_BLUE = MapDecorationTypeKeys.create(Key.key("banner_light_blue"));
    public static final TypedKey<MapCursor.Type> BANNER_LIGHT_GRAY = MapDecorationTypeKeys.create(Key.key("banner_light_gray"));
    public static final TypedKey<MapCursor.Type> BANNER_LIME = MapDecorationTypeKeys.create(Key.key("banner_lime"));
    public static final TypedKey<MapCursor.Type> BANNER_MAGENTA = MapDecorationTypeKeys.create(Key.key("banner_magenta"));
    public static final TypedKey<MapCursor.Type> BANNER_ORANGE = MapDecorationTypeKeys.create(Key.key("banner_orange"));
    public static final TypedKey<MapCursor.Type> BANNER_PINK = MapDecorationTypeKeys.create(Key.key("banner_pink"));
    public static final TypedKey<MapCursor.Type> BANNER_PURPLE = MapDecorationTypeKeys.create(Key.key("banner_purple"));
    public static final TypedKey<MapCursor.Type> BANNER_RED = MapDecorationTypeKeys.create(Key.key("banner_red"));
    public static final TypedKey<MapCursor.Type> BANNER_WHITE = MapDecorationTypeKeys.create(Key.key("banner_white"));
    public static final TypedKey<MapCursor.Type> BANNER_YELLOW = MapDecorationTypeKeys.create(Key.key("banner_yellow"));
    public static final TypedKey<MapCursor.Type> BLUE_MARKER = MapDecorationTypeKeys.create(Key.key("blue_marker"));
    public static final TypedKey<MapCursor.Type> FRAME = MapDecorationTypeKeys.create(Key.key("frame"));
    public static final TypedKey<MapCursor.Type> JUNGLE_TEMPLE = MapDecorationTypeKeys.create(Key.key("jungle_temple"));
    public static final TypedKey<MapCursor.Type> MANSION = MapDecorationTypeKeys.create(Key.key("mansion"));
    public static final TypedKey<MapCursor.Type> MONUMENT = MapDecorationTypeKeys.create(Key.key("monument"));
    public static final TypedKey<MapCursor.Type> PLAYER = MapDecorationTypeKeys.create(Key.key("player"));
    public static final TypedKey<MapCursor.Type> PLAYER_OFF_LIMITS = MapDecorationTypeKeys.create(Key.key("player_off_limits"));
    public static final TypedKey<MapCursor.Type> PLAYER_OFF_MAP = MapDecorationTypeKeys.create(Key.key("player_off_map"));
    public static final TypedKey<MapCursor.Type> RED_MARKER = MapDecorationTypeKeys.create(Key.key("red_marker"));
    public static final TypedKey<MapCursor.Type> RED_X = MapDecorationTypeKeys.create(Key.key("red_x"));
    public static final TypedKey<MapCursor.Type> SWAMP_HUT = MapDecorationTypeKeys.create(Key.key("swamp_hut"));
    public static final TypedKey<MapCursor.Type> TARGET_POINT = MapDecorationTypeKeys.create(Key.key("target_point"));
    public static final TypedKey<MapCursor.Type> TARGET_X = MapDecorationTypeKeys.create(Key.key("target_x"));
    public static final TypedKey<MapCursor.Type> TRIAL_CHAMBERS = MapDecorationTypeKeys.create(Key.key("trial_chambers"));
    public static final TypedKey<MapCursor.Type> VILLAGE_DESERT = MapDecorationTypeKeys.create(Key.key("village_desert"));
    public static final TypedKey<MapCursor.Type> VILLAGE_PLAINS = MapDecorationTypeKeys.create(Key.key("village_plains"));
    public static final TypedKey<MapCursor.Type> VILLAGE_SAVANNA = MapDecorationTypeKeys.create(Key.key("village_savanna"));
    public static final TypedKey<MapCursor.Type> VILLAGE_SNOWY = MapDecorationTypeKeys.create(Key.key("village_snowy"));
    public static final TypedKey<MapCursor.Type> VILLAGE_TAIGA = MapDecorationTypeKeys.create(Key.key("village_taiga"));
    private static transient /* synthetic */ String ntasXGbhDO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapDecorationTypeKeys() {
    }

    private static TypedKey<MapCursor.Type> create(Key key) {
        return TypedKey.create(RegistryKey.MAP_DECORATION_TYPE, key);
    }
}

