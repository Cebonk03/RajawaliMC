// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

public class FurnaceResultSlot extends Slot
{
    private final Player player;
    private int removeCount;
    
    public FurnaceResultSlot(final Player player, final Container container, final int slot, final int x, final int y) {
        super(container, slot, x, y);
        this.player = player;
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
    public void onTake(final Player player, final ItemStack stack) {
        this.checkTakeAchievements(stack);
        super.onTake(player, stack);
    }
    
    @Override
    protected void onQuickCraft(final ItemStack stack, final int amount) {
        this.removeCount += amount;
        this.checkTakeAchievements(stack);
    }
    
    @Override
    protected void checkTakeAchievements(final ItemStack stack) {
        stack.onCraftedBy(this.player, this.removeCount);
        final Player player = this.player;
        if (player instanceof final ServerPlayer serverPlayer) {
            final Container container = super.container;
            if (container instanceof final AbstractFurnaceBlockEntity abstractFurnaceBlockEntity) {
                abstractFurnaceBlockEntity.awardUsedRecipesAndPopExperience(serverPlayer, stack, this.removeCount);
            }
        }
        this.removeCount = 0;
    }
}
