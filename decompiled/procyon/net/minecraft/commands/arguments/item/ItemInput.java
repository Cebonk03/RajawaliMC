// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.item;

import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.nbt.Tag;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.core.component.TypedDataComponent;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.HolderLookup;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;

public class ItemInput
{
    private static final Dynamic2CommandExceptionType ERROR_STACK_TOO_BIG;
    private final Holder<Item> item;
    private final DataComponentPatch components;
    
    public ItemInput(final Holder<Item> item, final DataComponentPatch components) {
        this.item = item;
        this.components = components;
    }
    
    public Item getItem() {
        return this.item.value();
    }
    
    public ItemStack createItemStack(final int count, final boolean allowOversizedStacks) throws CommandSyntaxException {
        final ItemStack itemStack = new ItemStack(this.item, count);
        itemStack.applyComponents(this.components);
        if (allowOversizedStacks && count > itemStack.getMaxStackSize()) {
            throw ItemInput.ERROR_STACK_TOO_BIG.create(this.getItemName(), itemStack.getMaxStackSize());
        }
        return itemStack;
    }
    
    public String serialize(final HolderLookup.Provider levelRegistry) {
        final StringBuilder stringBuilder = new StringBuilder(this.getItemName());
        final String string = this.serializeComponents(levelRegistry);
        if (!string.isEmpty()) {
            stringBuilder.append('[');
            stringBuilder.append(string);
            stringBuilder.append(']');
        }
        return stringBuilder.toString();
    }
    
    private String serializeComponents(final HolderLookup.Provider levelRegistries) {
        final DynamicOps<Tag> dynamicOps = (DynamicOps<Tag>)levelRegistries.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE);
        return this.components.entrySet().stream().flatMap(entry -> {
            final DataComponentType<?> dataComponentType = entry.getKey();
            final Identifier key = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(dataComponentType);
            if (key == null) {
                return Stream.empty();
            }
            else {
                final Optional<?> optional = entry.getValue();
                if (optional.isPresent()) {
                    final TypedDataComponent<?> typedDataComponent = TypedDataComponent.createUnchecked(dataComponentType, optional.get());
                    return typedDataComponent.encodeValue((DynamicOps<Object>)dynamicOps).result().stream().map(tag -> key.toString() + "=" + String.valueOf(tag));
                }
                else {
                    return Stream.of("!" + key.toString());
                }
            }
        }).collect((Collector<? super Object, ?, String>)Collectors.joining(String.valueOf(',')));
    }
    
    private String getItemName() {
        return this.item.unwrapKey().map((Function<? super ResourceKey<Item>, ?>)ResourceKey::identifier).orElseGet(() -> "unknown[" + String.valueOf(this.item)).toString();
    }
    
    static {
        ERROR_STACK_TOO_BIG = new Dynamic2CommandExceptionType((item, quantity) -> Component.translatableEscape("arguments.item.overstacked", item, quantity));
    }
}
