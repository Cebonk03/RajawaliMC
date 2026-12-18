// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.function.Consumer;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperChargedProjectiles(net.minecraft.world.item.component.ChargedProjectiles impl) implements ChargedProjectiles, Handleable<net.minecraft.world.item.component.ChargedProjectiles> {
    @Override
    public net.minecraft.world.item.component.ChargedProjectiles getHandle() {
        return this.impl;
    }
    
    @Override
    public List<ItemStack> projectiles() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.getItems(), (Function<? super Object, ? extends ItemStack>)CraftItemStack::asCraftMirror);
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<net.minecraft.world.item.ItemStack> items;
        
        BuilderImpl() {
            this.items = new ArrayList<net.minecraft.world.item.ItemStack>();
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
        public ChargedProjectiles build() {
            if (this.items.isEmpty()) {
                return new PaperChargedProjectiles(net.minecraft.world.item.component.ChargedProjectiles.EMPTY);
            }
            return new PaperChargedProjectiles(net.minecraft.world.item.component.ChargedProjectiles.of(this.items));
        }
    }
}
