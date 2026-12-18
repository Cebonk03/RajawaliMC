package org.bukkit.inventory;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.material.MaterialData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface RecipeChoice extends Predicate<ItemStack>, Cloneable {
   @NotNull
   static RecipeChoice empty() {
      return EmptyRecipeChoice.INSTANCE;
   }

   @Deprecated(since = "1.13.1")
   @NotNull
   ItemStack getItemStack();

   @NotNull
   RecipeChoice clone();

   boolean test(@NotNull ItemStack var1);

   @Internal
   @NotNull
   default RecipeChoice validate(boolean allowEmptyRecipes) {
      return this;
   }

   class ExactChoice implements RecipeChoice {
      private List<ItemStack> choices;

      public ExactChoice(@NotNull ItemStack stack) {
         this(Arrays.asList(stack));
      }

      public ExactChoice(@NotNull ItemStack... stacks) {
         this(Arrays.asList(stacks));
      }

      public ExactChoice(@NotNull List<ItemStack> choices) {
         Preconditions.checkArgument(choices != null, "choices");
         Preconditions.checkArgument(!choices.isEmpty(), "Must have at least one choice");

         for (ItemStack choice : choices) {
            Preconditions.checkArgument(choice != null, "Cannot have null choice");
            Preconditions.checkArgument(!choice.getType().isAir(), "Cannot have empty/air choice");
         }

         this.choices = new ArrayList<>(choices);
      }

      @NotNull
      @Override
      public ItemStack getItemStack() {
         return this.choices.get(0).clone();
      }

      @NotNull
      public List<ItemStack> getChoices() {
         return Collections.unmodifiableList(this.choices);
      }

      @NotNull
      public RecipeChoice.ExactChoice clone() {
         try {
            RecipeChoice.ExactChoice clone = (RecipeChoice.ExactChoice)super.clone();
            clone.choices = new ArrayList<>(this.choices.size());

            for (ItemStack choice : this.choices) {
               clone.choices.add(choice.clone());
            }

            return clone;
         } catch (CloneNotSupportedException ex) {
            throw new AssertionError(ex);
         }
      }

      @Override
      public boolean test(@NotNull ItemStack t) {
         for (ItemStack match : this.choices) {
            if (t.isSimilar(match)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public int hashCode() {
         int hash = 7;
         return 41 * hash + Objects.hashCode(this.choices);
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         }

         if (obj == null) {
            return false;
         }

         if (this.getClass() != obj.getClass()) {
            return false;
         }

         RecipeChoice.ExactChoice other = (RecipeChoice.ExactChoice)obj;
         return Objects.equals(this.choices, other.choices);
      }

      @Override
      public String toString() {
         return "ExactChoice{choices=" + this.choices + "}";
      }

      @NotNull
      @Override
      public RecipeChoice validate(boolean allowEmptyRecipes) {
         if (this.choices.stream().anyMatch(s -> s.getType().isAir())) {
            throw new IllegalArgumentException("RecipeChoice.ExactChoice cannot contain air");
         } else {
            return this;
         }
      }
   }

   class MaterialChoice implements RecipeChoice {
      private List<Material> choices;

      public MaterialChoice(@NotNull Material choice) {
         this(Arrays.asList(choice));
      }

      public MaterialChoice(@NotNull Material... choices) {
         this(Arrays.asList(choices));
      }

      public MaterialChoice(@NotNull Tag<Material> choices) {
         this(new ArrayList<>(Objects.requireNonNull(choices, "Cannot create a material choice with null tag").getValues()));
      }

      public MaterialChoice(@NotNull List<Material> choices) {
         Preconditions.checkArgument(choices != null, "choices");
         Preconditions.checkArgument(!choices.isEmpty(), "Must have at least one choice");
         this.choices = new ArrayList<>(choices.size());

         for (Material choice : choices) {
            Preconditions.checkArgument(choice != null, "Cannot have null choice");
            if (choice.isLegacy()) {
               choice = Bukkit.getUnsafe().fromLegacy(new MaterialData(choice, (byte)0), true);
            }

            Preconditions.checkArgument(!choice.isAir(), "Cannot have empty/air choice");
            Preconditions.checkArgument(choice.isItem(), "Cannot have non-item choice %s", choice);
            this.choices.add(choice);
         }
      }

      @Override
      public boolean test(@NotNull ItemStack t) {
         for (Material match : this.choices) {
            if (t.getType() == match) {
               return true;
            }
         }

         return false;
      }

      @NotNull
      @Override
      public ItemStack getItemStack() {
         ItemStack stack = new ItemStack(this.choices.get(0));
         if (this.choices.size() > 1) {
            stack.setDurability((short)32767);
         }

         return stack;
      }

      @NotNull
      public List<Material> getChoices() {
         return Collections.unmodifiableList(this.choices);
      }

      @NotNull
      public RecipeChoice.MaterialChoice clone() {
         try {
            RecipeChoice.MaterialChoice clone = (RecipeChoice.MaterialChoice)super.clone();
            clone.choices = new ArrayList<>(this.choices);
            return clone;
         } catch (CloneNotSupportedException ex) {
            throw new AssertionError(ex);
         }
      }

      @Override
      public int hashCode() {
         int hash = 3;
         return 37 * hash + Objects.hashCode(this.choices);
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         }

         if (obj == null) {
            return false;
         }

         if (this.getClass() != obj.getClass()) {
            return false;
         }

         RecipeChoice.MaterialChoice other = (RecipeChoice.MaterialChoice)obj;
         return Objects.equals(this.choices, other.choices);
      }

      @Override
      public String toString() {
         return "MaterialChoice{choices=" + this.choices + "}";
      }

      @NotNull
      @Override
      public RecipeChoice validate(boolean allowEmptyRecipes) {
         if (this.choices.stream().anyMatch(Material::isAir)) {
            throw new IllegalArgumentException("RecipeChoice.MaterialChoice cannot contain air");
         } else {
            return this;
         }
      }
   }
}
