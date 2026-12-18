// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.adventure.pagination;

import net.kyori.adventure.text.ComponentBuilder;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import java.util.List;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.format.Style;

@FunctionalInterface
public interface Pagination<T>
{
    public static final int WIDTH = 55;
    public static final int RESULTS_PER_PAGE = 6;
    public static final char LINE_CHARACTER = '-';
    public static final Style LINE_STYLE = Style.style(NamedTextColor.DARK_GRAY);
    public static final char PREVIOUS_PAGE_BUTTON_CHARACTER = '«';
    public static final Style PREVIOUS_PAGE_BUTTON_STYLE = Style.style(new StyleBuilderApplicable[] { NamedTextColor.RED, HoverEvent.showText(Component.text("Previous Page", NamedTextColor.RED)) });
    public static final char NEXT_PAGE_BUTTON_CHARACTER = '»';
    public static final Style NEXT_PAGE_BUTTON_STYLE = Style.style(new StyleBuilderApplicable[] { NamedTextColor.GREEN, HoverEvent.showText(Component.text("Next Page", NamedTextColor.GREEN)) });
    public static final Renderer DEFAULT_RENDERER = new Renderer() {
        @Override
        public String toString() {
            return "Pagination.DEFAULT_RENDERER";
        }
    };
    
    @NotNull
    default Builder builder() {
        return new PaginationBuilder();
    }
    
    @NotNull
    List<Component> render(@NotNull final Collection<? extends T> content, final int page);
    
    public interface Renderer
    {
        public static final Component GRAY_LEFT_ROUND_BRACKET = Component.text("(", NamedTextColor.GRAY);
        public static final Component GRAY_LEFT_SQUARE_BRACKET = Component.text("[", NamedTextColor.GRAY);
        public static final Component GRAY_RIGHT_ROUND_BRACKET = Component.text(")", NamedTextColor.GRAY);
        public static final Component GRAY_RIGHT_SQUARE_BRACKET = Component.text("]", NamedTextColor.GRAY);
        public static final Component GRAY_FORWARD_SLASH = Component.text("/", NamedTextColor.GRAY);
        
        @NotNull
        default Component renderEmpty() {
            return Component.text("No results match.", NamedTextColor.GRAY);
        }
        
        @NotNull
        default Component renderUnknownPage(final int page, final int pages) {
            return Component.text("Unknown page selected. " + pages + " total pages.", NamedTextColor.GRAY);
        }
        
        @NotNull
        default Component renderHeader(@NotNull final Component title, final int page, final int pages) {
            return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.space())).append(title)).append(Component.space())).append(Renderer.GRAY_LEFT_ROUND_BRACKET)).append(Component.text(page, NamedTextColor.WHITE))).append(Renderer.GRAY_FORWARD_SLASH)).append(Component.text(pages, NamedTextColor.WHITE))).append(Renderer.GRAY_RIGHT_ROUND_BRACKET)).append(Component.space())).build();
        }
        
        @NotNull
        default Component renderPreviousPageButton(final char character, @NotNull final Style style, @NotNull final ClickEvent clickEvent) {
            return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.space())).append(Renderer.GRAY_LEFT_SQUARE_BRACKET)).append(Component.text(character, style.clickEvent(clickEvent)))).append(Renderer.GRAY_RIGHT_SQUARE_BRACKET)).append(Component.space())).build();
        }
        
        @NotNull
        default Component renderNextPageButton(final char character, @NotNull final Style style, @NotNull final ClickEvent clickEvent) {
            return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.space())).append(Renderer.GRAY_LEFT_SQUARE_BRACKET)).append(Component.text(character, style.clickEvent(clickEvent)))).append(Renderer.GRAY_RIGHT_SQUARE_BRACKET)).append(Component.space())).build();
        }
        
        @FunctionalInterface
        public interface RowRenderer<T>
        {
            @NotNull
            Collection<Component> renderRow(@Nullable final T value, final int index);
        }
    }
    
    public interface Builder
    {
        @NotNull
        Builder width(final int width);
        
        @NotNull
        Builder resultsPerPage(final int resultsPerPage);
        
        @NotNull
        Builder renderer(@NotNull final Renderer renderer);
        
        @NotNull
        Builder line(@NotNull final Consumer<Builder.CharacterAndStyle> line);
        
        @NotNull
        Builder previousButton(@NotNull final Consumer<Builder.CharacterAndStyle> previousButton);
        
        @NotNull
        Builder nextButton(@NotNull final Consumer<Builder.CharacterAndStyle> nextButton);
        
        @NotNull
         <T> Pagination<T> build(@NotNull final Component title, final Renderer.RowRenderer<T> rowRenderer, @NotNull final Pagination.PageCommandFunction pageCommand);
    }
}
