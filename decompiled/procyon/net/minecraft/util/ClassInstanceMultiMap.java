// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterators;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.stream.Collector;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.Collection;
import java.util.Iterator;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.AbstractCollection;

public class ClassInstanceMultiMap<T> extends AbstractCollection<T>
{
    private final Map<Class<?>, List<T>> byClass;
    private final Class<T> baseClass;
    private final List<T> allInstances;
    
    public ClassInstanceMultiMap(final Class<T> baseClass) {
        this.byClass = (Map<Class<?>, List<T>>)Maps.newHashMap();
        this.allInstances = (List<T>)Lists.newArrayList();
        this.baseClass = baseClass;
        this.byClass.put((Class<?>)baseClass, (List<?>)this.allInstances);
    }
    
    @Override
    public boolean add(final T value) {
        boolean flag = false;
        for (final Map.Entry<Class<?>, List<T>> entry : this.byClass.entrySet()) {
            if (entry.getKey().isInstance(value)) {
                flag |= entry.getValue().add(value);
            }
        }
        return flag;
    }
    
    @Override
    public boolean remove(final Object key) {
        boolean flag = false;
        for (final Map.Entry<Class<?>, List<T>> entry : this.byClass.entrySet()) {
            if (entry.getKey().isInstance(key)) {
                final List<T> list = entry.getValue();
                flag |= list.remove(key);
            }
        }
        return flag;
    }
    
    @Override
    public boolean contains(final Object key) {
        return this.find(key.getClass()).contains(key);
    }
    
    public <S> Collection<S> find(final Class<S> type) {
        if (!this.baseClass.isAssignableFrom(type)) {
            throw new IllegalArgumentException("Don't know how to search for " + String.valueOf(type));
        }
        final List<? extends T> list = (List<? extends T>)this.byClass.computeIfAbsent((Class<?>)type, clazz -> {
            this.allInstances.stream();
            Objects.requireNonNull(clazz);
            final Stream<Object> stream;
            return (List<Object>)stream.filter(clazz::isInstance).collect((Collector<? super Object, ?, List<Object>>)Util.toMutableList());
        });
        return Collections.unmodifiableCollection((Collection<? extends S>)list);
    }
    
    @Override
    public Iterator<T> iterator() {
        return (Iterator<T>)(this.allInstances.isEmpty() ? Collections.emptyIterator() : Iterators.unmodifiableIterator((Iterator<?>)this.allInstances.iterator()));
    }
    
    public List<T> getAllInstances() {
        return (List<T>)ImmutableList.copyOf((Collection<?>)this.allInstances);
    }
    
    @Override
    public int size() {
        return this.allInstances.size();
    }
}
