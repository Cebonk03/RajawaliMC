package net.kyori.adventure.bossbar;

import net.kyori.adventure.util.Index;

public enum BossBar$Color {
   PINK("pink"),
   BLUE("blue"),
   RED("red"),
   GREEN("green"),
   YELLOW("yellow"),
   PURPLE("purple"),
   WHITE("white");

   public static final Index<String, BossBar$Color> NAMES = Index.create(BossBar$Color.class, color -> color.name);
   private final String name;

   BossBar$Color(final String name) {
      this.name = name;
   }
}
