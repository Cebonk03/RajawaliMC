// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.village.poi;

import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BedBlock;
import java.util.stream.Stream;
import net.minecraft.world.level.block.Blocks;
import java.util.Optional;
import net.minecraft.util.Util;
import java.util.Locale;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.Collection;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Set;
import net.minecraft.resources.ResourceKey;

public class PoiTypes
{
    public static final ResourceKey<PoiType> ARMORER;
    public static final ResourceKey<PoiType> BUTCHER;
    public static final ResourceKey<PoiType> CARTOGRAPHER;
    public static final ResourceKey<PoiType> CLERIC;
    public static final ResourceKey<PoiType> FARMER;
    public static final ResourceKey<PoiType> FISHERMAN;
    public static final ResourceKey<PoiType> FLETCHER;
    public static final ResourceKey<PoiType> LEATHERWORKER;
    public static final ResourceKey<PoiType> LIBRARIAN;
    public static final ResourceKey<PoiType> MASON;
    public static final ResourceKey<PoiType> SHEPHERD;
    public static final ResourceKey<PoiType> TOOLSMITH;
    public static final ResourceKey<PoiType> WEAPONSMITH;
    public static final ResourceKey<PoiType> HOME;
    public static final ResourceKey<PoiType> MEETING;
    public static final ResourceKey<PoiType> BEEHIVE;
    public static final ResourceKey<PoiType> BEE_NEST;
    public static final ResourceKey<PoiType> NETHER_PORTAL;
    public static final ResourceKey<PoiType> LODESTONE;
    public static final ResourceKey<PoiType> LIGHTNING_ROD;
    public static final ResourceKey<PoiType> TEST_INSTANCE;
    private static final Set<BlockState> BEDS;
    private static final Set<BlockState> CAULDRONS;
    private static final Set<BlockState> LIGHTNING_RODS;
    private static final Reference2ReferenceOpenHashMap<BlockState, Holder<PoiType>> TYPE_BY_STATE;
    
    private static Set<BlockState> getBlockStates(final Block block) {
        return (Set<BlockState>)ImmutableSet.copyOf((Collection<?>)block.getStateDefinition().getPossibleStates());
    }
    
    private static ResourceKey<PoiType> createKey(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<PoiType>>)Registries.POINT_OF_INTEREST_TYPE, Identifier.withDefaultNamespace(name));
    }
    
    private static PoiType register(final Registry<PoiType> key, final ResourceKey<PoiType> value, final Set<BlockState> matchingStates, final int maxTickets, final int validRange) {
        final PoiType poiType = new PoiType(matchingStates, maxTickets, validRange);
        Registry.register(key, value, poiType);
        registerBlockStates(key.getOrThrow(value), matchingStates);
        return poiType;
    }
    
    private static void registerBlockStates(final Holder<PoiType> poi, final Set<BlockState> states) {
        states.forEach(state -> {
            final Holder<PoiType> holder = PoiTypes.TYPE_BY_STATE.put(state, poi);
            if (holder != null) {
                new IllegalStateException(String.format(Locale.ROOT, "%s is defined in more than one PoI type", state));
                final IllegalStateException throwable;
                throw Util.pauseInIde(throwable);
            }
        });
    }
    
    public static Optional<Holder<PoiType>> forState(final BlockState state) {
        return (Optional<Holder<PoiType>>)Optional.ofNullable(PoiTypes.TYPE_BY_STATE.get(state));
    }
    
    public static boolean hasPoi(final BlockState state) {
        return PoiTypes.TYPE_BY_STATE.containsKey(state);
    }
    
    public static PoiType bootstrap(final Registry<PoiType> registry) {
        register(registry, PoiTypes.ARMORER, getBlockStates(Blocks.BLAST_FURNACE), 1, 1);
        register(registry, PoiTypes.BUTCHER, getBlockStates(Blocks.SMOKER), 1, 1);
        register(registry, PoiTypes.CARTOGRAPHER, getBlockStates(Blocks.CARTOGRAPHY_TABLE), 1, 1);
        register(registry, PoiTypes.CLERIC, getBlockStates(Blocks.BREWING_STAND), 1, 1);
        register(registry, PoiTypes.FARMER, getBlockStates(Blocks.COMPOSTER), 1, 1);
        register(registry, PoiTypes.FISHERMAN, getBlockStates(Blocks.BARREL), 1, 1);
        register(registry, PoiTypes.FLETCHER, getBlockStates(Blocks.FLETCHING_TABLE), 1, 1);
        register(registry, PoiTypes.LEATHERWORKER, PoiTypes.CAULDRONS, 1, 1);
        register(registry, PoiTypes.LIBRARIAN, getBlockStates(Blocks.LECTERN), 1, 1);
        register(registry, PoiTypes.MASON, getBlockStates(Blocks.STONECUTTER), 1, 1);
        register(registry, PoiTypes.SHEPHERD, getBlockStates(Blocks.LOOM), 1, 1);
        register(registry, PoiTypes.TOOLSMITH, getBlockStates(Blocks.SMITHING_TABLE), 1, 1);
        register(registry, PoiTypes.WEAPONSMITH, getBlockStates(Blocks.GRINDSTONE), 1, 1);
        register(registry, PoiTypes.HOME, PoiTypes.BEDS, 1, 1);
        register(registry, PoiTypes.MEETING, getBlockStates(Blocks.BELL), 32, 6);
        register(registry, PoiTypes.BEEHIVE, getBlockStates(Blocks.BEEHIVE), 0, 1);
        register(registry, PoiTypes.BEE_NEST, getBlockStates(Blocks.BEE_NEST), 0, 1);
        register(registry, PoiTypes.NETHER_PORTAL, getBlockStates(Blocks.NETHER_PORTAL), 0, 1);
        register(registry, PoiTypes.LODESTONE, getBlockStates(Blocks.LODESTONE), 0, 1);
        register(registry, PoiTypes.TEST_INSTANCE, getBlockStates(Blocks.TEST_INSTANCE_BLOCK), 0, 1);
        return register(registry, PoiTypes.LIGHTNING_ROD, PoiTypes.LIGHTNING_RODS, 0, 1);
    }
    
    static {
        ARMORER = createKey("armorer");
        BUTCHER = createKey("butcher");
        CARTOGRAPHER = createKey("cartographer");
        CLERIC = createKey("cleric");
        FARMER = createKey("farmer");
        FISHERMAN = createKey("fisherman");
        FLETCHER = createKey("fletcher");
        LEATHERWORKER = createKey("leatherworker");
        LIBRARIAN = createKey("librarian");
        MASON = createKey("mason");
        SHEPHERD = createKey("shepherd");
        TOOLSMITH = createKey("toolsmith");
        WEAPONSMITH = createKey("weaponsmith");
        HOME = createKey("home");
        MEETING = createKey("meeting");
        BEEHIVE = createKey("beehive");
        BEE_NEST = createKey("bee_nest");
        NETHER_PORTAL = createKey("nether_portal");
        LODESTONE = createKey("lodestone");
        LIGHTNING_ROD = createKey("lightning_rod");
        TEST_INSTANCE = createKey("test_instance");
        BEDS = ImmutableList.of(Blocks.RED_BED, Blocks.BLACK_BED, Blocks.BLUE_BED, Blocks.BROWN_BED, Blocks.CYAN_BED, Blocks.GRAY_BED, Blocks.GREEN_BED, Blocks.LIGHT_BLUE_BED, Blocks.LIGHT_GRAY_BED, Blocks.LIME_BED, Blocks.MAGENTA_BED, Blocks.ORANGE_BED, Blocks.PINK_BED, Blocks.PURPLE_BED, Blocks.WHITE_BED, Blocks.YELLOW_BED).stream().flatMap(block -> block.getStateDefinition().getPossibleStates().stream()).filter(blockState -> blockState.getValue(BedBlock.PART) == BedPart.HEAD).collect((Collector<? super Object, ?, Set<BlockState>>)ImmutableSet.toImmutableSet());
        CAULDRONS = ImmutableList.of(Blocks.CAULDRON, Blocks.LAVA_CAULDRON, Blocks.WATER_CAULDRON, Blocks.POWDER_SNOW_CAULDRON).stream().flatMap(block -> block.getStateDefinition().getPossibleStates().stream()).collect((Collector<? super Object, ?, Set<BlockState>>)ImmutableSet.toImmutableSet());
        LIGHTNING_RODS = ImmutableList.of(Blocks.LIGHTNING_ROD, Blocks.EXPOSED_LIGHTNING_ROD, Blocks.WEATHERED_LIGHTNING_ROD, Blocks.OXIDIZED_LIGHTNING_ROD, Blocks.WAXED_LIGHTNING_ROD, Blocks.WAXED_EXPOSED_LIGHTNING_ROD, Blocks.WAXED_WEATHERED_LIGHTNING_ROD, Blocks.WAXED_OXIDIZED_LIGHTNING_ROD).stream().flatMap(block -> block.getStateDefinition().getPossibleStates().stream()).collect((Collector<? super Object, ?, Set<BlockState>>)ImmutableSet.toImmutableSet());
        TYPE_BY_STATE = new Reference2ReferenceOpenHashMap<BlockState, Holder<PoiType>>();
    }
}
