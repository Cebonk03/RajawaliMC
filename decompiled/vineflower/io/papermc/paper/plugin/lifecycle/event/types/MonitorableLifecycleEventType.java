package io.papermc.paper.plugin.lifecycle.event.types;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.AbstractLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.MonitorLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.MonitorLifecycleEventHandlerConfigurationImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public class MonitorableLifecycleEventType<O extends LifecycleEventOwner, E extends LifecycleEvent>
   extends AbstractLifecycleEventType<O, E, MonitorLifecycleEventHandlerConfiguration<O>>
   implements LifecycleEventType.Monitorable<O, E> {
   final List<AbstractLifecycleEventType.RegisteredHandler<O, E>> handlers = new ArrayList<>();
   int nonMonitorIdx = 0;

   public MonitorableLifecycleEventType(String name, Class<? extends O> ownerType) {
      super(name, ownerType);
   }

   @Override
   public boolean hasHandlers() {
      return !this.handlers.isEmpty();
   }

   public MonitorLifecycleEventHandlerConfigurationImpl<O, E> newHandler(LifecycleEventHandler<? super E> handler) {
      return new MonitorLifecycleEventHandlerConfigurationImpl<>(handler, this);
   }

   @Override
   protected void register(O owner, AbstractLifecycleEventHandlerConfiguration<O, E> config) {
      if (config instanceof MonitorLifecycleEventHandlerConfigurationImpl<?, ?> monitor) {
         AbstractLifecycleEventType.RegisteredHandler registeredHandler = new AbstractLifecycleEventType.RegisteredHandler<>(owner, config);
         if (!monitor.isMonitor()) {
            this.handlers.add(this.nonMonitorIdx, registeredHandler);
            this.nonMonitorIdx++;
         } else {
            this.handlers.add(registeredHandler);
         }
      } else {
         throw new IllegalArgumentException("Configuration must be a MonitorLifecycleEventHandlerConfiguration");
      }
   }

   @Override
   public void forEachHandler(
      E event, Consumer<AbstractLifecycleEventType.RegisteredHandler<O, E>> consumer, Predicate<AbstractLifecycleEventType.RegisteredHandler<O, E>> predicate
   ) {
      for (AbstractLifecycleEventType.RegisteredHandler<O, E> handler : this.handlers) {
         if (predicate.test(handler)) {
            consumer.accept(handler);
         }
      }
   }

   @Override
   public void removeMatching(Predicate<AbstractLifecycleEventType.RegisteredHandler<O, E>> predicate) {
      this.handlers.removeIf(predicate);
   }
}
