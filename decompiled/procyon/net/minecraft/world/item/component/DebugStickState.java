// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Util;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Holder;
import java.util.Map;

record DebugStickState(Map<Holder<Block>, Property<?>> properties) {
    public static final DebugStickState EMPTY;
    public static final Codec<DebugStickState> CODEC;
    
    public DebugStickState withProperty(final Holder<Block> block, final Property<?> property) {
        return new DebugStickState(Util.copyAndPut(this.properties, block, property));
    }
    
    static {
        EMPTY = new DebugStickState(Map.of());
        CODEC = Codec.dispatchedMap(BuiltInRegistries.BLOCK.holderByNameCodec(), block -> Codec.STRING.comapFlatMap(string -> {
            final Property<?> property = block.value().getStateDefinition().getProperty(string);
            return (property != null) ? DataResult.success(property) : DataResult.error(() -> "No property on " + block.getRegisteredName() + " with name: " + string);
        }, (Function<? super Object, ?>)Property::getName)).xmap((Function<? super Map<Holder<Object>, Object>, ? extends DebugStickState>)DebugStickState::new, (Function<? super DebugStickState, ? extends Map<Holder<Object>, Object>>)DebugStickState::properties);
    }
}
