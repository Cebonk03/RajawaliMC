// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.serializer.plain;

import java.util.function.Function;
import net.kyori.adventure.util.Services;
import net.kyori.adventure.util.Buildable;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import java.util.function.Consumer;
import java.util.Optional;
import net.kyori.adventure.text.flattener.ComponentFlattener;

final class PlainTextComponentSerializerImpl implements PlainTextComponentSerializer
{
    private static final ComponentFlattener DEFAULT_FLATTENER;
    private static final Optional<Provider> SERVICE;
    static final Consumer<Builder> BUILDER;
    final ComponentFlattener flattener;
    
    PlainTextComponentSerializerImpl(final ComponentFlattener flattener) {
        this.flattener = flattener;
    }
    
    @Override
    public void serialize(@NotNull final StringBuilder sb, @NotNull final Component component) {
        final ComponentFlattener flattener = this.flattener;
        final Component input = Objects.requireNonNull(component, "component");
        Objects.requireNonNull(sb);
        flattener.flatten(input, sb::append);
    }
    
    @NotNull
    @Override
    public Builder toBuilder() {
        return new BuilderImpl(this);
    }
    
    static {
        DEFAULT_FLATTENER = ((Buildable<R, ComponentFlattener.Builder>)ComponentFlattener.basic()).toBuilder().unknownMapper(component -> {
            new UnsupportedOperationException("Don't know how to turn " + component.getClass().getSimpleName() + " into a string");
            throw;
        }).build();
        SERVICE = Services.service(Provider.class);
        BUILDER = PlainTextComponentSerializerImpl.SERVICE.map((Function<? super Provider, ? extends Consumer<Builder>>)Provider::plainText).orElseGet(() -> builder -> {});
    }
    
    static final class Instances
    {
        static final PlainTextComponentSerializer INSTANCE;
        
        static {
            INSTANCE = PlainTextComponentSerializerImpl.SERVICE.map(Provider::plainTextSimple).orElseGet(() -> new PlainTextComponentSerializerImpl(PlainTextComponentSerializerImpl.DEFAULT_FLATTENER));
        }
    }
    
    static final class BuilderImpl implements Builder
    {
        private ComponentFlattener flattener;
        
        BuilderImpl() {
            this.flattener = PlainTextComponentSerializerImpl.DEFAULT_FLATTENER;
            PlainTextComponentSerializerImpl.BUILDER.accept(this);
        }
        
        BuilderImpl(final PlainTextComponentSerializerImpl serializer) {
            this();
            this.flattener = serializer.flattener;
        }
        
        @Override
        public Builder flattener(@NotNull final ComponentFlattener flattener) {
            this.flattener = Objects.requireNonNull(flattener, "flattener");
            return this;
        }
        
        @NotNull
        @Override
        public PlainTextComponentSerializer build() {
            return new PlainTextComponentSerializerImpl(this.flattener);
        }
    }
}
