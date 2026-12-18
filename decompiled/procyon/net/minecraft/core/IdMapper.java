// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import java.util.Objects;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import com.google.common.collect.Lists;
import java.util.List;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;

public class IdMapper<T> implements IdMap<T>
{
    private int nextId;
    private final Reference2IntMap<T> tToId;
    private final List<T> idToT;
    
    public IdMapper() {
        this(512);
    }
    
    public IdMapper(final int expectedSize) {
        this.idToT = (List<T>)Lists.newArrayListWithExpectedSize(expectedSize);
        (this.tToId = new Reference2IntOpenHashMap<T>(expectedSize)).defaultReturnValue(-1);
    }
    
    public void addMapping(final T key, final int value) {
        this.tToId.put(key, value);
        while (this.idToT.size() <= value) {
            this.idToT.add(null);
        }
        this.idToT.set(value, key);
        if (this.nextId <= value) {
            this.nextId = value + 1;
        }
    }
    
    public void add(final T key) {
        this.addMapping(key, this.nextId);
    }
    
    @Override
    public int getId(final T value) {
        return this.tToId.getInt(value);
    }
    
    @Override
    public final T byId(final int id) {
        return (id >= 0 && id < this.idToT.size()) ? this.idToT.get(id) : null;
    }
    
    @Override
    public Iterator<T> iterator() {
        return Iterators.filter(this.idToT.iterator(), Objects::nonNull);
    }
    
    public boolean contains(final int id) {
        return this.byId(id) != null;
    }
    
    @Override
    public int size() {
        return this.tToId.size();
    }
}
