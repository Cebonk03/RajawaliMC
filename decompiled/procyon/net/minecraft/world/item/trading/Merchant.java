// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.trading;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.craftbukkit.inventory.CraftMerchant;
import java.util.OptionalInt;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import io.papermc.paper.event.player.PlayerPurchaseEvent;
import net.minecraft.world.entity.player.Player;

public interface Merchant
{
    boolean stillValid();
    
    void setTradingPlayer(final Player p0);
    
    Player getTradingPlayer();
    
    MerchantOffers getOffers();
    
    void overrideOffers(final MerchantOffers p0);
    
    default void processTrade(final MerchantOffer offer, final PlayerPurchaseEvent event) {
        this.notifyTrade(offer);
    }
    
    void notifyTrade(final MerchantOffer p0);
    
    void notifyTradeUpdated(final ItemStack p0);
    
    int getVillagerXp();
    
    void overrideXp(final int p0);
    
    boolean showProgressBar();
    
    SoundEvent getNotifyTradeSound();
    
    default boolean canRestock() {
        return false;
    }
    
    default void openTradingScreen(final Player player, final Component displayName, final int level) {
        final OptionalInt optionalInt = player.openMenu(new SimpleMenuProvider((containerId, inventory, player1) -> new MerchantMenu(containerId, inventory, this), displayName));
        if (optionalInt.isPresent()) {
            final MerchantOffers offers = this.getOffers();
            if (!offers.isEmpty()) {
                player.sendMerchantOffers(optionalInt.getAsInt(), offers, level, this.getVillagerXp(), this.showProgressBar(), this.canRestock());
            }
        }
    }
    
    boolean isClientSide();
    
    boolean stillValid(final Player p0);
    
    CraftMerchant getCraftMerchant();
}
