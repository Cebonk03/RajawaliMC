package me.lucko.spark.paper.lib.adventure.pagination;

import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

final class PaginationBuilder implements Pagination.Builder {
   private int width = 55;
   private int resultsPerPage = 6;
   private char lineCharacter = '-';
   private Style lineStyle = Pagination.LINE_STYLE;
   private Pagination.Renderer renderer = Pagination.DEFAULT_RENDERER;
   private char previousPageButtonCharacter = 171;
   private Style previousPageButtonStyle = Pagination.PREVIOUS_PAGE_BUTTON_STYLE;
   private char nextPageButtonCharacter = 187;
   private Style nextPageButtonStyle = Pagination.NEXT_PAGE_BUTTON_STYLE;

   @Override
   public Pagination.@NotNull Builder width(final int width) {
      this.width = width;
      return this;
   }

   @Override
   public Pagination.@NotNull Builder resultsPerPage(final @Range(from = 0L, to = 2147483647L) int resultsPerPage) {
      this.resultsPerPage = resultsPerPage;
      return this;
   }

   @Override
   public Pagination.@NotNull Builder renderer(final Pagination.@NotNull Renderer renderer) {
      this.renderer = renderer;
      return this;
   }

   @Override
   public Pagination.@NotNull Builder line(@NotNull final Consumer<Pagination.Builder.CharacterAndStyle> line) {
      line.accept(new Pagination.Builder.CharacterAndStyle() {
         @NotNull
         @Override
         public Pagination.Builder.CharacterAndStyle character(final char character) {
            PaginationBuilder.this.lineCharacter = character;
            return this;
         }

         @NotNull
         @Override
         public Pagination.Builder.CharacterAndStyle style(@NotNull final Style style) {
            PaginationBuilder.this.lineStyle = style;
            return this;
         }
      });
      return this;
   }

   @Override
   public Pagination.@NotNull Builder previousButton(@NotNull final Consumer<Pagination.Builder.CharacterAndStyle> previousButton) {
      previousButton.accept(new Pagination.Builder.CharacterAndStyle() {
         @NotNull
         @Override
         public Pagination.Builder.CharacterAndStyle character(final char character) {
            PaginationBuilder.this.previousPageButtonCharacter = character;
            return this;
         }

         @NotNull
         @Override
         public Pagination.Builder.CharacterAndStyle style(@NotNull final Style style) {
            PaginationBuilder.this.previousPageButtonStyle = style;
            return this;
         }
      });
      return this;
   }

   @Override
   public Pagination.@NotNull Builder nextButton(@NotNull final Consumer<Pagination.Builder.CharacterAndStyle> nextButton) {
      nextButton.accept(new Pagination.Builder.CharacterAndStyle() {
         @NotNull
         @Override
         public Pagination.Builder.CharacterAndStyle character(final char character) {
            PaginationBuilder.this.nextPageButtonCharacter = character;
            return this;
         }

         @NotNull
         @Override
         public Pagination.Builder.CharacterAndStyle style(@NotNull final Style style) {
            PaginationBuilder.this.nextPageButtonStyle = style;
            return this;
         }
      });
      return this;
   }

   @NotNull
   @Override
   public <T> Pagination<T> build(
      @NotNull final Component title, final Pagination.Renderer.@NotNull RowRenderer<T> rowRenderer, final Pagination.@NotNull PageCommandFunction pageCommand
   ) {
      return new PaginationImpl<>(
         this.width,
         this.resultsPerPage,
         this.renderer,
         this.lineCharacter,
         this.lineStyle,
         this.previousPageButtonCharacter,
         this.previousPageButtonStyle,
         this.nextPageButtonCharacter,
         this.nextPageButtonStyle,
         title,
         rowRenderer,
         pageCommand
      );
   }
}
