// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import java.util.Objects;
import net.minecraft.network.protocol.game.ClientboundRecipeBookSettingsPacket;
import java.util.function.Predicate;
import java.util.function.Consumer;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.network.protocol.game.ClientboundRecipeBookRemovePacket;
import com.google.common.collect.Lists;
import org.bukkit.event.player.PlayerRecipeDiscoverEvent;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket;
import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.Collection;
import com.google.common.collect.Sets;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import java.util.Set;
import org.slf4j.Logger;

public class ServerRecipeBook extends RecipeBook
{
    public static final String RECIPE_BOOK_TAG = "recipeBook";
    private static final Logger LOGGER;
    private final DisplayResolver displayResolver;
    @VisibleForTesting
    public final Set<ResourceKey<Recipe<?>>> known;
    @VisibleForTesting
    protected final Set<ResourceKey<Recipe<?>>> highlight;
    
    public ServerRecipeBook(final DisplayResolver displayResolver) {
        this.known = Sets.newIdentityHashSet();
        this.highlight = Sets.newIdentityHashSet();
        this.displayResolver = displayResolver;
    }
    
    public void add(final ResourceKey<Recipe<?>> recipe) {
        this.known.add(recipe);
    }
    
    public boolean contains(final ResourceKey<Recipe<?>> recipe) {
        return this.known.contains(recipe);
    }
    
    public void remove(final ResourceKey<Recipe<?>> recipe) {
        this.known.remove(recipe);
        this.highlight.remove(recipe);
    }
    
    public void removeHighlight(final ResourceKey<Recipe<?>> recipe) {
        this.highlight.remove(recipe);
    }
    
    private void addHighlight(final ResourceKey<Recipe<?>> recipe) {
        this.highlight.add(recipe);
    }
    
    public int addRecipes(final Collection<RecipeHolder<?>> recipes, final ServerPlayer player) {
        final List<ClientboundRecipeBookAddPacket.Entry> list = new ArrayList<ClientboundRecipeBookAddPacket.Entry>();
        for (final RecipeHolder<?> recipeHolder : recipes) {
            final ResourceKey<Recipe<?>> resourceKey = recipeHolder.id();
            if (!this.known.contains(resourceKey) && !((Recipe)recipeHolder.value()).isSpecial()) {
                final PlayerRecipeDiscoverEvent event = CraftEventFactory.callPlayerRecipeListUpdateEvent(player, recipeHolder);
                if (event.isCancelled()) {
                    continue;
                }
                this.add(resourceKey);
                this.addHighlight(resourceKey);
                this.displayResolver.displaysForRecipe(resourceKey, entry -> list.add(new ClientboundRecipeBookAddPacket.Entry(entry, event.shouldShowNotification(), true)));
                CriteriaTriggers.RECIPE_UNLOCKED.trigger(player, recipeHolder);
            }
        }
        if (!list.isEmpty() && player.connection != null) {
            player.connection.send(new ClientboundRecipeBookAddPacket(list, false));
        }
        return list.size();
    }
    
    public int removeRecipes(final Collection<RecipeHolder<?>> recipes, final ServerPlayer player) {
        final List<RecipeDisplayId> list = (List<RecipeDisplayId>)Lists.newArrayList();
        for (final RecipeHolder<?> recipeHolder : recipes) {
            final ResourceKey<Recipe<?>> resourceKey = recipeHolder.id();
            if (this.known.contains(resourceKey)) {
                this.remove(resourceKey);
                this.displayResolver.displaysForRecipe(resourceKey, entry -> list.add(entry.id()));
            }
        }
        if (!list.isEmpty() && player.connection != null) {
            player.connection.send(new ClientboundRecipeBookRemovePacket(list));
        }
        return list.size();
    }
    
    private void loadRecipes(final List<ResourceKey<Recipe<?>>> recipes, final Consumer<ResourceKey<Recipe<?>>> output, final Predicate<ResourceKey<Recipe<?>>> isRecognized) {
        for (final ResourceKey<Recipe<?>> resourceKey : recipes) {
            if (!isRecognized.test(resourceKey)) {
                ServerRecipeBook.LOGGER.error("Tried to load unrecognized recipe: {} removed now.", resourceKey);
            }
            else {
                output.accept(resourceKey);
            }
        }
    }
    
    public void sendInitialRecipeBook(final ServerPlayer player) {
        player.connection.send(new ClientboundRecipeBookSettingsPacket(this.getBookSettings().copy()));
        final List<ClientboundRecipeBookAddPacket.Entry> list = new ArrayList<ClientboundRecipeBookAddPacket.Entry>(this.known.size());
        for (final ResourceKey<Recipe<?>> resourceKey : this.known) {
            this.displayResolver.displaysForRecipe(resourceKey, entry -> list.add(new ClientboundRecipeBookAddPacket.Entry(entry, false, this.highlight.contains(resourceKey))));
        }
        player.connection.send(new ClientboundRecipeBookAddPacket(list, true));
    }
    
    public void copyOverData(final ServerRecipeBook other) {
        this.apply(other.pack());
    }
    
    public Packed pack() {
        return new Packed(super.bookSettings.copy(), List.copyOf((Collection<? extends ResourceKey<Recipe<?>>>)this.known), List.copyOf((Collection<? extends ResourceKey<Recipe<?>>>)this.highlight));
    }
    
    private void apply(final Packed recipeBook) {
        this.known.clear();
        this.highlight.clear();
        super.bookSettings.replaceFrom(recipeBook.settings);
        this.known.addAll(recipeBook.known);
        this.highlight.addAll(recipeBook.highlight);
    }
    
    public void loadUntrusted(final Packed recipeBook, final Predicate<ResourceKey<Recipe<?>>> predicate) {
        super.bookSettings.replaceFrom(recipeBook.settings);
        final List<ResourceKey<Recipe<?>>> known = recipeBook.known;
        final Set<ResourceKey<Recipe<?>>> known2 = this.known;
        Objects.requireNonNull(known2);
        this.loadRecipes(known, (Consumer<ResourceKey<Recipe<?>>>)known2::add, predicate);
        final List<ResourceKey<Recipe<?>>> highlight = recipeBook.highlight;
        final Set<ResourceKey<Recipe<?>>> highlight2 = this.highlight;
        Objects.requireNonNull(highlight2);
        this.loadRecipes(highlight, (Consumer<ResourceKey<Recipe<?>>>)highlight2::add, predicate);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record Packed(RecipeBookSettings settings, List<ResourceKey<Recipe<?>>> known, List<ResourceKey<Recipe<?>>> highlight) {
        public static final Codec<Packed> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(RecipeBookSettings.MAP_CODEC.forGetter(Packed::settings), Recipe.KEY_CODEC.listOf().fieldOf("recipes").forGetter(Packed::known), Recipe.KEY_CODEC.listOf().fieldOf("toBeDisplayed").forGetter(Packed::highlight)).apply(instance, Packed::new));
        }
    }
    
    @FunctionalInterface
    public interface DisplayResolver
    {
        void displaysForRecipe(final ResourceKey<Recipe<?>> p0, final Consumer<RecipeDisplayEntry> p1);
    }
}
