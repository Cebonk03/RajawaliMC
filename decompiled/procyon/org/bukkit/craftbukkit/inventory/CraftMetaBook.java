// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.AbstractList;
import net.md_5.bungee.api.chat.BaseComponent;
import java.util.Collections;
import net.minecraft.core.component.DataComponents;
import net.kyori.adventure.util.Buildable;
import net.kyori.adventure.inventory.Book;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.Objects;
import com.google.common.collect.ImmutableList;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import net.minecraft.server.network.FilteredText;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.server.network.Filterable;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.component.WritableBookContent;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.WritableBookMeta;
import org.bukkit.inventory.meta.BookMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBook extends CraftMetaItem implements BookMeta, WritableBookMeta
{
    static final ItemMetaKeyType<WritableBookContent> BOOK_CONTENT;
    static final ItemMetaKey BOOK_PAGES;
    static final int MAX_PAGES = 100;
    static final int MAX_PAGE_LENGTH = 1024;
    protected List<String> pages;
    private Spigot spigot;
    
    CraftMetaBook(final CraftMetaItem meta) {
        super(meta);
        this.spigot = new SpigotMeta();
        if (meta instanceof final CraftMetaBook bookMeta) {
            if (bookMeta.pages != null) {
                (this.pages = new ArrayList<String>(bookMeta.pages.size())).addAll(bookMeta.pages);
            }
        }
        else if (meta instanceof final CraftMetaBookSigned bookMeta2) {
            if (bookMeta2.pages != null) {
                (this.pages = new ArrayList<String>(bookMeta2.pages.size())).addAll((Collection<? extends String>)Lists.transform(bookMeta2.pages, (Function<? super Component, ?>)CraftChatMessage::fromComponent));
            }
        }
    }
    
    CraftMetaBook(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        this.spigot = new SpigotMeta();
        CraftMetaItem.getOrEmpty(tag, CraftMetaBook.BOOK_CONTENT).ifPresent(writable -> {
            final List<Filterable<String>> pages = writable.pages();
            this.pages = new ArrayList<String>(pages.size());
            for (int i = 0; i < Math.min(pages.size(), 100); ++i) {
                final String page = pages.get(i).raw();
                final String page2 = this.validatePage(page);
                this.pages.add(page2);
            }
        });
    }
    
    CraftMetaBook(final Map<String, Object> map) {
        super(map);
        this.spigot = new SpigotMeta();
        final Iterable<?> pages = SerializableMeta.getObject(Iterable.class, map, CraftMetaBook.BOOK_PAGES.BUKKIT, true);
        if (pages != null) {
            this.pages = new ArrayList<String>();
            for (final Object page : pages) {
                if (page instanceof String) {
                    this.internalAddPage(this.validatePage((String)page));
                }
            }
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.pages != null) {
            final List<Filterable<String>> list = new ArrayList<Filterable<String>>();
            for (final String page : this.pages) {
                list.add(Filterable.from(FilteredText.passThrough(page)));
            }
            tag.put(CraftMetaBook.BOOK_CONTENT, new WritableBookContent(list));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isBookEmpty();
    }
    
    boolean isBookEmpty() {
        return this.pages == null;
    }
    
    @Override
    boolean applicableTo(final Material type) {
        return type == Material.WRITABLE_BOOK;
    }
    
    @Override
    public boolean hasAuthor() {
        return false;
    }
    
    @Override
    public boolean hasTitle() {
        return false;
    }
    
    @Override
    public boolean hasPages() {
        return this.pages != null && !this.pages.isEmpty();
    }
    
    @Override
    public boolean hasGeneration() {
        return false;
    }
    
    @Override
    public String getTitle() {
        return null;
    }
    
    @Override
    public boolean setTitle(final String title) {
        return false;
    }
    
    @Override
    public String getAuthor() {
        return null;
    }
    
    @Override
    public void setAuthor(final String author) {
    }
    
    @Override
    public Generation getGeneration() {
        return null;
    }
    
    @Override
    public void setGeneration(final Generation generation) {
    }
    
    @Override
    public net.kyori.adventure.text.Component title() {
        return null;
    }
    
    @Override
    public BookMeta title(final net.kyori.adventure.text.Component title) {
        return this;
    }
    
    @Override
    public net.kyori.adventure.text.Component author() {
        return null;
    }
    
    @Override
    public BookMeta author(final net.kyori.adventure.text.Component author) {
        return this;
    }
    
    @Override
    public net.kyori.adventure.text.Component page(final int page) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
        return LegacyComponentSerializer.legacySection().deserialize((String)this.pages.get(page - 1));
    }
    
    @Override
    public void page(final int page, net.kyori.adventure.text.Component data) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
        if (data == null) {
            data = net.kyori.adventure.text.Component.empty();
        }
        this.pages.set(page - 1, LegacyComponentSerializer.legacySection().serialize(data));
    }
    
    @Override
    public List<net.kyori.adventure.text.Component> pages() {
        if (this.pages == null) {
            return (List<net.kyori.adventure.text.Component>)ImmutableList.of();
        }
        final Stream<Object> stream = this.pages.stream();
        final LegacyComponentSerializer legacySection = LegacyComponentSerializer.legacySection();
        Objects.requireNonNull(legacySection);
        return stream.map((java.util.function.Function<? super Object, ?>)legacySection::deserialize).collect((Collector<? super Object, ?, List<net.kyori.adventure.text.Component>>)ImmutableList.toImmutableList());
    }
    
    @Override
    public BookMeta pages(final List<net.kyori.adventure.text.Component> pages) {
        if (this.pages != null) {
            this.pages.clear();
        }
        for (final net.kyori.adventure.text.Component page : pages) {
            this.addPages(page);
        }
        return this;
    }
    
    @Override
    public BookMeta pages(final net.kyori.adventure.text.Component... pages) {
        if (this.pages != null) {
            this.pages.clear();
        }
        this.addPages(pages);
        return this;
    }
    
    @Override
    public void addPages(final net.kyori.adventure.text.Component... pages) {
        if (this.pages == null) {
            this.pages = new ArrayList<String>();
        }
        for (net.kyori.adventure.text.Component page : pages) {
            if (this.pages.size() >= 100) {
                return;
            }
            if (page == null) {
                page = net.kyori.adventure.text.Component.empty();
            }
            this.pages.add(LegacyComponentSerializer.legacySection().serialize(page));
        }
    }
    
    private CraftMetaBook(final List<net.kyori.adventure.text.Component> pages) {
        super((CraftMetaItem)Bukkit.getItemFactory().getItemMeta(Material.WRITABLE_BOOK));
        this.spigot = new SpigotMeta();
        final Stream<Object> stream = pages.subList(0, Math.min(100, pages.size())).stream();
        final LegacyComponentSerializer legacySection = LegacyComponentSerializer.legacySection();
        Objects.requireNonNull(legacySection);
        this.pages = stream.map((java.util.function.Function<? super Object, ?>)legacySection::serialize).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
    }
    
    @Override
    public BookMetaBuilder toBuilder() {
        return new CraftMetaBookBuilder();
    }
    
    @Override
    public String getPage(final int page) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s)", page);
        return this.pages.get(page - 1);
    }
    
    @Override
    public void setPage(final int page, final String text) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
        final String newText = this.validatePage(text);
        this.pages.set(page - 1, newText);
    }
    
    @Override
    public void setPages(final String... pages) {
        this.setPages(Arrays.asList(pages));
    }
    
    @Override
    public void addPage(final String... pages) {
        for (String page : pages) {
            page = this.validatePage(page);
            this.internalAddPage(page);
        }
    }
    
    String validatePage(String page) {
        if (page == null) {
            page = "";
        }
        else if (page.length() > 1024) {
            page = page.substring(0, 1024);
        }
        return page;
    }
    
    private void internalAddPage(final String page) {
        if (this.pages == null) {
            this.pages = new ArrayList<String>();
        }
        else if (this.pages.size() >= 100) {
            return;
        }
        this.pages.add(page);
    }
    
    @Override
    public int getPageCount() {
        return (this.pages == null) ? 0 : this.pages.size();
    }
    
    @Override
    public List<String> getPages() {
        if (this.pages == null) {
            return (List<String>)ImmutableList.of();
        }
        return this.pages.stream().collect((Collector<? super Object, ?, List<String>>)ImmutableList.toImmutableList());
    }
    
    @Override
    public void setPages(final List<String> pages) {
        if (pages.isEmpty()) {
            this.pages = null;
            return;
        }
        if (this.pages != null) {
            this.pages.clear();
        }
        for (final String page : pages) {
            this.addPage(page);
        }
    }
    
    private boolean isValidPage(final int page) {
        return page > 0 && page <= this.getPageCount();
    }
    
    @Override
    public CraftMetaBook clone() {
        final CraftMetaBook meta = (CraftMetaBook)super.clone();
        if (this.pages != null) {
            meta.pages = new ArrayList<String>(this.pages);
        }
        meta.spigot = new SpigotMeta();
        return meta;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.pages != null) {
            hash = 61 * hash + 17 * this.pages.hashCode();
        }
        return (original != hash) ? (CraftMetaBook.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaBook other) {
            return Objects.equals(this.pages, other.pages);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaBook || this.isBookEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.pages != null) {
            builder.put(CraftMetaBook.BOOK_PAGES.BUKKIT, ImmutableList.copyOf((Collection<?>)this.pages));
        }
        return builder;
    }
    
    @Override
    public Spigot spigot() {
        return this.spigot;
    }
    
    static {
        BOOK_CONTENT = new ItemMetaKeyType<WritableBookContent>(DataComponents.WRITABLE_BOOK_CONTENT);
        BOOK_PAGES = new ItemMetaKey("pages");
    }
    
    static class CraftMetaBookBuilder implements BookMetaBuilder
    {
        protected final List<net.kyori.adventure.text.Component> pages;
        
        CraftMetaBookBuilder() {
            this.pages = new ArrayList<net.kyori.adventure.text.Component>();
        }
        
        @Override
        public BookMetaBuilder title(final net.kyori.adventure.text.Component title) {
            return this;
        }
        
        @Override
        public BookMetaBuilder author(final net.kyori.adventure.text.Component author) {
            return this;
        }
        
        @Override
        public BookMetaBuilder addPage(final net.kyori.adventure.text.Component page) {
            this.pages.add(page);
            return this;
        }
        
        @Override
        public BookMetaBuilder pages(final net.kyori.adventure.text.Component... pages) {
            Collections.addAll(this.pages, pages);
            return this;
        }
        
        @Override
        public BookMetaBuilder pages(final Collection<net.kyori.adventure.text.Component> pages) {
            this.pages.addAll(pages);
            return this;
        }
        
        @Override
        public BookMeta build() {
            return new CraftMetaBook(this.pages);
        }
    }
    
    private class SpigotMeta extends Spigot
    {
        private String pageToJSON(final String page) {
            final Component component = CraftChatMessage.fromString(page, true, true)[0];
            return CraftChatMessage.toJSON(component);
        }
        
        private String componentsToPage(final BaseComponent[] components) {
            final Component component = CraftChatMessage.bungeeToVanilla(components);
            return CraftChatMessage.fromComponent(component);
        }
        
        @Override
        public BaseComponent[] getPage(final int page) {
            Preconditions.checkArgument(CraftMetaBook.this.isValidPage(page), (Object)"Invalid page number");
            return CraftChatMessage.jsonToBungee(this.pageToJSON(CraftMetaBook.this.pages.get(page - 1)));
        }
        
        @Override
        public void setPage(final int page, final BaseComponent... text) {
            if (!CraftMetaBook.this.isValidPage(page)) {
                throw new IllegalArgumentException("Invalid page number " + page + "/" + CraftMetaBook.this.getPageCount());
            }
            final BaseComponent[] newText = (text == null) ? new BaseComponent[0] : text;
            CraftMetaBook.this.pages.set(page - 1, this.componentsToPage(newText));
        }
        
        @Override
        public void setPages(final BaseComponent[]... pages) {
            this.setPages(Arrays.asList(pages));
        }
        
        @Override
        public void addPage(final BaseComponent[]... pages) {
            for (BaseComponent[] page : pages) {
                if (page == null) {
                    page = new BaseComponent[0];
                }
                CraftMetaBook.this.internalAddPage(this.componentsToPage(page));
            }
        }
        
        @Override
        public List<BaseComponent[]> getPages() {
            if (CraftMetaBook.this.pages == null) {
                return (List<BaseComponent[]>)ImmutableList.of();
            }
            final List<String> copy = (List<String>)ImmutableList.copyOf((Collection<?>)CraftMetaBook.this.pages);
            return new AbstractList<BaseComponent[]>() {
                @Override
                public BaseComponent[] get(final int index) {
                    return CraftChatMessage.jsonToBungee(SpigotMeta.this.pageToJSON(copy.get(index)));
                }
                
                @Override
                public int size() {
                    return copy.size();
                }
            };
        }
        
        @Override
        public void setPages(final List<BaseComponent[]> pages) {
            if (pages.isEmpty()) {
                CraftMetaBook.this.pages = null;
                return;
            }
            if (CraftMetaBook.this.pages != null) {
                CraftMetaBook.this.pages.clear();
            }
            for (final BaseComponent[] page : pages) {
                this.addPage(new BaseComponent[][] { page });
            }
        }
    }
}
