package net.kyori.ansi;

import java.util.Locale;
import org.jetbrains.annotations.NotNull;

public enum ColorLevel {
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

            for (int i = 0; i < ColorLevel.indexed256ColorTable.length; i++) {
               if (i < 16) {
                  ColorLevel.indexed256ColorTable[i] = ColorLevel.StandardColor.values()[i].color;
               } else {
                  int red;
                  int green;
                  int blue;
                  if (i < 232) {
                     int j = i - 16;
                     int r = j / 36;
                     int g = j / 6 % 6;
                     int b = j % 6;
                     red = r == 0 ? 0 : r * 40 + 55;
                     green = g == 0 ? 0 : g * 40 + 55;
                     blue = b == 0 ? 0 : b * 40 + 55;
                  } else {
                     int grayscale = 8 + (i - 232) * 10;
                     red = grayscale;
                     green = grayscale;
                     blue = grayscale;
                  }

                  ColorLevel.indexed256ColorTable[i] = red << 16 | green << 8 | blue;
               }
            }
         }

         int idx = -1;
         int bestDistance = Integer.MAX_VALUE;
         int r1 = rgbColor >> 16 & 0xFF;
         int g1 = rgbColor >> 8 & 0xFF;
         int b1 = rgbColor & 0xFF;

         for (int i = 0; i < ColorLevel.indexed256ColorTable.length; i++) {
            int r2 = ColorLevel.indexed256ColorTable[i] >> 16 & 0xFF;
            int g2 = ColorLevel.indexed256ColorTable[i] >> 8 & 0xFF;
            int b2 = ColorLevel.indexed256ColorTable[i] & 0xFF;
            int distance = Math.abs(r1 - r2) + Math.abs(g1 - g2) + Math.abs(b1 - b2);
            if (distance < bestDistance) {
               bestDistance = distance;
               idx = i;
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
         return ColorLevel.findClosestColorEscape(rgbColor, ColorLevel.StandardColor.VALUES_INDEXED16);
      }
   },
   INDEXED_8 {
      @NotNull
      @Override
      public String determineEscape(final int rgbColor) {
         return ColorLevel.findClosestColorEscape(rgbColor, ColorLevel.StandardColor.VALUES_INDEXED8);
      }
   };

   public static final String COLOR_LEVEL_PROPERTY = "net.kyori.ansi.colorLevel";
   public static final String TERMINAL_ANSI_OVERRIDE_PROPERTY = "terminal.ansi";
   private static final String COLORTERM = System.getenv("COLORTERM");
   private static final String TERM = System.getenv("TERM");
   private static final String WT_SESSION = System.getenv("WT_SESSION");
   private static int[] indexed256ColorTable = null;

   ColorLevel() {
   }

   @NotNull
   public static ColorLevel compute() {
      String colorLevelPropertyValue = System.getProperty("net.kyori.ansi.colorLevel");
      if (colorLevelPropertyValue != null) {
         switch (colorLevelPropertyValue.toLowerCase(Locale.ROOT)) {
            case "none":
               return NONE;
            case "truecolor":
               return TRUE_COLOR;
            case "indexed256":
               return INDEXED_256;
            case "indexed16":
               return INDEXED_16;
            case "indexed8":
               return INDEXED_8;
         }
      }

      String terminalAnsiPropertyValue = System.getProperty("terminal.ansi");
      if (terminalAnsiPropertyValue != null && terminalAnsiPropertyValue.equals("false")) {
         return NONE;
      }

      if (COLORTERM != null) {
         if (COLORTERM.contains("truecolor") || COLORTERM.contains("24bit")) {
            return TRUE_COLOR;
         }
      } else {
         if (TERM == null) {
            if (WT_SESSION != null) {
               return TRUE_COLOR;
            }

            if (SystemConsole.isTerminal()) {
               if (JAnsiColorLevel.isAvailable()) {
                  return JAnsiColorLevel.computeFromJAnsi();
               }

               return INDEXED_16;
            }

            return NONE;
         }

         if (TERM.contains("truecolor") || TERM.contains("-direct")) {
            return TRUE_COLOR;
         }

         if (TERM.contains("-256color")) {
            return INDEXED_256;
         }
      }

      return INDEXED_16;
   }

   @NotNull
   public abstract String determineEscape(final int rgbColor);

   private static String findClosestColorEscape(final int rgbColor, final ColorLevel.StandardColor[] potentialColors) {
      float matchedDistance = Float.MAX_VALUE;
      ColorLevel.StandardColor match = ColorLevel.StandardColor.BLACK;

      for (ColorLevel.StandardColor potential : potentialColors) {
         float distance = ColorLevel.HSV.fromRGB(rgbColor).distance(ColorLevel.HSV.fromRGB(potential.color));
         if (distance < matchedDistance) {
            match = potential;
            matchedDistance = distance;
         }

         if (distance == 0.0F) {
            break;
         }
      }

      return match.index;
   }

   private static class HSV {
      float h;
      float s;
      float v;

      HSV(final float h, final float s, final float v) {
         this.h = h;
         this.s = s;
         this.v = v;
      }

      private float distance(@NotNull final ColorLevel.HSV other) {
         float hueDistance = 3.0F * Math.min(Math.abs(this.h - other.h), 1.0F - Math.abs(this.h - other.h));
         float saturationDiff = this.s - other.s;
         float valueDiff = this.v - other.v;
         return hueDistance * hueDistance + saturationDiff * saturationDiff + valueDiff * valueDiff;
      }

      private static ColorLevel.HSV fromRGB(final int rgb) {
         float r = (rgb >> 16 & 0xFF) / 255.0F;
         float g = (rgb >> 8 & 0xFF) / 255.0F;
         float b = (rgb & 0xFF) / 255.0F;
         float min = Math.min(r, Math.min(g, b));
         float max = Math.max(r, Math.max(g, b));
         float delta = max - min;
         float s;
         if (max != 0.0F) {
            s = delta / max;
         } else {
            s = 0.0F;
         }

         if (s == 0.0F) {
            return new ColorLevel.HSV(0.0F, s, max);
         }

         float h;
         if (r == max) {
            h = (g - b) / delta;
         } else if (g == max) {
            h = 2.0F + (b - r) / delta;
         } else {
            h = 4.0F + (r - g) / delta;
         }

         h *= 60.0F;
         if (h < 0.0F) {
            h += 360.0F;
         }

         return new ColorLevel.HSV(h / 360.0F, s, max);
      }
   }

   private enum StandardColor {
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

      static final ColorLevel.StandardColor[] VALUES_INDEXED16 = values();
      static final ColorLevel.StandardColor[] VALUES_INDEXED8;
      final int color;
      final String index;

      StandardColor(final int color, final String index) {
         this.color = color;
         this.index = index;
      }

      static {
         ColorLevel.StandardColor[] indexed8 = new ColorLevel.StandardColor[8];
         System.arraycopy(values(), 0, indexed8, 0, 8);
         VALUES_INDEXED8 = indexed8;
      }
   }
}
