// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperItemContainerContents(net.minecraft.world.item.component.ItemContainerContents impl) implements ItemContainerContents, Handleable<net.minecraft.world.item.component.ItemContainerContents> {
    @Override
    public net.minecraft.world.item.component.ItemContainerContents getHandle() {
        return this.impl;
    }
    
    @Override
    public List<ItemStack> contents() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.items, (Function<? super Object, ? extends ItemStack>)CraftItemStack::asBukkitCopy);
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<net.minecraft.world.item.ItemStack> items;
        
        BuilderImpl() {
            this.items = new ObjectArrayList<net.minecraft.world.item.ItemStack>();
        }
        
        @Override
        public Builder add(final ItemStack stack) {
            Preconditions.checkArgument(stack != null, (Object)"Item cannot be null");
            Preconditions.checkArgument(this.items.size() + 1 <= 256, "Cannot have more than %s items, had %s", 256, this.items.size() + 1);
            this.items.add(CraftItemStack.asNMSCopy(stack));
            return this;
        }
        
        @Override
        public Builder addAll(final List<ItemStack> stacks) {
            Preconditions.checkArgument(this.items.size() + stacks.size() <= 256, "Cannot have more than %s items, had %s", 256, this.items.size() + stacks.size());
            MCUtil.addAndConvert(this.items, (Collection<ItemStack>)stacks, stack -> {
                Preconditions.checkArgument(stack != null, (Object)"Cannot pass null item!");
                return CraftItemStack.asNMSCopy(stack);
            });
            return this;
        }
        
        @Override
        public ItemContainerContents build() {
            if (this.items.isEmpty()) {
                return new PaperItemContainerContents(net.minecraft.world.item.component.ItemContainerContents.EMPTY);
            }
            return new PaperItemContainerContents(net.minecraft.world.item.component.ItemContainerContents.fromItems(this.items));
        }
    }
}
