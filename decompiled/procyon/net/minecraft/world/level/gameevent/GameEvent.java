// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import io.papermc.paper.registry.PaperRegistryListenerManager;
import net.minecraft.core.Registry;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;

public final class GameEvent
{
    private final int notificationRadius;
    public org.bukkit.GameEvent asBukkitEvent;
    public static final Holder.Reference<GameEvent> BLOCK_ACTIVATE;
    public static final Holder.Reference<GameEvent> BLOCK_ATTACH;
    public static final Holder.Reference<GameEvent> BLOCK_CHANGE;
    public static final Holder.Reference<GameEvent> BLOCK_CLOSE;
    public static final Holder.Reference<GameEvent> BLOCK_DEACTIVATE;
    public static final Holder.Reference<GameEvent> BLOCK_DESTROY;
    public static final Holder.Reference<GameEvent> BLOCK_DETACH;
    public static final Holder.Reference<GameEvent> BLOCK_OPEN;
    public static final Holder.Reference<GameEvent> BLOCK_PLACE;
    public static final Holder.Reference<GameEvent> CONTAINER_CLOSE;
    public static final Holder.Reference<GameEvent> CONTAINER_OPEN;
    public static final Holder.Reference<GameEvent> DRINK;
    public static final Holder.Reference<GameEvent> EAT;
    public static final Holder.Reference<GameEvent> ELYTRA_GLIDE;
    public static final Holder.Reference<GameEvent> ENTITY_DAMAGE;
    public static final Holder.Reference<GameEvent> ENTITY_DIE;
    public static final Holder.Reference<GameEvent> ENTITY_DISMOUNT;
    public static final Holder.Reference<GameEvent> ENTITY_INTERACT;
    public static final Holder.Reference<GameEvent> ENTITY_MOUNT;
    public static final Holder.Reference<GameEvent> ENTITY_PLACE;
    public static final Holder.Reference<GameEvent> ENTITY_ACTION;
    public static final Holder.Reference<GameEvent> EQUIP;
    public static final Holder.Reference<GameEvent> EXPLODE;
    public static final Holder.Reference<GameEvent> FLAP;
    public static final Holder.Reference<GameEvent> FLUID_PICKUP;
    public static final Holder.Reference<GameEvent> FLUID_PLACE;
    public static final Holder.Reference<GameEvent> HIT_GROUND;
    public static final Holder.Reference<GameEvent> INSTRUMENT_PLAY;
    public static final Holder.Reference<GameEvent> ITEM_INTERACT_FINISH;
    public static final Holder.Reference<GameEvent> ITEM_INTERACT_START;
    public static final Holder.Reference<GameEvent> JUKEBOX_PLAY;
    public static final Holder.Reference<GameEvent> JUKEBOX_STOP_PLAY;
    public static final Holder.Reference<GameEvent> LIGHTNING_STRIKE;
    public static final Holder.Reference<GameEvent> NOTE_BLOCK_PLAY;
    public static final Holder.Reference<GameEvent> PRIME_FUSE;
    public static final Holder.Reference<GameEvent> PROJECTILE_LAND;
    public static final Holder.Reference<GameEvent> PROJECTILE_SHOOT;
    public static final Holder.Reference<GameEvent> SCULK_SENSOR_TENDRILS_CLICKING;
    public static final Holder.Reference<GameEvent> SHEAR;
    public static final Holder.Reference<GameEvent> SHRIEK;
    public static final Holder.Reference<GameEvent> SPLASH;
    public static final Holder.Reference<GameEvent> STEP;
    public static final Holder.Reference<GameEvent> SWIM;
    public static final Holder.Reference<GameEvent> TELEPORT;
    public static final Holder.Reference<GameEvent> UNEQUIP;
    public static final Holder.Reference<GameEvent> RESONATE_1;
    public static final Holder.Reference<GameEvent> RESONATE_2;
    public static final Holder.Reference<GameEvent> RESONATE_3;
    public static final Holder.Reference<GameEvent> RESONATE_4;
    public static final Holder.Reference<GameEvent> RESONATE_5;
    public static final Holder.Reference<GameEvent> RESONATE_6;
    public static final Holder.Reference<GameEvent> RESONATE_7;
    public static final Holder.Reference<GameEvent> RESONATE_8;
    public static final Holder.Reference<GameEvent> RESONATE_9;
    public static final Holder.Reference<GameEvent> RESONATE_10;
    public static final Holder.Reference<GameEvent> RESONATE_11;
    public static final Holder.Reference<GameEvent> RESONATE_12;
    public static final Holder.Reference<GameEvent> RESONATE_13;
    public static final Holder.Reference<GameEvent> RESONATE_14;
    public static final Holder.Reference<GameEvent> RESONATE_15;
    public static final int DEFAULT_NOTIFICATION_RADIUS = 16;
    public static final Codec<Holder<GameEvent>> CODEC;
    
    public GameEvent(final int notificationRadius) {
        this.notificationRadius = notificationRadius;
    }
    
    public int notificationRadius() {
        return this.notificationRadius;
    }
    
    public static Holder<GameEvent> bootstrap(final Registry<GameEvent> registry) {
        return GameEvent.BLOCK_ACTIVATE;
    }
    
    private static Holder.Reference<GameEvent> register(final String name) {
        return register(name, 16);
    }
    
    private static Holder.Reference<GameEvent> register(final String name, final int notificationRadius) {
        return PaperRegistryListenerManager.INSTANCE.registerForHolderWithListeners(BuiltInRegistries.GAME_EVENT, Identifier.withDefaultNamespace(name), new GameEvent(notificationRadius));
    }
    
    static {
        BLOCK_ACTIVATE = register("block_activate");
        BLOCK_ATTACH = register("block_attach");
        BLOCK_CHANGE = register("block_change");
        BLOCK_CLOSE = register("block_close");
        BLOCK_DEACTIVATE = register("block_deactivate");
        BLOCK_DESTROY = register("block_destroy");
        BLOCK_DETACH = register("block_detach");
        BLOCK_OPEN = register("block_open");
        BLOCK_PLACE = register("block_place");
        CONTAINER_CLOSE = register("container_close");
        CONTAINER_OPEN = register("container_open");
        DRINK = register("drink");
        EAT = register("eat");
        ELYTRA_GLIDE = register("elytra_glide");
        ENTITY_DAMAGE = register("entity_damage");
        ENTITY_DIE = register("entity_die");
        ENTITY_DISMOUNT = register("entity_dismount");
        ENTITY_INTERACT = register("entity_interact");
        ENTITY_MOUNT = register("entity_mount");
        ENTITY_PLACE = register("entity_place");
        ENTITY_ACTION = register("entity_action");
        EQUIP = register("equip");
        EXPLODE = register("explode");
        FLAP = register("flap");
        FLUID_PICKUP = register("fluid_pickup");
        FLUID_PLACE = register("fluid_place");
        HIT_GROUND = register("hit_ground");
        INSTRUMENT_PLAY = register("instrument_play");
        ITEM_INTERACT_FINISH = register("item_interact_finish");
        ITEM_INTERACT_START = register("item_interact_start");
        JUKEBOX_PLAY = register("jukebox_play", 10);
        JUKEBOX_STOP_PLAY = register("jukebox_stop_play", 10);
        LIGHTNING_STRIKE = register("lightning_strike");
        NOTE_BLOCK_PLAY = register("note_block_play");
        PRIME_FUSE = register("prime_fuse");
        PROJECTILE_LAND = register("projectile_land");
        PROJECTILE_SHOOT = register("projectile_shoot");
        SCULK_SENSOR_TENDRILS_CLICKING = register("sculk_sensor_tendrils_clicking");
        SHEAR = register("shear");
        SHRIEK = register("shriek", 32);
        SPLASH = register("splash");
        STEP = register("step");
        SWIM = register("swim");
        TELEPORT = register("teleport");
        UNEQUIP = register("unequip");
        RESONATE_1 = register("resonate_1");
        RESONATE_2 = register("resonate_2");
        RESONATE_3 = register("resonate_3");
        RESONATE_4 = register("resonate_4");
        RESONATE_5 = register("resonate_5");
        RESONATE_6 = register("resonate_6");
        RESONATE_7 = register("resonate_7");
        RESONATE_8 = register("resonate_8");
        RESONATE_9 = register("resonate_9");
        RESONATE_10 = register("resonate_10");
        RESONATE_11 = register("resonate_11");
        RESONATE_12 = register("resonate_12");
        RESONATE_13 = register("resonate_13");
        RESONATE_14 = register("resonate_14");
        RESONATE_15 = register("resonate_15");
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.GAME_EVENT);
    }
    
    record Context(Entity sourceEntity, BlockState affectedState) {
        public static Context of(final Entity sourceEntity) {
            return new Context(sourceEntity, null);
        }
        
        public static Context of(final BlockState affectedState) {
            return new Context(null, affectedState);
        }
        
        public static Context of(final Entity sourceEntity, final BlockState affectedState) {
            return new Context(sourceEntity, affectedState);
        }
    }
    
    public static final class ListenerInfo implements Comparable<ListenerInfo>
    {
        private final Holder<GameEvent> gameEvent;
        private final Vec3 source;
        private final Context context;
        private final GameEventListener recipient;
        private final double distanceToRecipient;
        
        public ListenerInfo(final Holder<GameEvent> gameEvent, final Vec3 source, final Context context, final GameEventListener recipient, final Vec3 pos) {
            this.gameEvent = gameEvent;
            this.source = source;
            this.context = context;
            this.recipient = recipient;
            this.distanceToRecipient = source.distanceToSqr(pos);
        }
        
        @Override
        public int compareTo(final ListenerInfo other) {
            return Double.compare(this.distanceToRecipient, other.distanceToRecipient);
        }
        
        public Holder<GameEvent> gameEvent() {
            return this.gameEvent;
        }
        
        public Vec3 source() {
            return this.source;
        }
        
        public Context context() {
            return this.context;
        }
        
        public GameEventListener recipient() {
            return this.recipient;
        }
    }
}
