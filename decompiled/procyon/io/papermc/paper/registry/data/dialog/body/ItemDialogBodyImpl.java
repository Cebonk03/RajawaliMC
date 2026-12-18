// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.body;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

record ItemDialogBodyImpl(ItemStack item, PlainMessageDialogBody description, boolean showDecorations, boolean showTooltip, int width, int height) implements ItemDialogBody {
    public static final class BuilderImpl implements Builder
    {
        private final ItemStack item;
        private PlainMessageDialogBody description;
        private boolean showDecorations;
        private boolean showTooltip;
        private int width;
        private int height;
        
        public BuilderImpl(final ItemStack item) {
            this.showDecorations = true;
            this.showTooltip = true;
            this.width = 16;
            this.height = 16;
            net.minecraft.world.item.ItemStack.validateStrict(CraftItemStack.unwrap(item)).getOrThrow();
            this.item = item;
        }
        
        @Override
        public Builder description(final PlainMessageDialogBody description) {
            this.description = description;
            return this;
        }
        
        @Override
        public Builder showDecorations(final boolean showDecorations) {
            this.showDecorations = showDecorations;
            return this;
        }
        
        @Override
        public Builder showTooltip(final boolean showTooltip) {
            this.showTooltip = showTooltip;
            return this;
        }
        
        @Override
        public Builder width(final int width) {
            Preconditions.checkArgument(width >= 1 && width <= 256, (Object)"Width must be between 1 and 256");
            this.width = width;
            return this;
        }
        
        @Override
        public Builder height(final int height) {
            Preconditions.checkArgument(height >= 1 && height <= 256, (Object)"Height must be between 1 and 256");
            this.height = height;
            return this;
        }
        
        @Override
        public ItemDialogBody build() {
            return new ItemDialogBodyImpl(this.item, this.description, this.showDecorations, this.showTooltip, this.width, this.height);
        }
    }
}
