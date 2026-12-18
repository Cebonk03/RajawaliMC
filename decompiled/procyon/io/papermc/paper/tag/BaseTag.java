// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import org.jetbrains.annotations.ApiStatus;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Collection;
import com.google.common.collect.Lists;
import org.jetbrains.annotations.NotNull;
import java.util.function.Predicate;
import java.util.List;
import java.util.Set;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.Keyed;

public abstract class BaseTag<T extends Keyed, C extends BaseTag<T, C>> implements Tag<T>
{
    protected final NamespacedKey key;
    protected final Set<T> tagged;
    private final List<Predicate<T>> globalPredicates;
    private boolean locked;
    
    public BaseTag(@NotNull final Class<T> clazz, @NotNull final NamespacedKey key, @NotNull final Predicate<T> filter) {
        this((Class<Keyed>)clazz, key, new Keyed[0]);
        this.add(filter);
    }
    
    public BaseTag(@NotNull final Class<T> clazz, @NotNull final NamespacedKey key, @NotNull final T... values) {
        this(clazz, key, Lists.newArrayList(values));
    }
    
    public BaseTag(@NotNull final Class<T> clazz, @NotNull final NamespacedKey key, @NotNull final Collection<T> values) {
        this(clazz, key, values, (Predicate[])new Predicate[] { o -> true });
    }
    
    public BaseTag(@NotNull final Class<T> clazz, @NotNull final NamespacedKey key, @NotNull final Collection<T> values, @NotNull final Predicate<T>... globalPredicates) {
        this.locked = false;
        this.key = key;
        (this.tagged = (clazz.isEnum() ? this.createEnumSet(clazz) : new HashSet<T>())).addAll((Collection<? extends T>)values);
        this.globalPredicates = Lists.newArrayList(globalPredicates);
    }
    
    private <E> Set<E> createEnumSet(final Class<E> enumClass) {
        assert enumClass.isEnum();
        return EnumSet.noneOf(enumClass);
    }
    
    @NotNull
    public C lock() {
        this.locked = true;
        return (C)this;
    }
    
    public boolean isLocked() {
        return this.locked;
    }
    
    private void checkLock() {
        if (this.locked) {
            throw new UnsupportedOperationException("Tag (" + String.valueOf(this.key) + ") is locked");
        }
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    @NotNull
    @Override
    public Set<T> getValues() {
        return Collections.unmodifiableSet((Set<? extends T>)this.tagged);
    }
    
    @Override
    public boolean isTagged(@NotNull final T item) {
        return this.tagged.contains(item);
    }
    
    @NotNull
    public C add(@NotNull final Tag<T>... tags) {
        for (final Tag<T> tag : tags) {
            this.add(tag.getValues());
        }
        return (C)this;
    }
    
    @NotNull
    public C add(@NotNull final T... values) {
        this.checkLock();
        this.tagged.addAll((Collection<? extends T>)Lists.newArrayList(values));
        return (C)this;
    }
    
    @NotNull
    public C add(@NotNull final Collection<T> collection) {
        this.checkLock();
        this.tagged.addAll((Collection<? extends T>)collection);
        return (C)this;
    }
    
    @NotNull
    public C add(@NotNull final Predicate<T> filter) {
        return this.add(this.getAllPossibleValues().stream().filter(this.globalPredicates.stream().reduce(Predicate::or).orElse(t -> true)).filter((Predicate<? super Object>)filter).collect((Collector<? super Object, ?, Collection<T>>)Collectors.toSet()));
    }
    
    @NotNull
    public C contains(@NotNull final String with) {
        return this.add(value -> this.getName(value).contains(with));
    }
    
    @NotNull
    public C endsWith(@NotNull final String with) {
        return this.add(value -> this.getName(value).endsWith(with));
    }
    
    @NotNull
    public C startsWith(@NotNull final String with) {
        return this.add(value -> this.getName(value).startsWith(with));
    }
    
    @NotNull
    public C not(@NotNull final Tag<T>... tags) {
        for (final Tag<T> tag : tags) {
            this.not(tag.getValues());
        }
        return (C)this;
    }
    
    @NotNull
    public C not(@NotNull final T... values) {
        this.checkLock();
        this.tagged.removeAll(Lists.newArrayList(values));
        return (C)this;
    }
    
    @NotNull
    public C not(@NotNull final Collection<T> values) {
        this.checkLock();
        this.tagged.removeAll(values);
        return (C)this;
    }
    
    @NotNull
    public C not(@NotNull final Predicate<T> filter) {
        this.not(this.getAllPossibleValues().stream().filter(this.globalPredicates.stream().reduce(Predicate::or).orElse(t -> true)).filter((Predicate<? super Object>)filter).collect((Collector<? super Object, ?, Collection<T>>)Collectors.toSet()));
        return (C)this;
    }
    
    @NotNull
    public C notContains(@NotNull final String with) {
        return this.not(value -> this.getName(value).contains(with));
    }
    
    @NotNull
    public C notEndsWith(@NotNull final String with) {
        return this.not(value -> this.getName(value).endsWith(with));
    }
    
    @NotNull
    public C notStartsWith(@NotNull final String with) {
        return this.not(value -> this.getName(value).startsWith(with));
    }
    
    @NotNull
    public C ensureSize(@NotNull final String label, final int size) {
        final long actual = this.tagged.stream().filter(this.globalPredicates.stream().reduce(Predicate::or).orElse(t -> true)).count();
        if (size != actual) {
            throw new IllegalStateException(this.key.toString() + ": " + label + " - Expected " + size + " values, got " + actual);
        }
        return (C)this;
    }
    
    @NotNull
    @ApiStatus.Internal
    protected abstract Set<T> getAllPossibleValues();
    
    @NotNull
    @ApiStatus.Internal
    protected abstract String getName(@NotNull final T p0);
}
