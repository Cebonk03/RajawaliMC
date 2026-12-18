// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.Merchant;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerPurchaseEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Merchant merchant;
    private boolean rewardExp;
    private boolean increaseTradeUses;
    private MerchantRecipe trade;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerPurchaseEvent(final Player player, final Merchant merchant, final MerchantRecipe trade, final boolean rewardExp, final boolean increaseTradeUses) {
        super(player);
        this.merchant = merchant;
        this.trade = trade;
        this.rewardExp = rewardExp;
        this.increaseTradeUses = increaseTradeUses;
    }
    
    public Merchant getMerchant() {
        return this.merchant;
    }
    
    public MerchantRecipe getTrade() {
        return this.trade;
    }
    
    public void setTrade(final MerchantRecipe trade) {
        Preconditions.checkArgument(trade != null, (Object)"Trade cannot be null!");
        this.trade = trade;
    }
    
    public boolean isRewardingExp() {
        return this.rewardExp;
    }
    
    public void setRewardExp(final boolean rewardExp) {
        this.rewardExp = rewardExp;
    }
    
    public boolean willIncreaseTradeUses() {
        return this.increaseTradeUses;
    }
    
    public void setIncreaseTradeUses(final boolean increaseTradeUses) {
        this.increaseTradeUses = increaseTradeUses;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerPurchaseEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerPurchaseEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
