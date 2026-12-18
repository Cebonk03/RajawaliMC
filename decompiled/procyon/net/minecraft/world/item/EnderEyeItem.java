// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.state.StateHolder;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import java.util.Iterator;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class EnderEyeItem extends Item
{
    public EnderEyeItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        if (!blockState.is(Blocks.END_PORTAL_FRAME) || blockState.getValue((Property<Boolean>)EndPortalFrameBlock.HAS_EYE)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        final BlockState blockState2 = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, true);
        if (!CraftEventFactory.callEntityChangeBlockEvent(context.getPlayer(), clickedPos, blockState2)) {
            return InteractionResult.PASS;
        }
        Block.pushEntitiesUp(blockState, blockState2, level, clickedPos);
        level.setBlock(clickedPos, blockState2, 2);
        level.updateNeighbourForOutputSignal(clickedPos, Blocks.END_PORTAL_FRAME);
        context.getItemInHand().shrink(1);
        level.levelEvent(1503, clickedPos, 0);
        final BlockPattern.BlockPatternMatch blockPatternMatch = EndPortalFrameBlock.getOrCreatePortalShape().find(level, clickedPos);
        if (blockPatternMatch != null) {
            final BlockPos blockPos = blockPatternMatch.getFrontTopLeft().offset(-3, 0, -3);
            for (int i = 0; i < 3; ++i) {
                for (int i2 = 0; i2 < 3; ++i2) {
                    final BlockPos blockPos2 = blockPos.offset(i, 0, i2);
                    level.destroyBlock(blockPos2, true, null);
                    level.setBlock(blockPos2, Blocks.END_PORTAL.defaultBlockState(), 2);
                }
            }
            final int viewDistance = level.getCraftServer().getViewDistance() * 16;
            final BlockPos soundPos = blockPos.offset(1, 0, 1);
            final ServerLevel serverLevel = (ServerLevel)level;
            for (final ServerPlayer player : serverLevel.getPlayersForGlobalSoundGamerule()) {
                final double deltaX = soundPos.getX() - player.getX();
                final double deltaZ = soundPos.getZ() - player.getZ();
                final double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                final double soundRadiusSquared = serverLevel.getGlobalSoundRangeSquared(config -> config.endPortalSoundRadius);
                if (!serverLevel.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) {
                    continue;
                }
                if (distanceSquared > viewDistance * viewDistance) {
                    final double deltaLength = Math.sqrt(distanceSquared);
                    final double relativeX = player.getX() + deltaX / deltaLength * viewDistance;
                    final double relativeZ = player.getZ() + deltaZ / deltaLength * viewDistance;
                    player.connection.send(new ClientboundLevelEventPacket(1038, new BlockPos((int)relativeX, soundPos.getY(), (int)relativeZ), 0, true));
                }
                else {
                    player.connection.send(new ClientboundLevelEventPacket(1038, soundPos, 0, true));
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 0;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final BlockHitResult playerPovHitResult = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (playerPovHitResult.getType() == HitResult.Type.BLOCK && level.getBlockState(playerPovHitResult.getBlockPos()).is(Blocks.END_PORTAL_FRAME)) {
            return InteractionResult.PASS;
        }
        player.startUsingItem(hand);
        if (level instanceof final ServerLevel serverLevel) {
            final BlockPos blockPos = serverLevel.findNearestMapStructure(StructureTags.EYE_OF_ENDER_LOCATED, player.blockPosition(), 100, false);
            if (blockPos == null) {
                return InteractionResult.CONSUME;
            }
            final EyeOfEnder eyeOfEnder = new EyeOfEnder(level, player.getX(), player.getY(0.5), player.getZ());
            eyeOfEnder.setItem(itemInHand);
            eyeOfEnder.signalTo(Vec3.atLowerCornerOf(blockPos));
            level.gameEvent(GameEvent.PROJECTILE_SHOOT, eyeOfEnder.position(), GameEvent.Context.of(player));
            if (!level.addFreshEntity(eyeOfEnder)) {
                return InteractionResult.FAIL;
            }
            if (player instanceof final ServerPlayer serverPlayer) {
                CriteriaTriggers.USED_ENDER_EYE.trigger(serverPlayer, blockPos);
            }
            final float f = Mth.lerp(level.random.nextFloat(), 0.33f, 0.5f);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL, 1.0f, f);
            itemInHand.consume(1, player);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
