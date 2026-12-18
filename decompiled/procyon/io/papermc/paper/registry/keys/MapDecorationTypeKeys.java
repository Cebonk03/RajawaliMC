// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.map.MapCursor;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class MapDecorationTypeKeys
{
    public static final TypedKey<MapCursor.Type> BANNER_BLACK;
    public static final TypedKey<MapCursor.Type> BANNER_BLUE;
    public static final TypedKey<MapCursor.Type> BANNER_BROWN;
    public static final TypedKey<MapCursor.Type> BANNER_CYAN;
    public static final TypedKey<MapCursor.Type> BANNER_GRAY;
    public static final TypedKey<MapCursor.Type> BANNER_GREEN;
    public static final TypedKey<MapCursor.Type> BANNER_LIGHT_BLUE;
    public static final TypedKey<MapCursor.Type> BANNER_LIGHT_GRAY;
    public static final TypedKey<MapCursor.Type> BANNER_LIME;
    public static final TypedKey<MapCursor.Type> BANNER_MAGENTA;
    public static final TypedKey<MapCursor.Type> BANNER_ORANGE;
    public static final TypedKey<MapCursor.Type> BANNER_PINK;
    public static final TypedKey<MapCursor.Type> BANNER_PURPLE;
    public static final TypedKey<MapCursor.Type> BANNER_RED;
    public static final TypedKey<MapCursor.Type> BANNER_WHITE;
    public static final TypedKey<MapCursor.Type> BANNER_YELLOW;
    public static final TypedKey<MapCursor.Type> BLUE_MARKER;
    public static final TypedKey<MapCursor.Type> FRAME;
    public static final TypedKey<MapCursor.Type> JUNGLE_TEMPLE;
    public static final TypedKey<MapCursor.Type> MANSION;
    public static final TypedKey<MapCursor.Type> MONUMENT;
    public static final TypedKey<MapCursor.Type> PLAYER;
    public static final TypedKey<MapCursor.Type> PLAYER_OFF_LIMITS;
    public static final TypedKey<MapCursor.Type> PLAYER_OFF_MAP;
    public static final TypedKey<MapCursor.Type> RED_MARKER;
    public static final TypedKey<MapCursor.Type> RED_X;
    public static final TypedKey<MapCursor.Type> SWAMP_HUT;
    public static final TypedKey<MapCursor.Type> TARGET_POINT;
    public static final TypedKey<MapCursor.Type> TARGET_X;
    public static final TypedKey<MapCursor.Type> TRIAL_CHAMBERS;
    public static final TypedKey<MapCursor.Type> VILLAGE_DESERT;
    public static final TypedKey<MapCursor.Type> VILLAGE_PLAINS;
    public static final TypedKey<MapCursor.Type> VILLAGE_SAVANNA;
    public static final TypedKey<MapCursor.Type> VILLAGE_SNOWY;
    public static final TypedKey<MapCursor.Type> VILLAGE_TAIGA;
    
    private MapDecorationTypeKeys() {
    }
    
    private static TypedKey<MapCursor.Type> create(final Key key) {
        return TypedKey.create(RegistryKey.MAP_DECORATION_TYPE, key);
    }
    
    static {
        BANNER_BLACK = create(Key.key("banner_black"));
        BANNER_BLUE = create(Key.key("banner_blue"));
        BANNER_BROWN = create(Key.key("banner_brown"));
        BANNER_CYAN = create(Key.key("banner_cyan"));
        BANNER_GRAY = create(Key.key("banner_gray"));
        BANNER_GREEN = create(Key.key("banner_green"));
        BANNER_LIGHT_BLUE = create(Key.key("banner_light_blue"));
        BANNER_LIGHT_GRAY = create(Key.key("banner_light_gray"));
        BANNER_LIME = create(Key.key("banner_lime"));
        BANNER_MAGENTA = create(Key.key("banner_magenta"));
        BANNER_ORANGE = create(Key.key("banner_orange"));
        BANNER_PINK = create(Key.key("banner_pink"));
        BANNER_PURPLE = create(Key.key("banner_purple"));
        BANNER_RED = create(Key.key("banner_red"));
        BANNER_WHITE = create(Key.key("banner_white"));
        BANNER_YELLOW = create(Key.key("banner_yellow"));
        BLUE_MARKER = create(Key.key("blue_marker"));
        FRAME = create(Key.key("frame"));
        JUNGLE_TEMPLE = create(Key.key("jungle_temple"));
        MANSION = create(Key.key("mansion"));
        MONUMENT = create(Key.key("monument"));
        PLAYER = create(Key.key("player"));
        PLAYER_OFF_LIMITS = create(Key.key("player_off_limits"));
        PLAYER_OFF_MAP = create(Key.key("player_off_map"));
        RED_MARKER = create(Key.key("red_marker"));
        RED_X = create(Key.key("red_x"));
        SWAMP_HUT = create(Key.key("swamp_hut"));
        TARGET_POINT = create(Key.key("target_point"));
        TARGET_X = create(Key.key("target_x"));
        TRIAL_CHAMBERS = create(Key.key("trial_chambers"));
        VILLAGE_DESERT = create(Key.key("village_desert"));
        VILLAGE_PLAINS = create(Key.key("village_plains"));
        VILLAGE_SAVANNA = create(Key.key("village_savanna"));
        VILLAGE_SNOWY = create(Key.key("village_snowy"));
        VILLAGE_TAIGA = create(Key.key("village_taiga"));
    }
}
