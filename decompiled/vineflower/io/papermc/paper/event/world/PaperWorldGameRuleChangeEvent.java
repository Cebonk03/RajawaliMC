package io.papermc.paper.event.world;

import com.mojang.serialization.DataResult;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftGameRule;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class PaperWorldGameRuleChangeEvent extends WorldGameRuleChangeEvent {
   public PaperWorldGameRuleChangeEvent(World world, @Nullable CommandSender commandSender, GameRule<?> gameRule, String value) {
      super(world, commandSender, gameRule, value);
   }

   @Override
   public void setValue(String value) {
      ((CraftGameRule)this.gameRule).getHandle().deserialize(value).ifError(error -> {
         throw (IllegalArgumentException)CraftGameRule.INVALID_VALUE.apply(value, (DataResult.Error<?>)error);
      });
      super.setValue(value);
   }
}
