// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.saveddata.maps;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;

public class MapDecorationTypes
{
    private static final int COPPER_COLOR = 12741452;
    public static final Holder<MapDecorationType> PLAYER;
    public static final Holder<MapDecorationType> FRAME;
    public static final Holder<MapDecorationType> RED_MARKER;
    public static final Holder<MapDecorationType> BLUE_MARKER;
    public static final Holder<MapDecorationType> TARGET_X;
    public static final Holder<MapDecorationType> TARGET_POINT;
    public static final Holder<MapDecorationType> PLAYER_OFF_MAP;
    public static final Holder<MapDecorationType> PLAYER_OFF_LIMITS;
    public static final Holder<MapDecorationType> WOODLAND_MANSION;
    public static final Holder<MapDecorationType> OCEAN_MONUMENT;
    public static final Holder<MapDecorationType> WHITE_BANNER;
    public static final Holder<MapDecorationType> ORANGE_BANNER;
    public static final Holder<MapDecorationType> MAGENTA_BANNER;
    public static final Holder<MapDecorationType> LIGHT_BLUE_BANNER;
    public static final Holder<MapDecorationType> YELLOW_BANNER;
    public static final Holder<MapDecorationType> LIME_BANNER;
    public static final Holder<MapDecorationType> PINK_BANNER;
    public static final Holder<MapDecorationType> GRAY_BANNER;
    public static final Holder<MapDecorationType> LIGHT_GRAY_BANNER;
    public static final Holder<MapDecorationType> CYAN_BANNER;
    public static final Holder<MapDecorationType> PURPLE_BANNER;
    public static final Holder<MapDecorationType> BLUE_BANNER;
    public static final Holder<MapDecorationType> BROWN_BANNER;
    public static final Holder<MapDecorationType> GREEN_BANNER;
    public static final Holder<MapDecorationType> RED_BANNER;
    public static final Holder<MapDecorationType> BLACK_BANNER;
    public static final Holder<MapDecorationType> RED_X;
    public static final Holder<MapDecorationType> DESERT_VILLAGE;
    public static final Holder<MapDecorationType> PLAINS_VILLAGE;
    public static final Holder<MapDecorationType> SAVANNA_VILLAGE;
    public static final Holder<MapDecorationType> SNOWY_VILLAGE;
    public static final Holder<MapDecorationType> TAIGA_VILLAGE;
    public static final Holder<MapDecorationType> JUNGLE_TEMPLE;
    public static final Holder<MapDecorationType> SWAMP_HUT;
    public static final Holder<MapDecorationType> TRIAL_CHAMBERS;
    
    public static Holder<MapDecorationType> bootstrap(final Registry<MapDecorationType> registry) {
        return MapDecorationTypes.PLAYER;
    }
    
    private static Holder<MapDecorationType> register(final String name, final String assetId, final boolean showOnItemFrame, final boolean trackCount) {
        return register(name, assetId, showOnItemFrame, -1, trackCount, false);
    }
    
    private static Holder<MapDecorationType> register(final String name, final String assetId, final boolean showOnItemFrame, final int mapColor, final boolean explorationMapElement, final boolean trackCount) {
        final ResourceKey<MapDecorationType> resourceKey = ResourceKey.create((ResourceKey<? extends Registry<MapDecorationType>>)Registries.MAP_DECORATION_TYPE, Identifier.withDefaultNamespace(name));
        final MapDecorationType mapDecorationType = new MapDecorationType(Identifier.withDefaultNamespace(assetId), showOnItemFrame, mapColor, trackCount, explorationMapElement);
        return Registry.registerForHolder(BuiltInRegistries.MAP_DECORATION_TYPE, resourceKey, mapDecorationType);
    }
    
    static {
        PLAYER = register("player", "player", false, true);
        FRAME = register("frame", "frame", true, true);
        RED_MARKER = register("red_marker", "red_marker", false, true);
        BLUE_MARKER = register("blue_marker", "blue_marker", false, true);
        TARGET_X = register("target_x", "target_x", true, false);
        TARGET_POINT = register("target_point", "target_point", true, false);
        PLAYER_OFF_MAP = register("player_off_map", "player_off_map", false, true);
        PLAYER_OFF_LIMITS = register("player_off_limits", "player_off_limits", false, true);
        WOODLAND_MANSION = register("mansion", "woodland_mansion", true, 5393476, false, true);
        OCEAN_MONUMENT = register("monument", "ocean_monument", true, 3830373, false, true);
        WHITE_BANNER = register("banner_white", "white_banner", true, true);
        ORANGE_BANNER = register("banner_orange", "orange_banner", true, true);
        MAGENTA_BANNER = register("banner_magenta", "magenta_banner", true, true);
        LIGHT_BLUE_BANNER = register("banner_light_blue", "light_blue_banner", true, true);
        YELLOW_BANNER = register("banner_yellow", "yellow_banner", true, true);
        LIME_BANNER = register("banner_lime", "lime_banner", true, true);
        PINK_BANNER = register("banner_pink", "pink_banner", true, true);
        GRAY_BANNER = register("banner_gray", "gray_banner", true, true);
        LIGHT_GRAY_BANNER = register("banner_light_gray", "light_gray_banner", true, true);
        CYAN_BANNER = register("banner_cyan", "cyan_banner", true, true);
        PURPLE_BANNER = register("banner_purple", "purple_banner", true, true);
        BLUE_BANNER = register("banner_blue", "blue_banner", true, true);
        BROWN_BANNER = register("banner_brown", "brown_banner", true, true);
        GREEN_BANNER = register("banner_green", "green_banner", true, true);
        RED_BANNER = register("banner_red", "red_banner", true, true);
        BLACK_BANNER = register("banner_black", "black_banner", true, true);
        RED_X = register("red_x", "red_x", true, false);
        DESERT_VILLAGE = register("village_desert", "desert_village", true, MapColor.COLOR_LIGHT_GRAY.col, false, true);
        PLAINS_VILLAGE = register("village_plains", "plains_village", true, MapColor.COLOR_LIGHT_GRAY.col, false, true);
        SAVANNA_VILLAGE = register("village_savanna", "savanna_village", true, MapColor.COLOR_LIGHT_GRAY.col, false, true);
        SNOWY_VILLAGE = register("village_snowy", "snowy_village", true, MapColor.COLOR_LIGHT_GRAY.col, false, true);
        TAIGA_VILLAGE = register("village_taiga", "taiga_village", true, MapColor.COLOR_LIGHT_GRAY.col, false, true);
        JUNGLE_TEMPLE = register("jungle_temple", "jungle_temple", true, MapColor.COLOR_LIGHT_GRAY.col, false, true);
        SWAMP_HUT = register("swamp_hut", "swamp_hut", true, MapColor.COLOR_LIGHT_GRAY.col, false, true);
        TRIAL_CHAMBERS = register("trial_chambers", "trial_chambers", true, 12741452, false, true);
    }
}
