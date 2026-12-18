// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.Arrays;
import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import java.util.Iterator;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;
import net.minecraft.core.IdMap;

public class CrudeIncrementalIntIdentityHashBiMap<K> implements IdMap<K>, FastPalette<K>
{
    private static final int NOT_FOUND = -1;
    private static final Object EMPTY_SLOT;
    private static final float LOADFACTOR = 0.8f;
    private K[] keys;
    private int[] values;
    private K[] byId;
    private int nextId;
    private int size;
    private FastPaletteData<K> reference;
    
    @Override
    public final K[] moonrise$getRawPalette(final FastPaletteData<K> src) {
        this.reference = src;
        return this.byId;
    }
    
    private CrudeIncrementalIntIdentityHashBiMap(final int size) {
        this.keys = (K[])new Object[size];
        this.values = new int[size];
        this.byId = (K[])new Object[size];
    }
    
    private CrudeIncrementalIntIdentityHashBiMap(final K[] keys, final int[] values, final K[] byId, final int nextId, final int size) {
        this.keys = keys;
        this.values = values;
        this.byId = byId;
        this.nextId = nextId;
        this.size = size;
    }
    
    public static <A> CrudeIncrementalIntIdentityHashBiMap<A> create(final int size) {
        return new CrudeIncrementalIntIdentityHashBiMap<A>((int)(size / 0.8f));
    }
    
    @Override
    public int getId(final K value) {
        return this.getValue(this.indexOf(value, this.hash(value)));
    }
    
    @Override
    public K byId(final int id) {
        return (id >= 0 && id < this.byId.length) ? this.byId[id] : null;
    }
    
    private int getValue(final int key) {
        return (key == -1) ? -1 : this.values[key];
    }
    
    public boolean contains(final K value) {
        return this.getId(value) != -1;
    }
    
    public boolean contains(final int id) {
        return this.byId(id) != null;
    }
    
    public int add(final K object) {
        final int i = this.nextId();
        this.addMapping(object, i);
        return i;
    }
    
    private int nextId() {
        while (this.nextId < this.byId.length && this.byId[this.nextId] != null) {
            ++this.nextId;
        }
        return this.nextId;
    }
    
    private void grow(final int capacity) {
        final K[] objects = this.keys;
        final int[] ints = this.values;
        final CrudeIncrementalIntIdentityHashBiMap<K> crudeIncrementalIntIdentityHashBiMap = new CrudeIncrementalIntIdentityHashBiMap<K>(capacity);
        for (int i = 0; i < objects.length; ++i) {
            if (objects[i] != null) {
                crudeIncrementalIntIdentityHashBiMap.addMapping(objects[i], ints[i]);
            }
        }
        this.keys = crudeIncrementalIntIdentityHashBiMap.keys;
        this.values = crudeIncrementalIntIdentityHashBiMap.values;
        this.byId = crudeIncrementalIntIdentityHashBiMap.byId;
        this.nextId = crudeIncrementalIntIdentityHashBiMap.nextId;
        this.size = crudeIncrementalIntIdentityHashBiMap.size;
        final FastPaletteData<K> ref = this.reference;
        if (ref != null) {
            ref.moonrise$setPalette(this.byId);
        }
    }
    
    public void addMapping(final K object, final int intKey) {
        final int max = Math.max(intKey, this.size + 1);
        if (max >= this.keys.length * 0.8f) {
            int i;
            for (i = this.keys.length << 1; i < intKey; i <<= 1) {}
            this.grow(i);
        }
        int i = this.findEmpty(this.hash(object));
        this.keys[i] = object;
        this.values[i] = intKey;
        this.byId[intKey] = object;
        ++this.size;
        if (intKey == this.nextId) {
            ++this.nextId;
        }
    }
    
    private int hash(final K object) {
        return (Mth.murmurHash3Mixer(System.identityHashCode(object)) & Integer.MAX_VALUE) % this.keys.length;
    }
    
    private int indexOf(final K object, final int startIndex) {
        for (int i = startIndex; i < this.keys.length; ++i) {
            if (this.keys[i] == object) {
                return i;
            }
            if (this.keys[i] == CrudeIncrementalIntIdentityHashBiMap.EMPTY_SLOT) {
                return -1;
            }
        }
        for (int i = 0; i < startIndex; ++i) {
            if (this.keys[i] == object) {
                return i;
            }
            if (this.keys[i] == CrudeIncrementalIntIdentityHashBiMap.EMPTY_SLOT) {
                return -1;
            }
        }
        return -1;
    }
    
    private int findEmpty(final int startIndex) {
        for (int i = startIndex; i < this.keys.length; ++i) {
            if (this.keys[i] == CrudeIncrementalIntIdentityHashBiMap.EMPTY_SLOT) {
                return i;
            }
        }
        for (int ix = 0; ix < startIndex; ++ix) {
            if (this.keys[ix] == CrudeIncrementalIntIdentityHashBiMap.EMPTY_SLOT) {
                return ix;
            }
        }
        throw new RuntimeException("Overflowed :(");
    }
    
    @Override
    public Iterator<K> iterator() {
        return Iterators.filter(Iterators.forArray(this.byId), Predicates.notNull());
    }
    
    public void clear() {
        Arrays.fill(this.keys, null);
        Arrays.fill(this.byId, null);
        this.nextId = 0;
        this.size = 0;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    public CrudeIncrementalIntIdentityHashBiMap<K> copy() {
        return new CrudeIncrementalIntIdentityHashBiMap<K>(this.keys.clone(), this.values.clone(), this.byId.clone(), this.nextId, this.size);
    }
    
    static {
        EMPTY_SLOT = null;
    }
}
