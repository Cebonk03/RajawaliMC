// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.material;

import com.google.common.base.Preconditions;
import net.minecraft.util.ARGB;

public class MapColor
{
    public static final MapColor[] MATERIAL_COLORS;
    public static final MapColor NONE;
    public static final MapColor GRASS;
    public static final MapColor SAND;
    public static final MapColor WOOL;
    public static final MapColor FIRE;
    public static final MapColor ICE;
    public static final MapColor METAL;
    public static final MapColor PLANT;
    public static final MapColor SNOW;
    public static final MapColor CLAY;
    public static final MapColor DIRT;
    public static final MapColor STONE;
    public static final MapColor WATER;
    public static final MapColor WOOD;
    public static final MapColor QUARTZ;
    public static final MapColor COLOR_ORANGE;
    public static final MapColor COLOR_MAGENTA;
    public static final MapColor COLOR_LIGHT_BLUE;
    public static final MapColor COLOR_YELLOW;
    public static final MapColor COLOR_LIGHT_GREEN;
    public static final MapColor COLOR_PINK;
    public static final MapColor COLOR_GRAY;
    public static final MapColor COLOR_LIGHT_GRAY;
    public static final MapColor COLOR_CYAN;
    public static final MapColor COLOR_PURPLE;
    public static final MapColor COLOR_BLUE;
    public static final MapColor COLOR_BROWN;
    public static final MapColor COLOR_GREEN;
    public static final MapColor COLOR_RED;
    public static final MapColor COLOR_BLACK;
    public static final MapColor GOLD;
    public static final MapColor DIAMOND;
    public static final MapColor LAPIS;
    public static final MapColor EMERALD;
    public static final MapColor PODZOL;
    public static final MapColor NETHER;
    public static final MapColor TERRACOTTA_WHITE;
    public static final MapColor TERRACOTTA_ORANGE;
    public static final MapColor TERRACOTTA_MAGENTA;
    public static final MapColor TERRACOTTA_LIGHT_BLUE;
    public static final MapColor TERRACOTTA_YELLOW;
    public static final MapColor TERRACOTTA_LIGHT_GREEN;
    public static final MapColor TERRACOTTA_PINK;
    public static final MapColor TERRACOTTA_GRAY;
    public static final MapColor TERRACOTTA_LIGHT_GRAY;
    public static final MapColor TERRACOTTA_CYAN;
    public static final MapColor TERRACOTTA_PURPLE;
    public static final MapColor TERRACOTTA_BLUE;
    public static final MapColor TERRACOTTA_BROWN;
    public static final MapColor TERRACOTTA_GREEN;
    public static final MapColor TERRACOTTA_RED;
    public static final MapColor TERRACOTTA_BLACK;
    public static final MapColor CRIMSON_NYLIUM;
    public static final MapColor CRIMSON_STEM;
    public static final MapColor CRIMSON_HYPHAE;
    public static final MapColor WARPED_NYLIUM;
    public static final MapColor WARPED_STEM;
    public static final MapColor WARPED_HYPHAE;
    public static final MapColor WARPED_WART_BLOCK;
    public static final MapColor DEEPSLATE;
    public static final MapColor RAW_IRON;
    public static final MapColor GLOW_LICHEN;
    public final int col;
    public final int id;
    
    private MapColor(final int id, final int col) {
        if (id >= 0 && id <= 63) {
            this.id = id;
            this.col = col;
            MapColor.MATERIAL_COLORS[id] = this;
            return;
        }
        throw new IndexOutOfBoundsException("Map colour ID must be between 0 and 63 (inclusive)");
    }
    
    public int calculateARGBColor(final Brightness brightness) {
        return (this == MapColor.NONE) ? 0 : ARGB.scaleRGB(ARGB.opaque(this.col), brightness.modifier);
    }
    
    public static MapColor byId(final int id) {
        Preconditions.checkPositionIndex(id, MapColor.MATERIAL_COLORS.length, "material id");
        return byIdUnsafe(id);
    }
    
    private static MapColor byIdUnsafe(final int id) {
        final MapColor mapColor = MapColor.MATERIAL_COLORS[id];
        return (mapColor != null) ? mapColor : MapColor.NONE;
    }
    
    public static int getColorFromPackedId(final int packedId) {
        final int i = packedId & 0xFF;
        return byIdUnsafe(i >> 2).calculateARGBColor(Brightness.byIdUnsafe(i & 0x3));
    }
    
    public byte getPackedId(final Brightness brightness) {
        return (byte)(this.id << 2 | (brightness.id & 0x3));
    }
    
    static {
        MATERIAL_COLORS = new MapColor[64];
        NONE = new MapColor(0, 0);
        GRASS = new MapColor(1, 8368696);
        SAND = new MapColor(2, 16247203);
        WOOL = new MapColor(3, 13092807);
        FIRE = new MapColor(4, 16711680);
        ICE = new MapColor(5, 10526975);
        METAL = new MapColor(6, 10987431);
        PLANT = new MapColor(7, 31744);
        SNOW = new MapColor(8, 16777215);
        CLAY = new MapColor(9, 10791096);
        DIRT = new MapColor(10, 9923917);
        STONE = new MapColor(11, 7368816);
        WATER = new MapColor(12, 4210943);
        WOOD = new MapColor(13, 9402184);
        QUARTZ = new MapColor(14, 16776437);
        COLOR_ORANGE = new MapColor(15, 14188339);
        COLOR_MAGENTA = new MapColor(16, 11685080);
        COLOR_LIGHT_BLUE = new MapColor(17, 6724056);
        COLOR_YELLOW = new MapColor(18, 15066419);
        COLOR_LIGHT_GREEN = new MapColor(19, 8375321);
        COLOR_PINK = new MapColor(20, 15892389);
        COLOR_GRAY = new MapColor(21, 5000268);
        COLOR_LIGHT_GRAY = new MapColor(22, 10066329);
        COLOR_CYAN = new MapColor(23, 5013401);
        COLOR_PURPLE = new MapColor(24, 8339378);
        COLOR_BLUE = new MapColor(25, 3361970);
        COLOR_BROWN = new MapColor(26, 6704179);
        COLOR_GREEN = new MapColor(27, 6717235);
        COLOR_RED = new MapColor(28, 10040115);
        COLOR_BLACK = new MapColor(29, 1644825);
        GOLD = new MapColor(30, 16445005);
        DIAMOND = new MapColor(31, 6085589);
        LAPIS = new MapColor(32, 4882687);
        EMERALD = new MapColor(33, 55610);
        PODZOL = new MapColor(34, 8476209);
        NETHER = new MapColor(35, 7340544);
        TERRACOTTA_WHITE = new MapColor(36, 13742497);
        TERRACOTTA_ORANGE = new MapColor(37, 10441252);
        TERRACOTTA_MAGENTA = new MapColor(38, 9787244);
        TERRACOTTA_LIGHT_BLUE = new MapColor(39, 7367818);
        TERRACOTTA_YELLOW = new MapColor(40, 12223780);
        TERRACOTTA_LIGHT_GREEN = new MapColor(41, 6780213);
        TERRACOTTA_PINK = new MapColor(42, 10505550);
        TERRACOTTA_GRAY = new MapColor(43, 3746083);
        TERRACOTTA_LIGHT_GRAY = new MapColor(44, 8874850);
        TERRACOTTA_CYAN = new MapColor(45, 5725276);
        TERRACOTTA_PURPLE = new MapColor(46, 8014168);
        TERRACOTTA_BLUE = new MapColor(47, 4996700);
        TERRACOTTA_BROWN = new MapColor(48, 4993571);
        TERRACOTTA_GREEN = new MapColor(49, 5001770);
        TERRACOTTA_RED = new MapColor(50, 9321518);
        TERRACOTTA_BLACK = new MapColor(51, 2430480);
        CRIMSON_NYLIUM = new MapColor(52, 12398641);
        CRIMSON_STEM = new MapColor(53, 9715553);
        CRIMSON_HYPHAE = new MapColor(54, 6035741);
        WARPED_NYLIUM = new MapColor(55, 1474182);
        WARPED_STEM = new MapColor(56, 3837580);
        WARPED_HYPHAE = new MapColor(57, 5647422);
        WARPED_WART_BLOCK = new MapColor(58, 1356933);
        DEEPSLATE = new MapColor(59, 6579300);
        RAW_IRON = new MapColor(60, 14200723);
        GLOW_LICHEN = new MapColor(61, 8365974);
    }
    
    public enum Brightness
    {
        LOW(0, 180), 
        NORMAL(1, 220), 
        HIGH(2, 255), 
        LOWEST(3, 135);
        
        private static final Brightness[] VALUES;
        public final int id;
        public final int modifier;
        
        private Brightness(final int id, final int modifier) {
            this.id = id;
            this.modifier = modifier;
        }
        
        public static Brightness byId(final int id) {
            Preconditions.checkPositionIndex(id, Brightness.VALUES.length, "brightness id");
            return byIdUnsafe(id);
        }
        
        static Brightness byIdUnsafe(final int id) {
            return Brightness.VALUES[id];
        }
        
        static {
            VALUES = new Brightness[] { Brightness.LOW, Brightness.NORMAL, Brightness.HIGH, Brightness.LOWEST };
        }
    }
}
