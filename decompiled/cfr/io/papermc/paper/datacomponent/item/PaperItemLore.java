/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperItemLore(net.minecraft.world.item.component.ItemLore impl) implements ItemLore,
Handleable<net.minecraft.world.item.component.ItemLore>
{
    private static transient /* synthetic */ String SEOQeNMUuH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.ItemLore getHandle() {
        return this.impl;
    }

    @Override
    public @Unmodifiable List<Component> lines() {
        return MCUtil.transformUnmodifiable(this.impl.lines(), PaperAdventure::asAdventure);
    }

    @Override
    public @Unmodifiable List<Component> styledLines() {
        return MCUtil.transformUnmodifiable(this.impl.styledLines(), PaperAdventure::asAdventure);
    }

    static final class BuilderImpl
    implements ItemLore.Builder {
        private List<Component> lines = new ObjectArrayList<Component>();
        private static transient /* synthetic */ String skEowmZzKv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        private static void validateLineCount(int current, int add) {
            int newSize = current + add;
            Preconditions.checkArgument(newSize <= 256, "Cannot have more than %s lines, had %s", 256, newSize);
        }

        @Override
        public ItemLore.Builder lines(List<? extends ComponentLike> lines) {
            BuilderImpl.validateLineCount(0, lines.size());
            this.lines = new ArrayList<Component>(ComponentLike.asComponents(lines));
            return this;
        }

        @Override
        public ItemLore.Builder addLine(ComponentLike line) {
            BuilderImpl.validateLineCount(this.lines.size(), 1);
            this.lines.add(line.asComponent());
            return this;
        }

        @Override
        public ItemLore.Builder addLines(List<? extends ComponentLike> lines) {
            BuilderImpl.validateLineCount(this.lines.size(), lines.size());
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

