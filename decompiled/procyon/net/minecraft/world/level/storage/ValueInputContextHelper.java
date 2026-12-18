// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.Iterator;
import java.util.stream.Stream;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderLookup;

public class ValueInputContextHelper
{
    final HolderLookup.Provider lookup;
    private final DynamicOps<Tag> ops;
    final ValueInput.ValueInputList emptyChildList;
    private final ValueInput.TypedInputList<Object> emptyTypedList;
    private final ValueInput empty;
    
    public ValueInputContextHelper(final HolderLookup.Provider lookup, final DynamicOps<Tag> ops) {
        this.emptyChildList = new ValueInput.ValueInputList() {
            @Override
            public boolean isEmpty() {
                return true;
            }
            
            @Override
            public Stream<ValueInput> stream() {
                return Stream.empty();
            }
            
            @Override
            public Iterator<ValueInput> iterator() {
                return Collections.emptyIterator();
            }
        };
        this.emptyTypedList = new ValueInput.TypedInputList<Object>() {
            @Override
            public boolean isEmpty() {
                return true;
            }
            
            @Override
            public Stream<Object> stream() {
                return Stream.empty();
            }
            
            @Override
            public Iterator<Object> iterator() {
                return Collections.emptyIterator();
            }
        };
        this.empty = new ValueInput() {
            @Override
            public <T> Optional<T> read(final String key, final Codec<T> codec) {
                return Optional.empty();
            }
            
            @Override
            public <T> Optional<T> read(final MapCodec<T> codec) {
                return Optional.empty();
            }
            
            @Override
            public Optional<ValueInput> child(final String key) {
                return Optional.empty();
            }
            
            @Override
            public ValueInput childOrEmpty(final String key) {
                return this;
            }
            
            @Override
            public Optional<ValueInputList> childrenList(final String key) {
                return Optional.empty();
            }
            
            @Override
            public ValueInputList childrenListOrEmpty(final String key) {
                return ValueInputContextHelper.this.emptyChildList;
            }
            
            @Override
            public <T> Optional<TypedInputList<T>> list(final String key, final Codec<T> elementCodec) {
                return Optional.empty();
            }
            
            @Override
            public <T> TypedInputList<T> listOrEmpty(final String key, final Codec<T> elementCodec) {
                return ValueInputContextHelper.this.emptyTypedList();
            }
            
            @Override
            public boolean getBooleanOr(final String key, final boolean defaultValue) {
                return defaultValue;
            }
            
            @Override
            public byte getByteOr(final String key, final byte defaultValue) {
                return defaultValue;
            }
            
            @Override
            public int getShortOr(final String key, final short defaultValue) {
                return defaultValue;
            }
            
            @Override
            public Optional<Integer> getInt(final String key) {
                return Optional.empty();
            }
            
            @Override
            public int getIntOr(final String key, final int defaultValue) {
                return defaultValue;
            }
            
            @Override
            public long getLongOr(final String key, final long defaultValue) {
                return defaultValue;
            }
            
            @Override
            public Optional<Long> getLong(final String key) {
                return Optional.empty();
            }
            
            @Override
            public float getFloatOr(final String key, final float defaultValue) {
                return defaultValue;
            }
            
            @Override
            public double getDoubleOr(final String key, final double defaultValue) {
                return defaultValue;
            }
            
            @Override
            public Optional<String> getString(final String key) {
                return Optional.empty();
            }
            
            @Override
            public String getStringOr(final String key, final String defaultValue) {
                return defaultValue;
            }
            
            @Override
            public HolderLookup.Provider lookup() {
                return ValueInputContextHelper.this.lookup;
            }
            
            @Override
            public Optional<int[]> getIntArray(final String key) {
                return Optional.empty();
            }
        };
        this.lookup = lookup;
        this.ops = lookup.createSerializationContext(ops);
    }
    
    public DynamicOps<Tag> ops() {
        return this.ops;
    }
    
    public HolderLookup.Provider lookup() {
        return this.lookup;
    }
    
    public ValueInput empty() {
        return this.empty;
    }
    
    public ValueInput.ValueInputList emptyList() {
        return this.emptyChildList;
    }
    
    public <T> ValueInput.TypedInputList<T> emptyTypedList() {
        return (ValueInput.TypedInputList<T>)this.emptyTypedList;
    }
}
