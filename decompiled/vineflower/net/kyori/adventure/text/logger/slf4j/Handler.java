package net.kyori.adventure.text.logger.slf4j;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.util.Services;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class Handler {
   private static final ComponentLoggerProvider PROVIDER = Services.service(ComponentLoggerProvider.class)
      .orElse(
         LoggerFactory.getILoggerFactory() instanceof ComponentLoggerProvider
            ? (ComponentLoggerProvider)LoggerFactory.getILoggerFactory()
            : new Handler.DefaultProvider()
      );

   private Handler() {
   }

   static ComponentLogger logger(final String name) {
      return PROVIDER.logger(Handler.LoggerHelperImpl.INSTANCE, name);
   }

   static final class DefaultProvider implements ComponentLoggerProvider {
      private final Map<String, ComponentLogger> loggers = new ConcurrentHashMap<>();

      @NotNull
      @Override
      public ComponentLogger logger(@NotNull final ComponentLoggerProvider.LoggerHelper helper, @NotNull final String name) {
         ComponentLogger initial = this.loggers.get(name);
         if (initial != null) {
            return initial;
         }

         Logger backing = LoggerFactory.getLogger(name);
         ComponentLogger created = helper.delegating(backing, helper.plainSerializer());
         ComponentLogger existing = this.loggers.putIfAbsent(name, created);
         return existing == null ? created : existing;
      }
   }

   static final class LoggerHelperImpl implements ComponentLoggerProvider.LoggerHelper {
      static final Handler.LoggerHelperImpl INSTANCE = new Handler.LoggerHelperImpl();

      @NotNull
      @Override
      public Function<Component, String> plainSerializer() {
         return comp -> {
            Component translated = GlobalTranslator.render(comp, Locale.getDefault());
            StringBuilder contents = new StringBuilder();
            ComponentFlattener.basic().flatten(translated, contents::append);
            return contents.toString();
         };
      }

      @NotNull
      @Override
      public ComponentLogger delegating(@NotNull final Logger base, @NotNull final Function<Component, String> serializer) {
         return new WrappingComponentLoggerImpl(base, serializer);
      }
   }
}
