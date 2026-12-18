/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.player;

import io.papermc.paper.event.player.PlayerPurchaseEvent;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MerchantRecipe;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerTradeEvent
extends PlayerPurchaseEvent {
    private static transient /* synthetic */ String ZTJJuCVidt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerTradeEvent(Player player, AbstractVillager villager, MerchantRecipe trade, boolean rewardExp, boolean increaseTradeUses) {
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

