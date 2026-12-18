package ca.spottedleaf.moonrise.common.util;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;

public final class WorldUtil {
   public static int getMaxSection(LevelHeightAccessor world) {
      return world.getMaxSectionY();
   }

   public static int getMaxSection(Level world) {
      return world.getMaxSectionY();
   }

   public static int getMinSection(LevelHeightAccessor world) {
      return world.getMinSectionY();
   }

   public static int getMinSection(Level world) {
      return world.getMinSectionY();
   }

   public static int getMaxLightSection(LevelHeightAccessor world) {
      return getMaxSection(world) + 1;
   }

   public static int getMinLightSection(LevelHeightAccessor world) {
      return getMinSection(world) - 1;
   }

   public static int getTotalSections(LevelHeightAccessor world) {
      return getMaxSection(world) - getMinSection(world) + 1;
   }

   public static int getTotalLightSections(LevelHeightAccessor world) {
      return getMaxLightSection(world) - getMinLightSection(world) + 1;
   }

   public static int getMinBlockY(LevelHeightAccessor world) {
      return getMinSection(world) << 4;
   }

   public static int getMaxBlockY(LevelHeightAccessor world) {
      return getMaxSection(world) << 4 | 15;
   }

   public static String getWorldName(Level world) {
      return world == null ? "null world" : world.getWorld().getName();
   }

   private WorldUtil() {
      throw new RuntimeException();
   }
}
