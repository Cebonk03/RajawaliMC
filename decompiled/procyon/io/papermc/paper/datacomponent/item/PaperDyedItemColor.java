// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.bukkit.Color;
import org.bukkit.craftbukkit.util.Handleable;

record PaperDyedItemColor(net.minecraft.world.item.component.DyedItemColor impl) implements DyedItemColor, Handleable<net.minecraft.world.item.component.DyedItemColor> {
    @Override
    public net.minecraft.world.item.component.DyedItemColor getHandle() {
        return this.impl;
    }
    
    @Override
    public Color color() {
        return Color.fromRGB(this.impl.rgb() & 0xFFFFFF);
    }
    
    static final class BuilderImpl implements Builder
    {
        private Color color;
        
        BuilderImpl() {
            this.color = Color.WHITE;
        }
        
        @Override
        public Builder color(final Color color) {
            this.color = color;
            return this;
        }
        
        @Override
        public DyedItemColor build() {
            return new PaperDyedItemColor(new net.minecraft.world.item.component.DyedItemColor(this.color.asRGB()));
        }
    }
}
