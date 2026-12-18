// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.GameEvent;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class GameEventKeys
{
    public static final TypedKey<GameEvent> BLOCK_ACTIVATE;
    public static final TypedKey<GameEvent> BLOCK_ATTACH;
    public static final TypedKey<GameEvent> BLOCK_CHANGE;
    public static final TypedKey<GameEvent> BLOCK_CLOSE;
    public static final TypedKey<GameEvent> BLOCK_DEACTIVATE;
    public static final TypedKey<GameEvent> BLOCK_DESTROY;
    public static final TypedKey<GameEvent> BLOCK_DETACH;
    public static final TypedKey<GameEvent> BLOCK_OPEN;
    public static final TypedKey<GameEvent> BLOCK_PLACE;
    public static final TypedKey<GameEvent> CONTAINER_CLOSE;
    public static final TypedKey<GameEvent> CONTAINER_OPEN;
    public static final TypedKey<GameEvent> DRINK;
    public static final TypedKey<GameEvent> EAT;
    public static final TypedKey<GameEvent> ELYTRA_GLIDE;
    public static final TypedKey<GameEvent> ENTITY_ACTION;
    public static final TypedKey<GameEvent> ENTITY_DAMAGE;
    public static final TypedKey<GameEvent> ENTITY_DIE;
    public static final TypedKey<GameEvent> ENTITY_DISMOUNT;
    public static final TypedKey<GameEvent> ENTITY_INTERACT;
    public static final TypedKey<GameEvent> ENTITY_MOUNT;
    public static final TypedKey<GameEvent> ENTITY_PLACE;
    public static final TypedKey<GameEvent> EQUIP;
    public static final TypedKey<GameEvent> EXPLODE;
    public static final TypedKey<GameEvent> FLAP;
    public static final TypedKey<GameEvent> FLUID_PICKUP;
    public static final TypedKey<GameEvent> FLUID_PLACE;
    public static final TypedKey<GameEvent> HIT_GROUND;
    public static final TypedKey<GameEvent> INSTRUMENT_PLAY;
    public static final TypedKey<GameEvent> ITEM_INTERACT_FINISH;
    public static final TypedKey<GameEvent> ITEM_INTERACT_START;
    public static final TypedKey<GameEvent> JUKEBOX_PLAY;
    public static final TypedKey<GameEvent> JUKEBOX_STOP_PLAY;
    public static final TypedKey<GameEvent> LIGHTNING_STRIKE;
    public static final TypedKey<GameEvent> NOTE_BLOCK_PLAY;
    public static final TypedKey<GameEvent> PRIME_FUSE;
    public static final TypedKey<GameEvent> PROJECTILE_LAND;
    public static final TypedKey<GameEvent> PROJECTILE_SHOOT;
    public static final TypedKey<GameEvent> RESONATE_1;
    public static final TypedKey<GameEvent> RESONATE_2;
    public static final TypedKey<GameEvent> RESONATE_3;
    public static final TypedKey<GameEvent> RESONATE_4;
    public static final TypedKey<GameEvent> RESONATE_5;
    public static final TypedKey<GameEvent> RESONATE_6;
    public static final TypedKey<GameEvent> RESONATE_7;
    public static final TypedKey<GameEvent> RESONATE_8;
    public static final TypedKey<GameEvent> RESONATE_9;
    public static final TypedKey<GameEvent> RESONATE_10;
    public static final TypedKey<GameEvent> RESONATE_11;
    public static final TypedKey<GameEvent> RESONATE_12;
    public static final TypedKey<GameEvent> RESONATE_13;
    public static final TypedKey<GameEvent> RESONATE_14;
    public static final TypedKey<GameEvent> RESONATE_15;
    public static final TypedKey<GameEvent> SCULK_SENSOR_TENDRILS_CLICKING;
    public static final TypedKey<GameEvent> SHEAR;
    public static final TypedKey<GameEvent> SHRIEK;
    public static final TypedKey<GameEvent> SPLASH;
    public static final TypedKey<GameEvent> STEP;
    public static final TypedKey<GameEvent> SWIM;
    public static final TypedKey<GameEvent> TELEPORT;
    public static final TypedKey<GameEvent> UNEQUIP;
    
    private GameEventKeys() {
    }
    
    public static TypedKey<GameEvent> create(final Key key) {
        return TypedKey.create(RegistryKey.GAME_EVENT, key);
    }
    
    static {
        BLOCK_ACTIVATE = create(Key.key("block_activate"));
        BLOCK_ATTACH = create(Key.key("block_attach"));
        BLOCK_CHANGE = create(Key.key("block_change"));
        BLOCK_CLOSE = create(Key.key("block_close"));
        BLOCK_DEACTIVATE = create(Key.key("block_deactivate"));
        BLOCK_DESTROY = create(Key.key("block_destroy"));
        BLOCK_DETACH = create(Key.key("block_detach"));
        BLOCK_OPEN = create(Key.key("block_open"));
        BLOCK_PLACE = create(Key.key("block_place"));
        CONTAINER_CLOSE = create(Key.key("container_close"));
        CONTAINER_OPEN = create(Key.key("container_open"));
        DRINK = create(Key.key("drink"));
        EAT = create(Key.key("eat"));
        ELYTRA_GLIDE = create(Key.key("elytra_glide"));
        ENTITY_ACTION = create(Key.key("entity_action"));
        ENTITY_DAMAGE = create(Key.key("entity_damage"));
        ENTITY_DIE = create(Key.key("entity_die"));
        ENTITY_DISMOUNT = create(Key.key("entity_dismount"));
        ENTITY_INTERACT = create(Key.key("entity_interact"));
        ENTITY_MOUNT = create(Key.key("entity_mount"));
        ENTITY_PLACE = create(Key.key("entity_place"));
        EQUIP = create(Key.key("equip"));
        EXPLODE = create(Key.key("explode"));
        FLAP = create(Key.key("flap"));
        FLUID_PICKUP = create(Key.key("fluid_pickup"));
        FLUID_PLACE = create(Key.key("fluid_place"));
        HIT_GROUND = create(Key.key("hit_ground"));
        INSTRUMENT_PLAY = create(Key.key("instrument_play"));
        ITEM_INTERACT_FINISH = create(Key.key("item_interact_finish"));
        ITEM_INTERACT_START = create(Key.key("item_interact_start"));
        JUKEBOX_PLAY = create(Key.key("jukebox_play"));
        JUKEBOX_STOP_PLAY = create(Key.key("jukebox_stop_play"));
        LIGHTNING_STRIKE = create(Key.key("lightning_strike"));
        NOTE_BLOCK_PLAY = create(Key.key("note_block_play"));
        PRIME_FUSE = create(Key.key("prime_fuse"));
        PROJECTILE_LAND = create(Key.key("projectile_land"));
        PROJECTILE_SHOOT = create(Key.key("projectile_shoot"));
        RESONATE_1 = create(Key.key("resonate_1"));
        RESONATE_2 = create(Key.key("resonate_2"));
        RESONATE_3 = create(Key.key("resonate_3"));
        RESONATE_4 = create(Key.key("resonate_4"));
        RESONATE_5 = create(Key.key("resonate_5"));
        RESONATE_6 = create(Key.key("resonate_6"));
        RESONATE_7 = create(Key.key("resonate_7"));
        RESONATE_8 = create(Key.key("resonate_8"));
        RESONATE_9 = create(Key.key("resonate_9"));
        RESONATE_10 = create(Key.key("resonate_10"));
        RESONATE_11 = create(Key.key("resonate_11"));
        RESONATE_12 = create(Key.key("resonate_12"));
        RESONATE_13 = create(Key.key("resonate_13"));
        RESONATE_14 = create(Key.key("resonate_14"));
        RESONATE_15 = create(Key.key("resonate_15"));
        SCULK_SENSOR_TENDRILS_CLICKING = create(Key.key("sculk_sensor_tendrils_clicking"));
        SHEAR = create(Key.key("shear"));
        SHRIEK = create(Key.key("shriek"));
        SPLASH = create(Key.key("splash"));
        STEP = create(Key.key("step"));
        SWIM = create(Key.key("swim"));
        TELEPORT = create(Key.key("teleport"));
        UNEQUIP = create(Key.key("unequip"));
    }
}
