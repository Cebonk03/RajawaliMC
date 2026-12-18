// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.Difficulty;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;
import net.minecraft.core.BlockPos;

public interface LevelAccessor extends CommonLevelAccessor, LevelReader, ScheduledTickAccess
{
    long nextSubTickCount();
    
    default <T> ScheduledTick<T> createTick(final BlockPos pos, final T type, final int delay, final TickPriority priority) {
        return new ScheduledTick<T>(type, pos, this.getGameTime() + delay, priority, this.nextSubTickCount());
    }
    
    default <T> ScheduledTick<T> createTick(final BlockPos pos, final T type, final int delay) {
        return new ScheduledTick<T>(type, pos, this.getGameTime() + delay, this.nextSubTickCount());
    }
    
    LevelData getLevelData();
    
    default long getGameTime() {
        return this.getLevelData().getGameTime();
    }
    
    MinecraftServer getServer();
    
    default Difficulty getDifficulty() {
        return this.getLevelData().getDifficulty();
    }
    
    ChunkSource getChunkSource();
    
    default boolean hasChunk(final int chunkX, final int chunkZ) {
        return this.getChunkSource().hasChunk(chunkX, chunkZ);
    }
    
    RandomSource getRandom();
    
    default void updateNeighborsAt(final BlockPos pos, final Block block) {
    }
    
    default void neighborShapeChanged(final Direction direction, final BlockPos pos, final BlockPos neighborPos, final BlockState neighborState, @Block.UpdateFlags final int flags, final int recursionLeft) {
        NeighborUpdater.executeShapeUpdate(this, direction, pos, neighborPos, neighborState, flags, recursionLeft - 1);
    }
    
    default void playSound(final Entity entity, final BlockPos pos, final SoundEvent sound, final SoundSource source) {
        this.playSound(entity, pos, sound, source, 1.0f, 1.0f);
    }
    
    void playSound(final Entity p0, final BlockPos p1, final SoundEvent p2, final SoundSource p3, final float p4, final float p5);
    
    void addParticle(final ParticleOptions p0, final double p1, final double p2, final double p3, final double p4, final double p5, final double p6);
    
    void levelEvent(final Entity p0, final int p1, final BlockPos p2, final int p3);
    
    default void levelEvent(final int type, final BlockPos pos, final int data) {
        this.levelEvent(null, type, pos, data);
    }
    
    void gameEvent(final Holder<GameEvent> p0, final Vec3 p1, final GameEvent.Context p2);
    
    default void gameEvent(final Entity entity, final Holder<GameEvent> gameEvent, final Vec3 pos) {
        this.gameEvent(gameEvent, pos, new GameEvent.Context(entity, null));
    }
    
    default void gameEvent(final Entity entity, final Holder<GameEvent> gameEvent, final BlockPos pos) {
        this.gameEvent(gameEvent, pos, new GameEvent.Context(entity, null));
    }
    
    default void gameEvent(final Holder<GameEvent> gameEvent, final BlockPos pos, final GameEvent.Context context) {
        this.gameEvent(gameEvent, Vec3.atCenterOf(pos), context);
    }
    
    default void gameEvent(final ResourceKey<GameEvent> gameEvent, final BlockPos pos, final GameEvent.Context context) {
        this.gameEvent(this.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.GAME_EVENT).getOrThrow(gameEvent), pos, context);
    }
    
    ServerLevel getMinecraftWorld();
}
