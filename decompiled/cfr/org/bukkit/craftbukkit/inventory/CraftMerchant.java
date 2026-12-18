/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Function;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.bukkit.craftbukkit.inventory.CraftMerchantRecipe;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.MerchantRecipe;

public interface CraftMerchant
extends org.bukkit.inventory.Merchant {
    public Merchant getMerchant();

    @Override
    default public List<MerchantRecipe> getRecipes() {
        return List.copyOf(Lists.transform(this.getMerchant().getOffers(), new Function<MerchantOffer, MerchantRecipe>(this){
            private static transient /* synthetic */ String ZMEMhtLUEd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MerchantRecipe apply(MerchantOffer recipe) {
                return recipe.asBukkit();
            }
        }));
    }

    @Override
    default public void setRecipes(List<MerchantRecipe> recipes) {
        MerchantOffers recipesList = this.getMerchant().getOffers();
        recipesList.clear();
        for (MerchantRecipe recipe : recipes) {
            recipesList.add(CraftMerchantRecipe.fromBukkit(recipe).toMinecraft());
        }
    }

    @Override
    default public MerchantRecipe getRecipe(int i) {
        return ((MerchantOffer)this.getMerchant().getOffers().get(i)).asBukkit();
    }

    @Override
    default public void setRecipe(int i, MerchantRecipe merchantRecipe) {
        this.getMerchant().getOffers().set(i, CraftMerchantRecipe.fromBukkit(merchantRecipe).toMinecraft());
    }

    @Override
    default public int getRecipeCount() {
        return this.getMerchant().getOffers().size();
    }

    @Override
    default public boolean isTrading() {
        return this.getTrader() != null;
    }

    @Override
    default public HumanEntity getTrader() {
        Player eh = this.getMerchant().getTradingPlayer();
        return eh == null ? null : eh.getBukkitEntity();
    }
}

