// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.function.Consumer;
import net.minecraft.world.phys.Vec3;
import java.util.function.Function;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.SectionPos;

public class DynamicGameEventListener<T extends GameEventListener>
{
    private final T listener;
    private SectionPos lastSection;
    
    public DynamicGameEventListener(final T listener) {
        this.listener = listener;
    }
    
    public void add(final ServerLevel level) {
        this.move(level);
    }
    
    public T getListener() {
        return this.listener;
    }
    
    public void remove(final ServerLevel level) {
        ifChunkExists(level, this.lastSection, listenerRegistry -> listenerRegistry.unregister(this.listener));
        this.lastSection = null;
    }
    
    public void move(final ServerLevel level) {
        this.listener.getListenerSource().getPosition(level).map((Function<? super Vec3, ?>)SectionPos::of).ifPresent(sectionPos -> {
            if (this.lastSection == null || !this.lastSection.equals(sectionPos)) {
                ifChunkExists(level, this.lastSection, listenerRegistry -> listenerRegistry.unregister(this.listener));
                ifChunkExists(level, this.lastSection = sectionPos, listenerRegistry -> listenerRegistry.register(this.listener));
            }
        });
    }
    
    private static void ifChunkExists(final LevelReader level, final SectionPos sectionPos, final Consumer<GameEventListenerRegistry> dispatcherConsumer) {
        if (sectionPos != null) {
            final ChunkAccess chunk = level.getChunkIfLoadedImmediately(sectionPos.getX(), sectionPos.getZ());
            if (chunk != null) {
                dispatcherConsumer.accept(chunk.getListenerRegistry(sectionPos.y()));
            }
        }
    }
}
