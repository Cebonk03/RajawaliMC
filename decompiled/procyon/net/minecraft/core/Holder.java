// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Collection;
import java.util.Set;
import java.util.Optional;
import com.mojang.datafixers.util.Either;
import java.util.stream.Stream;
import net.minecraft.tags.TagKey;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

public interface Holder<T>
{
    default int attributeIndex() {
        return -1;
    }
    
    T value();
    
    boolean isBound();
    
    boolean is(final Identifier p0);
    
    boolean is(final ResourceKey<T> p0);
    
    boolean is(final Predicate<ResourceKey<T>> p0);
    
    boolean is(final TagKey<T> p0);
    
    @Deprecated
    boolean is(final Holder<T> p0);
    
    Stream<TagKey<T>> tags();
    
    Either<ResourceKey<T>, T> unwrap();
    
    Optional<ResourceKey<T>> unwrapKey();
    
    Kind kind();
    
    boolean canSerializeIn(final HolderOwner<T> p0);
    
    default String getRegisteredName() {
        return this.unwrapKey().map(key -> key.identifier().toString()).orElse("[unregistered]");
    }
    
    default <T> Holder<T> direct(final T value) {
        return new Direct<T>(value);
    }
    
    record Direct<T>(T value) implements Holder<T> {
        @Override
        public boolean isBound() {
            return true;
        }
        
        @Override
        public boolean is(final Identifier location) {
            return false;
        }
        
        @Override
        public boolean is(final ResourceKey<T> resourceKey) {
            return false;
        }
        
        @Override
        public boolean is(final TagKey<T> tagKey) {
            return false;
        }
        
        @Override
        public boolean is(final Holder<T> holder) {
            return this.value.equals(holder.value());
        }
        
        @Override
        public boolean is(final Predicate<ResourceKey<T>> predicate) {
            return false;
        }
        
        @Override
        public Either<ResourceKey<T>, T> unwrap() {
            return Either.right(this.value);
        }
        
        @Override
        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.empty();
        }
        
        @Override
        public Kind kind() {
            return Kind.DIRECT;
        }
        
        @Override
        public String toString() {
            return "Direct{" + String.valueOf(this.value);
        }
        
        @Override
        public boolean canSerializeIn(final HolderOwner<T> owner) {
            return true;
        }
        
        @Override
        public Stream<TagKey<T>> tags() {
            return (Stream<TagKey<T>>)Stream.of((TagKey[])new TagKey[0]);
        }
    }
    
    public enum Kind
    {
        REFERENCE, 
        DIRECT;
    }
    
    public static class Reference<T> implements Holder<T>
    {
        private final HolderOwner<T> owner;
        private Set<TagKey<T>> tags;
        private final Type type;
        private ResourceKey<T> key;
        private T value;
        public int attributeIndex;
        public boolean isWater;
        public boolean isLava;
        
        @Override
        public final int attributeIndex() {
            return this.attributeIndex;
        }
        
        protected Reference(final Type type, final HolderOwner<T> owner, final ResourceKey<T> key, final T value) {
            this.owner = owner;
            this.type = type;
            this.key = key;
            this.value = value;
        }
        
        public static <T> Reference<T> createStandAlone(final HolderOwner<T> owner, final ResourceKey<T> key) {
            return new Reference<T>(Type.STAND_ALONE, owner, key, null);
        }
        
        @Deprecated
        public static <T> Reference<T> createIntrusive(final HolderOwner<T> owner, final T value) {
            return new Reference<T>(Type.INTRUSIVE, owner, null, value);
        }
        
        public ResourceKey<T> key() {
            if (this.key == null) {
                throw new IllegalStateException("Trying to access unbound value '" + String.valueOf(this.value) + "' from registry " + String.valueOf(this.owner));
            }
            return this.key;
        }
        
        @Override
        public T value() {
            if (this.value == null) {
                throw new IllegalStateException("Trying to access unbound value '" + String.valueOf(this.key) + "' from registry " + String.valueOf(this.owner));
            }
            return this.value;
        }
        
        @Override
        public boolean is(final Identifier location) {
            return this.key().identifier().equals(location);
        }
        
        @Override
        public boolean is(final ResourceKey<T> resourceKey) {
            return this.key() == resourceKey;
        }
        
        private Set<TagKey<T>> boundTags() {
            if (this.tags == null) {
                throw new IllegalStateException("Tags not bound");
            }
            return this.tags;
        }
        
        @Override
        public boolean is(final TagKey<T> tagKey) {
            return this.boundTags().contains(tagKey);
        }
        
        @Override
        public boolean is(final Holder<T> holder) {
            return holder.is(this.key());
        }
        
        @Override
        public boolean is(final Predicate<ResourceKey<T>> predicate) {
            return predicate.test(this.key());
        }
        
        @Override
        public boolean canSerializeIn(final HolderOwner<T> owner) {
            return this.owner.canSerializeIn(owner);
        }
        
        @Override
        public Either<ResourceKey<T>, T> unwrap() {
            return Either.left(this.key());
        }
        
        @Override
        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.of(this.key());
        }
        
        @Override
        public Kind kind() {
            return Kind.REFERENCE;
        }
        
        @Override
        public boolean isBound() {
            return this.key != null && this.value != null;
        }
        
        void bindKey(final ResourceKey<T> key) {
            if (this.key != null && key != this.key) {
                throw new IllegalStateException("Can't change holder key: existing=" + String.valueOf(this.key) + ", new=" + String.valueOf(key));
            }
            this.key = key;
        }
        
        protected void bindValue(final T value) {
            if (this.type == Type.INTRUSIVE && this.value != value) {
                throw new IllegalStateException("Can't change holder " + String.valueOf(this.key) + " value: existing=" + String.valueOf(this.value) + ", new=" + String.valueOf(value));
            }
            this.value = value;
        }
        
        void bindTags(final Collection<TagKey<T>> tags) {
            this.tags = new ReferenceOpenHashSet<TagKey<T>>(tags);
        }
        
        @Override
        public Stream<TagKey<T>> tags() {
            return this.boundTags().stream();
        }
        
        @Override
        public String toString() {
            return "Reference{" + String.valueOf(this.key) + "=" + String.valueOf(this.value);
        }
        
        protected enum Type
        {
            STAND_ALONE, 
            INTRUSIVE;
        }
    }
}
