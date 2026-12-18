package io.papermc.paper.registry.event.type;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.types.PrioritizableLifecycleEventType;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.event.RegistryEntryAddEvent;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class RegistryEntryAddEventTypeImpl<T, B extends RegistryBuilder<T>>
   extends PrioritizableLifecycleEventType<BootstrapContext, RegistryEntryAddEvent<T, B>, RegistryEntryAddConfiguration<T>>
   implements RegistryEntryAddEventType<T, B> {
   public RegistryEntryAddEventTypeImpl(RegistryKey<T> registryKey, String eventName) {
      super(registryKey + " / " + eventName, BootstrapContext.class);
   }

   public boolean blocksReloading(BootstrapContext eventOwner) {
      return false;
   }

   public RegistryEntryAddConfiguration<T> newHandler(LifecycleEventHandler<? super RegistryEntryAddEvent<T, B>> handler) {
      return new RegistryEntryAddHandlerConfiguration<>(handler, this);
   }

   public void forEachHandler(
      RegistryEntryAddEvent<T, B> event,
      Consumer<AbstractLifecycleEventType.RegisteredHandler<BootstrapContext, RegistryEntryAddEvent<T, B>>> consumer,
      Predicate<AbstractLifecycleEventType.RegisteredHandler<BootstrapContext, RegistryEntryAddEvent<T, B>>> predicate
   ) {
      super.forEachHandler(
         event,
         consumer,
         predicate.and(
            handler -> this.matchesTarget(event, (AbstractLifecycleEventType.RegisteredHandler<BootstrapContext, RegistryEntryAddEvent<T, B>>)handler)
         )
      );
   }

   private boolean matchesTarget(
      RegistryEntryAddEvent<T, B> event, AbstractLifecycleEventType.RegisteredHandler<BootstrapContext, RegistryEntryAddEvent<T, B>> handler
   ) {
      RegistryEntryAddHandlerConfiguration<T, B> config = (RegistryEntryAddHandlerConfiguration<T, B>)handler.config();
      return config.filter() == null || config.filter().test(event.key());
   }
}
