// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import java.util.function.Function;
import net.minecraft.resources.Identifier;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.item.ItemEntity;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Iterator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;
import net.minecraft.commands.CacheableFunction;
import java.util.Optional;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.List;

record AdvancementRewards(int experience, List<ResourceKey<LootTable>> loot, List<ResourceKey<Recipe<?>>> recipes, Optional<CacheableFunction> function) {
    public static final Codec<AdvancementRewards> CODEC;
    public static final AdvancementRewards EMPTY;
    
    public void grant(final ServerPlayer player) {
        player.giveExperiencePoints(this.experience);
        final ServerLevel serverLevel = player.level();
        final MinecraftServer server = serverLevel.getServer();
        final LootParams lootParams = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, player).withParameter(LootContextParams.ORIGIN, player.position()).create(LootContextParamSets.ADVANCEMENT_REWARD);
        boolean flag = false;
        for (final ResourceKey<LootTable> resourceKey : this.loot) {
            for (final ItemStack itemStack : server.reloadableRegistries().getLootTable(resourceKey).getRandomItems(lootParams)) {
                if (player.addItem(itemStack)) {
                    serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7f + 1.0f) * 2.0f);
                    flag = true;
                }
                else {
                    final ItemEntity itemEntity = player.drop(itemStack, false);
                    if (itemEntity == null) {
                        continue;
                    }
                    itemEntity.setNoPickUpDelay();
                    itemEntity.setTarget(player.getUUID());
                }
            }
        }
        if (flag) {
            player.containerMenu.broadcastChanges();
        }
        if (!this.recipes.isEmpty()) {
            player.awardRecipesByKey(this.recipes);
        }
        this.function.flatMap(function -> function.get(server.getFunctions())).ifPresent(function -> server.getFunctions().execute(function, player.createCommandSourceStack().withSuppressedOutput().withPermission(LevelBasedPermissionSet.GAMEMASTER)));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.optionalFieldOf("experience", 0).forGetter(AdvancementRewards::experience), LootTable.KEY_CODEC.listOf().optionalFieldOf("loot", List.of()).forGetter(AdvancementRewards::loot), Recipe.KEY_CODEC.listOf().optionalFieldOf("recipes", List.of()).forGetter(AdvancementRewards::recipes), CacheableFunction.CODEC.optionalFieldOf("function").forGetter(AdvancementRewards::function)).apply(instance, AdvancementRewards::new));
        EMPTY = new AdvancementRewards(0, List.of(), List.of(), Optional.empty());
    }
    
    public static class Builder
    {
        private int experience;
        private final ImmutableList.Builder<ResourceKey<LootTable>> loot;
        private final ImmutableList.Builder<ResourceKey<Recipe<?>>> recipes;
        private Optional<Identifier> function;
        
        public Builder() {
            this.loot = ImmutableList.builder();
            this.recipes = ImmutableList.builder();
            this.function = Optional.empty();
        }
        
        public static Builder experience(final int experience) {
            return new Builder().addExperience(experience);
        }
        
        public Builder addExperience(final int experience) {
            this.experience += experience;
            return this;
        }
        
        public static Builder loot(final ResourceKey<LootTable> lootTable) {
            return new Builder().addLootTable(lootTable);
        }
        
        public Builder addLootTable(final ResourceKey<LootTable> lootTable) {
            this.loot.add(lootTable);
            return this;
        }
        
        public static Builder recipe(final ResourceKey<Recipe<?>> recipe) {
            return new Builder().addRecipe(recipe);
        }
        
        public Builder addRecipe(final ResourceKey<Recipe<?>> recipe) {
            this.recipes.add(recipe);
            return this;
        }
        
        public static Builder function(final Identifier functionId) {
            return new Builder().runs(functionId);
        }
        
        public Builder runs(final Identifier functionId) {
            this.function = Optional.of(functionId);
            return this;
        }
        
        public AdvancementRewards build() {
            return new AdvancementRewards(this.experience, this.loot.build(), this.recipes.build(), this.function.map((Function<? super Identifier, ? extends CacheableFunction>)CacheableFunction::new));
        }
    }
}
