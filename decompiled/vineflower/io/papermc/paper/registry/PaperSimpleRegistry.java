package io.papermc.paper.registry;

import io.papermc.paper.registry.set.NamedRegistryKeySetImpl;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import java.util.Collection;
import java.util.function.Predicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.Keyed;
import org.bukkit.Particle;
import org.bukkit.entity.EntityType;
import org.bukkit.potion.PotionType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperSimpleRegistry<T extends Enum<T> & Keyed, M> extends org.bukkit.Registry.SimpleRegistry<T> {
   private final Registry<M> nmsRegistry;

   static org.bukkit.Registry<EntityType> entityType() {
      return new PaperSimpleRegistry<>(EntityType.class, entity -> entity != EntityType.UNKNOWN, BuiltInRegistries.ENTITY_TYPE);
   }

   static org.bukkit.Registry<Particle> particleType() {
      return new PaperSimpleRegistry<>(Particle.class, BuiltInRegistries.PARTICLE_TYPE);
   }

   static org.bukkit.Registry<PotionType> potion() {
      return new PaperSimpleRegistry<>(PotionType.class, BuiltInRegistries.POTION);
   }

   protected PaperSimpleRegistry(Class<T> type, Registry<M> nmsRegistry) {
      super(type);
      this.nmsRegistry = nmsRegistry;
   }

   public PaperSimpleRegistry(Class<T> type, Predicate<T> predicate, Registry<M> nmsRegistry) {
      super(type, predicate);
      this.nmsRegistry = nmsRegistry;
   }

   @Override
   public boolean hasTag(TagKey<T> key) {
      net.minecraft.tags.TagKey<M> nmsKey = PaperRegistries.toNms(key);
      return this.nmsRegistry.get(nmsKey).isPresent();
   }

   @Override
   public Tag<T> getTag(TagKey<T> key) {
      HolderSet.Named<M> namedHolderSet = this.nmsRegistry.get(PaperRegistries.toNms(key)).orElseThrow();
      return new NamedRegistryKeySetImpl<>(key, namedHolderSet);
   }

   @Override
   public Collection<Tag<T>> getTags() {
      return this.nmsRegistry.getTags().map(NamedRegistryKeySetImpl::new).toList();
   }
}
