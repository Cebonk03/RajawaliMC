// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.NullOps;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.Holder;
import net.minecraft.util.Unit;
import java.util.function.Function;

record DataComponentAdapter<NMS, API>(Function<API, NMS> apiToVanilla, Function<NMS, API> vanillaToApi, boolean codecValidation) {
    static final Function<Void, Unit> API_TO_UNIT_CONVERTER;
    static final Function API_TO_UNIMPLEMENTED_CONVERTER;
    
    public boolean isValued() {
        return this.apiToVanilla != DataComponentAdapter.API_TO_UNIT_CONVERTER;
    }
    
    public boolean isUnimplemented() {
        return this.apiToVanilla == DataComponentAdapter.API_TO_UNIMPLEMENTED_CONVERTER;
    }
    
    public NMS toVanilla(final API value, final Holder<? extends DataComponentType<NMS>> type) {
        final NMS nms = this.apiToVanilla.apply(value);
        if (this.codecValidation && !((DataComponentType)type.value()).isTransient()) {
            ((DataComponentType)type.value()).codecOrThrow().encodeStart(CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NullOps.INSTANCE), nms).ifError(error -> {
                new IllegalArgumentException("Failed to encode data component %s (%s)".formatted(type.unwrapKey().orElseThrow(), error.message()));
                throw;
            });
        }
        return nms;
    }
    
    public API fromVanilla(final NMS value) {
        return this.vanillaToApi.apply(value);
    }
    
    static {
        API_TO_UNIT_CONVERTER = ($ -> Unit.INSTANCE);
        API_TO_UNIMPLEMENTED_CONVERTER = ($ -> {
            throw new UnsupportedOperationException("Cannot convert an API value to an unimplemented type");
        });
    }
}
