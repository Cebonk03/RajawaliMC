// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import java.util.Collections;
import java.util.Iterator;
import org.bukkit.material.MaterialData;
import org.bukkit.Bukkit;
import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Objects;
import org.bukkit.Tag;
import java.util.Arrays;
import org.bukkit.Material;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.function.Predicate;

public interface RecipeChoice extends Predicate<ItemStack>, Cloneable
{
    @NotNull
    default RecipeChoice empty() {
        return EmptyRecipeChoice.INSTANCE;
    }
    
    @Deprecated(since = "1.13.1")
    @NotNull
    ItemStack getItemStack();
    
    @NotNull
    RecipeChoice clone();
    
    boolean test(@NotNull final ItemStack p0);
    
    @ApiStatus.Internal
    @NotNull
    default RecipeChoice validate(final boolean allowEmptyRecipes) {
        return this;
    }
    
    public static class MaterialChoice implements RecipeChoice
    {
        private List<Material> choices;
        
        public MaterialChoice(@NotNull final Material choice) {
            this(Arrays.asList(choice));
        }
        
        public MaterialChoice(@NotNull final Material... choices) {
            this(Arrays.asList(choices));
        }
        
        public MaterialChoice(@NotNull final Tag<Material> choices) {
            this(new ArrayList<Material>(Objects.requireNonNull(choices, "Cannot create a material choice with null tag").getValues()));
        }
        
        public MaterialChoice(@NotNull final List<Material> choices) {
            Preconditions.checkArgument(choices != null, (Object)"choices");
            Preconditions.checkArgument(!choices.isEmpty(), (Object)"Must have at least one choice");
            this.choices = new ArrayList<Material>(choices.size());
            for (Material choice : choices) {
                Preconditions.checkArgument(choice != null, (Object)"Cannot have null choice");
                if (choice.isLegacy()) {
                    choice = Bukkit.getUnsafe().fromLegacy(new MaterialData(choice, (byte)0), true);
                }
                Preconditions.checkArgument(!choice.isAir(), (Object)"Cannot have empty/air choice");
                Preconditions.checkArgument(choice.isItem(), "Cannot have non-item choice %s", choice);
                this.choices.add(choice);
            }
        }
        
        @Override
        public boolean test(@NotNull final ItemStack t) {
            for (final Material match : this.choices) {
                if (t.getType() == match) {
                    return true;
                }
            }
            return false;
        }
        
        @NotNull
        @Override
        public ItemStack getItemStack() {
            final ItemStack stack = new ItemStack(this.choices.get(0));
            if (this.choices.size() > 1) {
                stack.setDurability((short)32767);
            }
            return stack;
        }
        
        @NotNull
        public List<Material> getChoices() {
            return Collections.unmodifiableList((List<? extends Material>)this.choices);
        }
        
        @NotNull
        @Override
        public MaterialChoice clone() {
            try {
                final MaterialChoice clone = (MaterialChoice)super.clone();
                clone.choices = new ArrayList<Material>(this.choices);
                return clone;
            }
            catch (final CloneNotSupportedException ex) {
                throw new AssertionError((Object)ex);
            }
        }
        
        @Override
        public int hashCode() {
            int hash = 3;
            hash = 37 * hash + Objects.hashCode(this.choices);
            return hash;
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (this.getClass() != obj.getClass()) {
                return false;
            }
            final MaterialChoice other = (MaterialChoice)obj;
            return Objects.equals(this.choices, other.choices);
        }
        
        @Override
        public String toString() {
            return "MaterialChoice{choices=" + String.valueOf(this.choices);
        }
        
        @NotNull
        @Override
        public RecipeChoice validate(final boolean allowEmptyRecipes) {
            if (this.choices.stream().anyMatch(Material::isAir)) {
                throw new IllegalArgumentException("RecipeChoice.MaterialChoice cannot contain air");
            }
            return this;
        }
    }
    
    public static class ExactChoice implements RecipeChoice
    {
        private List<ItemStack> choices;
        
        public ExactChoice(@NotNull final ItemStack stack) {
            this(Arrays.asList(stack));
        }
        
        public ExactChoice(@NotNull final ItemStack... stacks) {
            this(Arrays.asList(stacks));
        }
        
        public ExactChoice(@NotNull final List<ItemStack> choices) {
            Preconditions.checkArgument(choices != null, (Object)"choices");
            Preconditions.checkArgument(!choices.isEmpty(), (Object)"Must have at least one choice");
            for (final ItemStack choice : choices) {
                Preconditions.checkArgument(choice != null, (Object)"Cannot have null choice");
                Preconditions.checkArgument(!choice.getType().isAir(), (Object)"Cannot have empty/air choice");
            }
            this.choices = new ArrayList<ItemStack>(choices);
        }
        
        @NotNull
        @Override
        public ItemStack getItemStack() {
            return this.choices.get(0).clone();
        }
        
        @NotNull
        public List<ItemStack> getChoices() {
            return Collections.unmodifiableList((List<? extends ItemStack>)this.choices);
        }
        
        @NotNull
        @Override
        public ExactChoice clone() {
            try {
                final ExactChoice clone = (ExactChoice)super.clone();
                clone.choices = new ArrayList<ItemStack>(this.choices.size());
                for (final ItemStack choice : this.choices) {
                    clone.choices.add(choice.clone());
                }
                return clone;
            }
            catch (final CloneNotSupportedException ex) {
                throw new AssertionError((Object)ex);
            }
        }
        
        @Override
        public boolean test(@NotNull final ItemStack t) {
            for (final ItemStack match : this.choices) {
                if (t.isSimilar(match)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            int hash = 7;
            hash = 41 * hash + Objects.hashCode(this.choices);
            return hash;
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (this.getClass() != obj.getClass()) {
                return false;
            }
            final ExactChoice other = (ExactChoice)obj;
            return Objects.equals(this.choices, other.choices);
        }
        
        @Override
        public String toString() {
            return "ExactChoice{choices=" + String.valueOf(this.choices);
        }
        
        @NotNull
        @Override
        public RecipeChoice validate(final boolean allowEmptyRecipes) {
            if (this.choices.stream().anyMatch(s -> s.getType().isAir())) {
                throw new IllegalArgumentException("RecipeChoice.ExactChoice cannot contain air");
            }
            return this;
        }
    }
}
