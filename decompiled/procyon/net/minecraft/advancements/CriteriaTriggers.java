// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.advancements.criterion.FallAfterExplosionTrigger;
import net.minecraft.advancements.criterion.RecipeCraftedTrigger;
import net.minecraft.advancements.criterion.UsingItemTrigger;
import net.minecraft.advancements.criterion.LightningStrikeTrigger;
import net.minecraft.advancements.criterion.StartRidingTrigger;
import net.minecraft.advancements.criterion.PlayerInteractTrigger;
import net.minecraft.advancements.criterion.PickedUpItemTrigger;
import net.minecraft.advancements.criterion.LootTableTrigger;
import net.minecraft.advancements.criterion.AnyBlockInteractionTrigger;
import net.minecraft.advancements.criterion.DefaultBlockInteractionTrigger;
import net.minecraft.advancements.criterion.TargetBlockTrigger;
import net.minecraft.advancements.criterion.BeeNestDestroyedTrigger;
import net.minecraft.advancements.criterion.SlideDownBlockTrigger;
import net.minecraft.advancements.criterion.KilledByArrowTrigger;
import net.minecraft.advancements.criterion.SpearMobsTrigger;
import net.minecraft.advancements.criterion.ShotCrossbowTrigger;
import net.minecraft.advancements.criterion.ChanneledLightningTrigger;
import net.minecraft.advancements.criterion.FishingRodHookedTrigger;
import net.minecraft.advancements.criterion.DistanceTrigger;
import net.minecraft.advancements.criterion.UsedTotemTrigger;
import net.minecraft.advancements.criterion.EffectsChangedTrigger;
import net.minecraft.advancements.criterion.ConsumeItemTrigger;
import net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.criterion.TameAnimalTrigger;
import net.minecraft.advancements.criterion.ChangeDimensionTrigger;
import net.minecraft.advancements.criterion.LevitationTrigger;
import net.minecraft.advancements.criterion.ItemDurabilityTrigger;
import net.minecraft.advancements.criterion.TradeTrigger;
import net.minecraft.advancements.criterion.CuredZombieVillagerTrigger;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.advancements.criterion.BredAnimalsTrigger;
import net.minecraft.advancements.criterion.SummonedEntityTrigger;
import net.minecraft.advancements.criterion.UsedEnderEyeTrigger;
import net.minecraft.advancements.criterion.ConstructBeaconTrigger;
import net.minecraft.advancements.criterion.BrewedPotionTrigger;
import net.minecraft.advancements.criterion.FilledBucketTrigger;
import net.minecraft.advancements.criterion.EnchantedItemTrigger;
import net.minecraft.advancements.criterion.EntityHurtPlayerTrigger;
import net.minecraft.advancements.criterion.PlayerHurtEntityTrigger;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.EnterBlockTrigger;
import net.minecraft.advancements.criterion.KilledTrigger;
import net.minecraft.advancements.criterion.ImpossibleTrigger;
import com.mojang.serialization.Codec;

public class CriteriaTriggers
{
    public static final Codec<CriterionTrigger<?>> CODEC;
    public static final ImpossibleTrigger IMPOSSIBLE;
    public static final KilledTrigger PLAYER_KILLED_ENTITY;
    public static final KilledTrigger ENTITY_KILLED_PLAYER;
    public static final EnterBlockTrigger ENTER_BLOCK;
    public static final InventoryChangeTrigger INVENTORY_CHANGED;
    public static final RecipeUnlockedTrigger RECIPE_UNLOCKED;
    public static final PlayerHurtEntityTrigger PLAYER_HURT_ENTITY;
    public static final EntityHurtPlayerTrigger ENTITY_HURT_PLAYER;
    public static final EnchantedItemTrigger ENCHANTED_ITEM;
    public static final FilledBucketTrigger FILLED_BUCKET;
    public static final BrewedPotionTrigger BREWED_POTION;
    public static final ConstructBeaconTrigger CONSTRUCT_BEACON;
    public static final UsedEnderEyeTrigger USED_ENDER_EYE;
    public static final SummonedEntityTrigger SUMMONED_ENTITY;
    public static final BredAnimalsTrigger BRED_ANIMALS;
    public static final PlayerTrigger LOCATION;
    public static final PlayerTrigger SLEPT_IN_BED;
    public static final CuredZombieVillagerTrigger CURED_ZOMBIE_VILLAGER;
    public static final TradeTrigger TRADE;
    public static final ItemDurabilityTrigger ITEM_DURABILITY_CHANGED;
    public static final LevitationTrigger LEVITATION;
    public static final ChangeDimensionTrigger CHANGED_DIMENSION;
    public static final PlayerTrigger TICK;
    public static final TameAnimalTrigger TAME_ANIMAL;
    public static final ItemUsedOnLocationTrigger PLACED_BLOCK;
    public static final ConsumeItemTrigger CONSUME_ITEM;
    public static final EffectsChangedTrigger EFFECTS_CHANGED;
    public static final UsedTotemTrigger USED_TOTEM;
    public static final DistanceTrigger NETHER_TRAVEL;
    public static final FishingRodHookedTrigger FISHING_ROD_HOOKED;
    public static final ChanneledLightningTrigger CHANNELED_LIGHTNING;
    public static final ShotCrossbowTrigger SHOT_CROSSBOW;
    public static final SpearMobsTrigger SPEAR_MOBS_TRIGGER;
    public static final KilledByArrowTrigger KILLED_BY_ARROW;
    public static final PlayerTrigger RAID_WIN;
    public static final PlayerTrigger RAID_OMEN;
    public static final SlideDownBlockTrigger HONEY_BLOCK_SLIDE;
    public static final BeeNestDestroyedTrigger BEE_NEST_DESTROYED;
    public static final TargetBlockTrigger TARGET_BLOCK_HIT;
    public static final ItemUsedOnLocationTrigger ITEM_USED_ON_BLOCK;
    public static final DefaultBlockInteractionTrigger DEFAULT_BLOCK_USE;
    public static final AnyBlockInteractionTrigger ANY_BLOCK_USE;
    public static final LootTableTrigger GENERATE_LOOT;
    public static final PickedUpItemTrigger THROWN_ITEM_PICKED_UP_BY_ENTITY;
    public static final PickedUpItemTrigger THROWN_ITEM_PICKED_UP_BY_PLAYER;
    public static final PlayerInteractTrigger PLAYER_INTERACTED_WITH_ENTITY;
    public static final PlayerInteractTrigger PLAYER_SHEARED_EQUIPMENT;
    public static final StartRidingTrigger START_RIDING_TRIGGER;
    public static final LightningStrikeTrigger LIGHTNING_STRIKE;
    public static final UsingItemTrigger USING_ITEM;
    public static final DistanceTrigger FALL_FROM_HEIGHT;
    public static final DistanceTrigger RIDE_ENTITY_IN_LAVA_TRIGGER;
    public static final KilledTrigger KILL_MOB_NEAR_SCULK_CATALYST;
    public static final ItemUsedOnLocationTrigger ALLAY_DROP_ITEM_ON_BLOCK;
    public static final PlayerTrigger AVOID_VIBRATION;
    public static final RecipeCraftedTrigger RECIPE_CRAFTED;
    public static final RecipeCraftedTrigger CRAFTER_RECIPE_CRAFTED;
    public static final FallAfterExplosionTrigger FALL_AFTER_EXPLOSION;
    
    private static <T extends CriterionTrigger<?>> T register(final String name, final T trigger) {
        return Registry.register(BuiltInRegistries.TRIGGER_TYPES, name, trigger);
    }
    
    public static CriterionTrigger<?> bootstrap(final Registry<CriterionTrigger<?>> registry) {
        return CriteriaTriggers.IMPOSSIBLE;
    }
    
    static {
        CODEC = BuiltInRegistries.TRIGGER_TYPES.byNameCodec();
        IMPOSSIBLE = register("impossible", new ImpossibleTrigger());
        PLAYER_KILLED_ENTITY = register("player_killed_entity", new KilledTrigger());
        ENTITY_KILLED_PLAYER = register("entity_killed_player", new KilledTrigger());
        ENTER_BLOCK = register("enter_block", new EnterBlockTrigger());
        INVENTORY_CHANGED = register("inventory_changed", new InventoryChangeTrigger());
        RECIPE_UNLOCKED = register("recipe_unlocked", new RecipeUnlockedTrigger());
        PLAYER_HURT_ENTITY = register("player_hurt_entity", new PlayerHurtEntityTrigger());
        ENTITY_HURT_PLAYER = register("entity_hurt_player", new EntityHurtPlayerTrigger());
        ENCHANTED_ITEM = register("enchanted_item", new EnchantedItemTrigger());
        FILLED_BUCKET = register("filled_bucket", new FilledBucketTrigger());
        BREWED_POTION = register("brewed_potion", new BrewedPotionTrigger());
        CONSTRUCT_BEACON = register("construct_beacon", new ConstructBeaconTrigger());
        USED_ENDER_EYE = register("used_ender_eye", new UsedEnderEyeTrigger());
        SUMMONED_ENTITY = register("summoned_entity", new SummonedEntityTrigger());
        BRED_ANIMALS = register("bred_animals", new BredAnimalsTrigger());
        LOCATION = register("location", new PlayerTrigger());
        SLEPT_IN_BED = register("slept_in_bed", new PlayerTrigger());
        CURED_ZOMBIE_VILLAGER = register("cured_zombie_villager", new CuredZombieVillagerTrigger());
        TRADE = register("villager_trade", new TradeTrigger());
        ITEM_DURABILITY_CHANGED = register("item_durability_changed", new ItemDurabilityTrigger());
        LEVITATION = register("levitation", new LevitationTrigger());
        CHANGED_DIMENSION = register("changed_dimension", new ChangeDimensionTrigger());
        TICK = register("tick", new PlayerTrigger());
        TAME_ANIMAL = register("tame_animal", new TameAnimalTrigger());
        PLACED_BLOCK = register("placed_block", new ItemUsedOnLocationTrigger());
        CONSUME_ITEM = register("consume_item", new ConsumeItemTrigger());
        EFFECTS_CHANGED = register("effects_changed", new EffectsChangedTrigger());
        USED_TOTEM = register("used_totem", new UsedTotemTrigger());
        NETHER_TRAVEL = register("nether_travel", new DistanceTrigger());
        FISHING_ROD_HOOKED = register("fishing_rod_hooked", new FishingRodHookedTrigger());
        CHANNELED_LIGHTNING = register("channeled_lightning", new ChanneledLightningTrigger());
        SHOT_CROSSBOW = register("shot_crossbow", new ShotCrossbowTrigger());
        SPEAR_MOBS_TRIGGER = register("spear_mobs", new SpearMobsTrigger());
        KILLED_BY_ARROW = register("killed_by_arrow", new KilledByArrowTrigger());
        RAID_WIN = register("hero_of_the_village", new PlayerTrigger());
        RAID_OMEN = register("voluntary_exile", new PlayerTrigger());
        HONEY_BLOCK_SLIDE = register("slide_down_block", new SlideDownBlockTrigger());
        BEE_NEST_DESTROYED = register("bee_nest_destroyed", new BeeNestDestroyedTrigger());
        TARGET_BLOCK_HIT = register("target_hit", new TargetBlockTrigger());
        ITEM_USED_ON_BLOCK = register("item_used_on_block", new ItemUsedOnLocationTrigger());
        DEFAULT_BLOCK_USE = register("default_block_use", new DefaultBlockInteractionTrigger());
        ANY_BLOCK_USE = register("any_block_use", new AnyBlockInteractionTrigger());
        GENERATE_LOOT = register("player_generates_container_loot", new LootTableTrigger());
        THROWN_ITEM_PICKED_UP_BY_ENTITY = register("thrown_item_picked_up_by_entity", new PickedUpItemTrigger());
        THROWN_ITEM_PICKED_UP_BY_PLAYER = register("thrown_item_picked_up_by_player", new PickedUpItemTrigger());
        PLAYER_INTERACTED_WITH_ENTITY = register("player_interacted_with_entity", new PlayerInteractTrigger());
        PLAYER_SHEARED_EQUIPMENT = register("player_sheared_equipment", new PlayerInteractTrigger());
        START_RIDING_TRIGGER = register("started_riding", new StartRidingTrigger());
        LIGHTNING_STRIKE = register("lightning_strike", new LightningStrikeTrigger());
        USING_ITEM = register("using_item", new UsingItemTrigger());
        FALL_FROM_HEIGHT = register("fall_from_height", new DistanceTrigger());
        RIDE_ENTITY_IN_LAVA_TRIGGER = register("ride_entity_in_lava", new DistanceTrigger());
        KILL_MOB_NEAR_SCULK_CATALYST = register("kill_mob_near_sculk_catalyst", new KilledTrigger());
        ALLAY_DROP_ITEM_ON_BLOCK = register("allay_drop_item_on_block", new ItemUsedOnLocationTrigger());
        AVOID_VIBRATION = register("avoid_vibration", new PlayerTrigger());
        RECIPE_CRAFTED = register("recipe_crafted", new RecipeCraftedTrigger());
        CRAFTER_RECIPE_CRAFTED = register("crafter_recipe_crafted", new RecipeCraftedTrigger());
        FALL_AFTER_EXPLOSION = register("fall_after_explosion", new FallAfterExplosionTrigger());
    }
}
