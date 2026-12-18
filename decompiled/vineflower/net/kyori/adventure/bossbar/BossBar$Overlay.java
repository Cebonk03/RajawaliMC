package net.kyori.adventure.bossbar;

import net.kyori.adventure.util.Index;

public enum BossBar$Overlay {
   PROGRESS("progress"),
   NOTCHED_6("notched_6"),
   NOTCHED_10("notched_10"),
   NOTCHED_12("notched_12"),
   NOTCHED_20("notched_20");

   public static final Index<String, BossBar$Overlay> NAMES = Index.create(BossBar$Overlay.class, overlay -> overlay.name);
   private final String name;

   BossBar$Overlay(final String name) {
      this.name = name;
   }
}
