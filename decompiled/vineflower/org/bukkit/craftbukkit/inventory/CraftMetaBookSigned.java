package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.item.component.WrittenBookContent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.inventory.meta.BookMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBookSigned extends CraftMetaItem implements BookMeta {
   static final CraftMetaItem.ItemMetaKeyType<WrittenBookContent> BOOK_CONTENT = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.WRITTEN_BOOK_CONTENT);
   static final CraftMetaItem.ItemMetaKey BOOK_TITLE = new CraftMetaItem.ItemMetaKey("title");
   static final CraftMetaItem.ItemMetaKey BOOK_AUTHOR = new CraftMetaItem.ItemMetaKey("author");
   static final CraftMetaItem.ItemMetaKey BOOK_PAGES = new CraftMetaItem.ItemMetaKey("pages");
   static final CraftMetaItem.ItemMetaKey RESOLVED = new CraftMetaItem.ItemMetaKey("resolved");
   static final CraftMetaItem.ItemMetaKey GENERATION = new CraftMetaItem.ItemMetaKey("generation");
   static final int MAX_PAGE_LENGTH = 1024;
   static final int MAX_TITLE_LENGTH = 32;
   protected String title;
   protected String author;
   protected List<Component> pages;
   protected boolean resolved;
   protected int generation;
   private BookMeta.Spigot spigot = new CraftMetaBookSigned.SpigotMeta();
   public static final LegacyComponentSerializer LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER = LegacyComponentSerializer.builder().character('§').build();

   CraftMetaBookSigned(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaBookSigned bookMeta) {
         this.title = bookMeta.title;
         this.author = bookMeta.author;
         this.resolved = bookMeta.resolved;
         this.generation = bookMeta.generation;
         if (bookMeta.pages != null) {
            this.pages = new ArrayList<>(bookMeta.pages.size());
            this.pages.addAll(bookMeta.pages);
         }
      } else if (meta instanceof CraftMetaBook bookMeta && bookMeta.pages != null) {
         this.pages = new ArrayList<>(bookMeta.pages.size());

         for (String page : bookMeta.pages) {
            Component component = CraftChatMessage.fromString(page, true, true)[0];
            this.pages.add(component);
         }
      }
   }

   CraftMetaBookSigned(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, BOOK_CONTENT).ifPresent(written -> {
         this.title = written.title().raw();
         this.author = written.author();
         this.resolved = written.resolved();
         this.generation = written.generation();
         List<Filterable<Component>> pages = written.pages();
         this.pages = new ArrayList<>(pages.size());

         for (Filterable<Component> page : pages) {
            this.pages.add(page.raw());
         }
      });
   }

   CraftMetaBookSigned(Map<String, Object> map) {
      super(map);
      this.setAuthor(SerializableMeta.getString(map, BOOK_AUTHOR.BUKKIT, true));
      this.setTitle(SerializableMeta.getString(map, BOOK_TITLE.BUKKIT, true));
      Iterable<?> pages = SerializableMeta.getObject(Iterable.class, map, BOOK_PAGES.BUKKIT, true);
      if (pages != null) {
         this.pages = new ArrayList<>();

         for (Object page : pages) {
            if (page instanceof String) {
               this.internalAddPage(CraftChatMessage.fromJSONOrString((String)page, false, true, 1024, false));
            }
         }
      }

      this.resolved = SerializableMeta.getBoolean(map, RESOLVED.BUKKIT);
      this.generation = SerializableMeta.getInteger(map, GENERATION.BUKKIT);
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      List<Filterable<Component>> list = new ArrayList<>();
      if (this.pages != null) {
         for (Component page : this.pages) {
            list.add(Filterable.passThrough(page));
         }
      }

      tag.put(
         BOOK_CONTENT,
         new WrittenBookContent(
            Filterable.from(this.title == null ? FilteredText.EMPTY : FilteredText.passThrough(this.title)),
            this.author == null ? "" : this.author,
            this.generation,
            list,
            this.resolved
         )
      );
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isBookEmpty();
   }

   boolean isBookEmpty() {
      return this.pages == null && !this.hasAuthor() && !this.hasTitle() && !this.hasGeneration() && !this.resolved;
   }

   @Override
   boolean applicableTo(Material type) {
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
   public boolean setTitle(String title) {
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
   public void setAuthor(String author) {
      this.author = author;
   }

   @Override
   public BookMeta.Generation getGeneration() {
      return BookMeta.Generation.values()[this.generation];
   }

   @Override
   public void setGeneration(BookMeta.Generation generation) {
      this.generation = generation == null ? 0 : generation.ordinal();
   }

   @Override
   public String getPage(int page) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s)", page);
      return CraftChatMessage.fromComponent(this.pages.get(page - 1));
   }

   @Override
   public void setPage(int page, String text) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
      String newText = this.validatePage(text);
      this.pages.set(page - 1, CraftChatMessage.fromStringOrEmpty(newText, true));
   }

   @Override
   public void setPages(String... pages) {
      this.setPages(Arrays.asList(pages));
   }

   @Override
   public void addPage(String... pages) {
      for (String page : pages) {
         page = this.validatePage(page);
         this.internalAddPage(CraftChatMessage.fromStringOrEmpty(page, true));
      }
   }

   String validatePage(String page) {
      if (page == null) {
         page = "";
      } else if (page.length() > 1024) {
         page = page.substring(0, 1024);
      }

      return page;
   }

   private void internalAddPage(Component page) {
      if (this.pages == null) {
         this.pages = new ArrayList<>();
      }

      this.pages.add(page);
   }

   @Override
   public int getPageCount() {
      return this.pages == null ? 0 : this.pages.size();
   }

   @Override
   public List<String> getPages() {
      return this.pages == null ? ImmutableList.of() : this.pages.stream().map(CraftChatMessage::fromComponent).collect(ImmutableList.toImmutableList());
   }

   @Override
   public void setPages(List<String> pages) {
      if (pages.isEmpty()) {
         this.pages = null;
      } else {
         if (this.pages != null) {
            this.pages.clear();
         }

         for (String page : pages) {
            this.addPage(page);
         }
      }
   }

   private boolean isValidPage(int page) {
      return page > 0 && page <= this.getPageCount();
   }

   public boolean isResolved() {
      return this.resolved;
   }

   public void setResolved(boolean resolved) {
      this.resolved = resolved;
   }

   public CraftMetaBookSigned clone() {
      CraftMetaBookSigned meta = (CraftMetaBookSigned)super.clone();
      if (this.pages != null) {
         meta.pages = new ArrayList<>(this.pages);
      }

      meta.spigot = meta.new SpigotMeta();
      return meta;
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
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

      return original != hash ? CraftMetaBook.class.hashCode() ^ hash : hash;
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return !(meta instanceof CraftMetaBookSigned other)
            ? true
            : Objects.equals(this.title, other.title)
               && Objects.equals(this.author, other.author)
               && Objects.equals(this.pages, other.pages)
               && Objects.equals(this.resolved, other.resolved)
               && Objects.equals(this.generation, other.generation);
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaBookSigned || this.isBookEmpty());
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.hasTitle()) {
         builder.put(BOOK_TITLE.BUKKIT, this.title);
      }

      if (this.hasAuthor()) {
         builder.put(BOOK_AUTHOR.BUKKIT, this.author);
      }

      if (this.pages != null) {
         builder.put(BOOK_PAGES.BUKKIT, ImmutableList.copyOf(Lists.transform(this.pages, CraftChatMessage::toJSON)));
      }

      if (this.resolved) {
         builder.put(RESOLVED.BUKKIT, true);
      }

      if (this.generation != 0) {
         builder.put(GENERATION.BUKKIT, this.generation);
      }

      return builder;
   }

   @Override
   public BookMeta.Spigot spigot() {
      return this.spigot;
   }

   private CraftMetaBookSigned(
      net.kyori.adventure.text.Component title, net.kyori.adventure.text.Component author, List<net.kyori.adventure.text.Component> pages
   ) {
      super((CraftMetaItem)Bukkit.getItemFactory().getItemMeta(Material.WRITABLE_BOOK));
      this.title = title == null ? null : LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(title);
      this.author = author == null ? null : LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(author);
      this.pages = PaperAdventure.asVanilla(pages);
   }

   @Override
   public BookMeta.BookMetaBuilder toBuilder() {
      return new CraftMetaBookSigned.CraftMetaBookSignedBuilder();
   }

   @Override
   public net.kyori.adventure.text.Component title() {
      return this.title == null ? null : LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.deserialize(this.title);
   }

   @Override
   public BookMeta title(net.kyori.adventure.text.Component title) {
      this.setTitle(title == null ? null : LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(title));
      return this;
   }

   @Override
   public net.kyori.adventure.text.Component author() {
      return this.author == null ? null : LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.deserialize(this.author);
   }

   @Override
   public BookMeta author(net.kyori.adventure.text.Component author) {
      this.setAuthor(author == null ? null : LEGACY_DOWNSAMPLING_COMPONENT_SERIALIZER.serialize(author));
      return this;
   }

   @Override
   public net.kyori.adventure.text.Component page(int page) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
      return PaperAdventure.asAdventure(this.pages.get(page - 1));
   }

   @Override
   public void page(int page, net.kyori.adventure.text.Component data) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
      this.pages.set(page - 1, PaperAdventure.asVanillaNullToEmpty(data));
   }

   @Override
   public List<net.kyori.adventure.text.Component> pages() {
      return this.pages == null ? ImmutableList.of() : this.pages.stream().map(PaperAdventure::asAdventure).collect(ImmutableList.toImmutableList());
   }

   public BookMeta pages(List<net.kyori.adventure.text.Component> pages) {
      if (this.pages != null) {
         this.pages.clear();
      }

      for (net.kyori.adventure.text.Component page : pages) {
         this.addPages(page);
      }

      return this;
   }

   public BookMeta pages(net.kyori.adventure.text.Component... pages) {
      if (this.pages != null) {
         this.pages.clear();
      }

      this.addPages(pages);
      return this;
   }

   @Override
   public void addPages(net.kyori.adventure.text.Component... pages) {
      if (this.pages == null) {
         this.pages = new ArrayList<>();
      }

      for (net.kyori.adventure.text.Component page : pages) {
         this.pages.add(PaperAdventure.asVanillaNullToEmpty(page));
      }
   }

   static final class CraftMetaBookSignedBuilder extends CraftMetaBook.CraftMetaBookBuilder {
      private net.kyori.adventure.text.Component title;
      private net.kyori.adventure.text.Component author;

      @Override
      public BookMeta.BookMetaBuilder title(net.kyori.adventure.text.Component title) {
         this.title = title;
         return this;
      }

      @Override
      public BookMeta.BookMetaBuilder author(net.kyori.adventure.text.Component author) {
         this.author = author;
         return this;
      }

      @Override
      public BookMeta build() {
         return new CraftMetaBookSigned(this.title, this.author, super.pages);
      }
   }

   private class SpigotMeta extends BookMeta.Spigot {
      private String pageToJSON(Component page) {
         return CraftChatMessage.toJSON(page);
      }

      private Component componentsToPage(BaseComponent[] components) {
         return CraftChatMessage.bungeeToVanilla(components);
      }

      @Override
      public BaseComponent[] getPage(int page) {
         Preconditions.checkArgument(CraftMetaBookSigned.this.isValidPage(page), "Invalid page number");
         return CraftChatMessage.jsonToBungee(this.pageToJSON(CraftMetaBookSigned.this.pages.get(page - 1)));
      }

      @Override
      public void setPage(int page, BaseComponent... text) {
         if (!CraftMetaBookSigned.this.isValidPage(page)) {
            throw new IllegalArgumentException("Invalid page number " + page + "/" + CraftMetaBookSigned.this.getPageCount());
         }

         BaseComponent[] newText = text == null ? new BaseComponent[0] : text;
         CraftMetaBookSigned.this.pages.set(page - 1, this.componentsToPage(newText));
      }

      @Override
      public void setPages(BaseComponent[]... pages) {
         this.setPages(Arrays.asList(pages));
      }

      @Override
      public void addPage(BaseComponent[]... pages) {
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
            return ImmutableList.of();
         }

         final List<Component> copy = ImmutableList.copyOf(CraftMetaBookSigned.this.pages);
         return new AbstractList<BaseComponent[]>() {
            public BaseComponent[] get(int index) {
               return CraftChatMessage.jsonToBungee(SpigotMeta.this.pageToJSON(copy.get(index)));
            }

            @Override
            public int size() {
               return copy.size();
            }
         };
      }

      @Override
      public void setPages(List<BaseComponent[]> pages) {
         if (pages.isEmpty()) {
            CraftMetaBookSigned.this.pages = null;
         } else {
            if (CraftMetaBookSigned.this.pages != null) {
               CraftMetaBookSigned.this.pages.clear();
            }

            for (BaseComponent[] page : pages) {
               this.addPage(page);
            }
         }
      }
   }
}
