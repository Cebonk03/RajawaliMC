// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.Iterator;
import net.kyori.adventure.text.ComponentLike;
import net.minecraft.util.GsonHelper;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import com.google.common.base.Preconditions;
import java.util.Optional;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.network.Filterable;
import io.papermc.paper.util.MCUtil;
import java.util.function.Function;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import java.util.List;
import io.papermc.paper.text.Filtered;
import org.bukkit.craftbukkit.util.Handleable;

record PaperWrittenBookContent(net.minecraft.world.item.component.WrittenBookContent impl) implements WrittenBookContent, Handleable<net.minecraft.world.item.component.WrittenBookContent> {
    @Override
    public net.minecraft.world.item.component.WrittenBookContent getHandle() {
        return this.impl;
    }
    
    @Override
    public Filtered<String> title() {
        return Filtered.of(this.impl.title().raw(), this.impl.title().filtered().orElse(null));
    }
    
    @Override
    public String author() {
        return this.impl.author();
    }
    
    @Override
    public int generation() {
        return this.impl.generation();
    }
    
    @Override
    public List<Filtered<Component>> pages() {
        return MCUtil.transformUnmodifiable((List<?>)this.impl.pages(), page -> Filtered.of(PaperAdventure.asAdventure(page.raw()), (Component)page.filtered().map((Function<? super Object, ? extends T>)PaperAdventure::asAdventure).orElse(null)));
    }
    
    @Override
    public boolean resolved() {
        return this.impl.resolved();
    }
    
    static final class BuilderImpl implements Builder
    {
        private final List<Filterable<net.minecraft.network.chat.Component>> pages;
        private Filterable<String> title;
        private String author;
        private int generation;
        private boolean resolved;
        
        BuilderImpl(final Filtered<String> title, final String author) {
            this.pages = new ObjectArrayList<Filterable<net.minecraft.network.chat.Component>>();
            this.generation = 0;
            this.resolved = false;
            validateTitle(title.raw());
            if (title.filtered() != null) {
                validateTitle(title.filtered());
            }
            this.title = new Filterable<String>(title.raw(), Optional.ofNullable(title.filtered()));
            this.author = author;
        }
        
        private static void validateTitle(final String title) {
            Preconditions.checkArgument(title.length() <= 32, "Title cannot be longer than %s, was %s", 32, title.length());
        }
        
        private static void validatePageLength(final Component page) {
            final String flagPage = GsonHelper.toStableString(GsonComponentSerializer.gson().serializeToTree(page));
            Preconditions.checkArgument(flagPage.length() <= 32767, "Cannot have page length more than %s, had %s", 32767, flagPage.length());
        }
        
        @Override
        public Builder title(final String title) {
            validateTitle(title);
            this.title = Filterable.passThrough(title);
            return this;
        }
        
        @Override
        public Builder filteredTitle(final Filtered<String> title) {
            validateTitle(title.raw());
            if (title.filtered() != null) {
                validateTitle(title.filtered());
            }
            this.title = new Filterable<String>(title.raw(), Optional.ofNullable(title.filtered()));
            return this;
        }
        
        @Override
        public Builder author(final String author) {
            this.author = author;
            return this;
        }
        
        @Override
        public Builder generation(final int generation) {
            Preconditions.checkArgument(generation >= 0 && generation <= 3, "generation must be between %s and %s, was %s", (Object)0, 3, generation);
            this.generation = generation;
            return this;
        }
        
        @Override
        public Builder resolved(final boolean resolved) {
            this.resolved = resolved;
            return this;
        }
        
        @Override
        public Builder addPage(final ComponentLike page) {
            final Component component = page.asComponent();
            validatePageLength(component);
            this.pages.add(Filterable.passThrough(PaperAdventure.asVanilla(component)));
            return this;
        }
        
        @Override
        public Builder addPages(final List<? extends ComponentLike> pages) {
            for (final ComponentLike page : pages) {
                final Component component = page.asComponent();
                validatePageLength(component);
                this.pages.add(Filterable.passThrough(PaperAdventure.asVanilla(component)));
            }
            return this;
        }
        
        @Override
        public Builder addFilteredPage(final Filtered<? extends ComponentLike> page) {
            final Component raw = ((ComponentLike)page.raw()).asComponent();
            validatePageLength(raw);
            Component filtered = null;
            if (page.filtered() != null) {
                filtered = ((ComponentLike)page.filtered()).asComponent();
                validatePageLength(filtered);
            }
            this.pages.add(new Filterable<net.minecraft.network.chat.Component>(PaperAdventure.asVanilla(raw), Optional.ofNullable(filtered).map((Function<? super Component, ? extends net.minecraft.network.chat.Component>)PaperAdventure::asVanilla)));
            return this;
        }
        
        @Override
        public Builder addFilteredPages(final List<Filtered<? extends ComponentLike>> pages) {
            pages.forEach(this::addFilteredPage);
            return this;
        }
        
        @Override
        public WrittenBookContent build() {
            return new PaperWrittenBookContent(new net.minecraft.world.item.component.WrittenBookContent(this.title, this.author, this.generation, new ObjectArrayList<Filterable<net.minecraft.network.chat.Component>>(this.pages), this.resolved));
        }
    }
}
