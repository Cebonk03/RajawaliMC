// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.stats.Stats;
import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
import net.minecraft.world.entity.npc.villager.Villager;
import io.papermc.paper.event.player.PlayerPurchaseEvent;
import org.bukkit.craftbukkit.inventory.CraftMerchantCustom;
import org.bukkit.inventory.MerchantRecipe;
import io.papermc.paper.event.player.PlayerTradeEvent;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.entity.player.Player;

public class MerchantResultSlot extends Slot
{
    private final MerchantContainer slots;
    private final Player player;
    private int removeCount;
    private final Merchant merchant;
    
    public MerchantResultSlot(final Player player, final Merchant merchant, final MerchantContainer slots, final int slot, final int x, final int y) {
        super(slots, slot, x, y);
        this.player = player;
        this.merchant = merchant;
        this.slots = slots;
    }
    
    @Override
    public boolean mayPlace(final ItemStack stack) {
        return false;
    }
    
    @Override
    public ItemStack remove(final int amount) {
        if (this.hasItem()) {
            this.removeCount += Math.min(amount, this.getItem().getCount());
        }
        return super.remove(amount);
    }
    
    @Override
    protected void onQuickCraft(final ItemStack stack, final int amount) {
        this.removeCount += amount;
        this.checkTakeAchievements(stack);
    }
    
    @Override
    protected void checkTakeAchievements(final ItemStack stack) {
        stack.onCraftedBy(this.player, this.removeCount);
        this.removeCount = 0;
    }
    
    @Override
    public void onTake(final Player player, final ItemStack stack) {
        MerchantOffer activeOffer = this.slots.getActiveOffer();
        PlayerPurchaseEvent event = null;
        if (activeOffer != null && player instanceof ServerPlayer) {
            final ServerPlayer serverPlayer = (ServerPlayer)player;
            final Merchant merchant = this.merchant;
            if (merchant instanceof final AbstractVillager abstractVillager) {
                event = new PlayerTradeEvent(serverPlayer.getBukkitEntity(), (org.bukkit.entity.AbstractVillager)abstractVillager.getBukkitEntity(), activeOffer.asBukkit(), true, true);
            }
            else {
                final Merchant merchant2 = this.merchant;
                if (merchant2 instanceof final CraftMerchantCustom.MinecraftMerchant minecraftMerchant) {
                    event = new PlayerPurchaseEvent(serverPlayer.getBukkitEntity(), minecraftMerchant.getCraftMerchant(), activeOffer.asBukkit(), false, true);
                }
            }
            if (event != null) {
                if (!event.callEvent()) {
                    stack.setCount(0);
                    player.containerMenu.sendAllDataToRemote();
                    final Merchant merchant3 = this.merchant;
                    int level2;
                    if (merchant3 instanceof final Villager villager) {
                        level2 = villager.getVillagerData().level();
                    }
                    else {
                        level2 = 1;
                    }
                    final int level = level2;
                    serverPlayer.sendMerchantOffers(player.containerMenu.containerId, this.merchant.getOffers(), level, this.merchant.getVillagerXp(), this.merchant.showProgressBar(), this.merchant.canRestock());
                    return;
                }
                activeOffer = CraftMerchantRecipe.fromBukkit(event.getTrade()).toMinecraft();
            }
        }
        this.checkTakeAchievements(stack);
        if (activeOffer != null) {
            final ItemStack item = this.slots.getItem(0);
            final ItemStack item2 = this.slots.getItem(1);
            if (activeOffer.take(item, item2) || activeOffer.take(item2, item)) {
                this.merchant.processTrade(activeOffer, event);
                player.awardStat(Stats.TRADED_WITH_VILLAGER);
                this.slots.setItem(0, item);
                this.slots.setItem(1, item2);
            }
            this.merchant.overrideXp(this.merchant.getVillagerXp() + activeOffer.getXp());
        }
    }
}
