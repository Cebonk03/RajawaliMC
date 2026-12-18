/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.WrittenBookContent;
import io.papermc.paper.text.Filtered;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.GsonHelper;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperWrittenBookContent(net.minecraft.world.item.component.WrittenBookContent impl) implements WrittenBookContent,
Handleable<net.minecraft.world.item.component.WrittenBookContent>
{
    private static transient /* synthetic */ String ETZTSYCuIi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
    public @Unmodifiable List<Filtered<net.kyori.adventure.text.Component>> pages() {
        return MCUtil.transformUnmodifiable(this.impl.pages(), page -> Filtered.of(PaperAdventure.asAdventure((Component)page.raw()), page.filtered().map(PaperAdventure::asAdventure).orElse(null)));
    }

    @Override
    public boolean resolved() {
        return this.impl.resolved();
    }

    static final class BuilderImpl
    implements WrittenBookContent.Builder {
        private final List<Filterable<Component>> pages = new ObjectArrayList<Filterable<Component>>();
        private Filterable<String> title;
        private String author;
        private int generation = 0;
        private boolean resolved = false;
        private static transient /* synthetic */ String WzmscmpAcM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl(Filtered<String> title, String author) {
            BuilderImpl.validateTitle(title.raw());
            if (title.filtered() != null) {
                BuilderImpl.validateTitle(title.filtered());
            }
            this.title = new Filterable<String>(title.raw(), Optional.ofNullable(title.filtered()));
            this.author = author;
        }

        private static void validateTitle(String title) {
            Preconditions.checkArgument(title.length() <= 32, "Title cannot be longer than %s, was %s", 32, title.length());
        }

        private static void validatePageLength(net.kyori.adventure.text.Component page) {
            String flagPage = GsonHelper.toStableString(GsonComponentSerializer.gson().serializeToTree(page));
            Preconditions.checkArgument(flagPage.length() <= Short.MAX_VALUE, "Cannot have page length more than %s, had %s", Short.MAX_VALUE, flagPage.length());
        }

        @Override
        public WrittenBookContent.Builder title(String title) {
            BuilderImpl.validateTitle(title);
            this.title = Filterable.passThrough(title);
            return this;
        }

        @Override
        public WrittenBookContent.Builder filteredTitle(Filtered<String> title) {
            BuilderImpl.validateTitle(title.raw());
            if (title.filtered() != null) {
                BuilderImpl.validateTitle(title.filtered());
            }
            this.title = new Filterable<String>(title.raw(), Optional.ofNullable(title.filtered()));
            return this;
        }

        @Override
        public WrittenBookContent.Builder author(String author) {
            this.author = author;
            return this;
        }

        @Override
        public WrittenBookContent.Builder generation(int generation) {
            Preconditions.checkArgument(generation >= 0 && generation <= 3, "generation must be between %s and %s, was %s", (Object)0, (Object)3, (Object)generation);
            this.generation = generation;
            return this;
        }

        @Override
        public WrittenBookContent.Builder resolved(boolean resolved) {
            this.resolved = resolved;
            return this;
        }

        @Override
        public WrittenBookContent.Builder addPage(ComponentLike page) {
            net.kyori.adventure.text.Component component = page.asComponent();
            BuilderImpl.validatePageLength(component);
            this.pages.add(Filterable.passThrough(PaperAdventure.asVanilla(component)));
            return this;
        }

        @Override
        public WrittenBookContent.Builder addPages(List<? extends ComponentLike> pages) {
            for (ComponentLike componentLike : pages) {
                net.kyori.adventure.text.Component component = componentLike.asComponent();
                BuilderImpl.validatePageLength(component);
                this.pages.add(Filterable.passThrough(PaperAdventure.asVanilla(component)));
            }
            return this;
        }

        @Override
        public WrittenBookContent.Builder addFilteredPage(Filtered<? extends ComponentLike> page) {
            net.kyori.adventure.text.Component raw = page.raw().asComponent();
            BuilderImpl.validatePageLength(raw);
            net.kyori.adventure.text.Component filtered = null;
            if (page.filtered() != null) {
                filtered = page.filtered().asComponent();
                BuilderImpl.validatePageLength(filtered);
            }
            this.pages.add(new Filterable<Component>(PaperAdventure.asVanilla(raw), Optional.ofNullable(filtered).map(PaperAdventure::asVanilla)));
            return this;
        }

        @Override
        public WrittenBookContent.Builder addFilteredPages(List<Filtered<? extends ComponentLike>> pages) {
            pages.forEach(this::addFilteredPage);
            return this;
        }

        @Override
        public WrittenBookContent build() {
            return new PaperWrittenBookContent(new net.minecraft.world.item.component.WrittenBookContent(this.title, this.author, this.generation, new ObjectArrayList<Filterable<Component>>(this.pages), this.resolved));
        }
    }
}

