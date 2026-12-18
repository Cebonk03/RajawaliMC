// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.gui;

import java.awt.Color;

public class GraphColor
{
    private static final Color[] colorLine;
    private static final Color[] colorFill;
    
    public static Color getLineColor(final int percent) {
        return GraphColor.colorLine[percent];
    }
    
    public static Color getFillColor(final int percent) {
        return GraphColor.colorFill[percent];
    }
    
    private static Color createColor(final int percent) {
        if (percent <= 50) {
            return new Color(65280);
        }
        int value = 510 - (int)(Math.min(Math.max(0.0f, (percent - 50) / 50.0f), 1.0f) * 510.0f);
        int red;
        int green;
        if (value < 255) {
            red = 255;
            green = (int)(Math.sqrt(value) * 16.0);
        }
        else {
            green = 255;
            value -= 255;
            red = 255 - value * value / 255;
        }
        return new Color(red, green, 0);
    }
    
    static {
        colorLine = new Color[101];
        colorFill = new Color[101];
        for (int i = 0; i < 101; ++i) {
            final Color color = createColor(i);
            GraphColor.colorLine[i] = new Color(color.getRed() / 2, color.getGreen() / 2, color.getBlue() / 2, 255);
            GraphColor.colorFill[i] = new Color(GraphColor.colorLine[i].getRed(), GraphColor.colorLine[i].getGreen(), GraphColor.colorLine[i].getBlue(), 125);
        }
    }
}
