// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Collections;
import java.util.Map;
import java.util.Iterator;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import java.util.List;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.KnowledgeBookMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaKnowledgeBook extends CraftMetaItem implements KnowledgeBookMeta
{
    static final ItemMetaKeyType<List<ResourceKey<Recipe<?>>>> BOOK_RECIPES;
    static final int MAX_RECIPES = 32767;
    protected List<NamespacedKey> recipes;
    
    CraftMetaKnowledgeBook(final CraftMetaItem meta) {
        super(meta);
        this.recipes = new ArrayList<NamespacedKey>();
        if (meta instanceof final CraftMetaKnowledgeBook bookMeta) {
            this.recipes.addAll(bookMeta.recipes);
        }
    }
    
    CraftMetaKnowledgeBook(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        this.recipes = new ArrayList<NamespacedKey>();
        CraftMetaItem.getOrEmpty(tag, CraftMetaKnowledgeBook.BOOK_RECIPES).ifPresent(recipes -> {
            recipes.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final ResourceKey<?> recipe = iterator.next();
                this.addRecipe(CraftNamespacedKey.fromMinecraft(recipe.identifier()));
            }
        });
    }
    
    CraftMetaKnowledgeBook(final Map<String, Object> map) {
        super(map);
        this.recipes = new ArrayList<NamespacedKey>();
        final Iterable<?> pages = SerializableMeta.getObject(Iterable.class, map, ((ItemMetaKey)CraftMetaKnowledgeBook.BOOK_RECIPES).BUKKIT, true);
        if (pages != null) {
            for (final Object page : pages) {
                if (page instanceof String) {
                    this.addRecipe(CraftNamespacedKey.fromString((String)page));
                }
            }
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasRecipes()) {
            final List<ResourceKey<Recipe<?>>> list = new ArrayList<ResourceKey<Recipe<?>>>();
            for (final NamespacedKey recipe : this.recipes) {
                list.add(CraftRecipe.toMinecraft(recipe));
            }
            tag.put(CraftMetaKnowledgeBook.BOOK_RECIPES, list);
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isBookEmpty();
    }
    
    boolean isBookEmpty() {
        return !this.hasRecipes();
    }
    
    @Override
    public boolean hasRecipes() {
        return !this.recipes.isEmpty();
    }
    
    @Override
    public void addRecipe(final NamespacedKey... recipes) {
        for (final NamespacedKey recipe : recipes) {
            if (recipe != null) {
                if (this.recipes.size() >= 32767) {
                    return;
                }
                this.recipes.add(recipe);
            }
        }
    }
    
    @Override
    public List<NamespacedKey> getRecipes() {
        return Collections.unmodifiableList((List<? extends NamespacedKey>)this.recipes);
    }
    
    @Override
    public void setRecipes(final List<NamespacedKey> recipes) {
        this.recipes.clear();
        for (final NamespacedKey recipe : recipes) {
            this.addRecipe(recipe);
        }
    }
    
    @Override
    public CraftMetaKnowledgeBook clone() {
        final CraftMetaKnowledgeBook meta = (CraftMetaKnowledgeBook)super.clone();
        meta.recipes = new ArrayList<NamespacedKey>(this.recipes);
        return meta;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasRecipes()) {
            hash = 61 * hash + 17 * this.recipes.hashCode();
        }
        return (original != hash) ? (CraftMetaKnowledgeBook.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaKnowledgeBook other) {
            return this.hasRecipes() ? (other.hasRecipes() && this.recipes.equals(other.recipes)) : (!other.hasRecipes());
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaKnowledgeBook || this.isBookEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasRecipes()) {
            final List<String> recipesString = new ArrayList<String>();
            for (final NamespacedKey recipe : this.recipes) {
                recipesString.add(recipe.toString());
            }
            builder.put(((ItemMetaKey)CraftMetaKnowledgeBook.BOOK_RECIPES).BUKKIT, recipesString);
        }
        return builder;
    }
    
    static {
        BOOK_RECIPES = new ItemMetaKeyType<List<ResourceKey<Recipe<?>>>>(DataComponents.RECIPES, "Recipes");
    }
}
