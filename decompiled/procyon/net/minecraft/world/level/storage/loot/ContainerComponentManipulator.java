// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.world.item.slot.SlotCollection;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentType;

public interface ContainerComponentManipulator<T>
{
    DataComponentType<T> type();
    
    T empty();
    
    T setContents(final T p0, final Stream<ItemStack> p1);
    
    Stream<ItemStack> getContents(final T p0);
    
    default void setContents(final ItemStack stack, final T contents, final Stream<ItemStack> items) {
        final T orDefault = stack.getOrDefault(this.type(), contents);
        final T object = this.setContents(orDefault, items);
        stack.set(this.type(), object);
    }
    
    default void setContents(final ItemStack stack, final Stream<ItemStack> items) {
        this.setContents(stack, this.empty(), items);
    }
    
    default void modifyItems(final ItemStack stack, final UnaryOperator<ItemStack> modifier) {
        final T object = stack.get(this.type());
        if (object != null) {
            final UnaryOperator<ItemStack> unaryOperator = (UnaryOperator<ItemStack>)(itemStack -> {
                if (itemStack.isEmpty()) {
                    return itemStack;
                }
                else {
                    final ItemStack itemStack2 = (ItemStack)modifier.apply(itemStack);
                    itemStack2.limitSize(itemStack2.getMaxStackSize());
                    return itemStack2;
                }
            });
            this.setContents(stack, this.getContents(object).map((Function<? super ItemStack, ? extends ItemStack>)unaryOperator));
        }
    }
    
    default SlotCollection getSlots(final ItemStack stack) {
        return () -> {
            final T object = stack.get(this.type());
            return (object != null) ? this.getContents(object).filter(itemStack -> !itemStack.isEmpty()) : Stream.empty();
        };
    }
}
