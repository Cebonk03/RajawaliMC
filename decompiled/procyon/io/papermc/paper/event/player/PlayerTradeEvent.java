// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerTradeEvent extends PlayerPurchaseEvent
{
    @ApiStatus.Internal
    public PlayerTradeEvent(final Player player, final AbstractVillager villager, final MerchantRecipe trade, final boolean rewardExp, final boolean increaseTradeUses) {
        super(player, villager, trade, rewardExp, increaseTradeUses);
    }
    
    @Override
    public AbstractVillager getMerchant() {
        return (AbstractVillager)super.getMerchant();
    }
    
    @ApiStatus.Obsolete
    public AbstractVillager getVillager() {
        return this.getMerchant();
    }
}
