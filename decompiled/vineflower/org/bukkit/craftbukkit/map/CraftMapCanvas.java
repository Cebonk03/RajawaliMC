package org.bukkit.craftbukkit.map;

import com.google.common.base.Preconditions;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapCursorCollection;
import org.bukkit.map.MapFont;
import org.bukkit.map.MapPalette;

public class CraftMapCanvas implements MapCanvas {
   private final byte[] buffer = new byte[16384];
   private final CraftMapView mapView;
   private byte[] base;
   private MapCursorCollection cursors = new MapCursorCollection();

   protected CraftMapCanvas(CraftMapView mapView) {
      this.mapView = mapView;
      Arrays.fill(this.buffer, (byte)-1);
   }

   public CraftMapView getMapView() {
      return this.mapView;
   }

   @Override
   public MapCursorCollection getCursors() {
      return this.cursors;
   }

   @Override
   public void setCursors(MapCursorCollection cursors) {
      this.cursors = cursors;
   }

   @Override
   public void setPixelColor(int x, int y, Color color) {
      this.setPixel(x, y, color == null ? -1 : MapPalette.matchColor(color));
   }

   @Override
   public Color getPixelColor(int x, int y) {
      byte pixel = this.getPixel(x, y);
      return pixel == -1 ? null : MapPalette.getColor(pixel);
   }

   @Override
   public Color getBasePixelColor(int x, int y) {
      return MapPalette.getColor(this.getBasePixel(x, y));
   }

   @Override
   public void setPixel(int x, int y, byte color) {
      if (x >= 0 && y >= 0 && x < 128 && y < 128) {
         if (this.buffer[y * 128 + x] != color) {
            this.buffer[y * 128 + x] = color;
            this.mapView.worldMap.setColorsDirty(x, y, false);
         }
      }
   }

   @Override
   public byte getPixel(int x, int y) {
      return x >= 0 && y >= 0 && x < 128 && y < 128 ? this.buffer[y * 128 + x] : 0;
   }

   @Override
   public byte getBasePixel(int x, int y) {
      return x >= 0 && y >= 0 && x < 128 && y < 128 ? this.base[y * 128 + x] : 0;
   }

   protected void setBase(byte[] base) {
      this.base = base;
   }

   protected byte[] getBuffer() {
      return this.buffer;
   }

   @Override
   public void drawImage(int x, int y, Image image) {
      int imageWidth = image.getWidth(null);
      int imageHeight = image.getHeight(null);
      int sourceX = Math.max(-x, 0);
      int sourceY = Math.max(-y, 0);
      int destX = Math.max(x, 0);
      int destY = Math.max(y, 0);
      int effectiveWidth = Math.min(imageWidth - sourceX, 128 - destX);
      int effectiveHeight = Math.min(imageHeight - sourceY, 128 - destY);
      if (effectiveWidth > 0 && effectiveHeight > 0) {
         BufferedImage temp;
         if (imageWidth >= effectiveWidth && image instanceof BufferedImage bImage) {
            if (imageWidth <= effectiveWidth && imageHeight <= effectiveHeight) {
               temp = bImage;
            } else {
               temp = bImage.getSubimage(sourceX, sourceY, effectiveWidth, effectiveHeight);
            }
         } else {
            temp = new BufferedImage(effectiveWidth, effectiveHeight, 2);
            Graphics2D graphics = temp.createGraphics();
            graphics.drawImage(image, 0, 0, null);
            graphics.dispose();
         }

         byte[] bytes = MapPalette.imageToBytes(temp);
         if (x == 0 && effectiveWidth == 128) {
            System.arraycopy(bytes, 0, this.buffer, destY * effectiveWidth, effectiveWidth * effectiveHeight);
         } else {
            for (int yToCopy = 0; yToCopy < effectiveHeight; yToCopy++) {
               int src = yToCopy * effectiveWidth;
               int dest = (destY + yToCopy) * 128 + destX;
               System.arraycopy(bytes, src, this.buffer, dest, effectiveWidth);
            }
         }

         this.mapView.worldMap.setColorsDirty(destX, destY, false);
         this.mapView.worldMap.setColorsDirty(destX + effectiveWidth - 1, destY + effectiveHeight - 1, false);
      }
   }

   @Override
   public void drawText(int x, int y, MapFont font, String text) {
      int xStart = x;
      byte color = 44;
      Preconditions.checkArgument(font.isValid(text), "text (%s) contains invalid characters", text);

      for (int i = 0; i < text.length(); i++) {
         char ch = text.charAt(i);
         if (ch == '\n') {
            x = xStart;
            y += font.getHeight() + 1;
         } else {
            if (ch == 167) {
               int j = text.indexOf(59, i);
               Preconditions.checkArgument(j >= 0, "text (%s) unterminated color string", text);

               try {
                  color = Byte.parseByte(text.substring(i + 1, j));
                  i = j;
                  continue;
               } catch (NumberFormatException var12) {
               }
            }

            MapFont.CharacterSprite sprite = font.getChar(text.charAt(i));

            for (int r = 0; r < font.getHeight(); r++) {
               for (int c = 0; c < sprite.getWidth(); c++) {
                  if (sprite.get(r, c)) {
                     this.setPixel(x + c, y + r, color);
                  }
               }
            }

            x += sprite.getWidth() + 1;
         }
      }
   }
}
