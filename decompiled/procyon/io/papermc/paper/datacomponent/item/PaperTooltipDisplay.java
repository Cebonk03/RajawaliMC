// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.SequencedSet;
import java.util.Collection;
import java.util.Arrays;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import java.util.function.Function;
import io.papermc.paper.datacomponent.PaperDataComponentType;
import io.papermc.paper.datacomponent.DataComponentType;
import java.util.Set;
import org.bukkit.craftbukkit.util.Handleable;

record PaperTooltipDisplay(net.minecraft.world.item.component.TooltipDisplay impl) implements TooltipDisplay, Handleable<net.minecraft.world.item.component.TooltipDisplay> {
    @Override
    public net.minecraft.world.item.component.TooltipDisplay getHandle() {
        return this.impl;
    }
    
    @Override
    public boolean hideTooltip() {
        return this.impl.hideTooltip();
    }
    
    @Override
    public Set<DataComponentType> hiddenComponents() {
        return this.impl.hiddenComponents().stream().map((Function<? super Object, ?>)PaperDataComponentType::minecraftToBukkit).collect((Collector<? super Object, ?, Set<DataComponentType>>)Collectors.toCollection((Supplier<R>)ReferenceLinkedOpenHashSet::new));
    }
    
    static final class BuilderImpl implements Builder
    {
        private final Set<DataComponentType> hiddenComponents;
        private boolean hideTooltip;
        
        BuilderImpl() {
            this.hiddenComponents = new ReferenceLinkedOpenHashSet<DataComponentType>();
        }
        
        @Override
        public Builder hideTooltip(final boolean hide) {
            this.hideTooltip = hide;
            return this;
        }
        
        @Override
        public Builder addHiddenComponents(final DataComponentType... components) {
            this.hiddenComponents.addAll(Arrays.asList(components));
            return this;
        }
        
        @Override
        public Builder hiddenComponents(final Set<DataComponentType> components) {
            this.hiddenComponents.addAll(components);
            return this;
        }
        
        @Override
        public TooltipDisplay build() {
            return new PaperTooltipDisplay(new net.minecraft.world.item.component.TooltipDisplay(this.hideTooltip, this.hiddenComponents.stream().map((Function<? super Object, ?>)PaperDataComponentType::bukkitToMinecraft).collect((Collector<? super Object, ?, SequencedSet<net.minecraft.core.component.DataComponentType<?>>>)Collectors.toCollection((Supplier<R>)ReferenceLinkedOpenHashSet::new))));
        }
    }
}
