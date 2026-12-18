package net.minecraft.world.item.trading;

import io.papermc.paper.event.player.PlayerPurchaseEvent;
import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.inventory.CraftMerchant;
import org.jspecify.annotations.Nullable;

public interface Merchant {
   boolean stillValid();

   void setTradingPlayer(@Nullable Player var1);

   @Nullable Player getTradingPlayer();

   MerchantOffers getOffers();

   void overrideOffers(MerchantOffers var1);

   default void processTrade(MerchantOffer offer, @Nullable PlayerPurchaseEvent event) {
      this.notifyTrade(offer);
   }

   void notifyTrade(MerchantOffer var1);

   void notifyTradeUpdated(ItemStack var1);

   int getVillagerXp();

   void overrideXp(int var1);

   boolean showProgressBar();

   SoundEvent getNotifyTradeSound();

   default boolean canRestock() {
      return false;
   }

   default void openTradingScreen(Player player, Component displayName, int level) {
      OptionalInt optionalInt = player.openMenu(
         new SimpleMenuProvider((containerId, inventory, player1) -> new MerchantMenu(containerId, inventory, this), displayName)
      );
      if (optionalInt.isPresent()) {
         MerchantOffers offers = this.getOffers();
         if (!offers.isEmpty()) {
            player.sendMerchantOffers(optionalInt.getAsInt(), offers, level, this.getVillagerXp(), this.showProgressBar(), this.canRestock());
         }
      }
   }

   boolean isClientSide();

   boolean stillValid(Player var1);

   CraftMerchant getCraftMerchant();
}
