package net.minecraft.world.item;

import io.papermc.paper.event.player.PlayerMapFilledEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

public class EmptyMapItem extends Item {
   public EmptyMapItem(Item.Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack itemInHand = player.getItemInHand(hand);
      if (level instanceof ServerLevel serverLevel) {
         org.bukkit.inventory.ItemStack emptyMap = itemInHand.asBukkitCopy();
         itemInHand.consume(1, player);
         player.awardStat(Stats.ITEM_USED.get(this));
         serverLevel.playSound(null, player, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, player.getSoundSource(), 1.0F, 1.0F);
         ItemStack itemStack = MapItem.create(serverLevel, player.getBlockX(), player.getBlockZ(), (byte)0, true, false);
         PlayerMapFilledEvent event = new PlayerMapFilledEvent(
            (org.bukkit.entity.Player)player.getBukkitEntity(), emptyMap, CraftItemStack.asCraftMirror(itemStack)
         );
         event.callEvent();
         itemStack = CraftItemStack.unwrap(event.getCreatedMap());
         if (itemInHand.isEmpty()) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack);
         }

         if (!player.getInventory().add(itemStack.copy())) {
            player.drop(itemStack, false);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.SUCCESS;
      }
   }
}
