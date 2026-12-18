// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.Iterator;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import java.util.Collection;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.ArrayList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import java.util.List;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public class KnowledgeBookItem extends Item
{
    private static final Logger LOGGER;
    
    public KnowledgeBookItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final List<ResourceKey<Recipe<?>>> list = itemInHand.getOrDefault(DataComponents.RECIPES, List.of());
        itemInHand.consume(1, player);
        if (list.isEmpty()) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            final RecipeManager recipeManager = level.getServer().getRecipeManager();
            final List<RecipeHolder<?>> list2 = new ArrayList<RecipeHolder<?>>(list.size());
            for (final ResourceKey<Recipe<?>> resourceKey : list) {
                final Optional<RecipeHolder<?>> optional = recipeManager.byKey(resourceKey);
                if (!optional.isPresent()) {
                    KnowledgeBookItem.LOGGER.error("Invalid recipe: {}", resourceKey);
                    return InteractionResult.FAIL;
                }
                list2.add(optional.get());
            }
            player.awardRecipes(list2);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResult.SUCCESS;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
