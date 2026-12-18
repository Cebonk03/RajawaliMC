// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.AbstractReference2ObjectMap;
import java.util.Collections;
import java.util.Map;
import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import java.util.List;
import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Collection;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public final class ZeroCollidingReferenceStateTable<O, S>
{
    private final Int2ObjectOpenHashMap<Indexer> propertyToIndexer;
    private S[] lookup;
    private final Collection<Property<?>> properties;
    
    public ZeroCollidingReferenceStateTable(final Collection<Property<?>> properties) {
        this.propertyToIndexer = new Int2ObjectOpenHashMap<Indexer>(properties.size());
        this.properties = new ReferenceArrayList<Property<?>>(properties);
        final List<Property<?>> sortedProperties = new ArrayList<Property<?>>(properties);
        sortedProperties.sort((p1, p2) -> Integer.compare(p1.moonrise$getId(), p2.moonrise$getId()));
        int currentMultiple = 1;
        for (final Property<?> property : sortedProperties) {
            final int totalValues = property.getPossibleValues().size();
            this.propertyToIndexer.put(property.moonrise$getId(), new Indexer(totalValues, currentMultiple, IntegerUtil.getUnsignedDivisorMagic(currentMultiple, 32), IntegerUtil.getUnsignedDivisorMagic(totalValues, 32)));
            currentMultiple *= totalValues;
        }
    }
    
    public <T extends Comparable<T>> boolean hasProperty(final Property<T> property) {
        return this.propertyToIndexer.containsKey(property.moonrise$getId());
    }
    
    public long getIndex(final StateHolder<O, S> stateHolder) {
        long ret = 0L;
        for (final Map.Entry<Property<?>, Comparable<?>> entry : stateHolder.getValues().entrySet()) {
            final Property<?> property = entry.getKey();
            final Comparable<?> value = entry.getValue();
            final Indexer indexer = this.propertyToIndexer.get(property.moonrise$getId());
            ret += property.moonrise$getIdFor(value) * indexer.multiple;
        }
        return ret;
    }
    
    public boolean isLoaded() {
        return this.lookup != null;
    }
    
    public void loadInTable(final Map<Map<Property<?>, Comparable<?>>, S> universe) {
        if (this.lookup != null) {
            throw new IllegalStateException();
        }
        this.lookup = (S[])new StateHolder[universe.size()];
        for (final Map.Entry<Map<Property<?>, Comparable<?>>, S> entry : universe.entrySet()) {
            final S value = entry.getValue();
            if (value == null) {
                continue;
            }
            this.lookup[(int)((StateHolder)value).moonrise$getTableIndex()] = value;
        }
        for (final S value2 : this.lookup) {
            if (value2 == null) {
                throw new IllegalStateException();
            }
        }
    }
    
    public <T extends Comparable<T>> T get(final long index, final Property<T> property) {
        final Indexer indexer = this.propertyToIndexer.get(property.moonrise$getId());
        if (indexer == null) {
            return null;
        }
        final long divided = index * indexer.multipleDivMagic >>> 32;
        final long modded = (divided * indexer.modMagic & 0xFFFFFFFFL) * indexer.totalValues >>> 32;
        return property.moonrise$getById((int)modded);
    }
    
    public <T extends Comparable<T>> S set(final long index, final Property<T> property, final T with) {
        final int newValueId = property.moonrise$getIdFor(with);
        if (newValueId < 0) {
            return null;
        }
        final Indexer indexer = this.propertyToIndexer.get(property.moonrise$getId());
        if (indexer == null) {
            return null;
        }
        final long divided = index * indexer.multipleDivMagic >>> 32;
        final long modded = (divided * indexer.modMagic & 0xFFFFFFFFL) * indexer.totalValues >>> 32;
        final long newIndex = (newValueId - modded) * indexer.multiple + index;
        return this.lookup[(int)newIndex];
    }
    
    public <T extends Comparable<T>> S trySet(final long index, final Property<T> property, final T with, final S dfl) {
        final Indexer indexer = this.propertyToIndexer.get(property.moonrise$getId());
        if (indexer == null) {
            return dfl;
        }
        final int newValueId = property.moonrise$getIdFor(with);
        if (newValueId < 0) {
            return null;
        }
        final long divided = index * indexer.multipleDivMagic >>> 32;
        final long modded = (divided * indexer.modMagic & 0xFFFFFFFFL) * indexer.totalValues >>> 32;
        final long newIndex = (newValueId - modded) * indexer.multiple + index;
        return this.lookup[(int)newIndex];
    }
    
    public Collection<Property<?>> getProperties() {
        return Collections.unmodifiableCollection((Collection<? extends Property<?>>)this.properties);
    }
    
    public Map<Property<?>, Comparable<?>> getMapView(final long stateIndex) {
        return new MapView(stateIndex);
    }
    
    record Indexer(int totalValues, int multiple, long multipleDivMagic, long modMagic) {}
    
    private class MapView extends AbstractReference2ObjectMap<Property<?>, Comparable<?>>
    {
        private final long stateIndex;
        private EntrySet entrySet;
        
        MapView(final long stateIndex) {
            this.stateIndex = stateIndex;
        }
        
        @Override
        public boolean containsKey(final Object key) {
            if (key instanceof Property) {
                final Property<?> prop = (Property<?>)key;
                if (ZeroCollidingReferenceStateTable.this.hasProperty(prop)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public int size() {
            return ZeroCollidingReferenceStateTable.this.properties.size();
        }
        
        @Override
        public ObjectSet<Reference2ObjectMap.Entry<Property<?>, Comparable<?>>> reference2ObjectEntrySet() {
            if (this.entrySet == null) {
                this.entrySet = new EntrySet();
            }
            return this.entrySet;
        }
        
        @Override
        public Comparable<?> get(final Object key) {
            Object value;
            if (key instanceof Property) {
                final Property<?> prop = (Property<?>)key;
                value = ZeroCollidingReferenceStateTable.this.get(this.stateIndex, prop);
            }
            else {
                value = null;
            }
            return (Comparable<?>)value;
        }
        
        class EntrySet extends AbstractObjectSet<Reference2ObjectMap.Entry<Property<?>, Comparable<?>>>
        {
            @Override
            public ObjectIterator<Reference2ObjectMap.Entry<Property<?>, Comparable<?>>> iterator() {
                final Iterator<Property<?>> propIterator = ZeroCollidingReferenceStateTable.this.properties.iterator();
                return new ObjectIterator<Reference2ObjectMap.Entry<Property<?>, Comparable<?>>>() {
                    @Override
                    public boolean hasNext() {
                        return propIterator.hasNext();
                    }
                    
                    @Override
                    public Reference2ObjectMap.Entry<Property<?>, Comparable<?>> next() {
                        final Property<?> prop = propIterator.next();
                        return new BasicEntry<Property<?>, Comparable<?>>(prop, ZeroCollidingReferenceStateTable.this.get(MapView.this.stateIndex, prop));
                    }
                };
            }
            
            @Override
            public int size() {
                return ZeroCollidingReferenceStateTable.this.properties.size();
            }
        }
    }
}
