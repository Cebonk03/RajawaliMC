// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.map;

import org.bukkit.map.MapView;
import com.google.common.base.Preconditions;
import org.bukkit.map.MapFont;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.awt.Image;
import org.bukkit.map.MapPalette;
import java.awt.Color;
import java.util.Arrays;
import org.bukkit.map.MapCursorCollection;
import org.bukkit.map.MapCanvas;

public class CraftMapCanvas implements MapCanvas
{
    private final byte[] buffer;
    private final CraftMapView mapView;
    private byte[] base;
    private MapCursorCollection cursors;
    
    protected CraftMapCanvas(final CraftMapView mapView) {
        this.buffer = new byte[16384];
        this.cursors = new MapCursorCollection();
        this.mapView = mapView;
        Arrays.fill(this.buffer, (byte)(-1));
    }
    
    @Override
    public CraftMapView getMapView() {
        return this.mapView;
    }
    
    @Override
    public MapCursorCollection getCursors() {
        return this.cursors;
    }
    
    @Override
    public void setCursors(final MapCursorCollection cursors) {
        this.cursors = cursors;
    }
    
    @Override
    public void setPixelColor(final int x, final int y, final Color color) {
        this.setPixel(x, y, (byte)((color == null) ? -1 : MapPalette.matchColor(color)));
    }
    
    @Override
    public Color getPixelColor(final int x, final int y) {
        final byte pixel = this.getPixel(x, y);
        if (pixel == -1) {
            return null;
        }
        return MapPalette.getColor(pixel);
    }
    
    @Override
    public Color getBasePixelColor(final int x, final int y) {
        return MapPalette.getColor(this.getBasePixel(x, y));
    }
    
    @Override
    public void setPixel(final int x, final int y, final byte color) {
        if (x < 0 || y < 0 || x >= 128 || y >= 128) {
            return;
        }
        if (this.buffer[y * 128 + x] != color) {
            this.buffer[y * 128 + x] = color;
            this.mapView.worldMap.setColorsDirty(x, y, false);
        }
    }
    
    @Override
    public byte getPixel(final int x, final int y) {
        if (x < 0 || y < 0 || x >= 128 || y >= 128) {
            return 0;
        }
        return this.buffer[y * 128 + x];
    }
    
    @Override
    public byte getBasePixel(final int x, final int y) {
        if (x < 0 || y < 0 || x >= 128 || y >= 128) {
            return 0;
        }
        return this.base[y * 128 + x];
    }
    
    protected void setBase(final byte[] base) {
        this.base = base;
    }
    
    protected byte[] getBuffer() {
        return this.buffer;
    }
    
    @Override
    public void drawImage(final int x, final int y, final Image image) {
        final int imageWidth = image.getWidth(null);
        final int imageHeight = image.getHeight(null);
        final int sourceX = Math.max(-x, 0);
        final int sourceY = Math.max(-y, 0);
        final int destX = Math.max(x, 0);
        final int destY = Math.max(y, 0);
        final int effectiveWidth = Math.min(imageWidth - sourceX, 128 - destX);
        final int effectiveHeight = Math.min(imageHeight - sourceY, 128 - destY);
        if (effectiveWidth <= 0 || effectiveHeight <= 0) {
            return;
        }
        BufferedImage temp;
        if (imageWidth >= effectiveWidth && image instanceof BufferedImage) {
            final BufferedImage bImage = (BufferedImage)image;
            if (imageWidth > effectiveWidth || imageHeight > effectiveHeight) {
                temp = bImage.getSubimage(sourceX, sourceY, effectiveWidth, effectiveHeight);
            }
            else {
                temp = bImage;
            }
        }
        else {
            temp = new BufferedImage(effectiveWidth, effectiveHeight, 2);
            final Graphics2D graphics = temp.createGraphics();
            graphics.drawImage(image, 0, 0, null);
            graphics.dispose();
        }
        final byte[] bytes = MapPalette.imageToBytes(temp);
        if (x == 0 && effectiveWidth == 128) {
            System.arraycopy(bytes, 0, this.buffer, destY * effectiveWidth, effectiveWidth * effectiveHeight);
        }
        else {
            for (int yToCopy = 0; yToCopy < effectiveHeight; ++yToCopy) {
                final int src = yToCopy * effectiveWidth;
                final int dest = (destY + yToCopy) * 128 + destX;
                System.arraycopy(bytes, src, this.buffer, dest, effectiveWidth);
            }
        }
        this.mapView.worldMap.setColorsDirty(destX, destY, false);
        this.mapView.worldMap.setColorsDirty(destX + effectiveWidth - 1, destY + effectiveHeight - 1, false);
    }
    
    @Override
    public void drawText(int x, int y, final MapFont font, final String text) {
        final int xStart = x;
        byte color = 44;
        Preconditions.checkArgument(font.isValid(text), "text (%s) contains invalid characters", text);
        for (int i = 0; i < text.length(); ++i) {
            final char ch = text.charAt(i);
            if (ch == '\n') {
                x = xStart;
                y += font.getHeight() + 1;
            }
            else {
                if (ch == '§') {
                    final int j = text.indexOf(59, i);
                    Preconditions.checkArgument(j >= 0, "text (%s) unterminated color string", text);
                    try {
                        color = Byte.parseByte(text.substring(i + 1, j));
                        i = j;
                        continue;
                    }
                    catch (final NumberFormatException ex) {}
                }
                final MapFont.CharacterSprite sprite = font.getChar(text.charAt(i));
                for (int r = 0; r < font.getHeight(); ++r) {
                    for (int c = 0; c < sprite.getWidth(); ++c) {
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
