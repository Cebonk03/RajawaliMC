// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import net.md_5.bungee.api.chat.BaseComponent;
import java.util.Collection;
import net.kyori.adventure.util.Buildable;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.inventory.Book;

public interface BookMeta extends WritableBookMeta, Book
{
    boolean hasTitle();
    
    @Nullable
    String getTitle();
    
    boolean setTitle(@Nullable final String p0);
    
    boolean hasAuthor();
    
    @Nullable
    String getAuthor();
    
    void setAuthor(@Nullable final String p0);
    
    boolean hasGeneration();
    
    @Nullable
    Generation getGeneration();
    
    void setGeneration(@Nullable final Generation p0);
    
    @NotNull
    BookMeta clone();
    
    @Deprecated
    @NotNull
    String getPage(final int p0);
    
    @Deprecated
    void setPage(final int p0, @NotNull final String p1);
    
    @Deprecated
    @NotNull
    List<String> getPages();
    
    @Deprecated
    void setPages(@NotNull final List<String> p0);
    
    @Deprecated
    void setPages(@NotNull final String... p0);
    
    @Deprecated
    void addPage(@NotNull final String... p0);
    
    Component title();
    
    @Contract(value = "_ -> this", pure = false)
    @NotNull
    BookMeta title(final Component p0);
    
    Component author();
    
    @Contract(value = "_ -> this", pure = false)
    @NotNull
    BookMeta author(final Component p0);
    
    Component page(final int p0);
    
    void page(final int p0, final Component p1);
    
    void addPages(final Component... p0);
    
    @NotNull
    BookMetaBuilder toBuilder();
    
    @NotNull
    Spigot spigot();
    
    public enum Generation
    {
        ORIGINAL, 
        COPY_OF_ORIGINAL, 
        COPY_OF_COPY, 
        TATTERED;
    }
    
    public interface BookMetaBuilder extends Builder
    {
        @NotNull
        BookMetaBuilder title(final Component p0);
        
        @NotNull
        BookMetaBuilder author(final Component p0);
        
        @NotNull
        BookMetaBuilder addPage(final Component p0);
        
        @NotNull
        BookMetaBuilder pages(final Component... p0);
        
        @NotNull
        BookMetaBuilder pages(final Collection<Component> p0);
        
        @NotNull
        BookMeta build();
    }
    
    public static class Spigot
    {
        @Deprecated
        @NotNull
        public BaseComponent[] getPage(final int page) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void setPage(final int page, @Nullable final BaseComponent... data) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        @NotNull
        public List<BaseComponent[]> getPages() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void setPages(@NotNull final List<BaseComponent[]> pages) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void setPages(@NotNull final BaseComponent[]... pages) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void addPage(@NotNull final BaseComponent[]... pages) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}
