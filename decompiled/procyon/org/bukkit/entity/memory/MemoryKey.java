// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity.memory;

import java.util.HashMap;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;
import java.util.UUID;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.Keyed;

public final class MemoryKey<T> implements Keyed
{
    private final NamespacedKey namespacedKey;
    private final Class<T> tClass;
    private static final Map<NamespacedKey, MemoryKey<?>> MEMORY_KEYS;
    public static final MemoryKey<Boolean> ADMIRING_DISABLED;
    public static final MemoryKey<Boolean> ADMIRING_ITEM;
    public static final MemoryKey<UUID> ANGRY_AT;
    public static final MemoryKey<Boolean> ATE_RECENTLY;
    public static final MemoryKey<Boolean> ATTACK_COOLING_DOWN;
    public static final MemoryKey<Integer> ATTACK_TARGET_COOLDOWN;
    public static final MemoryKey<Long> CANT_REACH_WALK_TARGET_SINCE;
    public static final MemoryKey<Integer> CHARGE_COOLDOWN_TICKS;
    public static final MemoryKey<Boolean> DANCING;
    public static final MemoryKey<Boolean> DANGER_DETECTED_RECENTLY;
    public static final MemoryKey<Boolean> DISABLE_WALK_TO_ADMIRE_ITEM;
    public static final MemoryKey<Integer> GAZE_COOLDOWN_TICKS;
    public static final MemoryKey<Boolean> GOLEM_DETECTED_RECENTLY;
    public static final MemoryKey<Boolean> HAS_HUNTING_COOLDOWN;
    public static final MemoryKey<Long> HEARD_BELL_TIME;
    public static final MemoryKey<Location> HIDING_PLACE;
    public static final MemoryKey<Location> HOME;
    public static final MemoryKey<Boolean> HUNTED_RECENTLY;
    public static final MemoryKey<Boolean> IS_PANICKING;
    public static final MemoryKey<Boolean> IS_TEMPTED;
    public static final MemoryKey<Integer> ITEM_PICKUP_COOLDOWN_TICKS;
    public static final MemoryKey<Location> JOB_SITE;
    public static final MemoryKey<Long> LAST_SLEPT;
    public static final MemoryKey<Long> LAST_WOKEN;
    public static final MemoryKey<Long> LAST_WORKED_AT_POI;
    public static final MemoryKey<Location> LIKED_NOTEBLOCK_POSITION;
    public static final MemoryKey<Integer> LIKED_NOTEBLOCK_COOLDOWN_TICKS;
    public static final MemoryKey<UUID> LIKED_PLAYER;
    public static final MemoryKey<Integer> LONG_JUMP_COOLING_DOWN;
    public static final MemoryKey<Boolean> LONG_JUMP_MID_JUMP;
    public static final MemoryKey<Location> MEETING_POINT;
    public static final MemoryKey<Boolean> PACIFIED;
    public static final MemoryKey<Integer> PLAY_DEAD_TICKS;
    public static final MemoryKey<Location> POTENTIAL_JOB_SITE;
    public static final MemoryKey<Integer> RAM_COOLDOWN_TICKS;
    public static final MemoryKey<Boolean> SNIFFER_DIGGING;
    public static final MemoryKey<Boolean> SNIFFER_HAPPY;
    public static final MemoryKey<Integer> SPEAR_ENGAGE_TIME;
    public static final MemoryKey<Integer> SPEAR_FLEEING_TIME;
    public static final MemoryKey<Integer> TEMPTATION_COOLDOWN_TICKS;
    public static final MemoryKey<Integer> TIME_TRYING_TO_REACH_ADMIRE_ITEM;
    public static final MemoryKey<Integer> TRANSPORT_ITEMS_COOLDOWN_TICKS;
    public static final MemoryKey<Boolean> UNIVERSAL_ANGER;
    public static final MemoryKey<Integer> VISIBLE_ADULT_HOGLIN_COUNT;
    public static final MemoryKey<Integer> VISIBLE_ADULT_PIGLIN_COUNT;
    @Deprecated
    public static final MemoryKey<Location> SNIFFER_EXPLORED_POSITIONS;
    
    private MemoryKey(final NamespacedKey namespacedKey, final Class<T> tClass) {
        this.namespacedKey = namespacedKey;
        this.tClass = tClass;
        MemoryKey.MEMORY_KEYS.put(namespacedKey, this);
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.namespacedKey;
    }
    
    @NotNull
    public Class<T> getMemoryClass() {
        return this.tClass;
    }
    
    @Nullable
    public static MemoryKey<?> getByKey(@NotNull final NamespacedKey namespacedKey) {
        return MemoryKey.MEMORY_KEYS.get(namespacedKey);
    }
    
    @NotNull
    public static Set<MemoryKey<?>> values() {
        return new HashSet<MemoryKey<?>>(MemoryKey.MEMORY_KEYS.values());
    }
    
    static {
        MEMORY_KEYS = new HashMap<NamespacedKey, MemoryKey<?>>();
        ADMIRING_DISABLED = new MemoryKey<Boolean>(NamespacedKey.minecraft("admiring_disabled"), Boolean.class);
        ADMIRING_ITEM = new MemoryKey<Boolean>(NamespacedKey.minecraft("admiring_item"), Boolean.class);
        ANGRY_AT = new MemoryKey<UUID>(NamespacedKey.minecraft("angry_at"), UUID.class);
        ATE_RECENTLY = new MemoryKey<Boolean>(NamespacedKey.minecraft("ate_recently"), Boolean.class);
        ATTACK_COOLING_DOWN = new MemoryKey<Boolean>(NamespacedKey.minecraft("attack_cooling_down"), Boolean.class);
        ATTACK_TARGET_COOLDOWN = new MemoryKey<Integer>(NamespacedKey.minecraft("attack_target_cooldown"), Integer.class);
        CANT_REACH_WALK_TARGET_SINCE = new MemoryKey<Long>(NamespacedKey.minecraft("cant_reach_walk_target_since"), Long.class);
        CHARGE_COOLDOWN_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("charge_cooldown_ticks"), Integer.class);
        DANCING = new MemoryKey<Boolean>(NamespacedKey.minecraft("dancing"), Boolean.class);
        DANGER_DETECTED_RECENTLY = new MemoryKey<Boolean>(NamespacedKey.minecraft("danger_detected_recently"), Boolean.class);
        DISABLE_WALK_TO_ADMIRE_ITEM = new MemoryKey<Boolean>(NamespacedKey.minecraft("disable_walk_to_admire_item"), Boolean.class);
        GAZE_COOLDOWN_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("gaze_cooldown_ticks"), Integer.class);
        GOLEM_DETECTED_RECENTLY = new MemoryKey<Boolean>(NamespacedKey.minecraft("golem_detected_recently"), Boolean.class);
        HAS_HUNTING_COOLDOWN = new MemoryKey<Boolean>(NamespacedKey.minecraft("has_hunting_cooldown"), Boolean.class);
        HEARD_BELL_TIME = new MemoryKey<Long>(NamespacedKey.minecraft("heard_bell_time"), Long.class);
        HIDING_PLACE = new MemoryKey<Location>(NamespacedKey.minecraft("hiding_place"), Location.class);
        HOME = new MemoryKey<Location>(NamespacedKey.minecraft("home"), Location.class);
        HUNTED_RECENTLY = new MemoryKey<Boolean>(NamespacedKey.minecraft("hunted_recently"), Boolean.class);
        IS_PANICKING = new MemoryKey<Boolean>(NamespacedKey.minecraft("is_panicking"), Boolean.class);
        IS_TEMPTED = new MemoryKey<Boolean>(NamespacedKey.minecraft("is_tempted"), Boolean.class);
        ITEM_PICKUP_COOLDOWN_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("item_pickup_cooldown_ticks"), Integer.class);
        JOB_SITE = new MemoryKey<Location>(NamespacedKey.minecraft("job_site"), Location.class);
        LAST_SLEPT = new MemoryKey<Long>(NamespacedKey.minecraft("last_slept"), Long.class);
        LAST_WOKEN = new MemoryKey<Long>(NamespacedKey.minecraft("last_woken"), Long.class);
        LAST_WORKED_AT_POI = new MemoryKey<Long>(NamespacedKey.minecraft("last_worked_at_poi"), Long.class);
        LIKED_NOTEBLOCK_POSITION = new MemoryKey<Location>(NamespacedKey.minecraft("liked_noteblock"), Location.class);
        LIKED_NOTEBLOCK_COOLDOWN_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("liked_noteblock_cooldown_ticks"), Integer.class);
        LIKED_PLAYER = new MemoryKey<UUID>(NamespacedKey.minecraft("liked_player"), UUID.class);
        LONG_JUMP_COOLING_DOWN = new MemoryKey<Integer>(NamespacedKey.minecraft("long_jump_cooling_down"), Integer.class);
        LONG_JUMP_MID_JUMP = new MemoryKey<Boolean>(NamespacedKey.minecraft("long_jump_mid_jump"), Boolean.class);
        MEETING_POINT = new MemoryKey<Location>(NamespacedKey.minecraft("meeting_point"), Location.class);
        PACIFIED = new MemoryKey<Boolean>(NamespacedKey.minecraft("pacified"), Boolean.class);
        PLAY_DEAD_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("play_dead_ticks"), Integer.class);
        POTENTIAL_JOB_SITE = new MemoryKey<Location>(NamespacedKey.minecraft("potential_job_site"), Location.class);
        RAM_COOLDOWN_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("ram_cooldown_ticks"), Integer.class);
        SNIFFER_DIGGING = new MemoryKey<Boolean>(NamespacedKey.minecraft("sniffer_digging"), Boolean.class);
        SNIFFER_HAPPY = new MemoryKey<Boolean>(NamespacedKey.minecraft("sniffer_happy"), Boolean.class);
        SPEAR_ENGAGE_TIME = new MemoryKey<Integer>(NamespacedKey.minecraft("spear_engage_time"), Integer.class);
        SPEAR_FLEEING_TIME = new MemoryKey<Integer>(NamespacedKey.minecraft("spear_fleeing_time"), Integer.class);
        TEMPTATION_COOLDOWN_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("temptation_cooldown_ticks"), Integer.class);
        TIME_TRYING_TO_REACH_ADMIRE_ITEM = new MemoryKey<Integer>(NamespacedKey.minecraft("time_trying_to_reach_admire_item"), Integer.class);
        TRANSPORT_ITEMS_COOLDOWN_TICKS = new MemoryKey<Integer>(NamespacedKey.minecraft("transport_items_cooldown_ticks"), Integer.class);
        UNIVERSAL_ANGER = new MemoryKey<Boolean>(NamespacedKey.minecraft("universal_anger"), Boolean.class);
        VISIBLE_ADULT_HOGLIN_COUNT = new MemoryKey<Integer>(NamespacedKey.minecraft("visible_adult_hoglin_count"), Integer.class);
        VISIBLE_ADULT_PIGLIN_COUNT = new MemoryKey<Integer>(NamespacedKey.minecraft("visible_adult_piglin_count"), Integer.class);
        SNIFFER_EXPLORED_POSITIONS = new MemoryKey<Location>(NamespacedKey.minecraft("sniffer_explored_positions"), Location.class);
    }
}
