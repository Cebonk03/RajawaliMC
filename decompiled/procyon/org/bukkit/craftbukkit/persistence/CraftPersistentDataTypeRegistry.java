// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.persistence;

import java.util.AbstractList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.google.common.collect.Lists;
import org.bukkit.persistence.ListPersistentDataType;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import java.util.function.BiPredicate;
import org.bukkit.persistence.PersistentDataType;
import java.util.function.BiFunction;
import net.minecraft.nbt.Tag;
import java.util.Iterator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.bukkit.persistence.PersistentDataContainer;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.IntArrayTag;
import java.util.Arrays;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.ByteTag;
import java.util.Objects;
import com.google.common.primitives.Primitives;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.function.Function;

public final class CraftPersistentDataTypeRegistry
{
    private final Function<Class, TagAdapter> CREATE_ADAPTER;
    private final Map<Class, TagAdapter> adapters;
    
    public CraftPersistentDataTypeRegistry() {
        this.CREATE_ADAPTER = this::createAdapter;
        this.adapters = new ConcurrentHashMap<Class, TagAdapter>();
    }
    
    private <T> TagAdapter createAdapter(Class<T> type) {
        if (!Primitives.isWrapperType((Class)type)) {
            type = Primitives.wrap((Class)type);
        }
        if (Objects.equals(Byte.class, type)) {
            return this.createAdapter(Byte.class, ByteTag.class, (byte)1, ByteTag::valueOf, ByteTag::value);
        }
        if (Objects.equals(Short.class, type)) {
            return this.createAdapter(Short.class, ShortTag.class, (byte)2, ShortTag::valueOf, ShortTag::value);
        }
        if (Objects.equals(Integer.class, type)) {
            return this.createAdapter(Integer.class, IntTag.class, (byte)3, IntTag::valueOf, IntTag::value);
        }
        if (Objects.equals(Long.class, type)) {
            return this.createAdapter(Long.class, LongTag.class, (byte)4, LongTag::valueOf, LongTag::value);
        }
        if (Objects.equals(Float.class, type)) {
            return this.createAdapter(Float.class, FloatTag.class, (byte)5, FloatTag::valueOf, FloatTag::value);
        }
        if (Objects.equals(Double.class, type)) {
            return this.createAdapter(Double.class, DoubleTag.class, (byte)6, DoubleTag::valueOf, DoubleTag::value);
        }
        if (Objects.equals(String.class, type)) {
            return this.createAdapter(String.class, StringTag.class, (byte)8, StringTag::valueOf, StringTag::value);
        }
        if (Objects.equals(byte[].class, type)) {
            return this.createAdapter(byte[].class, ByteArrayTag.class, (byte)7, array -> new ByteArrayTag(Arrays.copyOf(array, array.length)), n -> Arrays.copyOf(n.getAsByteArray(), n.size()));
        }
        if (Objects.equals(int[].class, type)) {
            return this.createAdapter(int[].class, IntArrayTag.class, (byte)11, array -> new IntArrayTag(Arrays.copyOf(array, array.length)), n -> Arrays.copyOf(n.getAsIntArray(), n.size()));
        }
        if (Objects.equals(long[].class, type)) {
            return this.createAdapter(long[].class, LongArrayTag.class, (byte)12, array -> new LongArrayTag(Arrays.copyOf(array, array.length)), n -> Arrays.copyOf(n.getAsLongArray(), n.size()));
        }
        if (Objects.equals(PersistentDataContainer[].class, type)) {
            return this.createAdapter(PersistentDataContainer[].class, ListTag.class, (byte)9, containerArray -> {
                final ListTag list = new ListTag();
                int i = 0;
                for (int length = containerArray.length; i < length; ++i) {
                    final PersistentDataContainer persistentDataContainer = containerArray[i];
                    ((AbstractList<CompoundTag>)list).add(((CraftPersistentDataContainer)persistentDataContainer).toTagCompound());
                }
                return list;
            }, tag -> {
                final PersistentDataContainer[] containerArray2 = new CraftPersistentDataContainer[tag.size()];
                for (int j = 0; j < tag.size(); ++j) {
                    final CraftPersistentDataContainer container = new CraftPersistentDataContainer(this);
                    final CompoundTag compound = tag.getCompoundOrEmpty(j);
                    compound.keySet().iterator();
                    final Iterator iterator;
                    while (iterator.hasNext()) {
                        final String key = iterator.next();
                        container.put(key, compound.get(key));
                    }
                    containerArray2[j] = container;
                }
                return containerArray2;
            });
        }
        if (Objects.equals(PersistentDataContainer.class, type)) {
            return this.createAdapter(CraftPersistentDataContainer.class, CompoundTag.class, (byte)10, CraftPersistentDataContainer::toTagCompound, tag -> {
                final CraftPersistentDataContainer container2 = new CraftPersistentDataContainer(this);
                tag.keySet().iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final String key2 = iterator2.next();
                    container2.put(key2, tag.get(key2));
                }
                return container2;
            });
        }
        if (Objects.equals(List.class, type)) {
            return this.createAdapter(List.class, ListTag.class, (byte)9, this::constructList, this::extractList, this::matchesListTag);
        }
        throw new IllegalArgumentException("Could not find a valid TagAdapter implementation for the requested type " + type.getSimpleName());
    }
    
    private <T, Z extends Tag> TagAdapter<T, Z> createAdapter(final Class<T> primitiveType, final Class<Z> tagType, final byte nmsTypeByte, final Function<T, Z> builder, final Function<Z, T> extractor) {
        return this.createAdapter(primitiveType, tagType, nmsTypeByte, (type, t) -> builder.apply(t), (type, z) -> extractor.apply(z), (type, t) -> tagType.isInstance(t));
    }
    
    private <T, Z extends Tag> TagAdapter<T, Z> createAdapter(final Class<T> primitiveType, final Class<Z> tagType, final byte nmsTypeByte, final BiFunction<PersistentDataType<T, ?>, T, Z> builder, final BiFunction<PersistentDataType<T, ?>, Z, T> extractor, final BiPredicate<PersistentDataType<T, ?>, Tag> matcher) {
        return new TagAdapter<T, Z>(primitiveType, tagType, nmsTypeByte, builder, extractor, matcher);
    }
    
    public <T> Tag wrap(final PersistentDataType<T, ?> type, final T value) {
        return this.getOrCreateAdapter(type).build(type, value);
    }
    
    public <T> boolean isInstanceOf(final PersistentDataType<T, ?> type, final Tag base) {
        return this.getOrCreateAdapter(type).isInstance(type, base);
    }
    
    @NotNull
    private <T, Z extends Tag> TagAdapter<T, Z> getOrCreateAdapter(@NotNull final PersistentDataType<T, ?> type) {
        return this.adapters.computeIfAbsent(type.getPrimitiveType(), this.CREATE_ADAPTER);
    }
    
    public <T, Z extends Tag> T extract(final PersistentDataType<T, ?> type, final Tag tag) throws ClassCastException, IllegalArgumentException {
        final Class<T> primitiveType = type.getPrimitiveType();
        final TagAdapter<T, Z> adapter = this.getOrCreateAdapter(type);
        Preconditions.checkArgument(adapter.isInstance(type, tag), "The found tag instance (%s) cannot store %s", tag.getClass().getSimpleName(), primitiveType.getSimpleName());
        final Object foundValue = adapter.extract(type, tag);
        Preconditions.checkArgument(primitiveType.isInstance(foundValue), "The found object is of the type %s. Expected type %s", foundValue.getClass().getSimpleName(), primitiveType.getSimpleName());
        return primitiveType.cast(foundValue);
    }
    
    private <P, T extends List<P>> ListTag constructList(@NotNull final PersistentDataType<T, ?> type, @NotNull final List<P> list) {
        Preconditions.checkArgument(type instanceof ListPersistentDataType, "The passed list cannot be written to the PDC with a %s (expected a list data type)", type.getClass().getSimpleName());
        final ListPersistentDataType<P, ?> listPersistentDataType = (ListPersistentDataType)type;
        final List<Tag> values = (List<Tag>)Lists.newArrayListWithCapacity(list.size());
        for (final P primitiveValue : list) {
            values.add(this.wrap(listPersistentDataType.elementType(), primitiveValue));
        }
        return new ListTag(values);
    }
    
    private <P> List<P> extractList(@NotNull final PersistentDataType<P, ?> type, @NotNull final ListTag listTag) {
        Preconditions.checkArgument(type instanceof ListPersistentDataType, "The found list tag cannot be read with a %s (expected a list data type)", type.getClass().getSimpleName());
        final ListPersistentDataType<P, ?> listPersistentDataType = (ListPersistentDataType)type;
        final List<P> output = new ObjectArrayList<P>(listTag.size());
        for (final Tag tag : listTag) {
            output.add(this.extract(listPersistentDataType.elementType(), tag));
        }
        return output;
    }
    
    private boolean matchesListTag(final PersistentDataType<List, ?> type, final Tag tag) {
        if (!(type instanceof ListPersistentDataType)) {
            return false;
        }
        final ListPersistentDataType listPersistentDataType = (ListPersistentDataType)type;
        if (tag instanceof final ListTag listTag) {
            final byte elementType = listTag.identifyRawElementType();
            final TagAdapter elementAdapter = this.getOrCreateAdapter(listPersistentDataType.elementType());
            return elementAdapter.nmsTypeByte() == elementType || elementType == 0;
        }
        return false;
    }
    
    record TagAdapter<P, T extends Tag>(Class<P> primitiveType, Class<T> tagType, byte nmsTypeByte, BiFunction<PersistentDataType<P, ?>, P, T> builder, BiFunction<PersistentDataType<P, ?>, T, P> extractor, BiPredicate<PersistentDataType<P, ?>, Tag> matcher) {
        private P extract(final PersistentDataType<P, ?> dataType, final Tag base) {
            Preconditions.checkArgument(this.tagType.isInstance(base), "The provided Tag was of the type %s. Expected type %s", base.getClass().getSimpleName(), this.tagType.getSimpleName());
            return this.extractor.apply(dataType, this.tagType.cast(base));
        }
        
        private T build(final PersistentDataType<P, ?> dataType, final Object value) {
            Preconditions.checkArgument(this.primitiveType.isInstance(value), "The provided value was of the type %s. Expected type %s", value.getClass().getSimpleName(), this.primitiveType.getSimpleName());
            return this.builder.apply(dataType, this.primitiveType.cast(value));
        }
        
        private boolean isInstance(final PersistentDataType<P, ?> persistentDataType, final Tag base) {
            return this.matcher.test(persistentDataType, base);
        }
    }
}
