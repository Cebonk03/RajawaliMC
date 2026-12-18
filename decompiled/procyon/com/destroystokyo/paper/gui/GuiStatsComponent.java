// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.gui;

import java.awt.event.ActionEvent;
import java.awt.Dimension;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import net.minecraft.server.MinecraftServer;
import javax.swing.Timer;
import javax.swing.JPanel;

public class GuiStatsComponent extends JPanel
{
    private final Timer timer;
    private final RAMGraph ramGraph;
    
    public GuiStatsComponent(final MinecraftServer server) {
        super(new BorderLayout());
        this.setOpaque(false);
        this.ramGraph = new RAMGraph();
        final RAMDetails ramDetails = new RAMDetails(server);
        this.add(this.ramGraph, "North");
        this.add(ramDetails, "Center");
        (this.timer = new Timer(500, event -> {
            this.ramGraph.update();
            ramDetails.update();
        })).start();
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(350, 200);
    }
    
    public void close() {
        this.timer.stop();
        this.ramGraph.stop();
    }
}
