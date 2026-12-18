// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import java.util.Collection;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class DebugStickItem extends Item
{
    public DebugStickItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean canDestroyBlock(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof Player) {
            final Player player = (Player)entity;
            this.handleInteraction(player, state, level, pos, false, stack);
        }
        return false;
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Player player = context.getPlayer();
        final Level level = context.getLevel();
        if (!level.isClientSide() && player != null) {
            final BlockPos clickedPos = context.getClickedPos();
            if (!this.handleInteraction(player, level.getBlockState(clickedPos), level, clickedPos, true, context.getItemInHand())) {
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    public boolean handleInteraction(final Player player, final BlockState stateClicked, final LevelAccessor level, final BlockPos pos, final boolean shouldCycleState, final ItemStack debugStack) {
        if (!player.canUseGameMasterBlocks() && (!player.getAbilities().instabuild || !player.getBukkitEntity().hasPermission("minecraft.debugstick")) && !player.getBukkitEntity().hasPermission("minecraft.debugstick.always")) {
            return false;
        }
        final Holder<Block> blockHolder = stateClicked.getBlockHolder();
        final StateDefinition<Block, BlockState> stateDefinition = blockHolder.value().getStateDefinition();
        final Collection<Property<?>> properties = stateDefinition.getProperties();
        if (properties.isEmpty()) {
            message(player, Component.translatable(super.descriptionId + ".empty", blockHolder.getRegisteredName()));
            return false;
        }
        final DebugStickState debugStickState = debugStack.get((DataComponentType<? extends DebugStickState>)DataComponents.DEBUG_STICK_STATE);
        if (debugStickState == null) {
            return false;
        }
        Property<?> property = debugStickState.properties().get(blockHolder);
        if (shouldCycleState) {
            if (property == null) {
                property = properties.iterator().next();
            }
            final BlockState blockState = cycleState(stateClicked, property, player.isSecondaryUseActive());
            level.setBlock(pos, blockState, 18);
            message(player, Component.translatable(super.descriptionId + ".update", property.getName(), getNameHelper(blockState, property)));
        }
        else {
            property = getRelative(properties, property, player.isSecondaryUseActive());
            debugStack.set(DataComponents.DEBUG_STICK_STATE, debugStickState.withProperty(blockHolder, property));
            message(player, Component.translatable(super.descriptionId + ".select", property.getName(), getNameHelper(stateClicked, property)));
        }
        return true;
    }
    
    private static <T extends Comparable<T>> BlockState cycleState(final BlockState state, final Property<T> property, final boolean backwards) {
        return ((StateHolder<O, BlockState>)state).setValue(property, (Comparable)getRelative((Iterable<V>)property.getPossibleValues(), (V)state.getValue((Property<T>)property), backwards));
    }
    
    private static <T> T getRelative(final Iterable<T> allowedValues, final T currentValue, final boolean backwards) {
        return backwards ? Util.findPreviousInIterable(allowedValues, currentValue) : Util.findNextInIterable(allowedValues, currentValue);
    }
    
    private static void message(final Player player, final Component message) {
        ((ServerPlayer)player).sendSystemMessage(message, true);
    }
    
    private static <T extends Comparable<T>> String getNameHelper(final BlockState state, final Property<T> property) {
        return property.getName(state.getValue(property));
    }
}
