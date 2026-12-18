// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;

public class JukeboxSongPlayer
{
    public static final int PLAY_EVENT_INTERVAL_TICKS = 20;
    private long ticksSinceSongStarted;
    public Holder<JukeboxSong> song;
    private final BlockPos blockPos;
    private final OnSongChanged onSongChanged;
    
    public JukeboxSongPlayer(final OnSongChanged onSongChanged, final BlockPos blockPos) {
        this.onSongChanged = onSongChanged;
        this.blockPos = blockPos;
    }
    
    public boolean isPlaying() {
        return this.song != null;
    }
    
    public JukeboxSong getSong() {
        return (this.song == null) ? null : this.song.value();
    }
    
    public long getTicksSinceSongStarted() {
        return this.ticksSinceSongStarted;
    }
    
    public void setSongWithoutPlaying(final Holder<JukeboxSong> song, final long ticksSinceSongStarted) {
        if (!song.value().hasFinished(ticksSinceSongStarted)) {
            this.song = song;
            this.ticksSinceSongStarted = ticksSinceSongStarted;
        }
    }
    
    public void play(final LevelAccessor level, final Holder<JukeboxSong> song) {
        this.song = song;
        this.ticksSinceSongStarted = 0L;
        final int id = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends JukeboxSong>>)Registries.JUKEBOX_SONG).getId(this.song.value());
        level.levelEvent(null, 1010, this.blockPos, id);
        this.onSongChanged.notifyChange();
    }
    
    public void stop(final LevelAccessor level, final BlockState state) {
        if (this.song != null) {
            this.song = null;
            this.ticksSinceSongStarted = 0L;
            level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, this.blockPos, GameEvent.Context.of(state));
            level.levelEvent(1011, this.blockPos, 0);
            this.onSongChanged.notifyChange();
        }
    }
    
    public void tick(final LevelAccessor level, final BlockState state) {
        if (this.song != null) {
            if (this.song.value().hasFinished(this.ticksSinceSongStarted)) {
                this.stop(level, state);
            }
            else {
                if (this.shouldEmitJukeboxPlayingEvent()) {
                    level.gameEvent(GameEvent.JUKEBOX_PLAY, this.blockPos, GameEvent.Context.of(state));
                    spawnMusicParticles(level, this.blockPos);
                }
                ++this.ticksSinceSongStarted;
            }
        }
    }
    
    private boolean shouldEmitJukeboxPlayingEvent() {
        return this.ticksSinceSongStarted % 20L == 0L;
    }
    
    private static void spawnMusicParticles(final LevelAccessor level, final BlockPos pos) {
        if (level instanceof final ServerLevel serverLevel) {
            final Vec3 vec3 = Vec3.atBottomCenterOf(pos).add(0.0, 1.2000000476837158, 0.0);
            final float f = level.getRandom().nextInt(4) / 24.0f;
            serverLevel.sendParticles(ParticleTypes.NOTE, vec3.x(), vec3.y(), vec3.z(), 0, f, 0.0, 0.0, 1.0);
        }
    }
    
    @FunctionalInterface
    public interface OnSongChanged
    {
        void notifyChange();
    }
}
