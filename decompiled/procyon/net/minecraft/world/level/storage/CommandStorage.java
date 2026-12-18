// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import java.util.HashMap;
import java.util.Map;

public class CommandStorage
{
    private static final String ID_PREFIX = "command_storage_";
    private final Map<String, Container> namespaces;
    private final DimensionDataStorage storage;
    
    public CommandStorage(final DimensionDataStorage storage) {
        this.namespaces = new HashMap<String, Container>();
        this.storage = storage;
    }
    
    public CompoundTag get(final Identifier id) {
        final Container container = this.getContainer(id.getNamespace());
        return (container != null) ? container.get(id.getPath()) : new CompoundTag();
    }
    
    private Container getContainer(final String namespace) {
        final Container container = this.namespaces.get(namespace);
        if (container != null) {
            return container;
        }
        final Container container2 = this.storage.get(Container.type(namespace));
        if (container2 != null) {
            this.namespaces.put(namespace, container2);
        }
        return container2;
    }
    
    private Container getOrCreateContainer(final String namespace) {
        final Container container = this.namespaces.get(namespace);
        if (container != null) {
            return container;
        }
        final Container container2 = this.storage.computeIfAbsent(Container.type(namespace));
        this.namespaces.put(namespace, container2);
        return container2;
    }
    
    public void set(final Identifier id, final CompoundTag tag) {
        this.getOrCreateContainer(id.getNamespace()).put(id.getPath(), tag);
    }
    
    public Stream<Identifier> keys() {
        return this.namespaces.entrySet().stream().flatMap(entry -> entry.getValue().getKeys(entry.getKey()));
    }
    
    static String createId(final String namespace) {
        return "command_storage_" + namespace;
    }
    
    static class Container extends SavedData
    {
        public static final Codec<Container> CODEC;
        private final Map<String, CompoundTag> storage;
        
        private Container(final Map<String, CompoundTag> storage) {
            this.storage = new HashMap<String, CompoundTag>(storage);
        }
        
        private Container() {
            this(new HashMap<String, CompoundTag>());
        }
        
        public static SavedDataType<Container> type(final String namespace) {
            return new SavedDataType<Container>(CommandStorage.createId(namespace), Container::new, Container.CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
        }
        
        public CompoundTag get(final String id) {
            final CompoundTag compoundTag = this.storage.get(id);
            return (compoundTag != null) ? compoundTag : new CompoundTag();
        }
        
        public void put(final String id, final CompoundTag tag) {
            if (tag.isEmpty()) {
                this.storage.remove(id);
            }
            else {
                this.storage.put(id, tag);
            }
            this.setDirty();
        }
        
        public Stream<Identifier> getKeys(final String namespace) {
            return this.storage.keySet().stream().map(string -> Identifier.fromNamespaceAndPath(namespace, string));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.unboundedMap(ExtraCodecs.RESOURCE_PATH_CODEC, CompoundTag.CODEC).fieldOf("contents").forGetter(container -> container.storage)).apply(instance, Container::new));
        }
    }
}
