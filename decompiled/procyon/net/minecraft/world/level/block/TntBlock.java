// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.block.TNTPrimeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class TntBlock extends Block
{
    public static final MapCodec<TntBlock> CODEC;
    public static final BooleanProperty UNSTABLE;
    
    public MapCodec<TntBlock> codec() {
        return TntBlock.CODEC;
    }
    
    public TntBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)TntBlock.UNSTABLE, false));
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is(state.getBlock()) && level.hasNeighborSignal(pos) && prime(level, pos, () -> CraftEventFactory.callTNTPrimeEvent(level, pos, TNTPrimeEvent.PrimeCause.REDSTONE, null, null))) {
            level.removeBlock(pos, false);
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (level.hasNeighborSignal(pos) && prime(level, pos, () -> CraftEventFactory.callTNTPrimeEvent(level, pos, TNTPrimeEvent.PrimeCause.REDSTONE, null, null))) {
            level.removeBlock(pos, false);
        }
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!level.isClientSide() && !player.getAbilities().instabuild && state.getValue((Property<Boolean>)TntBlock.UNSTABLE)) {
            prime(level, pos, () -> CraftEventFactory.callTNTPrimeEvent(level, pos, TNTPrimeEvent.PrimeCause.BLOCK_BREAK, player, null));
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    public void wasExploded(final ServerLevel level, final BlockPos pos, final Explosion explosion) {
        if (level.getGameRules().get(GameRules.TNT_EXPLODES)) {
            final PrimedTnt primedTnt = new PrimedTnt(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, explosion.getIndirectSourceEntity());
            final int fuse = primedTnt.getFuse();
            primedTnt.setFuse((short)(level.random.nextInt(fuse / 4) + fuse / 8));
            level.addFreshEntity(primedTnt);
        }
    }
    
    public static boolean prime(final Level level, final BlockPos pos) {
        return prime(level, pos, null, () -> true);
    }
    
    public static boolean prime(final Level level, final BlockPos pos, final BooleanSupplier event) {
        return prime(level, pos, null, event);
    }
    
    private static boolean prime(final Level level, final BlockPos pos, final LivingEntity entity, final BooleanSupplier event) {
        if (level instanceof final ServerLevel serverLevel) {
            if (serverLevel.getGameRules().get(GameRules.TNT_EXPLODES) && event.getAsBoolean()) {
                final PrimedTnt primedTnt = new PrimedTnt(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, entity);
                level.addFreshEntity(primedTnt);
                level.playSound(null, primedTnt.getX(), primedTnt.getY(), primedTnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0f, 1.0f);
                level.gameEvent(entity, GameEvent.PRIME_FUSE, pos);
                return true;
            }
        }
        return false;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (prime(level, pos, player, () -> CraftEventFactory.callTNTPrimeEvent(level, pos, TNTPrimeEvent.PrimeCause.PLAYER, player, null))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            final Item item = stack.getItem();
            if (stack.is(Items.FLINT_AND_STEEL)) {
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            else {
                stack.consume(1, player);
            }
            player.awardStat(Stats.ITEM_USED.get(item));
        }
        else if (level instanceof final ServerLevel serverLevel) {
            if (!serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
                player.displayClientMessage(Component.translatable("block.minecraft.tnt.disabled"), true);
                return InteractionResult.PASS;
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
        if (level instanceof final ServerLevel serverLevel) {
            final BlockPos blockPos = hit.getBlockPos();
            final Entity owner = projectile.getOwner();
            if (projectile.isOnFire() && projectile.mayInteract(serverLevel, blockPos) && prime(level, blockPos, (owner instanceof LivingEntity) ? ((LivingEntity)owner) : null, () -> CraftEventFactory.callEntityChangeBlockEvent(projectile, blockPos, state.getFluidState().createLegacyBlock()) && CraftEventFactory.callTNTPrimeEvent(level, blockPos, TNTPrimeEvent.PrimeCause.PROJECTILE, projectile, null))) {
                level.removeBlock(blockPos, false);
            }
        }
    }
    
    @Override
    public boolean dropFromExplosion(final Explosion explosion) {
        return false;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TntBlock.UNSTABLE);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TntBlock::new);
        UNSTABLE = BlockStateProperties.UNSTABLE;
    }
}
