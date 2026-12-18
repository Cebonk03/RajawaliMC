// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import java.util.function.Consumer;
import ca.spottedleaf.moonrise.common.util.TickThread;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet;

public class EntityTickList
{
    public final IteratorSafeOrderedReferenceSet<Entity> entities;
    private final ServerLevel serverLevel;
    
    public EntityTickList() {
        this(null);
    }
    
    public EntityTickList(final ServerLevel serverLevel) {
        this.entities = new IteratorSafeOrderedReferenceSet<Entity>();
        this.serverLevel = serverLevel;
    }
    
    private void ensureActiveIsNotIterated() {
    }
    
    public void add(final Entity entity) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(entity, "Asynchronous entity ticklist addition");
        }
        this.ensureActiveIsNotIterated();
        this.entities.add(entity);
    }
    
    public void remove(final Entity entity) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(entity, "Asynchronous entity ticklist removal");
        }
        this.ensureActiveIsNotIterated();
        this.entities.remove(entity);
    }
    
    public boolean contains(final Entity entity) {
        return this.entities.contains(entity);
    }
    
    public void forEach(final Consumer<Entity> entity) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.serverLevel, "Asynchronous entity ticklist iteration");
        }
        final IteratorSafeOrderedReferenceSet.Iterator<Entity> iterator = this.entities.iterator();
        try {
            while (iterator.hasNext()) {
                entity.accept(iterator.next());
            }
        }
        finally {
            iterator.finishedIterating();
        }
    }
}
