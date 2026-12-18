// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent.vibrations;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import org.bukkit.event.Event;
import org.bukkit.entity.Entity;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockReceiveGameEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.CraftGameEvent;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.GameEventListener;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import java.util.function.Supplier;
import java.util.Optional;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.util.Mth;
import java.util.function.Function;
import net.minecraft.core.Holder;
import java.util.function.ToIntFunction;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.resources.ResourceKey;
import java.util.List;

public interface VibrationSystem
{
    public static final List<ResourceKey<GameEvent>> RESONANCE_EVENTS = List.of((ResourceKey[])new ResourceKey[] { GameEvent.RESONATE_1.key(), GameEvent.RESONATE_2.key(), GameEvent.RESONATE_3.key(), GameEvent.RESONATE_4.key(), GameEvent.RESONATE_5.key(), GameEvent.RESONATE_6.key(), GameEvent.RESONATE_7.key(), GameEvent.RESONATE_8.key(), GameEvent.RESONATE_9.key(), GameEvent.RESONATE_10.key(), GameEvent.RESONATE_11.key(), GameEvent.RESONATE_12.key(), GameEvent.RESONATE_13.key(), GameEvent.RESONATE_14.key(), GameEvent.RESONATE_15.key() });
    public static final int NO_VIBRATION_FREQUENCY = 0;
    public static final ToIntFunction<ResourceKey<GameEvent>> VIBRATION_FREQUENCY_FOR_EVENT = Util.make(new Reference2IntOpenHashMap(), map -> {
        map.defaultReturnValue(0);
        map.put(GameEvent.STEP.key(), 1);
        map.put(GameEvent.SWIM.key(), 1);
        map.put(GameEvent.FLAP.key(), 1);
        map.put(GameEvent.PROJECTILE_LAND.key(), 2);
        map.put(GameEvent.HIT_GROUND.key(), 2);
        map.put(GameEvent.SPLASH.key(), 2);
        map.put(GameEvent.ITEM_INTERACT_FINISH.key(), 3);
        map.put(GameEvent.PROJECTILE_SHOOT.key(), 3);
        map.put(GameEvent.INSTRUMENT_PLAY.key(), 3);
        map.put(GameEvent.ENTITY_ACTION.key(), 4);
        map.put(GameEvent.ELYTRA_GLIDE.key(), 4);
        map.put(GameEvent.UNEQUIP.key(), 4);
        map.put(GameEvent.ENTITY_DISMOUNT.key(), 5);
        map.put(GameEvent.EQUIP.key(), 5);
        map.put(GameEvent.ENTITY_INTERACT.key(), 6);
        map.put(GameEvent.SHEAR.key(), 6);
        map.put(GameEvent.ENTITY_MOUNT.key(), 6);
        map.put(GameEvent.ENTITY_DAMAGE.key(), 7);
        map.put(GameEvent.DRINK.key(), 8);
        map.put(GameEvent.EAT.key(), 8);
        map.put(GameEvent.CONTAINER_CLOSE.key(), 9);
        map.put(GameEvent.BLOCK_CLOSE.key(), 9);
        map.put(GameEvent.BLOCK_DEACTIVATE.key(), 9);
        map.put(GameEvent.BLOCK_DETACH.key(), 9);
        map.put(GameEvent.CONTAINER_OPEN.key(), 10);
        map.put(GameEvent.BLOCK_OPEN.key(), 10);
        map.put(GameEvent.BLOCK_ACTIVATE.key(), 10);
        map.put(GameEvent.BLOCK_ATTACH.key(), 10);
        map.put(GameEvent.PRIME_FUSE.key(), 10);
        map.put(GameEvent.NOTE_BLOCK_PLAY.key(), 10);
        map.put(GameEvent.BLOCK_CHANGE.key(), 11);
        map.put(GameEvent.BLOCK_DESTROY.key(), 12);
        map.put(GameEvent.FLUID_PICKUP.key(), 12);
        map.put(GameEvent.BLOCK_PLACE.key(), 13);
        map.put(GameEvent.FLUID_PLACE.key(), 13);
        map.put(GameEvent.ENTITY_PLACE.key(), 14);
        map.put(GameEvent.LIGHTNING_STRIKE.key(), 14);
        map.put(GameEvent.TELEPORT.key(), 14);
        map.put(GameEvent.ENTITY_DIE.key(), 15);
        map.put(GameEvent.EXPLODE.key(), 15);
        for (int i = 1; i <= 15; ++i) {
            map.put(getResonanceEventByFrequency(i), i);
        }
    });
    
    Data getVibrationData();
    
    User getVibrationUser();
    
    default int getGameEventFrequency(final Holder<GameEvent> gameEvent) {
        return gameEvent.unwrapKey().map((Function<? super ResourceKey<GameEvent>, ? extends Integer>)VibrationSystem::getGameEventFrequency).orElse(0);
    }
    
    default int getGameEventFrequency(final ResourceKey<GameEvent> eventKey) {
        return VibrationSystem.VIBRATION_FREQUENCY_FOR_EVENT.applyAsInt(eventKey);
    }
    
    default ResourceKey<GameEvent> getResonanceEventByFrequency(final int frequency) {
        return VibrationSystem.RESONANCE_EVENTS.get(frequency - 1);
    }
    
    default int getRedstoneStrengthForDistance(final float distance, final int maxDistance) {
        final double d = 15.0 / maxDistance;
        return Math.max(1, 15 - Mth.floor(d * distance));
    }
    
    public static final class Data
    {
        public static Codec<Data> CODEC;
        public static final String NBT_TAG_KEY = "listener";
        VibrationInfo currentVibration;
        private int travelTimeInTicks;
        final VibrationSelector selectionStrategy;
        private boolean reloadVibrationParticle;
        
        private Data(final VibrationInfo currentVibration, final VibrationSelector selectionStrategy, final int travelTimeInTicks, final boolean reloadVibrationParticle) {
            this.currentVibration = currentVibration;
            this.travelTimeInTicks = travelTimeInTicks;
            this.selectionStrategy = selectionStrategy;
            this.reloadVibrationParticle = reloadVibrationParticle;
        }
        
        public Data() {
            this(null, new VibrationSelector(), 0, false);
        }
        
        public VibrationSelector getSelectionStrategy() {
            return this.selectionStrategy;
        }
        
        public VibrationInfo getCurrentVibration() {
            return this.currentVibration;
        }
        
        public void setCurrentVibration(final VibrationInfo currentVibration) {
            this.currentVibration = currentVibration;
        }
        
        public int getTravelTimeInTicks() {
            return this.travelTimeInTicks;
        }
        
        public void setTravelTimeInTicks(final int travelTimeInTicks) {
            this.travelTimeInTicks = travelTimeInTicks;
        }
        
        public void decrementTravelTime() {
            this.travelTimeInTicks = Math.max(0, this.travelTimeInTicks - 1);
        }
        
        public boolean shouldReloadVibrationParticle() {
            return this.reloadVibrationParticle;
        }
        
        public void setReloadVibrationParticle(final boolean reloadVibrationParticle) {
            this.reloadVibrationParticle = reloadVibrationParticle;
        }
        
        static {
            Data.CODEC = RecordCodecBuilder.create(instance -> instance.group(VibrationInfo.CODEC.lenientOptionalFieldOf("event").forGetter(data -> Optional.ofNullable(data.currentVibration)), VibrationSelector.CODEC.optionalFieldOf("selector").xmap(o -> o.orElseGet(VibrationSelector::new), (Function<? super VibrationSelector, ? extends Optional<VibrationSelector>>)Optional::of).forGetter(Data::getSelectionStrategy), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter(Data::getTravelTimeInTicks)).apply(instance, (vibrationInfo, vibrationSelector, eventDelay) -> new Data(vibrationInfo.orElse(null), vibrationSelector, eventDelay, true)));
        }
    }
    
    public static class Listener implements GameEventListener
    {
        private final VibrationSystem system;
        
        public Listener(final VibrationSystem system) {
            this.system = system;
        }
        
        @Override
        public PositionSource getListenerSource() {
            return this.system.getVibrationUser().getPositionSource();
        }
        
        @Override
        public int getListenerRadius() {
            return this.system.getVibrationUser().getListenerRadius();
        }
        
        @Override
        public boolean handleGameEvent(final ServerLevel level, final Holder<GameEvent> gameEvent, final GameEvent.Context context, final Vec3 pos) {
            final Data vibrationData = this.system.getVibrationData();
            final User vibrationUser = this.system.getVibrationUser();
            if (vibrationData.getCurrentVibration() != null) {
                return false;
            }
            if (!vibrationUser.isValidVibration(gameEvent, context)) {
                return false;
            }
            final Optional<Vec3> position = vibrationUser.getPositionSource().getPosition(level);
            if (position.isEmpty()) {
                return false;
            }
            final Vec3 vec3 = position.get();
            final boolean defaultCancel = !vibrationUser.canReceiveVibration(level, BlockPos.containing(pos), gameEvent, context);
            final net.minecraft.world.entity.Entity entity = context.sourceEntity();
            final BlockReceiveGameEvent event1 = new BlockReceiveGameEvent(CraftGameEvent.minecraftHolderToBukkit(gameEvent), CraftBlock.at(level, BlockPos.containing(vec3)), (entity == null) ? null : entity.getBukkitEntity());
            event1.setCancelled(defaultCancel);
            level.getCraftServer().getPluginManager().callEvent(event1);
            if (event1.isCancelled()) {
                return false;
            }
            if (isOccluded(level, pos, vec3)) {
                return false;
            }
            this.scheduleVibration(level, vibrationData, gameEvent, context, pos, vec3);
            return true;
        }
        
        @Override
        public boolean listensToEvent(final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            return this.system.getVibrationData().currentVibration == null && gameEvent.is(this.system.getVibrationUser().getListenableEvents());
        }
        
        public void forceScheduleVibration(final ServerLevel level, final Holder<GameEvent> gameEvent, final GameEvent.Context context, final Vec3 pos) {
            this.system.getVibrationUser().getPositionSource().getPosition(level).ifPresent(vec3 -> this.scheduleVibration(level, this.system.getVibrationData(), gameEvent, context, pos, vec3));
        }
        
        private void scheduleVibration(final ServerLevel level, final Data data, final Holder<GameEvent> gameEvent, final GameEvent.Context context, final Vec3 pos, final Vec3 sensorPos) {
            data.selectionStrategy.addCandidate(new VibrationInfo(gameEvent, (float)pos.distanceTo(sensorPos), pos, context.sourceEntity()), level.getGameTime());
        }
        
        public static float distanceBetweenInBlocks(final BlockPos pos1, final BlockPos pos2) {
            return (float)Math.sqrt(pos1.distSqr(pos2));
        }
        
        private static boolean isOccluded(final Level level, final Vec3 eventPos, final Vec3 vibrationUserPos) {
            final Vec3 vec3 = new Vec3(Mth.floor(eventPos.x) + 0.5, Mth.floor(eventPos.y) + 0.5, Mth.floor(eventPos.z) + 0.5);
            final Vec3 vec4 = new Vec3(Mth.floor(vibrationUserPos.x) + 0.5, Mth.floor(vibrationUserPos.y) + 0.5, Mth.floor(vibrationUserPos.z) + 0.5);
            for (final Direction direction : Direction.VALUES) {
                final Vec3 vec5 = vec3.relative(direction, 9.999999747378752E-6);
                if (level.isBlockInLine(new ClipBlockStateContext(vec5, vec4, state -> state.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS))).getType() != HitResult.Type.BLOCK) {
                    return false;
                }
            }
            return true;
        }
    }
    
    public interface Ticker
    {
        default void tick(final Level level, final Data data, final User user) {
            if (level instanceof final ServerLevel serverLevel) {
                if (data.currentVibration == null) {
                    trySelectAndScheduleVibration(serverLevel, data, user);
                }
                if (data.currentVibration != null) {
                    boolean flag = data.getTravelTimeInTicks() > 0;
                    tryReloadVibrationParticle(serverLevel, data, user);
                    data.decrementTravelTime();
                    if (data.getTravelTimeInTicks() <= 0) {
                        flag = receiveVibration(serverLevel, data, user, data.currentVibration);
                    }
                    if (flag) {
                        user.onDataChanged();
                    }
                }
            }
        }
        
        default void trySelectAndScheduleVibration(final ServerLevel level, final Data data, final User user) {
            data.getSelectionStrategy().chosenCandidate(level.getGameTime()).ifPresent(vibrationInfo -> {
                data.setCurrentVibration(vibrationInfo);
                final Vec3 vec3 = vibrationInfo.pos();
                data.setTravelTimeInTicks(user.calculateTravelTimeInTicks(vibrationInfo.distance()));
                level.sendParticles(new VibrationParticleOption(user.getPositionSource(), data.getTravelTimeInTicks()), vec3.x, vec3.y, vec3.z, 1, 0.0, 0.0, 0.0, 0.0);
                user.onDataChanged();
                data.getSelectionStrategy().startOver();
            });
        }
        
        default void tryReloadVibrationParticle(final ServerLevel level, final Data data, final User user) {
            if (data.shouldReloadVibrationParticle()) {
                if (data.currentVibration == null) {
                    data.setReloadVibrationParticle(false);
                }
                else {
                    final Vec3 vec3 = data.currentVibration.pos();
                    final PositionSource positionSource = user.getPositionSource();
                    final Vec3 vec4 = positionSource.getPosition(level).orElse(vec3);
                    final int travelTimeInTicks = data.getTravelTimeInTicks();
                    final int i = user.calculateTravelTimeInTicks(data.currentVibration.distance());
                    final double d = 1.0 - travelTimeInTicks / (double)i;
                    final double d2 = Mth.lerp(d, vec3.x, vec4.x);
                    final double d3 = Mth.lerp(d, vec3.y, vec4.y);
                    final double d4 = Mth.lerp(d, vec3.z, vec4.z);
                    final boolean flag = level.sendParticles(new VibrationParticleOption(positionSource, travelTimeInTicks), d2, d3, d4, 1, 0.0, 0.0, 0.0, 0.0) > 0;
                    if (flag) {
                        data.setReloadVibrationParticle(false);
                    }
                }
            }
        }
        
        default boolean receiveVibration(final ServerLevel level, final Data data, final User user, final VibrationInfo vibrationInfo) {
            final BlockPos blockPos = BlockPos.containing(vibrationInfo.pos());
            final BlockPos blockPos2 = user.getPositionSource().getPosition(level).map((Function<? super Vec3, ? extends BlockPos>)BlockPos::containing).orElse(blockPos);
            if (user.requiresAdjacentChunksToBeTicking() && !areAdjacentChunksTicking(level, blockPos2)) {
                return false;
            }
            user.onReceiveVibration(level, blockPos, vibrationInfo.gameEvent(), vibrationInfo.getEntity(level).orElse(null), vibrationInfo.getProjectileOwner(level).orElse(null), Listener.distanceBetweenInBlocks(blockPos, blockPos2));
            data.setCurrentVibration(null);
            return true;
        }
        
        default boolean areAdjacentChunksTicking(final Level level, final BlockPos pos) {
            final ChunkPos chunkPos = new ChunkPos(pos);
            for (int i = chunkPos.x - 1; i <= chunkPos.x + 1; ++i) {
                for (int i2 = chunkPos.z - 1; i2 <= chunkPos.z + 1; ++i2) {
                    if (!level.shouldTickBlocksAt(ChunkPos.asLong(i, i2)) || level.getChunkSource().getChunkNow(i, i2) == null) {
                        return false;
                    }
                }
            }
            return true;
        }
    }
    
    public interface User
    {
        int getListenerRadius();
        
        PositionSource getPositionSource();
        
        boolean canReceiveVibration(final ServerLevel p0, final BlockPos p1, final Holder<GameEvent> p2, final GameEvent.Context p3);
        
        void onReceiveVibration(final ServerLevel p0, final BlockPos p1, final Holder<GameEvent> p2, final net.minecraft.world.entity.Entity p3, final net.minecraft.world.entity.Entity p4, final float p5);
        
        default TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.VIBRATIONS;
        }
        
        default boolean canTriggerAvoidVibration() {
            return false;
        }
        
        default boolean requiresAdjacentChunksToBeTicking() {
            return false;
        }
        
        default int calculateTravelTimeInTicks(final float distance) {
            return Mth.floor(distance);
        }
        
        default boolean isValidVibration(final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            if (!gameEvent.is(this.getListenableEvents())) {
                return false;
            }
            final net.minecraft.world.entity.Entity entity = context.sourceEntity();
            if (entity != null) {
                if (entity.isSpectator()) {
                    return false;
                }
                if (entity.isSteppingCarefully() && gameEvent.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) {
                    if (this.canTriggerAvoidVibration() && entity instanceof ServerPlayer) {
                        final ServerPlayer serverPlayer = (ServerPlayer)entity;
                        CriteriaTriggers.AVOID_VIBRATION.trigger(serverPlayer);
                    }
                    return false;
                }
                if (entity.dampensVibrations()) {
                    return false;
                }
            }
            return context.affectedState() == null || !context.affectedState().is(BlockTags.DAMPENS_VIBRATIONS);
        }
        
        default void onDataChanged() {
        }
    }
}
