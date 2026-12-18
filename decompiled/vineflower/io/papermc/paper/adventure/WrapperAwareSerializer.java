package io.papermc.paper.adventure;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Pair;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryOps;

public final class WrapperAwareSerializer implements ComponentSerializer<Component, Component, net.minecraft.network.chat.Component> {
   private final Supplier<RegistryOps<Object>> javaOps;

   public WrapperAwareSerializer(Supplier<RegistryOps<Object>> javaOps) {
      this.javaOps = Suppliers.memoize(javaOps::get);
   }

   public Component deserialize(net.minecraft.network.chat.Component input) {
      if (input instanceof AdventureComponent) {
         return ((AdventureComponent)input).adventure;
      }

      RegistryOps<Object> ops = this.javaOps.get();
      Object obj = ComponentSerialization.CODEC
         .encodeStart(ops, input)
         .getOrThrow(s -> new RuntimeException("Failed to encode Minecraft Component: " + input + "; " + s));
      Pair<Component, Object> converted = AdventureCodecs.COMPONENT_CODEC
         .decode(ops, obj)
         .getOrThrow(s -> new RuntimeException("Failed to decode to adventure Component: " + obj + "; " + s));
      return converted.getFirst();
   }

   public net.minecraft.network.chat.Component serialize(Component component) {
      RegistryOps<Object> ops = this.javaOps.get();
      Object obj = AdventureCodecs.COMPONENT_CODEC
         .encodeStart(ops, component)
         .getOrThrow(s -> new RuntimeException("Failed to encode adventure Component: " + component + "; " + s));
      Pair<net.minecraft.network.chat.Component, Object> converted = ComponentSerialization.CODEC
         .decode(ops, obj)
         .getOrThrow(s -> new RuntimeException("Failed to decode to Minecraft Component: " + obj + "; " + s));
      return converted.getFirst();
   }
}
