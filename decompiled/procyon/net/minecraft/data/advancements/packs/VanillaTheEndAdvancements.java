// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.advancements.packs;

import net.minecraft.core.HolderGetter;
import net.minecraft.advancements.criterion.LevitationTrigger;
import net.minecraft.advancements.criterion.DistancePredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.Holder;
import net.minecraft.advancements.criterion.LocationPredicate;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.advancements.criterion.SummonedEntityTrigger;
import net.minecraft.advancements.criterion.EnterBlockTrigger;
import net.minecraft.world.item.Items;
import net.minecraft.advancements.criterion.KilledTrigger;
import net.minecraft.world.entity.EntityType;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.ChangeDimensionTrigger;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.advancements.AdvancementHolder;
import java.util.function.Consumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.advancements.AdvancementSubProvider;

public class VanillaTheEndAdvancements implements AdvancementSubProvider
{
    @Override
    public void generate(final HolderLookup.Provider registries, final Consumer<AdvancementHolder> writer) {
        final HolderGetter<EntityType<?>> holderGetter = (HolderGetter<EntityType<?>>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENTITY_TYPE);
        final AdvancementHolder advancementHolder = Advancement.Builder.advancement().display(Blocks.END_STONE, Component.translatable("advancements.end.root.title"), Component.translatable("advancements.end.root.description"), Identifier.withDefaultNamespace("gui/advancements/backgrounds/end"), AdvancementType.TASK, false, false, false).addCriterion("entered_end", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(Level.END)).save(writer, "end/root");
        final AdvancementHolder advancementHolder2 = Advancement.Builder.advancement().parent(advancementHolder).display(Blocks.DRAGON_HEAD, Component.translatable("advancements.end.kill_dragon.title"), Component.translatable("advancements.end.kill_dragon.description"), null, AdvancementType.TASK, true, true, false).addCriterion("killed_dragon", KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(holderGetter, EntityType.ENDER_DRAGON))).save(writer, "end/kill_dragon");
        final AdvancementHolder advancementHolder3 = Advancement.Builder.advancement().parent(advancementHolder2).display(Items.ENDER_PEARL, Component.translatable("advancements.end.enter_end_gateway.title"), Component.translatable("advancements.end.enter_end_gateway.description"), null, AdvancementType.TASK, true, true, false).addCriterion("entered_end_gateway", EnterBlockTrigger.TriggerInstance.entersBlock(Blocks.END_GATEWAY)).save(writer, "end/enter_end_gateway");
        Advancement.Builder.advancement().parent(advancementHolder2).display(Items.END_CRYSTAL, Component.translatable("advancements.end.respawn_dragon.title"), Component.translatable("advancements.end.respawn_dragon.description"), null, AdvancementType.GOAL, true, true, false).addCriterion("summoned_dragon", SummonedEntityTrigger.TriggerInstance.summonedEntity(EntityPredicate.Builder.entity().of(holderGetter, EntityType.ENDER_DRAGON))).save(writer, "end/respawn_dragon");
        final AdvancementHolder advancementHolder4 = Advancement.Builder.advancement().parent(advancementHolder3).display(Blocks.PURPUR_BLOCK, Component.translatable("advancements.end.find_end_city.title"), Component.translatable("advancements.end.find_end_city.description"), null, AdvancementType.TASK, true, true, false).addCriterion("in_city", PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.STRUCTURE).getOrThrow(BuiltinStructures.END_CITY)))).save(writer, "end/find_end_city");
        Advancement.Builder.advancement().parent(advancementHolder2).display(Items.DRAGON_BREATH, Component.translatable("advancements.end.dragon_breath.title"), Component.translatable("advancements.end.dragon_breath.description"), null, AdvancementType.GOAL, true, true, false).addCriterion("dragon_breath", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DRAGON_BREATH)).save(writer, "end/dragon_breath");
        Advancement.Builder.advancement().parent(advancementHolder4).display(Items.SHULKER_SHELL, Component.translatable("advancements.end.levitate.title"), Component.translatable("advancements.end.levitate.description"), null, AdvancementType.CHALLENGE, true, true, false).rewards(AdvancementRewards.Builder.experience(50)).addCriterion("levitated", LevitationTrigger.TriggerInstance.levitated(DistancePredicate.vertical(MinMaxBounds.Doubles.atLeast(50.0)))).save(writer, "end/levitate");
        Advancement.Builder.advancement().parent(advancementHolder4).display(Items.ELYTRA, Component.translatable("advancements.end.elytra.title"), Component.translatable("advancements.end.elytra.description"), null, AdvancementType.GOAL, true, true, false).addCriterion("elytra", InventoryChangeTrigger.TriggerInstance.hasItems(Items.ELYTRA)).save(writer, "end/elytra");
        Advancement.Builder.advancement().parent(advancementHolder2).display(Blocks.DRAGON_EGG, Component.translatable("advancements.end.dragon_egg.title"), Component.translatable("advancements.end.dragon_egg.description"), null, AdvancementType.GOAL, true, true, false).addCriterion("dragon_egg", InventoryChangeTrigger.TriggerInstance.hasItems(Blocks.DRAGON_EGG)).save(writer, "end/dragon_egg");
    }
}
