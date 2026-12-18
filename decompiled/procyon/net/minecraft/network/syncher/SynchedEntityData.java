// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.syncher;

import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.mojang.logging.LogUtils;
import java.util.Locale;
import java.util.Objects;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.ObjectUtils;
import net.minecraft.util.ClassTreeIdRegistry;
import org.slf4j.Logger;

public class SynchedEntityData
{
    private static final Logger LOGGER;
    private static final int MAX_ID_VALUE = 254;
    static final ClassTreeIdRegistry ID_REGISTRY;
    private final SyncedDataHolder entity;
    private final DataItem<?>[] itemsById;
    private boolean isDirty;
    
    SynchedEntityData(final SyncedDataHolder entity, final DataItem<?>[] itemsById) {
        this.entity = entity;
        this.itemsById = itemsById;
    }
    
    public static <T> EntityDataAccessor<T> defineId(final Class<? extends SyncedDataHolder> clazz, final EntityDataSerializer<T> serializer) {
        if (SynchedEntityData.LOGGER.isDebugEnabled()) {
            try {
                final Class<?> clazz2 = Class.forName(Thread.currentThread().getStackTrace()[2].getClassName());
                if (!clazz2.equals(clazz)) {
                    SynchedEntityData.LOGGER.debug("defineId called for: {} from {}", clazz, clazz2, new RuntimeException());
                }
            }
            catch (final ClassNotFoundException ex) {}
        }
        final int i = SynchedEntityData.ID_REGISTRY.define(clazz);
        if (i > 254) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is 254)");
        }
        return serializer.createAccessor(i);
    }
    
    public <T> DataItem<T> getItem(final EntityDataAccessor<T> key) {
        return (DataItem<T>)this.itemsById[key.id()];
    }
    
    public <T> T get(final EntityDataAccessor<T> key) {
        return this.getItem(key).getValue();
    }
    
    public <T> void set(final EntityDataAccessor<T> key, final T value) {
        this.set(key, value, false);
    }
    
    public <T> void set(final EntityDataAccessor<T> key, final T value, final boolean force) {
        final DataItem<T> item = this.getItem(key);
        if (force || ObjectUtils.notEqual((Object)value, (Object)item.getValue())) {
            item.setValue(value);
            this.entity.onSyncedDataUpdated(key);
            item.setDirty(true);
            this.isDirty = true;
        }
    }
    
    public <T> void markDirty(final EntityDataAccessor<T> entityDataAccessor) {
        this.getItem(entityDataAccessor).setDirty(true);
        this.isDirty = true;
    }
    
    public boolean isDirty() {
        return this.isDirty;
    }
    
    public List<DataValue<?>> packDirty() {
        if (!this.isDirty) {
            return null;
        }
        this.isDirty = false;
        final List<DataValue<?>> list = new ArrayList<DataValue<?>>();
        for (final DataItem<?> dataItem : this.itemsById) {
            if (dataItem.isDirty()) {
                dataItem.setDirty(false);
                list.add(dataItem.value());
            }
        }
        return list;
    }
    
    public List<DataValue<?>> getNonDefaultValues() {
        List<DataValue<?>> list = null;
        for (final DataItem<?> dataItem : this.itemsById) {
            if (!dataItem.isSetToDefault()) {
                if (list == null) {
                    list = new ArrayList<DataValue<?>>();
                }
                list.add(dataItem.value());
            }
        }
        return list;
    }
    
    public void assignValues(final List<DataValue<?>> entries) {
        for (final DataValue<?> dataValue : entries) {
            final DataItem<?> dataItem = this.itemsById[dataValue.id];
            this.assignValue(dataItem, dataValue);
            this.entity.onSyncedDataUpdated(dataItem.getAccessor());
        }
        this.entity.onSyncedDataUpdated(entries);
    }
    
    private <T> void assignValue(final DataItem<T> target, final DataValue<?> entry) {
        if (!Objects.equals(entry.serializer(), target.accessor.serializer())) {
            throw new IllegalStateException(String.format(Locale.ROOT, "Invalid entity data item type for field %d on entity %s: old=%s(%s), new=%s(%s)", target.accessor.id(), this.entity, target.value, target.value.getClass(), entry.value, entry.value.getClass()));
        }
        target.setValue((T)entry.value);
    }
    
    public List<DataValue<?>> packAll() {
        final List<DataValue<?>> list = new ArrayList<DataValue<?>>(this.itemsById.length);
        for (final DataItem<?> dataItem : this.itemsById) {
            list.add(dataItem.value());
        }
        return list;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ID_REGISTRY = new ClassTreeIdRegistry();
    }
    
    public static class Builder
    {
        private final SyncedDataHolder entity;
        private final DataItem<?>[] itemsById;
        
        public Builder(final SyncedDataHolder entity) {
            this.entity = entity;
            this.itemsById = new DataItem[SynchedEntityData.ID_REGISTRY.getCount(entity.getClass())];
        }
        
        public <T> Builder define(final EntityDataAccessor<T> accessor, final T value) {
            final int id = accessor.id();
            if (id > this.itemsById.length) {
                throw new IllegalArgumentException("Data value id is too big with " + id + "! (Max is " + this.itemsById.length);
            }
            if (this.itemsById[id] != null) {
                throw new IllegalArgumentException("Duplicate id value for " + id);
            }
            if (EntityDataSerializers.getSerializedId(accessor.serializer()) < 0) {
                throw new IllegalArgumentException("Unregistered serializer " + String.valueOf(accessor.serializer()) + " for " + id);
            }
            this.itemsById[accessor.id()] = new DataItem<Object>(accessor, value);
            return this;
        }
        
        public SynchedEntityData build() {
            for (int i = 0; i < this.itemsById.length; ++i) {
                if (this.itemsById[i] == null) {
                    throw new IllegalStateException("Entity " + String.valueOf(this.entity.getClass()) + " has not defined synched data value " + i);
                }
            }
            return new SynchedEntityData(this.entity, this.itemsById);
        }
    }
    
    public static class DataItem<T>
    {
        final EntityDataAccessor<T> accessor;
        T value;
        private final T initialValue;
        private boolean dirty;
        
        public DataItem(final EntityDataAccessor<T> accessor, final T value) {
            this.accessor = accessor;
            this.initialValue = value;
            this.value = value;
        }
        
        public EntityDataAccessor<T> getAccessor() {
            return this.accessor;
        }
        
        public void setValue(final T value) {
            this.value = value;
        }
        
        public T getValue() {
            return this.value;
        }
        
        public boolean isDirty() {
            return this.dirty;
        }
        
        public void setDirty(final boolean dirty) {
            this.dirty = dirty;
        }
        
        public boolean isSetToDefault() {
            return this.initialValue.equals(this.value);
        }
        
        public DataValue<T> value() {
            return DataValue.create(this.accessor, this.value);
        }
    }
    
    record DataValue<T>(int id, EntityDataSerializer<T> serializer, T value) {
        public static <T> DataValue<T> create(final EntityDataAccessor<T> dataAccessor, final T value) {
            final EntityDataSerializer<T> entityDataSerializer = dataAccessor.serializer();
            return new DataValue<T>(dataAccessor.id(), entityDataSerializer, entityDataSerializer.copy(value));
        }
        
        public void write(final RegistryFriendlyByteBuf buffer) {
            final int serializedId = EntityDataSerializers.getSerializedId(this.serializer);
            if (serializedId < 0) {
                throw new EncoderException("Unknown serializer type " + String.valueOf(this.serializer));
            }
            buffer.writeByte(this.id);
            buffer.writeVarInt(serializedId);
            this.serializer.codec().encode(buffer, this.value);
        }
        
        public static DataValue<?> read(final RegistryFriendlyByteBuf buffer, final int id) {
            final int varInt = buffer.readVarInt();
            final EntityDataSerializer<?> serializer = EntityDataSerializers.getSerializer(varInt);
            if (serializer == null) {
                throw new DecoderException("Unknown serializer type " + varInt);
            }
            return read(buffer, id, serializer);
        }
        
        private static <T> DataValue<T> read(final RegistryFriendlyByteBuf buffer, final int id, final EntityDataSerializer<T> serializer) {
            return new DataValue<T>(id, serializer, serializer.codec().decode(buffer));
        }
    }
}
