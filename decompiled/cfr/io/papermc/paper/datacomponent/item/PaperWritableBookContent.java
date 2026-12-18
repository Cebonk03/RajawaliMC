/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.WritableBookContent;
import io.papermc.paper.text.Filtered;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.network.Filterable;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperWritableBookContent(net.minecraft.world.item.component.WritableBookContent impl) implements WritableBookContent,
Handleable<net.minecraft.world.item.component.WritableBookContent>
{
    private static transient /* synthetic */ String MrXznFqBLi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.WritableBookContent getHandle() {
        return this.impl;
    }

    @Override
    public @Unmodifiable List<Filtered<String>> pages() {
        return MCUtil.transformUnmodifiable(this.impl.pages(), input -> Filtered.of((String)input.raw(), input.filtered().orElse(null)));
    }

    static final class BuilderImpl
    implements WritableBookContent.Builder {
        private final List<Filterable<String>> pages = new ObjectArrayList<Filterable<String>>();
        private static transient /* synthetic */ String IujOGYJCJs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        private static void validatePageLength(String page) {
            Preconditions.checkArgument(page.length() <= 1024, "Cannot have page length more than %s, had %s", 1024, page.length());
        }

        private static void validatePageCount(int current, int add) {
            int newSize = current + add;
            Preconditions.checkArgument(newSize <= 100, "Cannot have more than %s pages, had %s", 100, newSize);
        }

        @Override
        public WritableBookContent.Builder addPage(String page) {
            BuilderImpl.validatePageLength(page);
            BuilderImpl.validatePageCount(this.pages.size(), 1);
            this.pages.add(Filterable.passThrough(page));
            return this;
        }

        @Override
        public WritableBookContent.Builder addPages(List<String> pages) {
            BuilderImpl.validatePageCount(this.pages.size(), pages.size());
            for (String page : pages) {
                BuilderImpl.validatePageLength(page);
                this.pages.add(Filterable.passThrough(page));
            }
            return this;
        }

        @Override
        public WritableBookContent.Builder addFilteredPage(Filtered<String> page) {
            BuilderImpl.validatePageLength(page.raw());
            if (page.filtered() != null) {
                BuilderImpl.validatePageLength(page.filtered());
            }
            BuilderImpl.validatePageCount(this.pages.size(), 1);
            this.pages.add(new Filterable<String>(page.raw(), Optional.ofNullable(page.filtered())));
            return this;
        }

        @Override
        public WritableBookContent.Builder addFilteredPages(List<Filtered<String>> pages) {
            BuilderImpl.validatePageCount(this.pages.size(), pages.size());
            for (Filtered<String> page : pages) {
                BuilderImpl.validatePageLength(page.raw());
                if (page.filtered() != null) {
                    BuilderImpl.validatePageLength(page.filtered());
                }
                this.pages.add(new Filterable<String>(page.raw(), Optional.ofNullable(page.filtered())));
            }
            return this;
        }

        @Override
        public WritableBookContent build() {
            if (this.pages.isEmpty()) {
                return new PaperWritableBookContent(net.minecraft.world.item.component.WritableBookContent.EMPTY);
            }
            return new PaperWritableBookContent(new net.minecraft.world.item.component.WritableBookContent(new ObjectArrayList<Filterable<String>>(this.pages)));
        }
    }
}

