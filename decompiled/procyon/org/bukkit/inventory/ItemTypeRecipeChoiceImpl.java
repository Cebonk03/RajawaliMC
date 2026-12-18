// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import java.util.Objects;
import java.util.Iterator;
import java.util.Collections;
import net.kyori.adventure.key.Key;
import java.util.ArrayList;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.Registry;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import java.util.List;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.jspecify.annotations.NullMarked;

@NullMarked
final class ItemTypeRecipeChoiceImpl extends RecipeChoice.MaterialChoice implements RecipeChoice.ItemTypeChoice
{
    private final RegistryKeySet<ItemType> itemTypes;
    private List<Material> legacyChoices;
    
    ItemTypeRecipeChoiceImpl(final RegistryKeySet<ItemType> itemTypes) {
        Preconditions.checkArgument(!itemTypes.isEmpty(), (Object)"ItemTypeChoice cannot be empty");
        Preconditions.checkArgument(!itemTypes.contains(ItemTypeKeys.AIR), (Object)"ItemTypeChoice cannot contain minecraft:air");
        this.itemTypes = itemTypes;
    }
    
    @Deprecated(since = "1.13.1")
    @Override
    public ItemStack getItemStack() {
        final ItemType type = Registry.ITEM.getOrThrow(this.itemTypes.iterator().next());
        final ItemStack item = type.createItemStack();
        if (this.itemTypes.size() > 1) {
            item.setDurability((short)32767);
        }
        return item;
    }
    
    @Override
    public ItemTypeRecipeChoiceImpl clone() {
        return new ItemTypeRecipeChoiceImpl(this.itemTypes);
    }
    
    @Override
    public boolean test(final ItemStack itemStack) {
        return this.itemTypes.contains(RegistryKey.ITEM.typedKey(itemStack.getType().key()));
    }
    
    @Override
    public RecipeChoice validate(final boolean allowEmptyRecipes) {
        Preconditions.checkArgument(!this.itemTypes.contains(ItemTypeKeys.AIR), (Object)"ItemTypeChoice cannot contain minecraft:air");
        return this;
    }
    
    @Override
    public RegistryKeySet<ItemType> itemTypes() {
        return this.itemTypes;
    }
    
    @Override
    public List<Material> getChoices() {
        if (this.legacyChoices == null) {
            final List<Material> choices = new ArrayList<Material>();
            for (final TypedKey<ItemType> itemTypeKey : this.itemTypes) {
                choices.add(Registry.MATERIAL.getOrThrow(itemTypeKey));
            }
            this.legacyChoices = Collections.unmodifiableList((List<? extends Material>)choices);
        }
        return this.legacyChoices;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        final ItemTypeRecipeChoiceImpl that = (ItemTypeRecipeChoiceImpl)obj;
        return Objects.equals(this.itemTypes, that.itemTypes);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.itemTypes);
    }
    
    @Override
    public String toString() {
        return "ItemTypeRecipeChoiceImpl[itemTypes=" + String.valueOf(this.itemTypes);
    }
}
