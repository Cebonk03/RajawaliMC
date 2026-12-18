package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.text.Filtered;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.GsonHelper;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperWrittenBookContent(net.minecraft.world.item.component.WrittenBookContent impl)
   implements WrittenBookContent,
   Handleable<net.minecraft.world.item.component.WrittenBookContent> {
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
   public @Unmodifiable List<Filtered<Component>> pages() {
      return MCUtil.transformUnmodifiable(
         this.impl.pages(), page -> Filtered.of(PaperAdventure.asAdventure(page.raw()), page.filtered().map(PaperAdventure::asAdventure).orElse(null))
      );
   }

   @Override
   public boolean resolved() {
      return this.impl.resolved();
   }

   static final class BuilderImpl implements WrittenBookContent.Builder {
      private final List<Filterable<net.minecraft.network.chat.Component>> pages = new ObjectArrayList<>();
      private Filterable<String> title;
      private String author;
      private int generation = 0;
      private boolean resolved = false;

      BuilderImpl(Filtered<String> title, String author) {
         validateTitle(title.raw());
         if (title.filtered() != null) {
            validateTitle(title.filtered());
         }

         this.title = new Filterable<>(title.raw(), Optional.ofNullable(title.filtered()));
         this.author = author;
      }

      private static void validateTitle(String title) {
         Preconditions.checkArgument(title.length() <= 32, "Title cannot be longer than %s, was %s", 32, title.length());
      }

      private static void validatePageLength(Component page) {
         String flagPage = GsonHelper.toStableString(GsonComponentSerializer.gson().serializeToTree(page));
         Preconditions.checkArgument(flagPage.length() <= 32767, "Cannot have page length more than %s, had %s", 32767, flagPage.length());
      }

      @Override
      public WrittenBookContent.Builder title(String title) {
         validateTitle(title);
         this.title = Filterable.passThrough(title);
         return this;
      }

      @Override
      public WrittenBookContent.Builder filteredTitle(Filtered<String> title) {
         validateTitle(title.raw());
         if (title.filtered() != null) {
            validateTitle(title.filtered());
         }

         this.title = new Filterable<>(title.raw(), Optional.ofNullable(title.filtered()));
         return this;
      }

      @Override
      public WrittenBookContent.Builder author(String author) {
         this.author = author;
         return this;
      }

      @Override
      public WrittenBookContent.Builder generation(int generation) {
         Preconditions.checkArgument(generation >= 0 && generation <= 3, "generation must be between %s and %s, was %s", 0, 3, generation);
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
         Component component = page.asComponent();
         validatePageLength(component);
         this.pages.add(Filterable.passThrough(PaperAdventure.asVanilla(component)));
         return this;
      }

      @Override
      public WrittenBookContent.Builder addPages(List<? extends ComponentLike> pages) {
         for (ComponentLike page : pages) {
            Component component = page.asComponent();
            validatePageLength(component);
            this.pages.add(Filterable.passThrough(PaperAdventure.asVanilla(component)));
         }

         return this;
      }

      @Override
      public WrittenBookContent.Builder addFilteredPage(Filtered<? extends ComponentLike> page) {
         Component raw = page.raw().asComponent();
         validatePageLength(raw);
         Component filtered = null;
         if (page.filtered() != null) {
            filtered = page.filtered().asComponent();
            validatePageLength(filtered);
         }

         this.pages.add(new Filterable<>(PaperAdventure.asVanilla(raw), Optional.ofNullable(filtered).map(PaperAdventure::asVanilla)));
         return this;
      }

      @Override
      public WrittenBookContent.Builder addFilteredPages(List<Filtered<? extends ComponentLike>> pages) {
         pages.forEach(this::addFilteredPage);
         return this;
      }

      public WrittenBookContent build() {
         return new PaperWrittenBookContent(
            new net.minecraft.world.item.component.WrittenBookContent(
               this.title, this.author, this.generation, new ObjectArrayList<>(this.pages), this.resolved
            )
         );
      }
   }
}
