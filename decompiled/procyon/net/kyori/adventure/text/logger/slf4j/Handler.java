// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.logger.slf4j;

import java.util.Objects;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.translation.GlobalTranslator;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import java.util.function.Function;
import org.slf4j.Logger;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import org.slf4j.LoggerFactory;
import net.kyori.adventure.util.Services;

final class Handler
{
    private static final ComponentLoggerProvider PROVIDER;
    
    private Handler() {
    }
    
    static ComponentLogger logger(final String name) {
        return Handler.PROVIDER.logger(LoggerHelperImpl.INSTANCE, name);
    }
    
    static {
        PROVIDER = Services.service(ComponentLoggerProvider.class).orElse((LoggerFactory.getILoggerFactory() instanceof ComponentLoggerProvider) ? LoggerFactory.getILoggerFactory() : new DefaultProvider());
    }
    
    static final class DefaultProvider implements ComponentLoggerProvider
    {
        private final Map<String, ComponentLogger> loggers;
        
        DefaultProvider() {
            this.loggers = new ConcurrentHashMap<String, ComponentLogger>();
        }
        
        @NotNull
        @Override
        public ComponentLogger logger(@NotNull final LoggerHelper helper, @NotNull final String name) {
            final ComponentLogger initial = this.loggers.get(name);
            if (initial != null) {
                return initial;
            }
            final Logger backing = LoggerFactory.getLogger(name);
            final ComponentLogger created = helper.delegating(backing, helper.plainSerializer());
            final ComponentLogger existing = this.loggers.putIfAbsent(name, created);
            return (existing == null) ? created : existing;
        }
    }
    
    static final class LoggerHelperImpl implements ComponentLoggerProvider.LoggerHelper
    {
        static final LoggerHelperImpl INSTANCE;
        
        @NotNull
        @Override
        public Function<Component, String> plainSerializer() {
            return (Function<Component, String>)(comp -> {
                final Component translated = GlobalTranslator.render(comp, Locale.getDefault());
                final StringBuilder contents = new StringBuilder();
                ComponentFlattener.basic();
                final Object obj;
                Objects.requireNonNull(obj);
                final ComponentFlattener componentFlattener;
                final Component input;
                componentFlattener.flatten(input, obj::append);
                return contents.toString();
            });
        }
        
        @NotNull
        @Override
        public ComponentLogger delegating(@NotNull final Logger base, @NotNull final Function<Component, String> serializer) {
            return new WrappingComponentLoggerImpl(base, serializer);
        }
        
        static {
            INSTANCE = new LoggerHelperImpl();
        }
    }
}
