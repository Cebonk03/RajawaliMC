package net.minecraft.world.level.entity;

import ca.spottedleaf.moonrise.common.list.IteratorSafeOrderedReferenceSet;
import ca.spottedleaf.moonrise.common.util.TickThread;
import com.universeprojects.config.UniverseConfig;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public class EntityTickList {
   public final IteratorSafeOrderedReferenceSet<Entity> entities = new IteratorSafeOrderedReferenceSet<>();
   private final ServerLevel serverLevel;

   public EntityTickList() {
      this(null);
   }

   public EntityTickList(ServerLevel serverLevel) {
      this.serverLevel = serverLevel;
   }

   private void ensureActiveIsNotIterated() {
   }

   public void add(Entity entity) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(entity, "Asynchronous entity ticklist addition");
      }

      this.ensureActiveIsNotIterated();
      this.entities.add(entity);
   }

   public void remove(Entity entity) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(entity, "Asynchronous entity ticklist removal");
      }

      this.ensureActiveIsNotIterated();
      this.entities.remove(entity);
   }

   public boolean contains(Entity entity) {
      return this.entities.contains(entity);
   }

   public void forEach(Consumer<Entity> entity) {
      if (UniverseConfig.enableParallelWorldTicking) {
         TickThread.ensureTickThread(this.serverLevel, "Asynchronous entity ticklist iteration");
      }

      IteratorSafeOrderedReferenceSet.Iterator<Entity> iterator = this.entities.iterator();

      try {
         while (iterator.hasNext()) {
            entity.accept(iterator.next());
         }
      } finally {
         iterator.finishedIterating();
      }
   }
}
