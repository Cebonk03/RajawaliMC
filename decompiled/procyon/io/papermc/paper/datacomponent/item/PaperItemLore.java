// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import java.util.ArrayList;
import net.kyori.adventure.text.ComponentLike;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Function;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperItemLore(net.minecraft.world.item.component.ItemLore impl) implements ItemLore, Handleable<net.minecraft.world.item.component.ItemLore> {
    @Override
    public net.minecraft.world.item.component.ItemLore getHandle() {
        return this.impl;
    }
    
    @Override
    public List<Component> lines() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.lines(), (Function<? super Object, ? extends Component>)PaperAdventure::asAdventure);
    }
    
    @Override
    public List<Component> styledLines() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.styledLines(), (Function<? super Object, ? extends Component>)PaperAdventure::asAdventure);
    }
    
    static final class BuilderImpl implements Builder
    {
        private List<Component> lines;
        
        BuilderImpl() {
            this.lines = new ObjectArrayList<Component>();
        }
        
        private static void validateLineCount(final int current, final int add) {
            final int newSize = current + add;
            Preconditions.checkArgument(newSize <= 256, "Cannot have more than %s lines, had %s", 256, newSize);
        }
        
        @Override
        public Builder lines(final List<? extends ComponentLike> lines) {
            validateLineCount(0, lines.size());
            this.lines = new ArrayList<Component>(ComponentLike.asComponents(lines));
            return this;
        }
        
        @Override
        public Builder addLine(final ComponentLike line) {
            validateLineCount(this.lines.size(), 1);
            this.lines.add(line.asComponent());
            return this;
        }
        
        @Override
        public Builder addLines(final List<? extends ComponentLike> lines) {
            validateLineCount(this.lines.size(), lines.size());
            this.lines.addAll(ComponentLike.asComponents(lines));
            return this;
        }
        
        @Override
        public ItemLore build() {
            if (this.lines.isEmpty()) {
                return new PaperItemLore(net.minecraft.world.item.component.ItemLore.EMPTY);
            }
            return new PaperItemLore(new net.minecraft.world.item.component.ItemLore(PaperAdventure.asVanilla(this.lines)));
        }
    }
}
