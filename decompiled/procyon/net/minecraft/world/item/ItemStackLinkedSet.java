// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenCustomHashSet;
import java.util.Set;
import it.unimi.dsi.fastutil.Hash;

public class ItemStackLinkedSet
{
    public static final Hash.Strategy<? super ItemStack> TYPE_AND_TAG;
    
    public static Set<ItemStack> createTypeAndComponentsSet() {
        return new ObjectLinkedOpenCustomHashSet<ItemStack>(ItemStackLinkedSet.TYPE_AND_TAG);
    }
    
    static {
        TYPE_AND_TAG = new Hash.Strategy<ItemStack>() {
            @Override
            public int hashCode(final ItemStack stack) {
                return ItemStack.hashItemAndComponents(stack);
            }
            
            @Override
            public boolean equals(final ItemStack first, final ItemStack second) {
                return first == second || (first != null && second != null && first.isEmpty() == second.isEmpty() && ItemStack.isSameItemSameComponents(first, second));
            }
        };
    }
}
