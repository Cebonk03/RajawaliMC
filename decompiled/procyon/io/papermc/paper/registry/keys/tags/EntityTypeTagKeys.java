// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.EntityType;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class EntityTypeTagKeys
{
    public static final TagKey<EntityType> ACCEPTS_IRON_GOLEM_GIFT;
    public static final TagKey<EntityType> AQUATIC;
    public static final TagKey<EntityType> ARROWS;
    public static final TagKey<EntityType> ARTHROPOD;
    public static final TagKey<EntityType> AXOLOTL_ALWAYS_HOSTILES;
    public static final TagKey<EntityType> AXOLOTL_HUNT_TARGETS;
    public static final TagKey<EntityType> BEEHIVE_INHABITORS;
    public static final TagKey<EntityType> BOAT;
    public static final TagKey<EntityType> BURN_IN_DAYLIGHT;
    public static final TagKey<EntityType> CAN_BREATHE_UNDER_WATER;
    public static final TagKey<EntityType> CAN_EQUIP_HARNESS;
    public static final TagKey<EntityType> CAN_EQUIP_SADDLE;
    public static final TagKey<EntityType> CAN_FLOAT_WHILE_RIDDEN;
    public static final TagKey<EntityType> CAN_TURN_IN_BOATS;
    public static final TagKey<EntityType> CAN_WEAR_HORSE_ARMOR;
    public static final TagKey<EntityType> CAN_WEAR_NAUTILUS_ARMOR;
    public static final TagKey<EntityType> CANDIDATE_FOR_IRON_GOLEM_GIFT;
    public static final TagKey<EntityType> CANNOT_BE_PUSHED_ONTO_BOATS;
    public static final TagKey<EntityType> DEFLECTS_PROJECTILES;
    public static final TagKey<EntityType> DISMOUNTS_UNDERWATER;
    public static final TagKey<EntityType> FALL_DAMAGE_IMMUNE;
    public static final TagKey<EntityType> FOLLOWABLE_FRIENDLY_MOBS;
    public static final TagKey<EntityType> FREEZE_HURTS_EXTRA_TYPES;
    public static final TagKey<EntityType> FREEZE_IMMUNE_ENTITY_TYPES;
    public static final TagKey<EntityType> FROG_FOOD;
    public static final TagKey<EntityType> IGNORES_POISON_AND_REGEN;
    public static final TagKey<EntityType> ILLAGER;
    public static final TagKey<EntityType> ILLAGER_FRIENDS;
    public static final TagKey<EntityType> IMMUNE_TO_INFESTED;
    public static final TagKey<EntityType> IMMUNE_TO_OOZING;
    public static final TagKey<EntityType> IMPACT_PROJECTILES;
    public static final TagKey<EntityType> INVERTED_HEALING_AND_HARM;
    public static final TagKey<EntityType> NAUTILUS_HOSTILES;
    public static final TagKey<EntityType> NO_ANGER_FROM_WIND_CHARGE;
    public static final TagKey<EntityType> NON_CONTROLLING_RIDER;
    public static final TagKey<EntityType> NOT_SCARY_FOR_PUFFERFISH;
    public static final TagKey<EntityType> POWDER_SNOW_WALKABLE_MOBS;
    public static final TagKey<EntityType> RAIDERS;
    public static final TagKey<EntityType> REDIRECTABLE_PROJECTILE;
    public static final TagKey<EntityType> SENSITIVE_TO_BANE_OF_ARTHROPODS;
    public static final TagKey<EntityType> SENSITIVE_TO_IMPALING;
    public static final TagKey<EntityType> SENSITIVE_TO_SMITE;
    public static final TagKey<EntityType> SKELETONS;
    public static final TagKey<EntityType> UNDEAD;
    public static final TagKey<EntityType> WITHER_FRIENDS;
    public static final TagKey<EntityType> ZOMBIES;
    
    private EntityTypeTagKeys() {
    }
    
    public static TagKey<EntityType> create(final Key key) {
        return TagKey.create(RegistryKey.ENTITY_TYPE, key);
    }
    
    static {
        ACCEPTS_IRON_GOLEM_GIFT = create(Key.key("accepts_iron_golem_gift"));
        AQUATIC = create(Key.key("aquatic"));
        ARROWS = create(Key.key("arrows"));
        ARTHROPOD = create(Key.key("arthropod"));
        AXOLOTL_ALWAYS_HOSTILES = create(Key.key("axolotl_always_hostiles"));
        AXOLOTL_HUNT_TARGETS = create(Key.key("axolotl_hunt_targets"));
        BEEHIVE_INHABITORS = create(Key.key("beehive_inhabitors"));
        BOAT = create(Key.key("boat"));
        BURN_IN_DAYLIGHT = create(Key.key("burn_in_daylight"));
        CAN_BREATHE_UNDER_WATER = create(Key.key("can_breathe_under_water"));
        CAN_EQUIP_HARNESS = create(Key.key("can_equip_harness"));
        CAN_EQUIP_SADDLE = create(Key.key("can_equip_saddle"));
        CAN_FLOAT_WHILE_RIDDEN = create(Key.key("can_float_while_ridden"));
        CAN_TURN_IN_BOATS = create(Key.key("can_turn_in_boats"));
        CAN_WEAR_HORSE_ARMOR = create(Key.key("can_wear_horse_armor"));
        CAN_WEAR_NAUTILUS_ARMOR = create(Key.key("can_wear_nautilus_armor"));
        CANDIDATE_FOR_IRON_GOLEM_GIFT = create(Key.key("candidate_for_iron_golem_gift"));
        CANNOT_BE_PUSHED_ONTO_BOATS = create(Key.key("cannot_be_pushed_onto_boats"));
        DEFLECTS_PROJECTILES = create(Key.key("deflects_projectiles"));
        DISMOUNTS_UNDERWATER = create(Key.key("dismounts_underwater"));
        FALL_DAMAGE_IMMUNE = create(Key.key("fall_damage_immune"));
        FOLLOWABLE_FRIENDLY_MOBS = create(Key.key("followable_friendly_mobs"));
        FREEZE_HURTS_EXTRA_TYPES = create(Key.key("freeze_hurts_extra_types"));
        FREEZE_IMMUNE_ENTITY_TYPES = create(Key.key("freeze_immune_entity_types"));
        FROG_FOOD = create(Key.key("frog_food"));
        IGNORES_POISON_AND_REGEN = create(Key.key("ignores_poison_and_regen"));
        ILLAGER = create(Key.key("illager"));
        ILLAGER_FRIENDS = create(Key.key("illager_friends"));
        IMMUNE_TO_INFESTED = create(Key.key("immune_to_infested"));
        IMMUNE_TO_OOZING = create(Key.key("immune_to_oozing"));
        IMPACT_PROJECTILES = create(Key.key("impact_projectiles"));
        INVERTED_HEALING_AND_HARM = create(Key.key("inverted_healing_and_harm"));
        NAUTILUS_HOSTILES = create(Key.key("nautilus_hostiles"));
        NO_ANGER_FROM_WIND_CHARGE = create(Key.key("no_anger_from_wind_charge"));
        NON_CONTROLLING_RIDER = create(Key.key("non_controlling_rider"));
        NOT_SCARY_FOR_PUFFERFISH = create(Key.key("not_scary_for_pufferfish"));
        POWDER_SNOW_WALKABLE_MOBS = create(Key.key("powder_snow_walkable_mobs"));
        RAIDERS = create(Key.key("raiders"));
        REDIRECTABLE_PROJECTILE = create(Key.key("redirectable_projectile"));
        SENSITIVE_TO_BANE_OF_ARTHROPODS = create(Key.key("sensitive_to_bane_of_arthropods"));
        SENSITIVE_TO_IMPALING = create(Key.key("sensitive_to_impaling"));
        SENSITIVE_TO_SMITE = create(Key.key("sensitive_to_smite"));
        SKELETONS = create(Key.key("skeletons"));
        UNDEAD = create(Key.key("undead"));
        WITHER_FRIENDS = create(Key.key("wither_friends"));
        ZOMBIES = create(Key.key("zombies"));
    }
}
