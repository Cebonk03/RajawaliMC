// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.entity.player.Player;
import org.bukkit.entity.HumanEntity;
import java.util.Iterator;
import net.minecraft.world.item.trading.MerchantOffers;
import java.util.Collection;
import com.google.common.collect.Lists;
import net.minecraft.world.item.trading.MerchantOffer;
import com.google.common.base.Function;
import org.bukkit.inventory.MerchantRecipe;
import java.util.List;
import org.bukkit.inventory.Merchant;

public interface CraftMerchant extends Merchant
{
    net.minecraft.world.item.trading.Merchant getMerchant();
    
    default List<MerchantRecipe> getRecipes() {
        return List.copyOf((Collection<? extends MerchantRecipe>)Lists.transform((List<Object>)this.getMerchant().getOffers(), (Function<? super Object, ?>)new Function<MerchantOffer, MerchantRecipe>(this) {
            @Override
            public MerchantRecipe apply(final MerchantOffer recipe) {
                return recipe.asBukkit();
            }
        }));
    }
    
    default void setRecipes(final List<MerchantRecipe> recipes) {
        final MerchantOffers recipesList = this.getMerchant().getOffers();
        recipesList.clear();
        for (final MerchantRecipe recipe : recipes) {
            recipesList.add(CraftMerchantRecipe.fromBukkit(recipe).toMinecraft());
        }
    }
    
    default MerchantRecipe getRecipe(final int i) {
        return this.getMerchant().getOffers().get(i).asBukkit();
    }
    
    default void setRecipe(final int i, final MerchantRecipe merchantRecipe) {
        this.getMerchant().getOffers().set(i, CraftMerchantRecipe.fromBukkit(merchantRecipe).toMinecraft());
    }
    
    default int getRecipeCount() {
        return this.getMerchant().getOffers().size();
    }
    
    default boolean isTrading() {
        return this.getTrader() != null;
    }
    
    default HumanEntity getTrader() {
        final Player eh = this.getMerchant().getTradingPlayer();
        return (eh == null) ? null : eh.getBukkitEntity();
    }
}
