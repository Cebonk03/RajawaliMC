package org.bukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.world.WeatheringCopperState;
import org.jetbrains.annotations.Range;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface CopperGolem extends Golem, io.papermc.paper.entity.Shearable {
   WeatheringCopperState getWeatheringState();

   void setWeatheringState(WeatheringCopperState var1);

   CopperGolem.Oxidizing getOxidizing();

   void setOxidizing(CopperGolem.Oxidizing var1);

   sealed interface Oxidizing permits CopperGolem.Oxidizing.Waxed, CopperGolem.Oxidizing.Unset, CopperGolem.Oxidizing.AtTime {
      static CopperGolem.Oxidizing waxed() {
         return CopperGolem.Oxidizing.Waxed.INSTANCE;
      }

      static CopperGolem.Oxidizing unset() {
         return CopperGolem.Oxidizing.Unset.INSTANCE;
      }

      static CopperGolem.Oxidizing.AtTime atTime(@Range(from = 0L, to = Long.MAX_VALUE) long time) {
         Preconditions.checkArgument(time >= 0L, "time must be non-negative");
         return new CopperGolem.Oxidizing.AtTimeImpl(time);
      }

      sealed interface AtTime extends CopperGolem.Oxidizing permits CopperGolem.Oxidizing.AtTimeImpl {
         @Range(from = 0L, to = Long.MAX_VALUE) long time();
      }

      @Internal
      record AtTimeImpl(long time) implements CopperGolem.Oxidizing.AtTime {
      }

      final class Unset implements CopperGolem.Oxidizing {
         private static final CopperGolem.Oxidizing.Unset INSTANCE = new CopperGolem.Oxidizing.Unset();

         private Unset() {
         }
      }

      final class Waxed implements CopperGolem.Oxidizing {
         private static final CopperGolem.Oxidizing.Waxed INSTANCE = new CopperGolem.Oxidizing.Waxed();

         private Waxed() {
         }
      }
   }
}
