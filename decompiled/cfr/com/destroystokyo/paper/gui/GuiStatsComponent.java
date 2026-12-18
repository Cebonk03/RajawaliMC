/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.gui;

import com.destroystokyo.paper.gui.RAMDetails;
import com.destroystokyo.paper.gui.RAMGraph;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.JPanel;
import javax.swing.Timer;
import net.minecraft.server.MinecraftServer;

public class GuiStatsComponent
extends JPanel {
    private final Timer timer;
    private final RAMGraph ramGraph;
    private static transient /* synthetic */ String jkOLDBRBhs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public GuiStatsComponent(MinecraftServer server) {
        super(new BorderLayout());
        this.setOpaque(false);
        this.ramGraph = new RAMGraph();
        RAMDetails ramDetails = new RAMDetails(server);
        this.add((Component)this.ramGraph, "North");
        this.add((Component)ramDetails, "Center");
        this.timer = new Timer(500, event -> {
            this.ramGraph.update();
            ramDetails.update();
        });
        this.timer.start();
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

