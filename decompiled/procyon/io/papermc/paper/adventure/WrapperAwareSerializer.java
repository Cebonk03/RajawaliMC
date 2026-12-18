// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DynamicOps;
import net.minecraft.network.chat.ComponentSerialization;
import com.google.common.base.Suppliers;
import java.util.Objects;
import net.minecraft.resources.RegistryOps;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.ComponentSerializer;

public final class WrapperAwareSerializer implements ComponentSerializer<Component, Component, net.minecraft.network.chat.Component>
{
    private final Supplier<RegistryOps<Object>> javaOps;
    
    public WrapperAwareSerializer(final Supplier<RegistryOps<Object>> javaOps) {
        Objects.requireNonNull(javaOps);
        this.javaOps = (Supplier<RegistryOps<Object>>)Suppliers.memoize(javaOps::get);
    }
    
    @Override
    public Component deserialize(final net.minecraft.network.chat.Component input) {
        if (input instanceof final AdventureComponent adventureComponent) {
            return adventureComponent.adventure;
        }
        final RegistryOps<Object> ops = this.javaOps.get();
        final Object obj = ComponentSerialization.CODEC.encodeStart(ops, input).getOrThrow(s -> new RuntimeException("Failed to encode Minecraft Component: " + String.valueOf(input) + "; " + s));
        final Pair<Component, Object> converted = (Pair<Component, Object>)AdventureCodecs.COMPONENT_CODEC.decode(ops, obj).getOrThrow(s -> new RuntimeException("Failed to decode to adventure Component: " + String.valueOf(obj) + "; " + s));
        return converted.getFirst();
    }
    
    @Override
    public net.minecraft.network.chat.Component serialize(final Component component) {
        final RegistryOps<Object> ops = this.javaOps.get();
        final Object obj = AdventureCodecs.COMPONENT_CODEC.encodeStart(ops, component).getOrThrow(s -> new RuntimeException("Failed to encode adventure Component: " + String.valueOf(component) + "; " + s));
        final Pair<net.minecraft.network.chat.Component, Object> converted = (Pair<net.minecraft.network.chat.Component, Object>)ComponentSerialization.CODEC.decode(ops, obj).getOrThrow(s -> new RuntimeException("Failed to decode to Minecraft Component: " + String.valueOf(obj) + "; " + s));
        return converted.getFirst();
    }
}
