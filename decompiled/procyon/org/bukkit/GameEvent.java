// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.Collections;
import com.google.common.collect.Lists;
import java.util.Collection;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public abstract class GameEvent implements Keyed
{
    public static final GameEvent BLOCK_ACTIVATE;
    public static final GameEvent BLOCK_ATTACH;
    public static final GameEvent BLOCK_CHANGE;
    public static final GameEvent BLOCK_CLOSE;
    public static final GameEvent BLOCK_DEACTIVATE;
    public static final GameEvent BLOCK_DESTROY;
    public static final GameEvent BLOCK_DETACH;
    public static final GameEvent BLOCK_OPEN;
    public static final GameEvent BLOCK_PLACE;
    public static final GameEvent CONTAINER_CLOSE;
    public static final GameEvent CONTAINER_OPEN;
    public static final GameEvent DRINK;
    public static final GameEvent EAT;
    public static final GameEvent ELYTRA_GLIDE;
    public static final GameEvent ENTITY_ACTION;
    public static final GameEvent ENTITY_DAMAGE;
    public static final GameEvent ENTITY_DIE;
    public static final GameEvent ENTITY_DISMOUNT;
    public static final GameEvent ENTITY_INTERACT;
    public static final GameEvent ENTITY_MOUNT;
    public static final GameEvent ENTITY_PLACE;
    public static final GameEvent EQUIP;
    public static final GameEvent EXPLODE;
    public static final GameEvent FLAP;
    public static final GameEvent FLUID_PICKUP;
    public static final GameEvent FLUID_PLACE;
    public static final GameEvent HIT_GROUND;
    public static final GameEvent INSTRUMENT_PLAY;
    public static final GameEvent ITEM_INTERACT_FINISH;
    public static final GameEvent ITEM_INTERACT_START;
    public static final GameEvent JUKEBOX_PLAY;
    public static final GameEvent JUKEBOX_STOP_PLAY;
    public static final GameEvent LIGHTNING_STRIKE;
    public static final GameEvent NOTE_BLOCK_PLAY;
    public static final GameEvent PRIME_FUSE;
    public static final GameEvent PROJECTILE_LAND;
    public static final GameEvent PROJECTILE_SHOOT;
    public static final GameEvent RESONATE_1;
    public static final GameEvent RESONATE_2;
    public static final GameEvent RESONATE_3;
    public static final GameEvent RESONATE_4;
    public static final GameEvent RESONATE_5;
    public static final GameEvent RESONATE_6;
    public static final GameEvent RESONATE_7;
    public static final GameEvent RESONATE_8;
    public static final GameEvent RESONATE_9;
    public static final GameEvent RESONATE_10;
    public static final GameEvent RESONATE_11;
    public static final GameEvent RESONATE_12;
    public static final GameEvent RESONATE_13;
    public static final GameEvent RESONATE_14;
    public static final GameEvent RESONATE_15;
    public static final GameEvent SCULK_SENSOR_TENDRILS_CLICKING;
    public static final GameEvent SHEAR;
    public static final GameEvent SHRIEK;
    public static final GameEvent SPLASH;
    public static final GameEvent STEP;
    public static final GameEvent SWIM;
    public static final GameEvent TELEPORT;
    public static final GameEvent UNEQUIP;
    @Deprecated(since = "1.19")
    public static final GameEvent BLOCK_PRESS;
    @Deprecated(since = "1.19")
    public static final GameEvent BLOCK_SWITCH;
    @Deprecated(since = "1.19")
    public static final GameEvent BLOCK_UNPRESS;
    @Deprecated(since = "1.19")
    public static final GameEvent BLOCK_UNSWITCH;
    @Deprecated(since = "1.20")
    public static final GameEvent DISPENSE_FAIL;
    @Deprecated(since = "1.19")
    public static final GameEvent DRINKING_FINISH;
    @Deprecated(since = "1.19")
    public static final GameEvent ELYTRA_FREE_FALL;
    @Deprecated(since = "1.19")
    public static final GameEvent ENTITY_DAMAGED;
    @Deprecated(since = "1.19")
    public static final GameEvent ENTITY_DYING;
    @Deprecated(since = "1.19")
    public static final GameEvent ENTITY_KILLED;
    @Deprecated(since = "1.20.2")
    public static final GameEvent ENTITY_ROAR;
    @Deprecated(since = "1.20.2")
    public static final GameEvent ENTITY_SHAKE;
    @Deprecated(since = "1.19")
    public static final GameEvent MOB_INTERACT;
    @Deprecated(since = "1.20")
    public static final GameEvent PISTON_CONTRACT;
    @Deprecated(since = "1.20")
    public static final GameEvent PISTON_EXTEND;
    @Deprecated(since = "1.19")
    public static final GameEvent RAVAGER_ROAR;
    @Deprecated(since = "1.19")
    public static final GameEvent RING_BELL;
    @Deprecated(since = "1.19")
    public static final GameEvent SHULKER_CLOSE;
    @Deprecated(since = "1.19")
    public static final GameEvent SHULKER_OPEN;
    @Deprecated(since = "1.19")
    public static final GameEvent WOLF_SHAKING;
    
    @Deprecated(since = "1.20.1")
    @Nullable
    public static GameEvent getByKey(@NotNull final NamespacedKey namespacedKey) {
        return Registry.GAME_EVENT.get(namespacedKey);
    }
    
    @Deprecated(since = "1.20.1")
    @NotNull
    public static Collection<GameEvent> values() {
        return Collections.unmodifiableCollection((Collection<? extends GameEvent>)Lists.newArrayList((Iterable<?>)Registry.GAME_EVENT));
    }
    
    @NotNull
    private static GameEvent getEvent(@NotNull final String key) {
        return Registry.GAME_EVENT.getOrThrow(NamespacedKey.minecraft(key));
    }
    
    public abstract int getRange();
    
    public abstract int getVibrationLevel();
    
    static {
        BLOCK_ACTIVATE = getEvent("block_activate");
        BLOCK_ATTACH = getEvent("block_attach");
        BLOCK_CHANGE = getEvent("block_change");
        BLOCK_CLOSE = getEvent("block_close");
        BLOCK_DEACTIVATE = getEvent("block_deactivate");
        BLOCK_DESTROY = getEvent("block_destroy");
        BLOCK_DETACH = getEvent("block_detach");
        BLOCK_OPEN = getEvent("block_open");
        BLOCK_PLACE = getEvent("block_place");
        CONTAINER_CLOSE = getEvent("container_close");
        CONTAINER_OPEN = getEvent("container_open");
        DRINK = getEvent("drink");
        EAT = getEvent("eat");
        ELYTRA_GLIDE = getEvent("elytra_glide");
        ENTITY_ACTION = getEvent("entity_action");
        ENTITY_DAMAGE = getEvent("entity_damage");
        ENTITY_DIE = getEvent("entity_die");
        ENTITY_DISMOUNT = getEvent("entity_dismount");
        ENTITY_INTERACT = getEvent("entity_interact");
        ENTITY_MOUNT = getEvent("entity_mount");
        ENTITY_PLACE = getEvent("entity_place");
        EQUIP = getEvent("equip");
        EXPLODE = getEvent("explode");
        FLAP = getEvent("flap");
        FLUID_PICKUP = getEvent("fluid_pickup");
        FLUID_PLACE = getEvent("fluid_place");
        HIT_GROUND = getEvent("hit_ground");
        INSTRUMENT_PLAY = getEvent("instrument_play");
        ITEM_INTERACT_FINISH = getEvent("item_interact_finish");
        ITEM_INTERACT_START = getEvent("item_interact_start");
        JUKEBOX_PLAY = getEvent("jukebox_play");
        JUKEBOX_STOP_PLAY = getEvent("jukebox_stop_play");
        LIGHTNING_STRIKE = getEvent("lightning_strike");
        NOTE_BLOCK_PLAY = getEvent("note_block_play");
        PRIME_FUSE = getEvent("prime_fuse");
        PROJECTILE_LAND = getEvent("projectile_land");
        PROJECTILE_SHOOT = getEvent("projectile_shoot");
        RESONATE_1 = getEvent("resonate_1");
        RESONATE_2 = getEvent("resonate_2");
        RESONATE_3 = getEvent("resonate_3");
        RESONATE_4 = getEvent("resonate_4");
        RESONATE_5 = getEvent("resonate_5");
        RESONATE_6 = getEvent("resonate_6");
        RESONATE_7 = getEvent("resonate_7");
        RESONATE_8 = getEvent("resonate_8");
        RESONATE_9 = getEvent("resonate_9");
        RESONATE_10 = getEvent("resonate_10");
        RESONATE_11 = getEvent("resonate_11");
        RESONATE_12 = getEvent("resonate_12");
        RESONATE_13 = getEvent("resonate_13");
        RESONATE_14 = getEvent("resonate_14");
        RESONATE_15 = getEvent("resonate_15");
        SCULK_SENSOR_TENDRILS_CLICKING = getEvent("sculk_sensor_tendrils_clicking");
        SHEAR = getEvent("shear");
        SHRIEK = getEvent("shriek");
        SPLASH = getEvent("splash");
        STEP = getEvent("step");
        SWIM = getEvent("swim");
        TELEPORT = getEvent("teleport");
        UNEQUIP = getEvent("unequip");
        BLOCK_PRESS = GameEvent.BLOCK_ACTIVATE;
        BLOCK_SWITCH = GameEvent.BLOCK_ACTIVATE;
        BLOCK_UNPRESS = GameEvent.BLOCK_DEACTIVATE;
        BLOCK_UNSWITCH = GameEvent.BLOCK_DEACTIVATE;
        DISPENSE_FAIL = GameEvent.BLOCK_ACTIVATE;
        DRINKING_FINISH = GameEvent.DRINK;
        ELYTRA_FREE_FALL = GameEvent.ELYTRA_GLIDE;
        ENTITY_DAMAGED = GameEvent.ENTITY_DAMAGE;
        ENTITY_DYING = GameEvent.ENTITY_DIE;
        ENTITY_KILLED = GameEvent.ENTITY_DIE;
        ENTITY_ROAR = GameEvent.ENTITY_ACTION;
        ENTITY_SHAKE = GameEvent.ENTITY_ACTION;
        MOB_INTERACT = GameEvent.ENTITY_INTERACT;
        PISTON_CONTRACT = GameEvent.BLOCK_DEACTIVATE;
        PISTON_EXTEND = GameEvent.BLOCK_ACTIVATE;
        RAVAGER_ROAR = GameEvent.ENTITY_ACTION;
        RING_BELL = GameEvent.BLOCK_CHANGE;
        SHULKER_CLOSE = GameEvent.CONTAINER_CLOSE;
        SHULKER_OPEN = GameEvent.CONTAINER_OPEN;
        WOLF_SHAKING = GameEvent.ENTITY_ACTION;
    }
}
