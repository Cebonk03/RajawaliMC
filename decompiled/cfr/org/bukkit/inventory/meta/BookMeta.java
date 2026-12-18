/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import java.util.Collection;
import java.util.List;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.inventory.meta.WritableBookMeta;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface BookMeta
extends WritableBookMeta,
Book {
    public boolean hasTitle();

    @Nullable
    public String getTitle();

    public boolean setTitle(@Nullable String var1);

    public boolean hasAuthor();

    @Nullable
    public String getAuthor();

    public void setAuthor(@Nullable String var1);

    public boolean hasGeneration();

    @Nullable
    public Generation getGeneration();

    public void setGeneration(@Nullable Generation var1);

    @Override
    @NotNull
    public BookMeta clone();

    @Override
    @Deprecated
    @NotNull
    public String getPage(int var1);

    @Override
    @Deprecated
    public void setPage(int var1, @NotNull String var2);

    @Override
    @Deprecated
    @NotNull
    public List<String> getPages();

    @Override
    @Deprecated
    public void setPages(@NotNull List<String> var1);

    @Override
    @Deprecated
    public void setPages(String ... var1);

    @Override
    @Deprecated
    public void addPage(String ... var1);

    @Override
    public @Nullable Component title();

    @Override
    @Contract(value="_ -> this", pure=false)
    @NotNull
    public BookMeta title(@Nullable Component var1);

    @Override
    public @Nullable Component author();

    @Override
    @Contract(value="_ -> this", pure=false)
    @NotNull
    public BookMeta author(@Nullable Component var1);

    public @NotNull Component page(int var1);

    public void page(int var1, @NotNull Component var2);

    public void addPages(Component ... var1);

    @Override
    @NotNull
    public BookMetaBuilder toBuilder();

    @NotNull
    public Spigot spigot();

    public static interface BookMetaBuilder
    extends Book.Builder {
        @Override
        @NotNull
        public BookMetaBuilder title(@Nullable Component var1);

        @Override
        @NotNull
        public BookMetaBuilder author(@Nullable Component var1);

        @Override
        @NotNull
        public BookMetaBuilder addPage(@NotNull Component var1);

        @Override
        @NotNull
        public BookMetaBuilder pages(Component ... var1);

        @Override
        @NotNull
        public BookMetaBuilder pages(@NotNull Collection<Component> var1);

        @Override
        @NotNull
        public BookMeta build();
    }

    public static class Spigot {
        private static transient /* synthetic */ String lukaDdhXqR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Deprecated
        @NotNull
        public BaseComponent[] getPage(int page) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void setPage(int page, BaseComponent ... data) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        @NotNull
        public List<BaseComponent[]> getPages() {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void setPages(@NotNull List<BaseComponent[]> pages) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void setPages(BaseComponent[] ... pages) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void addPage(BaseComponent[] ... pages) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }

    public static enum Generation {
        ORIGINAL,
        COPY_OF_ORIGINAL,
        COPY_OF_COPY,
        TATTERED;

    }
}

