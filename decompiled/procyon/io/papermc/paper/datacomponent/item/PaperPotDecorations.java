// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Optional;
import net.minecraft.world.item.Item;
import java.util.function.Function;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.inventory.ItemType;
import org.bukkit.craftbukkit.util.Handleable;

record PaperPotDecorations(net.minecraft.world.level.block.entity.PotDecorations impl) implements PotDecorations, Handleable<net.minecraft.world.level.block.entity.PotDecorations> {
    @Override
    public ItemType back() {
        return this.impl.back().map((Function<? super Item, ? extends ItemType>)CraftItemType::minecraftToBukkitNew).orElse(null);
    }
    
    @Override
    public ItemType left() {
        return this.impl.left().map((Function<? super Item, ? extends ItemType>)CraftItemType::minecraftToBukkitNew).orElse(null);
    }
    
    @Override
    public ItemType right() {
        return this.impl.right().map((Function<? super Item, ? extends ItemType>)CraftItemType::minecraftToBukkitNew).orElse(null);
    }
    
    @Override
    public ItemType front() {
        return this.impl.front().map((Function<? super Item, ? extends ItemType>)CraftItemType::minecraftToBukkitNew).orElse(null);
    }
    
    @Override
    public net.minecraft.world.level.block.entity.PotDecorations getHandle() {
        return this.impl;
    }
    
    static final class BuilderImpl implements Builder
    {
        private ItemType back;
        private ItemType left;
        private ItemType right;
        private ItemType front;
        
        @Override
        public Builder back(final ItemType back) {
            this.back = back;
            return this;
        }
        
        @Override
        public Builder left(final ItemType left) {
            this.left = left;
            return this;
        }
        
        @Override
        public Builder right(final ItemType right) {
            this.right = right;
            return this;
        }
        
        @Override
        public Builder front(final ItemType front) {
            this.front = front;
            return this;
        }
        
        @Override
        public PotDecorations build() {
            if (this.back == null && this.left == null && this.right == null && this.front == null) {
                return new PaperPotDecorations(net.minecraft.world.level.block.entity.PotDecorations.EMPTY);
            }
            return new PaperPotDecorations(new net.minecraft.world.level.block.entity.PotDecorations(Optional.ofNullable(this.back).map((Function<? super ItemType, ? extends Item>)CraftItemType::bukkitToMinecraftNew), Optional.ofNullable(this.left).map((Function<? super ItemType, ? extends Item>)CraftItemType::bukkitToMinecraftNew), Optional.ofNullable(this.right).map((Function<? super ItemType, ? extends Item>)CraftItemType::bukkitToMinecraftNew), Optional.ofNullable(this.front).map((Function<? super ItemType, ? extends Item>)CraftItemType::bukkitToMinecraftNew)));
        }
    }
}
