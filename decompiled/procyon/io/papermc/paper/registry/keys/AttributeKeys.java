// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.attribute.Attribute;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class AttributeKeys
{
    public static final TypedKey<Attribute> ARMOR;
    public static final TypedKey<Attribute> ARMOR_TOUGHNESS;
    public static final TypedKey<Attribute> ATTACK_DAMAGE;
    public static final TypedKey<Attribute> ATTACK_KNOCKBACK;
    public static final TypedKey<Attribute> ATTACK_SPEED;
    public static final TypedKey<Attribute> BLOCK_BREAK_SPEED;
    public static final TypedKey<Attribute> BLOCK_INTERACTION_RANGE;
    public static final TypedKey<Attribute> BURNING_TIME;
    public static final TypedKey<Attribute> CAMERA_DISTANCE;
    public static final TypedKey<Attribute> ENTITY_INTERACTION_RANGE;
    public static final TypedKey<Attribute> EXPLOSION_KNOCKBACK_RESISTANCE;
    public static final TypedKey<Attribute> FALL_DAMAGE_MULTIPLIER;
    public static final TypedKey<Attribute> FLYING_SPEED;
    public static final TypedKey<Attribute> FOLLOW_RANGE;
    public static final TypedKey<Attribute> GRAVITY;
    public static final TypedKey<Attribute> JUMP_STRENGTH;
    public static final TypedKey<Attribute> KNOCKBACK_RESISTANCE;
    public static final TypedKey<Attribute> LUCK;
    public static final TypedKey<Attribute> MAX_ABSORPTION;
    public static final TypedKey<Attribute> MAX_HEALTH;
    public static final TypedKey<Attribute> MINING_EFFICIENCY;
    public static final TypedKey<Attribute> MOVEMENT_EFFICIENCY;
    public static final TypedKey<Attribute> MOVEMENT_SPEED;
    public static final TypedKey<Attribute> OXYGEN_BONUS;
    public static final TypedKey<Attribute> SAFE_FALL_DISTANCE;
    public static final TypedKey<Attribute> SCALE;
    public static final TypedKey<Attribute> SNEAKING_SPEED;
    public static final TypedKey<Attribute> SPAWN_REINFORCEMENTS;
    public static final TypedKey<Attribute> STEP_HEIGHT;
    public static final TypedKey<Attribute> SUBMERGED_MINING_SPEED;
    public static final TypedKey<Attribute> SWEEPING_DAMAGE_RATIO;
    public static final TypedKey<Attribute> TEMPT_RANGE;
    public static final TypedKey<Attribute> WATER_MOVEMENT_EFFICIENCY;
    public static final TypedKey<Attribute> WAYPOINT_RECEIVE_RANGE;
    public static final TypedKey<Attribute> WAYPOINT_TRANSMIT_RANGE;
    
    private AttributeKeys() {
    }
    
    private static TypedKey<Attribute> create(final Key key) {
        return TypedKey.create(RegistryKey.ATTRIBUTE, key);
    }
    
    static {
        ARMOR = create(Key.key("armor"));
        ARMOR_TOUGHNESS = create(Key.key("armor_toughness"));
        ATTACK_DAMAGE = create(Key.key("attack_damage"));
        ATTACK_KNOCKBACK = create(Key.key("attack_knockback"));
        ATTACK_SPEED = create(Key.key("attack_speed"));
        BLOCK_BREAK_SPEED = create(Key.key("block_break_speed"));
        BLOCK_INTERACTION_RANGE = create(Key.key("block_interaction_range"));
        BURNING_TIME = create(Key.key("burning_time"));
        CAMERA_DISTANCE = create(Key.key("camera_distance"));
        ENTITY_INTERACTION_RANGE = create(Key.key("entity_interaction_range"));
        EXPLOSION_KNOCKBACK_RESISTANCE = create(Key.key("explosion_knockback_resistance"));
        FALL_DAMAGE_MULTIPLIER = create(Key.key("fall_damage_multiplier"));
        FLYING_SPEED = create(Key.key("flying_speed"));
        FOLLOW_RANGE = create(Key.key("follow_range"));
        GRAVITY = create(Key.key("gravity"));
        JUMP_STRENGTH = create(Key.key("jump_strength"));
        KNOCKBACK_RESISTANCE = create(Key.key("knockback_resistance"));
        LUCK = create(Key.key("luck"));
        MAX_ABSORPTION = create(Key.key("max_absorption"));
        MAX_HEALTH = create(Key.key("max_health"));
        MINING_EFFICIENCY = create(Key.key("mining_efficiency"));
        MOVEMENT_EFFICIENCY = create(Key.key("movement_efficiency"));
        MOVEMENT_SPEED = create(Key.key("movement_speed"));
        OXYGEN_BONUS = create(Key.key("oxygen_bonus"));
        SAFE_FALL_DISTANCE = create(Key.key("safe_fall_distance"));
        SCALE = create(Key.key("scale"));
        SNEAKING_SPEED = create(Key.key("sneaking_speed"));
        SPAWN_REINFORCEMENTS = create(Key.key("spawn_reinforcements"));
        STEP_HEIGHT = create(Key.key("step_height"));
        SUBMERGED_MINING_SPEED = create(Key.key("submerged_mining_speed"));
        SWEEPING_DAMAGE_RATIO = create(Key.key("sweeping_damage_ratio"));
        TEMPT_RANGE = create(Key.key("tempt_range"));
        WATER_MOVEMENT_EFFICIENCY = create(Key.key("water_movement_efficiency"));
        WAYPOINT_RECEIVE_RANGE = create(Key.key("waypoint_receive_range"));
        WAYPOINT_TRANSMIT_RANGE = create(Key.key("waypoint_transmit_range"));
    }
}
