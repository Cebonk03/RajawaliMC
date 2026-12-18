// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.function.Function;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class RecipeCraftedTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final ResourceKey<Recipe<?>> recipeId, final List<ItemStack> ingredients) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(recipeId, ingredients));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, ResourceKey<Recipe<?>> recipeId, List<ItemPredicate> ingredients) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> craftedItem(final ResourceKey<Recipe<?>> recipeId, final List<ItemPredicate.Builder> ingredients) {
            return CriteriaTriggers.RECIPE_CRAFTED.createCriterion(new TriggerInstance(Optional.empty(), recipeId, ingredients.stream().map((Function<? super Object, ? extends ItemPredicate>)ItemPredicate.Builder::build).toList()));
        }
        
        public static Criterion<TriggerInstance> craftedItem(final ResourceKey<Recipe<?>> recipeId) {
            return CriteriaTriggers.RECIPE_CRAFTED.createCriterion(new TriggerInstance(Optional.empty(), recipeId, List.of()));
        }
        
        public static Criterion<TriggerInstance> crafterCraftedItem(final ResourceKey<Recipe<?>> recipeId) {
            return CriteriaTriggers.CRAFTER_RECIPE_CRAFTED.createCriterion(new TriggerInstance(Optional.empty(), recipeId, List.of()));
        }
        
        boolean matches(final ResourceKey<Recipe<?>> recipeId, final List<ItemStack> ingredients) {
            if (recipeId != this.recipeId) {
                return false;
            }
            final List<ItemStack> list = new ArrayList<ItemStack>(ingredients);
            for (final ItemPredicate itemPredicate : this.ingredients) {
                boolean flag = false;
                final Iterator<ItemStack> iterator = list.iterator();
                while (iterator.hasNext()) {
                    if (itemPredicate.test(iterator.next())) {
                        iterator.remove();
                        flag = true;
                        break;
                    }
                }
                if (!flag) {
                    return false;
                }
            }
            return true;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), Recipe.KEY_CODEC.fieldOf("recipe_id").forGetter(TriggerInstance::recipeId), ItemPredicate.CODEC.listOf().optionalFieldOf("ingredients", List.of()).forGetter(TriggerInstance::ingredients)).apply(instance, TriggerInstance::new));
        }
    }
}
