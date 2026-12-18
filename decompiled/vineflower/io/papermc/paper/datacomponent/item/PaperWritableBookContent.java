package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.text.Filtered;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.network.Filterable;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperWritableBookContent(net.minecraft.world.item.component.WritableBookContent impl)
   implements WritableBookContent,
   Handleable<net.minecraft.world.item.component.WritableBookContent> {
   public net.minecraft.world.item.component.WritableBookContent getHandle() {
      return this.impl;
   }

   @Override
   public @Unmodifiable List<Filtered<String>> pages() {
      return MCUtil.transformUnmodifiable(this.impl.pages(), input -> Filtered.of(input.raw(), input.filtered().orElse(null)));
   }

   static final class BuilderImpl implements WritableBookContent.Builder {
      private final List<Filterable<String>> pages = new ObjectArrayList<>();

      private static void validatePageLength(String page) {
         Preconditions.checkArgument(page.length() <= 1024, "Cannot have page length more than %s, had %s", 1024, page.length());
      }

      private static void validatePageCount(int current, int add) {
         int newSize = current + add;
         Preconditions.checkArgument(newSize <= 100, "Cannot have more than %s pages, had %s", 100, newSize);
      }

      @Override
      public WritableBookContent.Builder addPage(String page) {
         validatePageLength(page);
         validatePageCount(this.pages.size(), 1);
         this.pages.add(Filterable.passThrough(page));
         return this;
      }

      @Override
      public WritableBookContent.Builder addPages(List<String> pages) {
         validatePageCount(this.pages.size(), pages.size());

         for (String page : pages) {
            validatePageLength(page);
            this.pages.add(Filterable.passThrough(page));
         }

         return this;
      }

      @Override
      public WritableBookContent.Builder addFilteredPage(Filtered<String> page) {
         validatePageLength(page.raw());
         if (page.filtered() != null) {
            validatePageLength(page.filtered());
         }

         validatePageCount(this.pages.size(), 1);
         this.pages.add(new Filterable<>(page.raw(), Optional.ofNullable(page.filtered())));
         return this;
      }

      @Override
      public WritableBookContent.Builder addFilteredPages(List<Filtered<String>> pages) {
         validatePageCount(this.pages.size(), pages.size());

         for (Filtered<String> page : pages) {
            validatePageLength(page.raw());
            if (page.filtered() != null) {
               validatePageLength(page.filtered());
            }

            this.pages.add(new Filterable<>(page.raw(), Optional.ofNullable(page.filtered())));
         }

         return this;
      }

      public WritableBookContent build() {
         return this.pages.isEmpty()
            ? new PaperWritableBookContent(net.minecraft.world.item.component.WritableBookContent.EMPTY)
            : new PaperWritableBookContent(new net.minecraft.world.item.component.WritableBookContent(new ObjectArrayList<>(this.pages)));
      }
   }
}
