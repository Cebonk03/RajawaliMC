/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.attribute.Attribute;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class AttributeKeys {
    public static final TypedKey<Attribute> ARMOR = AttributeKeys.create(Key.key("armor"));
    public static final TypedKey<Attribute> ARMOR_TOUGHNESS = AttributeKeys.create(Key.key("armor_toughness"));
    public static final TypedKey<Attribute> ATTACK_DAMAGE = AttributeKeys.create(Key.key("attack_damage"));
    public static final TypedKey<Attribute> ATTACK_KNOCKBACK = AttributeKeys.create(Key.key("attack_knockback"));
    public static final TypedKey<Attribute> ATTACK_SPEED = AttributeKeys.create(Key.key("attack_speed"));
    public static final TypedKey<Attribute> BLOCK_BREAK_SPEED = AttributeKeys.create(Key.key("block_break_speed"));
    public static final TypedKey<Attribute> BLOCK_INTERACTION_RANGE = AttributeKeys.create(Key.key("block_interaction_range"));
    public static final TypedKey<Attribute> BURNING_TIME = AttributeKeys.create(Key.key("burning_time"));
    public static final TypedKey<Attribute> CAMERA_DISTANCE = AttributeKeys.create(Key.key("camera_distance"));
    public static final TypedKey<Attribute> ENTITY_INTERACTION_RANGE = AttributeKeys.create(Key.key("entity_interaction_range"));
    public static final TypedKey<Attribute> EXPLOSION_KNOCKBACK_RESISTANCE = AttributeKeys.create(Key.key("explosion_knockback_resistance"));
    public static final TypedKey<Attribute> FALL_DAMAGE_MULTIPLIER = AttributeKeys.create(Key.key("fall_damage_multiplier"));
    public static final TypedKey<Attribute> FLYING_SPEED = AttributeKeys.create(Key.key("flying_speed"));
    public static final TypedKey<Attribute> FOLLOW_RANGE = AttributeKeys.create(Key.key("follow_range"));
    public static final TypedKey<Attribute> GRAVITY = AttributeKeys.create(Key.key("gravity"));
    public static final TypedKey<Attribute> JUMP_STRENGTH = AttributeKeys.create(Key.key("jump_strength"));
    public static final TypedKey<Attribute> KNOCKBACK_RESISTANCE = AttributeKeys.create(Key.key("knockback_resistance"));
    public static final TypedKey<Attribute> LUCK = AttributeKeys.create(Key.key("luck"));
    public static final TypedKey<Attribute> MAX_ABSORPTION = AttributeKeys.create(Key.key("max_absorption"));
    public static final TypedKey<Attribute> MAX_HEALTH = AttributeKeys.create(Key.key("max_health"));
    public static final TypedKey<Attribute> MINING_EFFICIENCY = AttributeKeys.create(Key.key("mining_efficiency"));
    public static final TypedKey<Attribute> MOVEMENT_EFFICIENCY = AttributeKeys.create(Key.key("movement_efficiency"));
    public static final TypedKey<Attribute> MOVEMENT_SPEED = AttributeKeys.create(Key.key("movement_speed"));
    public static final TypedKey<Attribute> OXYGEN_BONUS = AttributeKeys.create(Key.key("oxygen_bonus"));
    public static final TypedKey<Attribute> SAFE_FALL_DISTANCE = AttributeKeys.create(Key.key("safe_fall_distance"));
    public static final TypedKey<Attribute> SCALE = AttributeKeys.create(Key.key("scale"));
    public static final TypedKey<Attribute> SNEAKING_SPEED = AttributeKeys.create(Key.key("sneaking_speed"));
    public static final TypedKey<Attribute> SPAWN_REINFORCEMENTS = AttributeKeys.create(Key.key("spawn_reinforcements"));
    public static final TypedKey<Attribute> STEP_HEIGHT = AttributeKeys.create(Key.key("step_height"));
    public static final TypedKey<Attribute> SUBMERGED_MINING_SPEED = AttributeKeys.create(Key.key("submerged_mining_speed"));
    public static final TypedKey<Attribute> SWEEPING_DAMAGE_RATIO = AttributeKeys.create(Key.key("sweeping_damage_ratio"));
    public static final TypedKey<Attribute> TEMPT_RANGE = AttributeKeys.create(Key.key("tempt_range"));
    public static final TypedKey<Attribute> WATER_MOVEMENT_EFFICIENCY = AttributeKeys.create(Key.key("water_movement_efficiency"));
    public static final TypedKey<Attribute> WAYPOINT_RECEIVE_RANGE = AttributeKeys.create(Key.key("waypoint_receive_range"));
    public static final TypedKey<Attribute> WAYPOINT_TRANSMIT_RANGE = AttributeKeys.create(Key.key("waypoint_transmit_range"));
    private static transient /* synthetic */ String MAVSfUDGap = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttributeKeys() {
    }

    private static TypedKey<Attribute> create(Key key) {
        return TypedKey.create(RegistryKey.ATTRIBUTE, key);
    }
}

