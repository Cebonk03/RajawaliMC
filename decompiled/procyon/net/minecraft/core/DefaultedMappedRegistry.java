// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.util.RandomSource;
import java.util.Optional;
import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

public class DefaultedMappedRegistry<T> extends MappedRegistry<T> implements DefaultedRegistry<T>
{
    private final Identifier defaultKey;
    private Holder.Reference<T> defaultValue;
    
    public DefaultedMappedRegistry(final String defaultKey, final ResourceKey<? extends Registry<T>> key, final Lifecycle registryLifecycle, final boolean hasIntrusiveHolders) {
        super(key, registryLifecycle, hasIntrusiveHolders);
        this.defaultKey = Identifier.parse(defaultKey);
    }
    
    @Override
    public Holder.Reference<T> register(final ResourceKey<T> key, final T value, final RegistrationInfo registrationInfo) {
        final Holder.Reference<T> reference = super.register(key, value, registrationInfo);
        if (this.defaultKey.equals(key.identifier())) {
            this.defaultValue = reference;
        }
        return reference;
    }
    
    @Override
    public int getId(final T value) {
        final int i = super.getId(value);
        return (i == -1) ? super.getId(this.defaultValue.value()) : i;
    }
    
    @Override
    public Identifier getKey(final T value) {
        final Identifier identifier = super.getKey(value);
        return (identifier == null) ? this.defaultKey : identifier;
    }
    
    @Override
    public T getValue(final Identifier key) {
        final T object = super.getValue(key);
        return (object == null) ? this.defaultValue.value() : object;
    }
    
    @Override
    public Optional<T> getOptional(final Identifier key) {
        return Optional.ofNullable(super.getValue(key));
    }
    
    @Override
    public Optional<Holder.Reference<T>> getAny() {
        return Optional.ofNullable(this.defaultValue);
    }
    
    @Override
    public T byId(final int id) {
        final T object = super.byId(id);
        return (object == null) ? this.defaultValue.value() : object;
    }
    
    @Override
    public Optional<Holder.Reference<T>> getRandom(final RandomSource random) {
        return super.getRandom(random).or(() -> Optional.of(this.defaultValue));
    }
    
    @Override
    public Identifier getDefaultKey() {
        return this.defaultKey;
    }
}
