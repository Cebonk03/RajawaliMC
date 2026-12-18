// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class AbstractCandleBlock extends Block
{
    public static final int LIGHT_PER_CANDLE = 3;
    public static final BooleanProperty LIT;
    
    @Override
    protected abstract MapCodec<? extends AbstractCandleBlock> codec();
    
    protected AbstractCandleBlock(final Properties properties) {
        super(properties);
    }
    
    protected abstract Iterable<Vec3> getParticleOffsets(final BlockState p0);
    
    public static boolean isLit(final BlockState state) {
        return state.hasProperty(AbstractCandleBlock.LIT) && (state.is(BlockTags.CANDLES) || state.is(BlockTags.CANDLE_CAKES)) && state.getValue((Property<Boolean>)AbstractCandleBlock.LIT);
    }
    
    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
        if (!level.isClientSide() && projectile.isOnFire() && this.canBeLit(state)) {
            if (CraftEventFactory.callBlockIgniteEvent(level, hit.getBlockPos(), projectile).isCancelled()) {
                return;
            }
            setLit(level, state, hit.getBlockPos(), true);
        }
    }
    
    protected boolean canBeLit(final BlockState state) {
        return !state.getValue((Property<Boolean>)AbstractCandleBlock.LIT);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)AbstractCandleBlock.LIT)) {
            this.getParticleOffsets(state).forEach(offset -> addParticlesAndSound(level, offset.add(pos.getX(), pos.getY(), pos.getZ()), random));
        }
    }
    
    private static void addParticlesAndSound(final Level level, final Vec3 offset, final RandomSource random) {
        final float randomFloat = random.nextFloat();
        if (randomFloat < 0.3f) {
            level.addParticle(ParticleTypes.SMOKE, offset.x, offset.y, offset.z, 0.0, 0.0, 0.0);
            if (randomFloat < 0.17f) {
                level.playLocalSound(offset.x + 0.5, offset.y + 0.5, offset.z + 0.5, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.0f + random.nextFloat(), random.nextFloat() * 0.7f + 0.3f, false);
            }
        }
        level.addParticle(ParticleTypes.SMALL_FLAME, offset.x, offset.y, offset.z, 0.0, 0.0, 0.0);
    }
    
    public static void extinguish(final Player player, final BlockState state, final LevelAccessor level, final BlockPos pos) {
        setLit(level, state, pos, false);
        if (state.getBlock() instanceof final AbstractCandleBlock abstractCandleBlock) {
            abstractCandleBlock.getParticleOffsets(state).forEach(offset -> level.addParticle(ParticleTypes.SMOKE, pos.getX() + offset.x(), pos.getY() + offset.y(), pos.getZ() + offset.z(), 0.0, 0.10000000149011612, 0.0));
        }
        level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }
    
    private static void setLit(final LevelAccessor level, final BlockState state, final BlockPos pos, final boolean lit) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)AbstractCandleBlock.LIT, lit), 11);
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (explosion.canTriggerBlocks() && state.getValue((Property<Boolean>)AbstractCandleBlock.LIT)) {
            extinguish(null, state, level, pos);
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    static {
        LIT = BlockStateProperties.LIT;
    }
}
