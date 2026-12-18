// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import java.util.List;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;

public interface DisplayContentsFactory<T>
{
    public interface ForStacks<T> extends DisplayContentsFactory<T>
    {
        default T forStack(final Holder<Item> item) {
            return this.forStack(new ItemStack(item));
        }
        
        default T forStack(final Item item) {
            return this.forStack(new ItemStack(item));
        }
        
        T forStack(final ItemStack p0);
    }
    
    public interface ForRemainders<T> extends DisplayContentsFactory<T>
    {
        T addRemainder(final T p0, final List<T> p1);
    }
}
