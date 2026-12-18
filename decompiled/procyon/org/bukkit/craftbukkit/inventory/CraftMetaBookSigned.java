// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.AbstractList;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.core.component.DataComponents;
import net.kyori.adventure.util.Buildable;
import net.kyori.adventure.inventory.Book;
import org.bukkit.inventory.meta.WritableBookMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.Bukkit;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.function.Function;
import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import net.minecraft.server.network.FilteredText;
import java.util.Map;
import net.minecraft.server.network.Filterable;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Iterator;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import java.util.Collection;
import java.util.ArrayList;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.network.chat.Component;
import java.util.List;
import net.minecraft.world.item.component.WrittenBookContent;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.BookMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBookSigned extends CraftMetaItem implements BookMeta
{
    static final ItemMetaKeyType<WrittenBookContent> BOOK_CONTENT;
    static final ItemMetaKey BOOK_TITLE;
    static final ItemMetaKey BOOK_AUTHOR;
    static final ItemMetaKey BOOK_PAGES;
    static final ItemMetaKey RESOLVED;
    static final ItemMetaKey GENERATION;
    static final int MAX_PAGE_LENGTH = 1024;
    static final int MAX_TITLE_LENGTH = 32;
    protected String title;
    protected String author;
    protected List<Component> pages;
    protected boolean resolved;
    protected int generation;
    private Spigot spigot;
    public static final LegacyComponentSerializer LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER;
    
    CraftMetaBookSigned(final CraftMetaItem meta) {
        super(meta);
        this.spigot = new SpigotMeta();
        if (meta instanceof final CraftMetaBookSigned bookMeta) {
            this.title = bookMeta.title;
            this.author = bookMeta.author;
            this.resolved = bookMeta.resolved;
            this.generation = bookMeta.generation;
            if (bookMeta.pages != null) {
                (this.pages = new ArrayList<Component>(bookMeta.pages.size())).addAll(bookMeta.pages);
            }
        }
        else if (meta instanceof final CraftMetaBook bookMeta2) {
            if (bookMeta2.pages != null) {
                this.pages = new ArrayList<Component>(bookMeta2.pages.size());
                for (final String page : bookMeta2.pages) {
                    final Component component = CraftChatMessage.fromString(page, true, true)[0];
                    this.pages.add(component);
                }
            }
        }
    }
    
    CraftMetaBookSigned(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        this.spigot = new SpigotMeta();
        CraftMetaItem.getOrEmpty(tag, CraftMetaBookSigned.BOOK_CONTENT).ifPresent(written -> {
            this.title = written.title().raw();
            this.author = written.author();
            this.resolved = written.resolved();
            this.generation = written.generation();
            final List<Filterable<Component>> pages = written.pages();
            this.pages = new ArrayList<Component>(pages.size());
            pages.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Filterable<Component> page = iterator.next();
                this.pages.add(page.raw());
            }
        });
    }
    
    CraftMetaBookSigned(final Map<String, Object> map) {
        super(map);
        this.spigot = new SpigotMeta();
        this.setAuthor(SerializableMeta.getString(map, CraftMetaBookSigned.BOOK_AUTHOR.BUKKIT, true));
        this.setTitle(SerializableMeta.getString(map, CraftMetaBookSigned.BOOK_TITLE.BUKKIT, true));
        final Iterable<?> pages = SerializableMeta.getObject(Iterable.class, map, CraftMetaBookSigned.BOOK_PAGES.BUKKIT, true);
        if (pages != null) {
            this.pages = new ArrayList<Component>();
            for (final Object page : pages) {
                if (page instanceof String) {
                    this.internalAddPage(CraftChatMessage.fromJSONOrString((String)page, false, true, 1024, false));
                }
            }
        }
        this.resolved = SerializableMeta.getBoolean(map, CraftMetaBookSigned.RESOLVED.BUKKIT);
        this.generation = SerializableMeta.getInteger(map, CraftMetaBookSigned.GENERATION.BUKKIT);
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        final List<Filterable<Component>> list = new ArrayList<Filterable<Component>>();
        if (this.pages != null) {
            for (final Component page : this.pages) {
                list.add(Filterable.passThrough(page));
            }
        }
        tag.put(CraftMetaBookSigned.BOOK_CONTENT, new WrittenBookContent(Filterable.from((this.title == null) ? FilteredText.EMPTY : FilteredText.passThrough(this.title)), (this.author == null) ? "" : this.author, this.generation, list, this.resolved));
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isBookEmpty();
    }
    
    boolean isBookEmpty() {
        return this.pages == null && !this.hasAuthor() && !this.hasTitle() && !this.hasGeneration() && !this.resolved;
    }
    
    @Override
    boolean applicableTo(final Material type) {
        return type == Material.WRITTEN_BOOK;
    }
    
    @Override
    public boolean hasAuthor() {
        return this.author != null;
    }
    
    @Override
    public boolean hasTitle() {
        return this.title != null;
    }
    
    @Override
    public boolean hasPages() {
        return this.pages != null && !this.pages.isEmpty();
    }
    
    @Override
    public boolean hasGeneration() {
        return this.generation != 0;
    }
    
    @Override
    public String getTitle() {
        return this.title;
    }
    
    @Override
    public boolean setTitle(final String title) {
        if (title == null) {
            this.title = null;
            return true;
        }
        if (title.length() > 32) {
            return false;
        }
        this.title = title;
        return true;
    }
    
    @Override
    public String getAuthor() {
        return this.author;
    }
    
    @Override
    public void setAuthor(final String author) {
        this.author = author;
    }
    
    @Override
    public Generation getGeneration() {
        return Generation.values()[this.generation];
    }
    
    @Override
    public void setGeneration(final Generation generation) {
        this.generation = ((generation == null) ? 0 : generation.ordinal());
    }
    
    @Override
    public String getPage(final int page) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s)", page);
        return CraftChatMessage.fromComponent(this.pages.get(page - 1));
    }
    
    @Override
    public void setPage(final int page, final String text) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
        final String newText = this.validatePage(text);
        this.pages.set(page - 1, CraftChatMessage.fromStringOrEmpty(newText, true));
    }
    
    @Override
    public void setPages(final String... pages) {
        this.setPages(Arrays.asList(pages));
    }
    
    @Override
    public void addPage(final String... pages) {
        for (String page : pages) {
            page = this.validatePage(page);
            this.internalAddPage(CraftChatMessage.fromStringOrEmpty(page, true));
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
    
    private void internalAddPage(final Component page) {
        if (this.pages == null) {
            this.pages = new ArrayList<Component>();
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
        return this.pages.stream().map((Function<? super Object, ?>)CraftChatMessage::fromComponent).collect((Collector<? super Object, ?, List<String>>)ImmutableList.toImmutableList());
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
    
    public boolean isResolved() {
        return this.resolved;
    }
    
    public void setResolved(final boolean resolved) {
        this.resolved = resolved;
    }
    
    @Override
    public CraftMetaBookSigned clone() {
        final CraftMetaBookSigned meta = (CraftMetaBookSigned)super.clone();
        if (this.pages != null) {
            meta.pages = new ArrayList<Component>(this.pages);
        }
        meta.spigot = new SpigotMeta();
        return meta;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasTitle()) {
            hash = 61 * hash + this.title.hashCode();
        }
        if (this.hasAuthor()) {
            hash = 61 * hash + 13 * this.author.hashCode();
        }
        if (this.pages != null) {
            hash = 61 * hash + 17 * this.pages.hashCode();
        }
        if (this.resolved) {
            hash = 61 * hash + 17 * Boolean.hashCode(true);
        }
        if (this.hasGeneration()) {
            hash = 61 * hash + 19 * Integer.hashCode(this.generation);
        }
        return (original != hash) ? (CraftMetaBook.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaBookSigned other) {
            return Objects.equals(this.title, other.title) && Objects.equals(this.author, other.author) && Objects.equals(this.pages, other.pages) && Objects.equals(this.resolved, other.resolved) && Objects.equals(this.generation, other.generation);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaBookSigned || this.isBookEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasTitle()) {
            builder.put(CraftMetaBookSigned.BOOK_TITLE.BUKKIT, this.title);
        }
        if (this.hasAuthor()) {
            builder.put(CraftMetaBookSigned.BOOK_AUTHOR.BUKKIT, this.author);
        }
        if (this.pages != null) {
            builder.put(CraftMetaBookSigned.BOOK_PAGES.BUKKIT, ImmutableList.copyOf((Collection<?>)Lists.transform(this.pages, (com.google.common.base.Function<? super Component, ?>)CraftChatMessage::toJSON)));
        }
        if (this.resolved) {
            builder.put(CraftMetaBookSigned.RESOLVED.BUKKIT, true);
        }
        if (this.generation != 0) {
            builder.put(CraftMetaBookSigned.GENERATION.BUKKIT, this.generation);
        }
        return builder;
    }
    
    @Override
    public Spigot spigot() {
        return this.spigot;
    }
    
    private CraftMetaBookSigned(final net.kyori.adventure.text.Component title, final net.kyori.adventure.text.Component author, final List<net.kyori.adventure.text.Component> pages) {
        super((CraftMetaItem)Bukkit.getItemFactory().getItemMeta(Material.WRITABLE_BOOK));
        this.spigot = new SpigotMeta();
        this.title = ((title == null) ? null : CraftMetaBookSigned.LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(title));
        this.author = ((author == null) ? null : CraftMetaBookSigned.LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(author));
        this.pages = PaperAdventure.asVanilla(pages);
    }
    
    @Override
    public BookMetaBuilder toBuilder() {
        return new CraftMetaBookSignedBuilder();
    }
    
    @Override
    public net.kyori.adventure.text.Component title() {
        return (this.title == null) ? null : CraftMetaBookSigned.LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.deserialize(this.title);
    }
    
    @Override
    public BookMeta title(final net.kyori.adventure.text.Component title) {
        this.setTitle((title == null) ? null : CraftMetaBookSigned.LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(title));
        return this;
    }
    
    @Override
    public net.kyori.adventure.text.Component author() {
        return (this.author == null) ? null : CraftMetaBookSigned.LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.deserialize(this.author);
    }
    
    @Override
    public BookMeta author(final net.kyori.adventure.text.Component author) {
        this.setAuthor((author == null) ? null : CraftMetaBookSigned.LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(author));
        return this;
    }
    
    @Override
    public net.kyori.adventure.text.Component page(final int page) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
        return PaperAdventure.asAdventure(this.pages.get(page - 1));
    }
    
    @Override
    public void page(final int page, final net.kyori.adventure.text.Component data) {
        Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
        this.pages.set(page - 1, PaperAdventure.asVanillaNullToEmpty(data));
    }
    
    @Override
    public List<net.kyori.adventure.text.Component> pages() {
        if (this.pages == null) {
            return (List<net.kyori.adventure.text.Component>)ImmutableList.of();
        }
        return this.pages.stream().map((Function<? super Object, ?>)PaperAdventure::asAdventure).collect((Collector<? super Object, ?, List<net.kyori.adventure.text.Component>>)ImmutableList.toImmutableList());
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
            this.pages = new ArrayList<Component>();
        }
        for (final net.kyori.adventure.text.Component page : pages) {
            this.pages.add(PaperAdventure.asVanillaNullToEmpty(page));
        }
    }
    
    static {
        BOOK_CONTENT = new ItemMetaKeyType<WrittenBookContent>(DataComponents.WRITTEN_BOOK_CONTENT);
        BOOK_TITLE = new ItemMetaKey("title");
        BOOK_AUTHOR = new ItemMetaKey("author");
        BOOK_PAGES = new ItemMetaKey("pages");
        RESOLVED = new ItemMetaKey("resolved");
        GENERATION = new ItemMetaKey("generation");
        LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER = LegacyComponentSerializer.builder().character('§').build();
    }
    
    private class SpigotMeta extends Spigot
    {
        private String pageToJSON(final Component page) {
            return CraftChatMessage.toJSON(page);
        }
        
        private Component componentsToPage(final BaseComponent[] components) {
            return CraftChatMessage.bungeeToVanilla(components);
        }
        
        @Override
        public BaseComponent[] getPage(final int page) {
            Preconditions.checkArgument(CraftMetaBookSigned.this.isValidPage(page), (Object)"Invalid page number");
            return CraftChatMessage.jsonToBungee(this.pageToJSON(CraftMetaBookSigned.this.pages.get(page - 1)));
        }
        
        @Override
        public void setPage(final int page, final BaseComponent... text) {
            if (!CraftMetaBookSigned.this.isValidPage(page)) {
                throw new IllegalArgumentException("Invalid page number " + page + "/" + CraftMetaBookSigned.this.getPageCount());
            }
            final BaseComponent[] newText = (text == null) ? new BaseComponent[0] : text;
            CraftMetaBookSigned.this.pages.set(page - 1, this.componentsToPage(newText));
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
                CraftMetaBookSigned.this.internalAddPage(this.componentsToPage(page));
            }
        }
        
        @Override
        public List<BaseComponent[]> getPages() {
            if (CraftMetaBookSigned.this.pages == null) {
                return (List<BaseComponent[]>)ImmutableList.of();
            }
            final List<Component> copy = (List<Component>)ImmutableList.copyOf((Collection<?>)CraftMetaBookSigned.this.pages);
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
                CraftMetaBookSigned.this.pages = null;
                return;
            }
            if (CraftMetaBookSigned.this.pages != null) {
                CraftMetaBookSigned.this.pages.clear();
            }
            for (final BaseComponent[] page : pages) {
                this.addPage(new BaseComponent[][] { page });
            }
        }
    }
    
    static final class CraftMetaBookSignedBuilder extends CraftMetaBook.CraftMetaBookBuilder
    {
        private net.kyori.adventure.text.Component title;
        private net.kyori.adventure.text.Component author;
        
        @Override
        public BookMetaBuilder title(final net.kyori.adventure.text.Component title) {
            this.title = title;
            return this;
        }
        
        @Override
        public BookMetaBuilder author(final net.kyori.adventure.text.Component author) {
            this.author = author;
            return this;
        }
        
        @Override
        public BookMeta build() {
            return new CraftMetaBookSigned(this.title, this.author, super.pages);
        }
    }
}
