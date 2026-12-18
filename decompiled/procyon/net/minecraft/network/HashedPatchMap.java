// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import java.util.function.Function;
import java.util.HashSet;
import java.util.function.IntFunction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import java.util.HashMap;
import java.util.Iterator;
import net.minecraft.core.component.TypedDataComponent;
import java.util.IdentityHashMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.codec.StreamCodec;
import java.util.Set;
import net.minecraft.core.component.DataComponentType;
import java.util.Map;

record HashedPatchMap(Map<DataComponentType<?>, Integer> addedComponents, Set<DataComponentType<?>> removedComponents) {
    public static final StreamCodec<RegistryFriendlyByteBuf, HashedPatchMap> STREAM_CODEC;
    
    public static HashedPatchMap create(final DataComponentPatch patch, final HashGenerator hashGenerator) {
        final DataComponentPatch.SplitResult splitResult = patch.split();
        final Map<DataComponentType<?>, Integer> map = new IdentityHashMap<DataComponentType<?>, Integer>(splitResult.added().size());
        splitResult.added().forEach(typedDataComponent -> map.put(typedDataComponent.type(), ((Function<TypedDataComponent, Integer>)hashGenerator).apply(typedDataComponent)));
        return new HashedPatchMap(map, splitResult.removed());
    }
    
    public boolean matches(final DataComponentPatch patch, final HashGenerator hashGenerator) {
        final DataComponentPatch.SplitResult splitResult = patch.split();
        if (!splitResult.removed().equals(this.removedComponents)) {
            return false;
        }
        if (this.addedComponents.size() != splitResult.added().size()) {
            return false;
        }
        for (final TypedDataComponent<?> typedDataComponent : splitResult.added()) {
            final Integer integer = this.addedComponents.get(typedDataComponent.type());
            if (integer == null) {
                return false;
            }
            final Integer integer2 = hashGenerator.apply(typedDataComponent);
            if (!integer2.equals(integer)) {
                return false;
            }
        }
        return true;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map((IntFunction<? extends Map>)HashMap::new, (StreamCodec<? super RegistryFriendlyByteBuf, Object>)ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DATA_COMPONENT_TYPE), (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.INT, 256), HashedPatchMap::addedComponents, (StreamCodec<? super RegistryFriendlyByteBuf, Set>)ByteBufCodecs.collection((IntFunction<T2>)HashSet::new, (StreamCodec<? super RegistryFriendlyByteBuf, Object>)ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DATA_COMPONENT_TYPE), 256), HashedPatchMap::removedComponents, HashedPatchMap::new);
    }
    
    @FunctionalInterface
    public interface HashGenerator extends Function<TypedDataComponent<?>, Integer>
    {
    }
}
