package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.network.Filterable;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.item.component.WritableBookContent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.WritableBookMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBook extends CraftMetaItem implements BookMeta, WritableBookMeta {
   static final CraftMetaItem.ItemMetaKeyType<WritableBookContent> BOOK_CONTENT = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.WRITABLE_BOOK_CONTENT);
   static final CraftMetaItem.ItemMetaKey BOOK_PAGES = new CraftMetaItem.ItemMetaKey("pages");
   static final int MAX_PAGES = 100;
   static final int MAX_PAGE_LENGTH = 1024;
   protected List<String> pages;
   private BookMeta.Spigot spigot = new CraftMetaBook.SpigotMeta();

   CraftMetaBook(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaBook bookMeta) {
         if (bookMeta.pages != null) {
            this.pages = new ArrayList<>(bookMeta.pages.size());
            this.pages.addAll(bookMeta.pages);
         }
      } else if (meta instanceof CraftMetaBookSigned bookMeta && bookMeta.pages != null) {
         this.pages = new ArrayList<>(bookMeta.pages.size());
         this.pages.addAll(Lists.transform(bookMeta.pages, CraftChatMessage::fromComponent));
      }
   }

   CraftMetaBook(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, BOOK_CONTENT).ifPresent(writable -> {
         List<Filterable<String>> pages = writable.pages();
         this.pages = new ArrayList<>(pages.size());

         for (int i = 0; i < Math.min(pages.size(), 100); i++) {
            String page = pages.get(i).raw();
            page = this.validatePage(page);
            this.pages.add(page);
         }
      });
   }

   CraftMetaBook(Map<String, Object> map) {
      super(map);
      Iterable<?> pages = SerializableMeta.getObject(Iterable.class, map, BOOK_PAGES.BUKKIT, true);
      if (pages != null) {
         this.pages = new ArrayList<>();

         for (Object page : pages) {
            if (page instanceof String) {
               this.internalAddPage(this.validatePage((String)page));
            }
         }
      }
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (this.pages != null) {
         List<Filterable<String>> list = new ArrayList<>();

         for (String page : this.pages) {
            list.add(Filterable.from(FilteredText.passThrough(page)));
         }

         tag.put(BOOK_CONTENT, new WritableBookContent(list));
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
   boolean applicableTo(Material type) {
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
   public boolean setTitle(String title) {
      return false;
   }

   @Override
   public String getAuthor() {
      return null;
   }

   @Override
   public void setAuthor(String author) {
   }

   @Override
   public BookMeta.Generation getGeneration() {
      return null;
   }

   @Override
   public void setGeneration(BookMeta.Generation generation) {
   }

   @Override
   public Component title() {
      return null;
   }

   @Override
   public BookMeta title(Component title) {
      return this;
   }

   @Override
   public Component author() {
      return null;
   }

   @Override
   public BookMeta author(Component author) {
      return this;
   }

   @Override
   public Component page(int page) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
      return LegacyComponentSerializer.legacySection().deserialize(this.pages.get(page - 1));
   }

   @Override
   public void page(int page, Component data) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
      if (data == null) {
         data = Component.empty();
      }

      this.pages.set(page - 1, LegacyComponentSerializer.legacySection().serialize(data));
   }

   @Override
   public List<Component> pages() {
      return this.pages == null
         ? ImmutableList.of()
         : this.pages.stream().map(LegacyComponentSerializer.legacySection()::deserialize).collect(ImmutableList.toImmutableList());
   }

   public BookMeta pages(List<Component> pages) {
      if (this.pages != null) {
         this.pages.clear();
      }

      for (Component page : pages) {
         this.addPages(page);
      }

      return this;
   }

   public BookMeta pages(Component... pages) {
      if (this.pages != null) {
         this.pages.clear();
      }

      this.addPages(pages);
      return this;
   }

   @Override
   public void addPages(Component... pages) {
      if (this.pages == null) {
         this.pages = new ArrayList<>();
      }

      for (Component page : pages) {
         if (this.pages.size() >= 100) {
            return;
         }

         if (page == null) {
            page = Component.empty();
         }

         this.pages.add(LegacyComponentSerializer.legacySection().serialize(page));
      }
   }

   private CraftMetaBook(List<Component> pages) {
      super((CraftMetaItem)Bukkit.getItemFactory().getItemMeta(Material.WRITABLE_BOOK));
      this.pages = pages.subList(0, Math.min(100, pages.size()))
         .stream()
         .map(LegacyComponentSerializer.legacySection()::serialize)
         .collect(Collectors.toList());
   }

   @Override
   public BookMeta.BookMetaBuilder toBuilder() {
      return new CraftMetaBook.CraftMetaBookBuilder();
   }

   @Override
   public String getPage(int page) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s)", page);
      return this.pages.get(page - 1);
   }

   @Override
   public void setPage(int page, String text) {
      Preconditions.checkArgument(this.isValidPage(page), "Invalid page number (%s/%s)", page, this.getPageCount());
      String newText = this.validatePage(text);
      this.pages.set(page - 1, newText);
   }

   @Override
   public void setPages(String... pages) {
      this.setPages(Arrays.asList(pages));
   }

   @Override
   public void addPage(String... pages) {
      for (String page : pages) {
         page = this.validatePage(page);
         this.internalAddPage(page);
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

   private void internalAddPage(String page) {
      if (this.pages == null) {
         this.pages = new ArrayList<>();
      } else if (this.pages.size() >= 100) {
         return;
      }

      this.pages.add(page);
   }

   @Override
   public int getPageCount() {
      return this.pages == null ? 0 : this.pages.size();
   }

   @Override
   public List<String> getPages() {
      return this.pages == null ? ImmutableList.of() : this.pages.stream().collect(ImmutableList.toImmutableList());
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

   public CraftMetaBook clone() {
      CraftMetaBook meta = (CraftMetaBook)super.clone();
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
      if (this.pages != null) {
         hash = 61 * hash + 17 * this.pages.hashCode();
      }

      return original != hash ? CraftMetaBook.class.hashCode() ^ hash : hash;
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return meta instanceof CraftMetaBook other ? Objects.equals(this.pages, other.pages) : true;
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaBook || this.isBookEmpty());
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.pages != null) {
         builder.put(BOOK_PAGES.BUKKIT, ImmutableList.copyOf(this.pages));
      }

      return builder;
   }

   @Override
   public BookMeta.Spigot spigot() {
      return this.spigot;
   }

   static class CraftMetaBookBuilder implements BookMeta.BookMetaBuilder {
      protected final List<Component> pages = new ArrayList<>();

      @Override
      public BookMeta.BookMetaBuilder title(Component title) {
         return this;
      }

      @Override
      public BookMeta.BookMetaBuilder author(Component author) {
         return this;
      }

      @Override
      public BookMeta.BookMetaBuilder addPage(Component page) {
         this.pages.add(page);
         return this;
      }

      @Override
      public BookMeta.BookMetaBuilder pages(Component... pages) {
         Collections.addAll(this.pages, pages);
         return this;
      }

      @Override
      public BookMeta.BookMetaBuilder pages(Collection<Component> pages) {
         this.pages.addAll(pages);
         return this;
      }

      @Override
      public BookMeta build() {
         return new CraftMetaBook(this.pages);
      }
   }

   private class SpigotMeta extends BookMeta.Spigot {
      private String pageToJSON(String page) {
         net.minecraft.network.chat.Component component = CraftChatMessage.fromString(page, true, true)[0];
         return CraftChatMessage.toJSON(component);
      }

      private String componentsToPage(BaseComponent[] components) {
         net.minecraft.network.chat.Component component = CraftChatMessage.bungeeToVanilla(components);
         return CraftChatMessage.fromComponent(component);
      }

      @Override
      public BaseComponent[] getPage(int page) {
         Preconditions.checkArgument(CraftMetaBook.this.isValidPage(page), "Invalid page number");
         return CraftChatMessage.jsonToBungee(this.pageToJSON(CraftMetaBook.this.pages.get(page - 1)));
      }

      @Override
      public void setPage(int page, BaseComponent... text) {
         if (!CraftMetaBook.this.isValidPage(page)) {
            throw new IllegalArgumentException("Invalid page number " + page + "/" + CraftMetaBook.this.getPageCount());
         }

         BaseComponent[] newText = text == null ? new BaseComponent[0] : text;
         CraftMetaBook.this.pages.set(page - 1, this.componentsToPage(newText));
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

            CraftMetaBook.this.internalAddPage(this.componentsToPage(page));
         }
      }

      @Override
      public List<BaseComponent[]> getPages() {
         if (CraftMetaBook.this.pages == null) {
            return ImmutableList.of();
         }

         final List<String> copy = ImmutableList.copyOf(CraftMetaBook.this.pages);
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
            CraftMetaBook.this.pages = null;
         } else {
            if (CraftMetaBook.this.pages != null) {
               CraftMetaBook.this.pages.clear();
            }

            for (BaseComponent[] page : pages) {
               this.addPage(page);
            }
         }
      }
   }
}
