// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.server.level.ServerPlayer;
import javax.annotation.Nullable;
import io.papermc.paper.event.player.PlayerPurchaseEvent;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.entity.EntityType;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.Merchant;
import net.kyori.adventure.text.Component;

public class CraftMerchantCustom implements CraftMerchant
{
    private MinecraftMerchant merchant;
    
    @Deprecated
    public CraftMerchantCustom(final String title) {
        this.merchant = new MinecraftMerchant(title);
        this.getMerchant().craftMerchant = this;
    }
    
    public CraftMerchantCustom(final Component title) {
        this.merchant = new MinecraftMerchant(title);
        this.getMerchant().craftMerchant = this;
    }
    
    public CraftMerchantCustom() {
        this.merchant = new MinecraftMerchant();
        this.getMerchant().craftMerchant = this;
    }
    
    @Override
    public MinecraftMerchant getMerchant() {
        return this.merchant;
    }
    
    public static class MinecraftMerchant implements Merchant
    {
        private final net.minecraft.network.chat.Component title;
        private final MerchantOffers trades;
        private Player tradingPlayer;
        protected CraftMerchant craftMerchant;
        
        @Deprecated
        public MinecraftMerchant(final String title) {
            this.trades = new MerchantOffers();
            Preconditions.checkArgument(title != null, (Object)"Title cannot be null");
            this.title = CraftChatMessage.fromString(title)[0];
        }
        
        public MinecraftMerchant(final Component title) {
            this.trades = new MerchantOffers();
            Preconditions.checkArgument(title != null, (Object)"Title cannot be null");
            this.title = PaperAdventure.asVanilla(title);
        }
        
        public MinecraftMerchant() {
            this.trades = new MerchantOffers();
            this.title = EntityType.VILLAGER.getDescription();
        }
        
        @Override
        public boolean stillValid() {
            return true;
        }
        
        @Override
        public CraftMerchant getCraftMerchant() {
            return this.craftMerchant;
        }
        
        @Override
        public void setTradingPlayer(final Player customer) {
            this.tradingPlayer = customer;
        }
        
        @Override
        public Player getTradingPlayer() {
            return this.tradingPlayer;
        }
        
        @Override
        public MerchantOffers getOffers() {
            return this.trades;
        }
        
        @Override
        public void processTrade(final MerchantOffer offer, @Nullable final PlayerPurchaseEvent event) {
            if (this.getTradingPlayer() instanceof ServerPlayer) {
                if (event == null || event.willIncreaseTradeUses()) {
                    offer.increaseUses();
                }
                if (event == null || event.isRewardingExp()) {
                    this.tradingPlayer.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(this.tradingPlayer.level(), this.tradingPlayer.getX(), this.tradingPlayer.getY(), this.tradingPlayer.getZ(), offer.getXp(), ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.tradingPlayer, null));
                }
            }
            this.notifyTrade(offer);
        }
        
        @Override
        public void notifyTrade(final MerchantOffer offer) {
        }
        
        @Override
        public void notifyTradeUpdated(final ItemStack stack) {
        }
        
        public net.minecraft.network.chat.Component getScoreboardDisplayName() {
            return this.title;
        }
        
        @Override
        public int getVillagerXp() {
            return 0;
        }
        
        @Override
        public void overrideXp(final int experience) {
        }
        
        @Override
        public boolean showProgressBar() {
            return false;
        }
        
        @Override
        public SoundEvent getNotifyTradeSound() {
            return SoundEvents.VILLAGER_YES;
        }
        
        @Override
        public void overrideOffers(final MerchantOffers offers) {
        }
        
        @Override
        public boolean isClientSide() {
            return false;
        }
        
        @Override
        public boolean stillValid(final Player player) {
            return this.tradingPlayer == player;
        }
    }
}
