/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.EntityType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class EntityTypeTagKeys {
    public static final TagKey<EntityType> ACCEPTS_IRON_GOLEM_GIFT = EntityTypeTagKeys.create(Key.key("accepts_iron_golem_gift"));
    public static final TagKey<EntityType> AQUATIC = EntityTypeTagKeys.create(Key.key("aquatic"));
    public static final TagKey<EntityType> ARROWS = EntityTypeTagKeys.create(Key.key("arrows"));
    public static final TagKey<EntityType> ARTHROPOD = EntityTypeTagKeys.create(Key.key("arthropod"));
    public static final TagKey<EntityType> AXOLOTL_ALWAYS_HOSTILES = EntityTypeTagKeys.create(Key.key("axolotl_always_hostiles"));
    public static final TagKey<EntityType> AXOLOTL_HUNT_TARGETS = EntityTypeTagKeys.create(Key.key("axolotl_hunt_targets"));
    public static final TagKey<EntityType> BEEHIVE_INHABITORS = EntityTypeTagKeys.create(Key.key("beehive_inhabitors"));
    public static final TagKey<EntityType> BOAT = EntityTypeTagKeys.create(Key.key("boat"));
    public static final TagKey<EntityType> BURN_IN_DAYLIGHT = EntityTypeTagKeys.create(Key.key("burn_in_daylight"));
    public static final TagKey<EntityType> CAN_BREATHE_UNDER_WATER = EntityTypeTagKeys.create(Key.key("can_breathe_under_water"));
    public static final TagKey<EntityType> CAN_EQUIP_HARNESS = EntityTypeTagKeys.create(Key.key("can_equip_harness"));
    public static final TagKey<EntityType> CAN_EQUIP_SADDLE = EntityTypeTagKeys.create(Key.key("can_equip_saddle"));
    public static final TagKey<EntityType> CAN_FLOAT_WHILE_RIDDEN = EntityTypeTagKeys.create(Key.key("can_float_while_ridden"));
    public static final TagKey<EntityType> CAN_TURN_IN_BOATS = EntityTypeTagKeys.create(Key.key("can_turn_in_boats"));
    public static final TagKey<EntityType> CAN_WEAR_HORSE_ARMOR = EntityTypeTagKeys.create(Key.key("can_wear_horse_armor"));
    public static final TagKey<EntityType> CAN_WEAR_NAUTILUS_ARMOR = EntityTypeTagKeys.create(Key.key("can_wear_nautilus_armor"));
    public static final TagKey<EntityType> CANDIDATE_FOR_IRON_GOLEM_GIFT = EntityTypeTagKeys.create(Key.key("candidate_for_iron_golem_gift"));
    public static final TagKey<EntityType> CANNOT_BE_PUSHED_ONTO_BOATS = EntityTypeTagKeys.create(Key.key("cannot_be_pushed_onto_boats"));
    public static final TagKey<EntityType> DEFLECTS_PROJECTILES = EntityTypeTagKeys.create(Key.key("deflects_projectiles"));
    public static final TagKey<EntityType> DISMOUNTS_UNDERWATER = EntityTypeTagKeys.create(Key.key("dismounts_underwater"));
    public static final TagKey<EntityType> FALL_DAMAGE_IMMUNE = EntityTypeTagKeys.create(Key.key("fall_damage_immune"));
    public static final TagKey<EntityType> FOLLOWABLE_FRIENDLY_MOBS = EntityTypeTagKeys.create(Key.key("followable_friendly_mobs"));
    public static final TagKey<EntityType> FREEZE_HURTS_EXTRA_TYPES = EntityTypeTagKeys.create(Key.key("freeze_hurts_extra_types"));
    public static final TagKey<EntityType> FREEZE_IMMUNE_ENTITY_TYPES = EntityTypeTagKeys.create(Key.key("freeze_immune_entity_types"));
    public static final TagKey<EntityType> FROG_FOOD = EntityTypeTagKeys.create(Key.key("frog_food"));
    public static final TagKey<EntityType> IGNORES_POISON_AND_REGEN = EntityTypeTagKeys.create(Key.key("ignores_poison_and_regen"));
    public static final TagKey<EntityType> ILLAGER = EntityTypeTagKeys.create(Key.key("illager"));
    public static final TagKey<EntityType> ILLAGER_FRIENDS = EntityTypeTagKeys.create(Key.key("illager_friends"));
    public static final TagKey<EntityType> IMMUNE_TO_INFESTED = EntityTypeTagKeys.create(Key.key("immune_to_infested"));
    public static final TagKey<EntityType> IMMUNE_TO_OOZING = EntityTypeTagKeys.create(Key.key("immune_to_oozing"));
    public static final TagKey<EntityType> IMPACT_PROJECTILES = EntityTypeTagKeys.create(Key.key("impact_projectiles"));
    public static final TagKey<EntityType> INVERTED_HEALING_AND_HARM = EntityTypeTagKeys.create(Key.key("inverted_healing_and_harm"));
    public static final TagKey<EntityType> NAUTILUS_HOSTILES = EntityTypeTagKeys.create(Key.key("nautilus_hostiles"));
    public static final TagKey<EntityType> NO_ANGER_FROM_WIND_CHARGE = EntityTypeTagKeys.create(Key.key("no_anger_from_wind_charge"));
    public static final TagKey<EntityType> NON_CONTROLLING_RIDER = EntityTypeTagKeys.create(Key.key("non_controlling_rider"));
    public static final TagKey<EntityType> NOT_SCARY_FOR_PUFFERFISH = EntityTypeTagKeys.create(Key.key("not_scary_for_pufferfish"));
    public static final TagKey<EntityType> POWDER_SNOW_WALKABLE_MOBS = EntityTypeTagKeys.create(Key.key("powder_snow_walkable_mobs"));
    public static final TagKey<EntityType> RAIDERS = EntityTypeTagKeys.create(Key.key("raiders"));
    public static final TagKey<EntityType> REDIRECTABLE_PROJECTILE = EntityTypeTagKeys.create(Key.key("redirectable_projectile"));
    public static final TagKey<EntityType> SENSITIVE_TO_BANE_OF_ARTHROPODS = EntityTypeTagKeys.create(Key.key("sensitive_to_bane_of_arthropods"));
    public static final TagKey<EntityType> SENSITIVE_TO_IMPALING = EntityTypeTagKeys.create(Key.key("sensitive_to_impaling"));
    public static final TagKey<EntityType> SENSITIVE_TO_SMITE = EntityTypeTagKeys.create(Key.key("sensitive_to_smite"));
    public static final TagKey<EntityType> SKELETONS = EntityTypeTagKeys.create(Key.key("skeletons"));
    public static final TagKey<EntityType> UNDEAD = EntityTypeTagKeys.create(Key.key("undead"));
    public static final TagKey<EntityType> WITHER_FRIENDS = EntityTypeTagKeys.create(Key.key("wither_friends"));
    public static final TagKey<EntityType> ZOMBIES = EntityTypeTagKeys.create(Key.key("zombies"));
    private static transient /* synthetic */ String NyeNwFjGWm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityTypeTagKeys() {
    }

    public static TagKey<EntityType> create(Key key) {
        return TagKey.create(RegistryKey.ENTITY_TYPE, key);
    }
}

