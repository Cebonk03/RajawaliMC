// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.sounds.SoundEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.ItemLike;
import org.bukkit.event.player.PlayerBucketFillEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.CriteriaTriggers;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.util.DummyGeneratorAccess;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

public class BucketItem extends Item implements DispensibleContainerItem
{
    private static ItemStack itemLeftInHandAfterPlayerBucketEmptyEvent;
    public final Fluid content;
    
    public BucketItem(final Fluid content, final Properties properties) {
        super(properties);
        this.content = content;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final BlockHitResult playerPovHitResult = Item.getPlayerPOVHitResult(level, player, (this.content == Fluids.EMPTY) ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE);
        if (playerPovHitResult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        }
        if (playerPovHitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        final BlockPos blockPos = playerPovHitResult.getBlockPos();
        final Direction direction = playerPovHitResult.getDirection();
        final BlockPos blockPos2 = blockPos.relative(direction);
        if (!level.mayInteract(player, blockPos) || !player.mayUseItemAt(blockPos2, direction, itemInHand)) {
            return InteractionResult.FAIL;
        }
        if (this.content == Fluids.EMPTY) {
            final BlockState blockState = level.getBlockState(blockPos);
            final Block block = blockState.getBlock();
            if (block instanceof final BucketPickup bucketPickup) {
                final ItemStack dummyFluid = bucketPickup.pickupBlock(player, DummyGeneratorAccess.INSTANCE, blockPos, blockState);
                if (dummyFluid.isEmpty()) {
                    return InteractionResult.FAIL;
                }
                final PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(level, player, blockPos, blockPos, playerPovHitResult.getDirection(), itemInHand, dummyFluid.getItem(), hand);
                if (event.isCancelled()) {
                    player.containerMenu.sendAllDataToRemote();
                    return InteractionResult.FAIL;
                }
                final ItemStack itemStack = bucketPickup.pickupBlock(player, level, blockPos, blockState);
                if (!itemStack.isEmpty()) {
                    player.awardStat(Stats.ITEM_USED.get(this));
                    bucketPickup.getPickupSound().ifPresent(sound -> player.playSound(sound, 1.0f, 1.0f));
                    level.gameEvent(player, GameEvent.FLUID_PICKUP, blockPos);
                    final ItemStack itemStack2 = ItemUtils.createFilledResult(itemInHand, player, CraftItemStack.asNMSCopy(event.getItemStack()));
                    if (!level.isClientSide()) {
                        CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer)player, itemStack);
                    }
                    return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack2);
                }
            }
            return InteractionResult.FAIL;
        }
        final BlockState blockState = level.getBlockState(blockPos);
        final BlockPos blockPos3 = (blockState.getBlock() instanceof LiquidBlockContainer && this.content == Fluids.WATER) ? blockPos : blockPos2;
        if (this.emptyContents(player, level, blockPos3, playerPovHitResult, playerPovHitResult.getDirection(), blockPos, itemInHand, hand)) {
            this.checkExtraContent(player, level, itemInHand, blockPos3);
            if (player instanceof final ServerPlayer serverPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, blockPos3, itemInHand);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            final ItemStack itemStack3 = ItemUtils.createFilledResult(itemInHand, player, getEmptySuccessItem(itemInHand, player));
            return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack3);
        }
        return InteractionResult.FAIL;
    }
    
    public static ItemStack getEmptySuccessItem(final ItemStack bucketStack, final Player player) {
        if (BucketItem.itemLeftInHandAfterPlayerBucketEmptyEvent != null) {
            final ItemStack itemInHand = BucketItem.itemLeftInHandAfterPlayerBucketEmptyEvent;
            BucketItem.itemLeftInHandAfterPlayerBucketEmptyEvent = null;
            return itemInHand;
        }
        return player.hasInfiniteMaterials() ? bucketStack : new ItemStack(Items.BUCKET);
    }
    
    @Override
    public void checkExtraContent(final LivingEntity entity, final Level level, final ItemStack stack, final BlockPos pos) {
    }
    
    @Override
    public boolean emptyContents(final LivingEntity entity, final Level level, final BlockPos pos, final BlockHitResult hitResult) {
        return this.emptyContents(entity, level, pos, hitResult, null, null, null, InteractionHand.MAIN_HAND);
    }
    
    public boolean emptyContents(final LivingEntity entity, final Level level, final BlockPos pos, final BlockHitResult hitResult, final Direction direction, final BlockPos clicked, final ItemStack itemstack, final InteractionHand hand) {
        final Fluid content = this.content;
        if (!(content instanceof FlowingFluid)) {
            return false;
        }
        final FlowingFluid flowingFluid = (FlowingFluid)content;
        final BlockState blockState = level.getBlockState(pos);
        final Block block = blockState.getBlock();
        final boolean canBeReplaced = blockState.canBeReplaced(this.content);
        final boolean flag = entity != null && entity.isShiftKeyDown();
        boolean b = false;
        Label_0113: {
            Label_0108: {
                if (!canBeReplaced) {
                    if (block instanceof final LiquidBlockContainer liquidBlockContainer) {
                        if (liquidBlockContainer.canPlaceLiquid(entity, level, pos, blockState, this.content)) {
                            break Label_0108;
                        }
                    }
                    b = false;
                    break Label_0113;
                }
            }
            b = true;
        }
        final boolean flag2 = b;
        final boolean flag3 = blockState.isAir() || (flag2 && (!flag || hitResult == null));
        if (flag3 && entity instanceof Player) {
            final Player player = (Player)entity;
            final PlayerBucketEmptyEvent event = CraftEventFactory.callPlayerBucketEmptyEvent(level, player, pos, clicked, direction, itemstack, hand);
            if (event.isCancelled()) {
                player.containerMenu.sendAllDataToRemote();
                return false;
            }
            BucketItem.itemLeftInHandAfterPlayerBucketEmptyEvent = ((event.getItemStack() != null) ? (event.getItemStack().equals(CraftItemStack.asNewCraftStack(Items.BUCKET)) ? null : CraftItemStack.asNMSCopy(event.getItemStack())) : ItemStack.EMPTY);
        }
        if (!flag3) {
            return hitResult != null && this.emptyContents(entity, level, hitResult.getBlockPos().relative(hitResult.getDirection()), null, direction, clicked, itemstack, hand);
        }
        if (level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos) && this.content.is(FluidTags.WATER)) {
            final int x = pos.getX();
            final int y = pos.getY();
            final int z = pos.getZ();
            level.playSound(entity, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 2.6f + (level.random.nextFloat() - level.random.nextFloat()) * 0.8f);
            for (int i = 0; i < 8; ++i) {
                level.addParticle(ParticleTypes.LARGE_SMOKE, x + level.random.nextFloat(), y + level.random.nextFloat(), z + level.random.nextFloat(), 0.0, 0.0, 0.0);
            }
            return true;
        }
        if (block instanceof final LiquidBlockContainer liquidBlockContainer2) {
            if (this.content == Fluids.WATER) {
                liquidBlockContainer2.placeLiquid(level, pos, blockState, flowingFluid.getSource(false));
                this.playEmptySound(entity, level, pos);
                return true;
            }
        }
        if (!level.isClientSide() && canBeReplaced && !blockState.liquid()) {
            level.destroyBlock(pos, true);
        }
        if (!level.setBlock(pos, this.content.defaultFluidState().createLegacyBlock(), 11) && !blockState.getFluidState().isSource()) {
            return false;
        }
        this.playEmptySound(entity, level, pos);
        return true;
    }
    
    protected void playEmptySound(final LivingEntity entity, final LevelAccessor level, final BlockPos pos) {
        final SoundEvent soundEvent = this.content.is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
        level.playSound(entity, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(entity, GameEvent.FLUID_PLACE, pos);
    }
    
    public Fluid getContent() {
        return this.content;
    }
    
    static {
        BucketItem.itemLeftInHandAfterPlayerBucketEmptyEvent = null;
    }
}
