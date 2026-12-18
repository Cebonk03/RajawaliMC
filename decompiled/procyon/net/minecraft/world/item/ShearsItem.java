// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.HolderGetter;
import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.Tool;

public class ShearsItem extends Item
{
    public ShearsItem(final Properties properties) {
        super(properties);
    }
    
    public static Tool createToolProperties() {
        final HolderGetter<Block> holderGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
        return new Tool(List.of(Tool.Rule.minesAndDrops((HolderSet<Block>)HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0f), Tool.Rule.overrideSpeed(holderGetter.getOrThrow(BlockTags.LEAVES), 15.0f), Tool.Rule.overrideSpeed(holderGetter.getOrThrow(BlockTags.WOOL), 5.0f), Tool.Rule.overrideSpeed((HolderSet<Block>)HolderSet.direct(Blocks.VINE.builtInRegistryHolder(), Blocks.GLOW_LICHEN.builtInRegistryHolder()), 2.0f)), 1.0f, 1, true);
    }
    
    @Override
    public boolean mineBlock(final ItemStack stack, final Level level, final BlockState state, final BlockPos pos, final LivingEntity livingEntity) {
        final Tool tool = stack.get((DataComponentType<? extends Tool>)DataComponents.TOOL);
        if (tool == null) {
            return false;
        }
        if (!level.isClientSide() && !state.is(BlockTags.FIRE) && tool.damagePerBlock() > 0) {
            stack.hurtAndBreak(tool.damagePerBlock(), livingEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        final Block block = blockState.getBlock();
        if (block instanceof final GrowingPlantHeadBlock growingPlantHeadBlock) {
            if (!growingPlantHeadBlock.isMaxAge(blockState)) {
                final Player player = context.getPlayer();
                final ItemStack itemInHand = context.getItemInHand();
                if (player instanceof final ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, clickedPos, itemInHand);
                }
                level.playSound(player, clickedPos, SoundEvents.GROWING_PLANT_CROP, SoundSource.BLOCKS, 1.0f, 1.0f);
                final BlockState maxAgeState = growingPlantHeadBlock.getMaxAgeState(blockState);
                level.setBlockAndUpdate(clickedPos, maxAgeState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, clickedPos, GameEvent.Context.of(context.getPlayer(), maxAgeState));
                if (player != null) {
                    itemInHand.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useOn(context);
    }
}
