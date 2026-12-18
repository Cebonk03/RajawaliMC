// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import java.util.Optional;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.network.Filterable;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.text.Filtered;
import java.util.List;
import org.bukkit.craftbukkit.util.Handleable;

record PaperWritableBookContent(net.minecraft.world.item.component.WritableBookContent impl) implements WritableBookContent, Handleable<net.minecraft.world.item.component.WritableBookContent> {
    @Override
    public net.minecraft.world.item.component.WritableBookContent getHandle() {
        return this.impl;
    }
    
    @Override
    public List<Filtered<String>> pages() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.pages(), input -> Filtered.of(input.raw(), (Object)input.filtered().orElse(null)));
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<Filterable<String>> pages;
        
        BuilderImpl() {
            this.pages = new ObjectArrayList<Filterable<String>>();
        }
        
        private static void validatePageLength(final String page) {
            Preconditions.checkArgument(page.length() <= 1024, "Cannot have page length more than %s, had %s", 1024, page.length());
        }
        
        private static void validatePageCount(final int current, final int add) {
            final int newSize = current + add;
            Preconditions.checkArgument(newSize <= 100, "Cannot have more than %s pages, had %s", 100, newSize);
        }
        
        @Override
        public Builder addPage(final String page) {
            validatePageLength(page);
            validatePageCount(this.pages.size(), 1);
            this.pages.add(Filterable.passThrough(page));
            return this;
        }
        
        @Override
        public Builder addPages(final List<String> pages) {
            validatePageCount(this.pages.size(), pages.size());
            for (final String page : pages) {
                validatePageLength(page);
                this.pages.add(Filterable.passThrough(page));
            }
            return this;
        }
        
        @Override
        public Builder addFilteredPage(final Filtered<String> page) {
            validatePageLength(page.raw());
            if (page.filtered() != null) {
                validatePageLength(page.filtered());
            }
            validatePageCount(this.pages.size(), 1);
            this.pages.add(new Filterable<String>(page.raw(), Optional.ofNullable(page.filtered())));
            return this;
        }
        
        @Override
        public Builder addFilteredPages(final List<Filtered<String>> pages) {
            validatePageCount(this.pages.size(), pages.size());
            for (final Filtered<String> page : pages) {
                validatePageLength(page.raw());
                if (page.filtered() != null) {
                    validatePageLength(page.filtered());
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
