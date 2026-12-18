package com.destroystokyo.paper.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JPanel;
import javax.swing.Timer;
import net.minecraft.server.MinecraftServer;

public class GuiStatsComponent extends JPanel {
   private final Timer timer;
   private final RAMGraph ramGraph;

   public GuiStatsComponent(MinecraftServer server) {
      super(new BorderLayout());
      this.setOpaque(false);
      this.ramGraph = new RAMGraph();
      RAMDetails ramDetails = new RAMDetails(server);
      this.add(this.ramGraph, "North");
      this.add(ramDetails, "Center");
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
