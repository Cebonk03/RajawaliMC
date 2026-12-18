package com.destroystokyo.paper.gui;

import java.awt.Dimension;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Vector;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JList;
import javax.swing.border.EmptyBorder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.Util;

public class RAMDetails extends JList<String> {
   public static final DecimalFormat DECIMAL_FORMAT = Util.make(
      new DecimalFormat("########0.000"), format -> format.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT))
   );
   private final MinecraftServer server;

   public RAMDetails(MinecraftServer server) {
      this.server = server;
      this.setBorder(new EmptyBorder(0, 10, 0, 0));
      this.setFixedCellHeight(20);
      this.setOpaque(false);
      DefaultListCellRenderer renderer = new DefaultListCellRenderer();
      renderer.setOpaque(false);
      this.setCellRenderer(renderer);
      this.setSelectionModel(new DefaultListSelectionModel() {
         @Override
         public void setAnchorSelectionIndex(int anchorIndex) {
         }

         @Override
         public void setLeadAnchorNotificationEnabled(boolean flag) {
         }

         @Override
         public void setLeadSelectionIndex(int leadIndex) {
         }

         @Override
         public void setSelectionInterval(int index0, int index1) {
         }
      });
   }

   @Override
   public Dimension getPreferredSize() {
      return new Dimension(350, 100);
   }

   public void update() {
      GraphData data = RAMGraph.DATA.peekLast();
      Vector<String> vector = new Vector<>();
      double[] tps = this.server.getTPS();
      String[] tpsAvg = new String[tps.length];

      for (int g = 0; g < tps.length; g++) {
         tpsAvg[g] = format(tps[g]);
      }

      vector.add("Memory use: " + data.getUsedMem() / 1024L / 1024L + " mb (" + data.getFree() * 100L / data.getMax() + "% free)");
      vector.add("Heap: " + data.getTotal() / 1024L / 1024L + " / " + data.getMax() / 1024L / 1024L + " mb");
      vector.add("Avg tick: " + DECIMAL_FORMAT.format((double)this.server.getAverageTickTimeNanos() / TimeUtil.NANOSECONDS_PER_MILLISECOND) + " ms");
      vector.add("TPS from last 1m, 5m, 15m: " + String.join(", ", tpsAvg));
      this.setListData(vector);
   }

   private static String format(double tps) {
      return (tps > 21.0 ? "*" : "") + Math.min(Math.round(tps * 100.0) / 100.0, 20.0);
   }
}
