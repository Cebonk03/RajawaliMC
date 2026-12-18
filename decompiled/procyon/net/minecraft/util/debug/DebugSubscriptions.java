// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.util.Unit;
import net.minecraft.world.level.redstone.Orientation;

public class DebugSubscriptions<T>
{
    public static final DebugSubscription<?> DEDICATED_SERVER_TICK_TIME;
    public static final DebugSubscription<DebugBeeInfo> BEES;
    public static final DebugSubscription<DebugBrainDump> BRAINS;
    public static final DebugSubscription<DebugBreezeInfo> BREEZES;
    public static final DebugSubscription<DebugGoalInfo> GOAL_SELECTORS;
    public static final DebugSubscription<DebugPathInfo> ENTITY_PATHS;
    public static final DebugSubscription<DebugEntityBlockIntersection> ENTITY_BLOCK_INTERSECTIONS;
    public static final DebugSubscription<DebugHiveInfo> BEE_HIVES;
    public static final DebugSubscription<DebugPoiInfo> POIS;
    public static final DebugSubscription<Orientation> REDSTONE_WIRE_ORIENTATIONS;
    public static final DebugSubscription<Unit> VILLAGE_SECTIONS;
    public static final DebugSubscription<List<BlockPos>> RAIDS;
    public static final DebugSubscription<List<DebugStructureInfo>> STRUCTURES;
    public static final DebugSubscription<DebugGameEventListenerInfo> GAME_EVENT_LISTENERS;
    public static final DebugSubscription<BlockPos> NEIGHBOR_UPDATES;
    public static final DebugSubscription<DebugGameEventInfo> GAME_EVENTS;
    
    public static DebugSubscription<?> bootstrap(final Registry<DebugSubscription<?>> registry) {
        return DebugSubscriptions.DEDICATED_SERVER_TICK_TIME;
    }
    
    private static DebugSubscription<?> registerSimple(final String name) {
        return Registry.register(BuiltInRegistries.DEBUG_SUBSCRIPTION, Identifier.withDefaultNamespace(name), (DebugSubscription<?>)new DebugSubscription<Object>(null));
    }
    
    private static <T> DebugSubscription<T> registerWithValue(final String name, final StreamCodec<? super RegistryFriendlyByteBuf, T> valueStreamCodec) {
        return Registry.register(BuiltInRegistries.DEBUG_SUBSCRIPTION, Identifier.withDefaultNamespace(name), new DebugSubscription<T>(valueStreamCodec));
    }
    
    private static <T> DebugSubscription<T> registerTemporaryValue(final String name, final StreamCodec<? super RegistryFriendlyByteBuf, T> valueStreamCodec, final int expireAfterTicks) {
        return Registry.register(BuiltInRegistries.DEBUG_SUBSCRIPTION, Identifier.withDefaultNamespace(name), new DebugSubscription<T>(valueStreamCodec, expireAfterTicks));
    }
    
    static {
        DEDICATED_SERVER_TICK_TIME = registerSimple("dedicated_server_tick_time");
        BEES = registerWithValue("bees", DebugBeeInfo.STREAM_CODEC);
        BRAINS = registerWithValue("brains", DebugBrainDump.STREAM_CODEC);
        BREEZES = registerWithValue("breezes", DebugBreezeInfo.STREAM_CODEC);
        GOAL_SELECTORS = registerWithValue("goal_selectors", DebugGoalInfo.STREAM_CODEC);
        ENTITY_PATHS = registerWithValue("entity_paths", DebugPathInfo.STREAM_CODEC);
        ENTITY_BLOCK_INTERSECTIONS = registerTemporaryValue("entity_block_intersections", DebugEntityBlockIntersection.STREAM_CODEC, 100);
        BEE_HIVES = registerWithValue("bee_hives", DebugHiveInfo.STREAM_CODEC);
        POIS = registerWithValue("pois", DebugPoiInfo.STREAM_CODEC);
        REDSTONE_WIRE_ORIENTATIONS = registerTemporaryValue("redstone_wire_orientations", Orientation.STREAM_CODEC, 200);
        VILLAGE_SECTIONS = registerWithValue("village_sections", Unit.STREAM_CODEC);
        RAIDS = registerWithValue("raids", (StreamCodec<? super RegistryFriendlyByteBuf, List<BlockPos>>)BlockPos.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, BlockPos, T>)ByteBufCodecs.list()));
        STRUCTURES = registerWithValue("structures", (StreamCodec<? super RegistryFriendlyByteBuf, List<DebugStructureInfo>>)DebugStructureInfo.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, DebugStructureInfo, T>)ByteBufCodecs.list()));
        GAME_EVENT_LISTENERS = registerWithValue("game_event_listeners", DebugGameEventListenerInfo.STREAM_CODEC);
        NEIGHBOR_UPDATES = registerTemporaryValue("neighbor_updates", BlockPos.STREAM_CODEC, 200);
        GAME_EVENTS = registerTemporaryValue("game_events", DebugGameEventInfo.STREAM_CODEC, 60);
    }
}
