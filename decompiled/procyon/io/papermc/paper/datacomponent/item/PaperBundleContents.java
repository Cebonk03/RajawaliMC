// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import java.util.function.Consumer;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperBundleContents(net.minecraft.world.item.component.BundleContents impl) implements BundleContents, Handleable<net.minecraft.world.item.component.BundleContents> {
    @Override
    public net.minecraft.world.item.component.BundleContents getHandle() {
        return this.impl;
    }
    
    @Override
    public List<ItemStack> contents() {
        return MCUtil.transformUnmodifiable((List<?>)(List)this.impl.items(), (Function<? super Object, ? extends ItemStack>)CraftItemStack::asBukkitCopy);
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<net.minecraft.world.item.ItemStack> items;
        
        BuilderImpl() {
            this.items = new ObjectArrayList<net.minecraft.world.item.ItemStack>();
        }
        
        @Override
        public Builder add(final ItemStack stack) {
            Preconditions.checkArgument(stack != null, (Object)"stack cannot be null");
            Preconditions.checkArgument(!stack.isEmpty(), (Object)"stack cannot be empty");
            this.items.add(CraftItemStack.asNMSCopy(stack));
            return this;
        }
        
        @Override
        public Builder addAll(final List<ItemStack> stacks) {
            stacks.forEach(this::add);
            return this;
        }
        
        @Override
        public BundleContents build() {
            if (this.items.isEmpty()) {
                return new PaperBundleContents(net.minecraft.world.item.component.BundleContents.EMPTY);
            }
            return new PaperBundleContents(new net.minecraft.world.item.component.BundleContents(new ObjectArrayList<net.minecraft.world.item.ItemStack>(this.items)));
        }
    }
}
