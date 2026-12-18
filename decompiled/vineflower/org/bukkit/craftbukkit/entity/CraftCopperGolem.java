package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.entity.PaperShearable;
import io.papermc.paper.world.WeatheringCopperState;
import net.minecraft.world.level.block.WeatheringCopper;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.CopperGolem;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftCopperGolem extends CraftGolem implements CopperGolem, PaperShearable {
   public CraftCopperGolem(CraftServer server, net.minecraft.world.entity.animal.golem.CopperGolem entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.golem.CopperGolem getHandle() {
      return (net.minecraft.world.entity.animal.golem.CopperGolem)super.entity;
   }

   @Override
   public WeatheringCopperState getWeatheringState() {
      return WeatheringCopperState.valueOf(this.getHandle().getWeatherState().name());
   }

   @Override
   public void setWeatheringState(WeatheringCopperState state) {
      Preconditions.checkArgument(state != null, "state cannot be null");
      this.getHandle().setWeatherState(WeatheringCopper.WeatherState.valueOf(state.name()));
   }

   @Override
   public CopperGolem.Oxidizing getOxidizing() {
      long value = this.getHandle().nextWeatheringTick;
      if (value == -1L) {
         return CopperGolem.Oxidizing.unset();
      }

      if (value == -2L) {
         return CopperGolem.Oxidizing.waxed();
      }

      if (value < 0L) {
         value = 0L;
      }

      return CopperGolem.Oxidizing.atTime(value);
   }

   @Override
   public void setOxidizing(CopperGolem.Oxidizing oxidizing) {
      Preconditions.checkArgument(oxidizing != null, "oxidizing cannot be null");
      switch (oxidizing) {
         case CopperGolem.Oxidizing.Waxed waxed:
            this.getHandle().nextWeatheringTick = -2L;
            break;
         case CopperGolem.Oxidizing.Unset unset:
            this.getHandle().nextWeatheringTick = -1L;
            break;
         case CopperGolem.Oxidizing.AtTime atTime:
            this.getHandle().nextWeatheringTick = atTime.time();
            break;
         default:
            throw new IllegalStateException("Unexpected value: " + oxidizing);
      }
   }
}
