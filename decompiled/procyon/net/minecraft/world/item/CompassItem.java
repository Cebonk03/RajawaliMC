// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ItemLike;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

public class CompassItem extends Item
{
    private static final Component LODESTONE_COMPASS_NAME;
    
    public CompassItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean isFoil(final ItemStack stack) {
        return stack.has(DataComponents.LODESTONE_TRACKER) || super.isFoil(stack);
    }
    
    @Override
    public void inventoryTick(final ItemStack stack, final ServerLevel level, final Entity entity, final EquipmentSlot slot) {
        final LodestoneTracker lodestoneTracker = stack.get((DataComponentType<? extends LodestoneTracker>)DataComponents.LODESTONE_TRACKER);
        if (lodestoneTracker != null) {
            final LodestoneTracker lodestoneTracker2 = lodestoneTracker.tick(level);
            if (lodestoneTracker2 != lodestoneTracker) {
                stack.set(DataComponents.LODESTONE_TRACKER, lodestoneTracker2);
            }
        }
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final BlockPos clickedPos = context.getClickedPos();
        final Level level = context.getLevel();
        if (!level.getBlockState(clickedPos).is(Blocks.LODESTONE)) {
            return super.useOn(context);
        }
        level.playSound(null, clickedPos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0f, 1.0f);
        final Player player = context.getPlayer();
        final ItemStack itemInHand = context.getItemInHand();
        final boolean flag = !player.hasInfiniteMaterials() && itemInHand.getCount() == 1;
        final LodestoneTracker lodestoneTracker = new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), clickedPos)), true);
        if (flag) {
            itemInHand.set(DataComponents.LODESTONE_TRACKER, lodestoneTracker);
        }
        else {
            final ItemStack itemStack = itemInHand.transmuteCopy(Items.COMPASS, 1);
            itemInHand.consume(1, player);
            itemStack.set(DataComponents.LODESTONE_TRACKER, lodestoneTracker);
            if (!player.getInventory().add(itemStack)) {
                player.drop(itemStack, false);
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public Component getName(final ItemStack stack) {
        return stack.has(DataComponents.LODESTONE_TRACKER) ? CompassItem.LODESTONE_COMPASS_NAME : super.getName(stack);
    }
    
    static {
        LODESTONE_COMPASS_NAME = Component.translatable("item.minecraft.lodestone_compass");
    }
}
