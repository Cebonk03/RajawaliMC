// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.gui;

import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.awt.event.ActionEvent;
import java.awt.Graphics;
import net.minecraft.util.TimeUtil;
import org.bukkit.Bukkit;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.Timer;
import net.minecraft.server.MinecraftServer;
import java.text.DecimalFormat;
import javax.swing.JComponent;

public class StatsComponent extends JComponent
{
    private static final DecimalFormat DECIMAL_FORMAT;
    private final int[] values;
    private int vp;
    private final String[] msgs;
    private final MinecraftServer server;
    private final Timer timer;
    
    public StatsComponent(final MinecraftServer server) {
        this.values = new int[256];
        this.msgs = new String[11];
        this.server = server;
        this.setPreferredSize(new Dimension(456, 246));
        this.setMinimumSize(new Dimension(456, 246));
        this.setMaximumSize(new Dimension(456, 246));
        (this.timer = new Timer(500, actionEvent -> this.tick())).start();
        this.setBackground(Color.BLACK);
    }
    
    private void tick() {
        final long l = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        final double[] tps = Bukkit.getTPS();
        final String[] tpsAvg = new String[tps.length];
        for (int g = 0; g < tps.length; ++g) {
            tpsAvg[g] = format(tps[g]);
        }
        this.msgs[0] = "Memory use: " + l / 1024L / 1024L + " mb (" + Runtime.getRuntime().freeMemory() * 100L / Runtime.getRuntime().maxMemory() + "% free)";
        this.msgs[1] = "Avg tick: " + StatsComponent.DECIMAL_FORMAT.format(this.server.getAverageTickTimeNanos() / (double)TimeUtil.NANOSECONDS_PER_MILLISECOND) + " ms";
        this.msgs[2] = "TPS from last 1m, 5m, 15m: " + String.join(", ", (CharSequence[])tpsAvg);
        this.values[this.vp++ & 0xFF] = (int)(l * 100L / Runtime.getRuntime().maxMemory());
        this.repaint();
    }
    
    @Override
    public void paint(final Graphics graphics) {
        graphics.setColor(new Color(16777215));
        graphics.fillRect(0, 0, 456, 246);
        for (int i = 0; i < 256; ++i) {
            final int i2 = this.values[i + this.vp & 0xFF];
            graphics.setColor(new Color(i2 + 28 << 16));
            graphics.fillRect(i, 100 - i2, 1, i2);
        }
        graphics.setColor(Color.BLACK);
        for (int i = 0; i < this.msgs.length; ++i) {
            final String string = this.msgs[i];
            if (string != null) {
                graphics.drawString(string, 32, 116 + i * 16);
            }
        }
    }
    
    public void close() {
        this.timer.stop();
    }
    
    private static String format(final double tps) {
        return ((tps > 21.0) ? "*" : "") + Math.min(Math.round(tps * 100.0) / 100.0, 20.0);
    }
    
    static {
        DECIMAL_FORMAT = new DecimalFormat("########0.000", DecimalFormatSymbols.getInstance(Locale.ROOT));
    }
}
