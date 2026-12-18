// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.attribute;

import com.google.common.collect.Lists;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import java.util.Locale;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Translatable;
import org.bukkit.Keyed;
import org.bukkit.util.OldEnum;

public interface Attribute extends OldEnum<Attribute>, Keyed, Translatable, net.kyori.adventure.translation.Translatable
{
    public static final Attribute MAX_HEALTH = getAttribute("max_health");
    public static final Attribute FOLLOW_RANGE = getAttribute("follow_range");
    public static final Attribute KNOCKBACK_RESISTANCE = getAttribute("knockback_resistance");
    public static final Attribute MOVEMENT_SPEED = getAttribute("movement_speed");
    public static final Attribute FLYING_SPEED = getAttribute("flying_speed");
    public static final Attribute ATTACK_DAMAGE = getAttribute("attack_damage");
    public static final Attribute ATTACK_KNOCKBACK = getAttribute("attack_knockback");
    public static final Attribute ATTACK_SPEED = getAttribute("attack_speed");
    public static final Attribute ARMOR = getAttribute("armor");
    public static final Attribute ARMOR_TOUGHNESS = getAttribute("armor_toughness");
    public static final Attribute FALL_DAMAGE_MULTIPLIER = getAttribute("fall_damage_multiplier");
    public static final Attribute LUCK = getAttribute("luck");
    public static final Attribute MAX_ABSORPTION = getAttribute("max_absorption");
    public static final Attribute SAFE_FALL_DISTANCE = getAttribute("safe_fall_distance");
    public static final Attribute SCALE = getAttribute("scale");
    public static final Attribute STEP_HEIGHT = getAttribute("step_height");
    public static final Attribute GRAVITY = getAttribute("gravity");
    public static final Attribute JUMP_STRENGTH = getAttribute("jump_strength");
    public static final Attribute BURNING_TIME = getAttribute("burning_time");
    public static final Attribute CAMERA_DISTANCE = getAttribute("camera_distance");
    public static final Attribute EXPLOSION_KNOCKBACK_RESISTANCE = getAttribute("explosion_knockback_resistance");
    public static final Attribute MOVEMENT_EFFICIENCY = getAttribute("movement_efficiency");
    public static final Attribute OXYGEN_BONUS = getAttribute("oxygen_bonus");
    public static final Attribute WATER_MOVEMENT_EFFICIENCY = getAttribute("water_movement_efficiency");
    public static final Attribute TEMPT_RANGE = getAttribute("tempt_range");
    public static final Attribute BLOCK_INTERACTION_RANGE = getAttribute("block_interaction_range");
    public static final Attribute ENTITY_INTERACTION_RANGE = getAttribute("entity_interaction_range");
    public static final Attribute BLOCK_BREAK_SPEED = getAttribute("block_break_speed");
    public static final Attribute MINING_EFFICIENCY = getAttribute("mining_efficiency");
    public static final Attribute SNEAKING_SPEED = getAttribute("sneaking_speed");
    public static final Attribute SUBMERGED_MINING_SPEED = getAttribute("submerged_mining_speed");
    public static final Attribute SWEEPING_DAMAGE_RATIO = getAttribute("sweeping_damage_ratio");
    public static final Attribute SPAWN_REINFORCEMENTS = getAttribute("spawn_reinforcements");
    public static final Attribute WAYPOINT_TRANSMIT_RANGE = getAttribute("waypoint_transmit_range");
    public static final Attribute WAYPOINT_RECEIVE_RANGE = getAttribute("waypoint_receive_range");
    
    @NotNull
    default Attribute getAttribute(@NotNull final String key) {
        return Registry.ATTRIBUTE.getOrThrow(NamespacedKey.minecraft(key));
    }
    
    @NotNull
    Sentiment getSentiment();
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    default Attribute valueOf(@NotNull final String name) {
        final Attribute attribute = Bukkit.getUnsafe().get(RegistryKey.ATTRIBUTE, NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
        Preconditions.checkArgument(attribute != null, "No attribute found with the name %s", name);
        return attribute;
    }
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    default Attribute[] values() {
        return Lists.newArrayList((Iterable<?>)Registry.ATTRIBUTE).toArray(new Attribute[0]);
    }
    
    public enum Sentiment
    {
        POSITIVE, 
        NEUTRAL, 
        NEGATIVE;
    }
}
