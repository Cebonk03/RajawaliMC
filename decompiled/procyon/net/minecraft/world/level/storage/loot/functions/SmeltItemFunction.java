// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class SmeltItemFunction extends LootItemConditionalFunction
{
    private static final Logger LOGGER;
    public static final MapCodec<SmeltItemFunction> CODEC;
    
    private SmeltItemFunction(final List<LootItemCondition> predicates) {
        super(predicates);
    }
    
    @Override
    public LootItemFunctionType<SmeltItemFunction> getType() {
        return LootItemFunctions.FURNACE_SMELT;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }
        final SingleRecipeInput singleRecipeInput = new SingleRecipeInput(stack);
        final Optional<RecipeHolder<SmeltingRecipe>> recipeFor = context.getLevel().recipeAccess().getRecipeFor(RecipeType.SMELTING, singleRecipeInput, context.getLevel());
        if (recipeFor.isPresent()) {
            final ItemStack itemStack = recipeFor.get().value().assemble(singleRecipeInput, (HolderLookup.Provider)context.getLevel().registryAccess());
            if (!itemStack.isEmpty()) {
                return itemStack.copyWithCount(stack.getCount());
            }
        }
        SmeltItemFunction.LOGGER.warn("Couldn't smelt {} because there is no smelting recipe", stack);
        return stack;
    }
    
    public static Builder<?> smelted() {
        return LootItemConditionalFunction.simpleBuilder((Function<List<LootItemCondition>, LootItemFunction>)SmeltItemFunction::new);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).apply(instance, SmeltItemFunction::new));
    }
}
