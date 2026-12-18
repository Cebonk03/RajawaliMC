// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.Entity;

public class FoodOnAStickItem<T extends Entity & ItemSteerable> extends Item
{
    private final EntityType<T> canInteractWith;
    private final int consumeItemDamage;
    
    public FoodOnAStickItem(final EntityType<T> canInteractWith, final int consumeItemDamage, final Properties properties) {
        super(properties);
        this.canInteractWith = canInteractWith;
        this.consumeItemDamage = consumeItemDamage;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }
        final Entity controlledVehicle = player.getControlledVehicle();
        if (player.isPassenger() && controlledVehicle instanceof ItemSteerable) {
            final ItemSteerable itemSteerable = (ItemSteerable)controlledVehicle;
            if (controlledVehicle.getType() == this.canInteractWith && itemSteerable.boost()) {
                final EquipmentSlot equipmentSlot = hand.asEquipmentSlot();
                final ItemStack itemStack = itemInHand.hurtAndConvertOnBreak(this.consumeItemDamage, Items.FISHING_ROD, player, equipmentSlot);
                return InteractionResult.SUCCESS_SERVER.heldItemTransformedTo(itemStack);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.PASS;
    }
}
