package io.papermc.paper.tag;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.types.PrioritizableLifecycleEventType;
import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.event.RegistryEventMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagLoader;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public class PaperTagListenerManager {
   public static final String PRE_FLATTEN_EVENT_NAME = "pre-flatten";
   public static final String POST_FLATTEN_EVENT_NAME = "post-flatten";
   public static final PaperTagListenerManager INSTANCE = new PaperTagListenerManager();
   public final RegistryEventMap preFlatten = new RegistryEventMap("pre-flatten");
   public final RegistryEventMap postFlatten = new RegistryEventMap("post-flatten");

   private PaperTagListenerManager() {
   }

   public <A> Map<Identifier, List<TagLoader.EntryWithSource>> firePreFlattenEvent(
      Map<Identifier, List<TagLoader.EntryWithSource>> initial, @Nullable TagEventConfig<?, A> config
   ) {
      if (config != null && config.preFlatten() != null && config.preFlatten().hasHandlers()) {
         PaperPreFlattenTagRegistrar<A> registrar = new PaperPreFlattenTagRegistrar<>(initial, config);
         LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(config.preFlatten(), registrar, BootstrapContext.class, config.cause());
         return Map.copyOf(registrar.tags);
      } else {
         return initial;
      }
   }

   public <M, A> Map<Identifier, List<M>> firePostFlattenEvent(Map<Identifier, List<M>> initial, @Nullable TagEventConfig<M, A> config) {
      if (config != null && config.postFlatten() != null && config.postFlatten().hasHandlers()) {
         PaperPostFlattenTagRegistrar<M, A> registrar = new PaperPostFlattenTagRegistrar<>(initial, config);
         LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(config.postFlatten(), registrar, BootstrapContext.class, config.cause());
         return Map.copyOf(registrar.tags);
      } else {
         return initial;
      }
   }

   public <M, B> TagEventConfig<Holder<M>, B> createEventConfig(Registry<M> registry, ReloadableRegistrarEvent.Cause cause) {
      if (PaperRegistries.getEntry(registry.key()) == null) {
         return null;
      }

      RegistryKey<B> registryKey = PaperRegistries.registryFromNms(registry.key());
      AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PreFlattenTagRegistrar<B>>, ?> preFlatten = null;
      if (this.preFlatten.hasHandlers(registryKey)) {
         preFlatten = (AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PreFlattenTagRegistrar<B>>, ?>)this.preFlatten
            .<B, ReloadableRegistrarEvent<PreFlattenTagRegistrar<B>>>getEventType(registryKey);
      }

      AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PostFlattenTagRegistrar<B>>, ?> postFlatten = null;
      if (this.postFlatten.hasHandlers(registryKey)) {
         postFlatten = (AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PostFlattenTagRegistrar<B>>, ?>)this.postFlatten
            .<B, ReloadableRegistrarEvent<PostFlattenTagRegistrar<B>>>getEventType(registryKey);
      }

      return new TagEventConfig<>(
         preFlatten, postFlatten, cause, registry::get, h -> ((Holder.Reference)h).key().identifier(), PaperRegistries.registryFromNms(registry.key())
      );
   }

   public <T> PrioritizableLifecycleEventType.Simple<BootstrapContext, ReloadableRegistrarEvent<PreFlattenTagRegistrar<T>>> getPreFlattenType(
      RegistryKey<T> registryKey
   ) {
      return this.preFlatten.getOrCreate(registryKey, (ignored, name) -> new PrioritizableLifecycleEventType.Simple<>(name, BootstrapContext.class));
   }

   public <T> PrioritizableLifecycleEventType.Simple<BootstrapContext, ReloadableRegistrarEvent<PostFlattenTagRegistrar<T>>> getPostFlattenType(
      RegistryKey<T> registryKey
   ) {
      return this.postFlatten.getOrCreate(registryKey, (ignored, name) -> new PrioritizableLifecycleEventType.Simple<>(name, BootstrapContext.class));
   }
}
