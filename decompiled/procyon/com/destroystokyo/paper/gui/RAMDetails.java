// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.gui;

import net.minecraft.util.Util;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.util.TimeUtil;
import java.util.Vector;
import java.awt.Dimension;
import javax.swing.ListSelectionModel;
import javax.swing.DefaultListSelectionModel;
import javax.swing.ListCellRenderer;
import javax.swing.DefaultListCellRenderer;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import net.minecraft.server.MinecraftServer;
import java.text.DecimalFormat;
import javax.swing.JList;

public class RAMDetails extends JList<String>
{
    public static final DecimalFormat DECIMAL_FORMAT;
    private final MinecraftServer server;
    
    public RAMDetails(final MinecraftServer server) {
        this.server = server;
        this.setBorder(new EmptyBorder(0, 10, 0, 0));
        this.setFixedCellHeight(20);
        this.setOpaque(false);
        final DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        renderer.setOpaque(false);
        this.setCellRenderer(renderer);
        this.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setAnchorSelectionIndex(final int anchorIndex) {
            }
            
            @Override
            public void setLeadAnchorNotificationEnabled(final boolean flag) {
            }
            
            @Override
            public void setLeadSelectionIndex(final int leadIndex) {
            }
            
            @Override
            public void setSelectionInterval(final int index0, final int index1) {
            }
        });
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(350, 100);
    }
    
    public void update() {
        final GraphData data = RAMGraph.DATA.peekLast();
        final Vector<String> vector = new Vector<String>();
        final double[] tps = this.server.getTPS();
        final String[] tpsAvg = new String[tps.length];
        for (int g = 0; g < tps.length; ++g) {
            tpsAvg[g] = format(tps[g]);
        }
        vector.add("Memory use: " + data.getUsedMem() / 1024L / 1024L + " mb (" + data.getFree() * 100L / data.getMax() + "% free)");
        vector.add("Heap: " + data.getTotal() / 1024L / 1024L + " / " + data.getMax() / 1024L / 1024L + " mb");
        vector.add("Avg tick: " + RAMDetails.DECIMAL_FORMAT.format(this.server.getAverageTickTimeNanos() / (double)TimeUtil.NANOSECONDS_PER_MILLISECOND) + " ms");
        vector.add("TPS from last 1m, 5m, 15m: " + String.join(", ", (CharSequence[])tpsAvg));
        this.setListData(vector);
    }
    
    private static String format(final double tps) {
        return ((tps > 21.0) ? "*" : "") + Math.min(Math.round(tps * 100.0) / 100.0, 20.0);
    }
    
    static {
        DECIMAL_FORMAT = Util.make(new DecimalFormat("########0.000"), format -> format.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT)));
    }
}
