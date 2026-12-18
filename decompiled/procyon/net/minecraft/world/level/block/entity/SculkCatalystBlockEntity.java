// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.util.RandomSource;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.Position;
import net.minecraft.core.Direction;
import net.minecraft.Optionull;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gameevent.GameEventListener;

public class SculkCatalystBlockEntity extends BlockEntity implements GameEventListener.Provider<CatalystListener>
{
    private final CatalystListener catalystListener;
    
    public SculkCatalystBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.SCULK_CATALYST, pos, blockState);
        this.catalystListener = new CatalystListener(blockState, new BlockPositionSource(pos));
    }
    
    @Override
    public void setLevel(final Level level) {
        super.setLevel(level);
        this.catalystListener.sculkSpreader.level = level;
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final SculkCatalystBlockEntity sculkCatalyst) {
        if (UniverseConfig.enableParallelWorldTicking) {
            CraftEventFactory.sourceBlockOverrideLocal.set(sculkCatalyst.getBlockPos());
        }
        else {
            CraftEventFactory.sourceBlockOverride = sculkCatalyst.getBlockPos();
        }
        sculkCatalyst.catalystListener.getSculkSpreader().updateCursors(level, pos, level.getRandom(), true);
        if (UniverseConfig.enableParallelWorldTicking) {
            CraftEventFactory.sourceBlockOverrideLocal.set(null);
        }
        else {
            CraftEventFactory.sourceBlockOverride = null;
        }
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.catalystListener.sculkSpreader.load(input);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        this.catalystListener.sculkSpreader.save(output);
        super.saveAdditional(output);
    }
    
    @Override
    public CatalystListener getListener() {
        return this.catalystListener;
    }
    
    public static class CatalystListener implements GameEventListener
    {
        public static final int PULSE_TICKS = 8;
        final SculkSpreader sculkSpreader;
        private final BlockState blockState;
        private final PositionSource positionSource;
        
        public CatalystListener(final BlockState blockState, final PositionSource positionSource) {
            this.blockState = blockState;
            this.positionSource = positionSource;
            this.sculkSpreader = SculkSpreader.createLevelSpreader();
        }
        
        @Override
        public PositionSource getListenerSource() {
            return this.positionSource;
        }
        
        @Override
        public int getListenerRadius() {
            return 8;
        }
        
        @Override
        public DeliveryMode getDeliveryMode() {
            return DeliveryMode.BY_DISTANCE;
        }
        
        @Override
        public boolean listensToEvent(final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            return gameEvent == GameEvent.ENTITY_DIE && context.sourceEntity() instanceof LivingEntity;
        }
        
        @Override
        public boolean handleGameEvent(final ServerLevel level, final Holder<GameEvent> gameEvent, final GameEvent.Context context, final Vec3 pos) {
            final Entity sourceEntity = context.sourceEntity();
            if (sourceEntity instanceof final LivingEntity livingEntity) {
                if (gameEvent.is(GameEvent.ENTITY_DIE)) {
                    if (!livingEntity.wasExperienceConsumed()) {
                        final DamageSource lastDamageSource = livingEntity.getLastDamageSource();
                        final int experienceReward = livingEntity.getExperienceReward(level, Optionull.map(lastDamageSource, DamageSource::getEntity));
                        if (livingEntity.shouldDropExperience() && experienceReward > 0) {
                            this.sculkSpreader.addCursors(BlockPos.containing(pos.relative(Direction.UP, 0.5)), experienceReward);
                            this.tryAwardItSpreadsAdvancement(level, livingEntity);
                        }
                        livingEntity.skipDropExperience();
                        this.positionSource.getPosition(level).ifPresent(position -> this.bloom(level, BlockPos.containing(position), this.blockState, level.getRandom()));
                    }
                    return true;
                }
            }
            return false;
        }
        
        @VisibleForTesting
        public SculkSpreader getSculkSpreader() {
            return this.sculkSpreader;
        }
        
        public void bloom(final ServerLevel level, final BlockPos pos, final BlockState state, final RandomSource random) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SculkCatalystBlock.PULSE, true), 3);
            level.scheduleTick(pos, state.getBlock(), 8);
            level.sendParticles(ParticleTypes.SCULK_SOUL, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 2, 0.2, 0.0, 0.2, 0.0);
            level.playSound(null, pos, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 2.0f, 0.6f + random.nextFloat() * 0.4f);
        }
        
        private void tryAwardItSpreadsAdvancement(final Level level, final LivingEntity entity) {
            final LivingEntity lastHurtByMob = entity.getLastHurtByMob();
            if (lastHurtByMob instanceof final ServerPlayer serverPlayer) {
                final DamageSource damageSource = (entity.getLastDamageSource() == null) ? level.damageSources().playerAttack(serverPlayer) : entity.getLastDamageSource();
                CriteriaTriggers.KILL_MOB_NEAR_SCULK_CATALYST.trigger(serverPlayer, entity, damageSource);
            }
        }
    }
}
