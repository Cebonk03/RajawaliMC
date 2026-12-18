package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperSchoolableFish;
import org.bukkit.DyeColor;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.TropicalFish;

public class CraftTropicalFish extends PaperSchoolableFish implements TropicalFish {
   public CraftTropicalFish(CraftServer server, net.minecraft.world.entity.animal.fish.TropicalFish entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.fish.TropicalFish getHandle() {
      return (net.minecraft.world.entity.animal.fish.TropicalFish)super.entity;
   }

   @Override
   public DyeColor getPatternColor() {
      return getPatternColor(this.getHandle().getPackedVariant());
   }

   @Override
   public void setPatternColor(DyeColor color) {
      this.getHandle().setPackedVariant(getData(color, this.getBodyColor(), this.getPattern()));
   }

   @Override
   public DyeColor getBodyColor() {
      return getBodyColor(this.getHandle().getPackedVariant());
   }

   @Override
   public void setBodyColor(DyeColor color) {
      this.getHandle().setPackedVariant(getData(this.getPatternColor(), color, this.getPattern()));
   }

   @Override
   public TropicalFish.Pattern getPattern() {
      return getPattern(this.getHandle().getPackedVariant());
   }

   @Override
   public void setPattern(TropicalFish.Pattern pattern) {
      this.getHandle().setPackedVariant(getData(this.getPatternColor(), this.getBodyColor(), pattern));
   }

   public static int getData(DyeColor patternColor, DyeColor bodyColor, TropicalFish.Pattern type) {
      net.minecraft.world.entity.animal.fish.TropicalFish.Pattern pattern = net.minecraft.world.entity.animal.fish.TropicalFish.Pattern.valueOf(type.name());
      return patternColor.getWoolData() << 24 | bodyColor.getWoolData() << 16 | pattern.getPackedId();
   }

   public static DyeColor getPatternColor(int data) {
      return DyeColor.getByWoolData((byte)(data >> 24 & 0xFF));
   }

   public static DyeColor getBodyColor(int data) {
      return DyeColor.getByWoolData((byte)(data >> 16 & 0xFF));
   }

   public static TropicalFish.Pattern getPattern(int data) {
      return TropicalFish.Pattern.valueOf(net.minecraft.world.entity.animal.fish.TropicalFish.getPattern(data).name());
   }
}
