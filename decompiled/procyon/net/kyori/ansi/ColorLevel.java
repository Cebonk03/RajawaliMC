// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.ansi;

import org.jetbrains.annotations.NotNull;
import java.util.Locale;

public enum ColorLevel
{
    NONE {
        @NotNull
        @Override
        public String determineEscape(final int rgb) {
            return "";
        }
    }, 
    TRUE_COLOR {
        @NotNull
        @Override
        public String determineEscape(final int rgb) {
            return "38;2;" + (rgb >> 16 & 0xFF) + ';' + (rgb >> 8 & 0xFF) + ';' + (rgb & 0xFF);
        }
    }, 
    INDEXED_256 {
        @NotNull
        @Override
        public String determineEscape(final int rgbColor) {
            if (ColorLevel.indexed256ColorTable == null) {
                ColorLevel.indexed256ColorTable = new int[256];
                for (int i = 0; i < ColorLevel.indexed256ColorTable.length; ++i) {
                    if (i < 16) {
                        ColorLevel.indexed256ColorTable[i] = StandardColor.values()[i].color;
                    }
                    else {
                        int red;
                        int green;
                        int blue;
                        if (i < 232) {
                            final int j = i - 16;
                            final int r = j / 36;
                            final int g = j / 6 % 6;
                            final int b = j % 6;
                            red = ((r == 0) ? 0 : (r * 40 + 55));
                            green = ((g == 0) ? 0 : (g * 40 + 55));
                            blue = ((b == 0) ? 0 : (b * 40 + 55));
                        }
                        else {
                            green = (blue = (red = 8 + (i - 232) * 10));
                        }
                        ColorLevel.indexed256ColorTable[i] = (red << 16 | green << 8 | blue);
                    }
                }
            }
            int idx = -1;
            int bestDistance = Integer.MAX_VALUE;
            final int r2 = rgbColor >> 16 & 0xFF;
            final int g2 = rgbColor >> 8 & 0xFF;
            final int b2 = rgbColor & 0xFF;
            for (int k = 0; k < ColorLevel.indexed256ColorTable.length; ++k) {
                final int r3 = ColorLevel.indexed256ColorTable[k] >> 16 & 0xFF;
                final int g3 = ColorLevel.indexed256ColorTable[k] >> 8 & 0xFF;
                final int b3 = ColorLevel.indexed256ColorTable[k] & 0xFF;
                final int distance = Math.abs(r2 - r3) + Math.abs(g2 - g3) + Math.abs(b2 - b3);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    idx = k;
                }
                if (distance == 0) {
                    break;
                }
            }
            return "38;5;" + idx;
        }
    }, 
    INDEXED_16 {
        @NotNull
        @Override
        public String determineEscape(final int rgbColor) {
            return findClosestColorEscape(rgbColor, StandardColor.VALUES_INDEXED16);
        }
    }, 
    INDEXED_8 {
        @NotNull
        @Override
        public String determineEscape(final int rgbColor) {
            return findClosestColorEscape(rgbColor, StandardColor.VALUES_INDEXED8);
        }
    };
    
    public static final String COLOR_LEVEL_PROPERTY = "net.kyori.ansi.colorLevel";
    public static final String TERMINAL_ANSI_OVERRIDE_PROPERTY = "terminal.ansi";
    private static final String COLORTERM;
    private static final String TERM;
    private static final String WT_SESSION;
    private static int[] indexed256ColorTable;
    
    @NotNull
    public static ColorLevel compute() {
        final String colorLevelPropertyValue = System.getProperty("net.kyori.ansi.colorLevel");
        if (colorLevelPropertyValue != null) {
            final String lowerCase = colorLevelPropertyValue.toLowerCase(Locale.ROOT);
            switch (lowerCase) {
                case "none": {
                    return ColorLevel.NONE;
                }
                case "truecolor": {
                    return ColorLevel.TRUE_COLOR;
                }
                case "indexed256": {
                    return ColorLevel.INDEXED_256;
                }
                case "indexed16": {
                    return ColorLevel.INDEXED_16;
                }
                case "indexed8": {
                    return ColorLevel.INDEXED_8;
                }
            }
        }
        final String terminalAnsiPropertyValue = System.getProperty("terminal.ansi");
        if (terminalAnsiPropertyValue != null && terminalAnsiPropertyValue.equals("false")) {
            return ColorLevel.NONE;
        }
        if (ColorLevel.COLORTERM != null) {
            if (ColorLevel.COLORTERM.contains("truecolor") || ColorLevel.COLORTERM.contains("24bit")) {
                return ColorLevel.TRUE_COLOR;
            }
        }
        else if (ColorLevel.TERM != null) {
            if (ColorLevel.TERM.contains("truecolor") || ColorLevel.TERM.contains("-direct")) {
                return ColorLevel.TRUE_COLOR;
            }
            if (ColorLevel.TERM.contains("-256color")) {
                return ColorLevel.INDEXED_256;
            }
        }
        else {
            if (ColorLevel.WT_SESSION != null) {
                return ColorLevel.TRUE_COLOR;
            }
            if (!SystemConsole.isTerminal()) {
                return ColorLevel.NONE;
            }
            if (JAnsiColorLevel.isAvailable()) {
                return JAnsiColorLevel.computeFromJAnsi();
            }
            return ColorLevel.INDEXED_16;
        }
        return ColorLevel.INDEXED_16;
    }
    
    @NotNull
    public abstract String determineEscape(final int rgbColor);
    
    private static String findClosestColorEscape(final int rgbColor, final StandardColor[] potentialColors) {
        float matchedDistance = Float.MAX_VALUE;
        StandardColor match = StandardColor.BLACK;
        for (final StandardColor potential : potentialColors) {
            final float distance = fromRGB(rgbColor).distance(fromRGB(potential.color));
            if (distance < matchedDistance) {
                match = potential;
                matchedDistance = distance;
            }
            if (distance == 0.0f) {
                break;
            }
        }
        return match.index;
    }
    
    static {
        COLORTERM = System.getenv("COLORTERM");
        TERM = System.getenv("TERM");
        WT_SESSION = System.getenv("WT_SESSION");
        ColorLevel.indexed256ColorTable = null;
    }
    
    private enum StandardColor
    {
        BLACK(0, "30"), 
        DARK_RED(11141120, "31"), 
        DARK_GREEN(43520, "32"), 
        GOLD(16755200, "33"), 
        DARK_BLUE(170, "34"), 
        DARK_PURPLE(11141290, "35"), 
        DARK_AQUA(43690, "36"), 
        GRAY(11184810, "37"), 
        DARK_GRAY(5592405, "90"), 
        RED(16733525, "91"), 
        GREEN(5635925, "92"), 
        YELLOW(16777045, "93"), 
        BLUE(5592575, "94"), 
        LIGHT_PURPLE(16733695, "95"), 
        AQUA(5636095, "96"), 
        WHITE(16777215, "97");
        
        static final StandardColor[] VALUES_INDEXED16;
        static final StandardColor[] VALUES_INDEXED8;
        final int color;
        final String index;
        
        private StandardColor(final int color, final String index) {
            this.color = color;
            this.index = index;
        }
        
        static {
            VALUES_INDEXED16 = values();
            final StandardColor[] indexed8 = new StandardColor[8];
            System.arraycopy(values(), 0, indexed8, 0, 8);
            VALUES_INDEXED8 = indexed8;
        }
    }
    
    private static class HSV
    {
        float h;
        float s;
        float v;
        
        HSV(final float h, final float s, final float v) {
            this.h = h;
            this.s = s;
            this.v = v;
        }
        
        private float distance(@NotNull final HSV other) {
            final float hueDistance = 3.0f * Math.min(Math.abs(this.h - other.h), 1.0f - Math.abs(this.h - other.h));
            final float saturationDiff = this.s - other.s;
            final float valueDiff = this.v - other.v;
            return hueDistance * hueDistance + saturationDiff * saturationDiff + valueDiff * valueDiff;
        }
        
        private static HSV fromRGB(final int rgb) {
            final float r = (rgb >> 16 & 0xFF) / 255.0f;
            final float g = (rgb >> 8 & 0xFF) / 255.0f;
            final float b = (rgb & 0xFF) / 255.0f;
            final float min = Math.min(r, Math.min(g, b));
            final float max = Math.max(r, Math.max(g, b));
            final float delta = max - min;
            float s;
            if (max != 0.0f) {
                s = delta / max;
            }
            else {
                s = 0.0f;
            }
            if (s == 0.0f) {
                return new HSV(0.0f, s, max);
            }
            float h;
            if (r == max) {
                h = (g - b) / delta;
            }
            else if (g == max) {
                h = 2.0f + (b - r) / delta;
            }
            else {
                h = 4.0f + (r - g) / delta;
            }
            h *= 60.0f;
            if (h < 0.0f) {
                h += 360.0f;
            }
            return new HSV(h / 360.0f, s, max);
        }
    }
}
