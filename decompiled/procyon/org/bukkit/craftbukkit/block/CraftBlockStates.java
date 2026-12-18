// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import java.util.HashMap;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.LevelReader;
import org.bukkit.craftbukkit.CraftRegistry;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.block.BlockState;
import net.minecraft.core.BlockPos;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.World;
import java.util.function.BiFunction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.bukkit.Material;
import java.util.Map;

public final class CraftBlockStates
{
    private static final Map<Material, BlockStateFactory<?>> FACTORIES;
    private static final BlockStateFactory<?> DEFAULT_FACTORY;
    private static final Map<BlockEntityType<?>, BlockStateFactory<?>> FACTORIES_BY_BLOCK_ENTITY_TYPE;
    
    private static void register(final BlockEntityType<?> type, final BlockStateFactory<?> factory) {
        CraftBlockStates.FACTORIES_BY_BLOCK_ENTITY_TYPE.put(type, factory);
    }
    
    private static void register(final Material blockType, final BlockStateFactory<?> factory) {
        CraftBlockStates.FACTORIES.put(blockType, factory);
    }
    
    private static <T extends BlockEntity, B extends CraftBlockEntityState<T>> void register(final BlockEntityType<? extends T> blockEntityType, final Class<B> blockStateType, final BiFunction<World, T, B> blockStateConstructor) {
        final BlockStateFactory<B> factory = (BlockStateFactory<B>)new BlockEntityStateFactory((Class<CraftBlockEntityState>)blockStateType, (BiFunction<World, BlockEntity, CraftBlockEntityState>)blockStateConstructor, blockEntityType);
        for (final Block block : blockEntityType.validBlocks) {
            register(CraftBlockType.minecraftToBukkit(block), factory);
        }
        register(blockEntityType, factory);
    }
    
    private static BlockStateFactory<?> getFactory(final Material material) {
        return CraftBlockStates.FACTORIES.getOrDefault(material, CraftBlockStates.DEFAULT_FACTORY);
    }
    
    private static BlockStateFactory<?> getFactory(final Material material, final BlockEntityType<?> type) {
        if (type != null) {
            return CraftBlockStates.FACTORIES_BY_BLOCK_ENTITY_TYPE.getOrDefault(type, getFactory(material));
        }
        return getFactory(material);
    }
    
    public static Class<? extends CraftBlockState> getBlockStateType(final Material material) {
        Preconditions.checkNotNull(material, (Object)"material is null");
        return (Class<? extends CraftBlockState>)getFactory(material).blockStateType;
    }
    
    public static BlockEntity createNewBlockEntity(final Material material) {
        final BlockStateFactory<?> factory = getFactory(material);
        if (factory instanceof final BlockEntityStateFactory blockEntityStateFactory) {
            return blockEntityStateFactory.createBlockEntity(BlockPos.ZERO, CraftBlockType.bukkitToMinecraft(material).defaultBlockState());
        }
        return null;
    }
    
    public static Class<? extends CraftBlockState> getBlockStateType(final BlockEntityType<?> blockEntityType) {
        Preconditions.checkNotNull(blockEntityType, (Object)"blockEntityType is null");
        return (Class<? extends CraftBlockState>)getFactory(null, blockEntityType).blockStateType;
    }
    
    public static BlockState getBlockState(final org.bukkit.block.Block block) {
        return getBlockState(block, true);
    }
    
    public static BlockState getBlockState(final org.bukkit.block.Block block, final boolean useSnapshot) {
        Preconditions.checkNotNull(block, (Object)"block is null");
        final CraftBlock craftBlock = (CraftBlock)block;
        final CraftWorld world = (CraftWorld)block.getWorld();
        final BlockPos pos = craftBlock.getPosition();
        final net.minecraft.world.level.block.state.BlockState state = craftBlock.getNMS();
        final BlockEntity blockEntity = craftBlock.getHandle().getBlockEntity(pos);
        final boolean prev = UniverseConfig.enableParallelWorldTicking ? CraftBlockEntityState.DISABLE_SNAPSHOT_LOCAL.get() : CraftBlockEntityState.DISABLE_SNAPSHOT;
        if (UniverseConfig.enableParallelWorldTicking) {
            CraftBlockEntityState.DISABLE_SNAPSHOT_LOCAL.set(!useSnapshot);
        }
        else {
            CraftBlockEntityState.DISABLE_SNAPSHOT = !useSnapshot;
        }
        try {
            final CraftBlockState blockState = getBlockState(world, pos, state, blockEntity);
            blockState.setWorldHandle(craftBlock.getHandle());
            return blockState;
        }
        finally {
            if (UniverseConfig.enableParallelWorldTicking) {
                CraftBlockEntityState.DISABLE_SNAPSHOT_LOCAL.set(prev);
            }
            else {
                CraftBlockEntityState.DISABLE_SNAPSHOT = prev;
            }
        }
    }
    
    @Deprecated
    public static BlockState getBlockState(final BlockPos pos, final Material material, @Nullable final CompoundTag blockEntityTag) {
        return getBlockState(CraftRegistry.getMinecraftRegistry(), pos, material, blockEntityTag);
    }
    
    public static BlockState getBlockState(final LevelReader world, final BlockPos pos, final Material material, @Nullable final CompoundTag blockEntityTag) {
        return getBlockState(world.registryAccess(), pos, material, blockEntityTag);
    }
    
    public static BlockState getBlockState(final RegistryAccess registry, final BlockPos pos, final Material material, @Nullable final CompoundTag blockEntityTag) {
        Preconditions.checkNotNull(material, (Object)"material is null");
        final net.minecraft.world.level.block.state.BlockState blockData = CraftBlockType.bukkitToMinecraft(material).defaultBlockState();
        return getBlockState(registry, pos, blockData, blockEntityTag);
    }
    
    @Deprecated
    public static BlockState getBlockState(final net.minecraft.world.level.block.state.BlockState state, @Nullable final CompoundTag blockEntityTag) {
        return getBlockState(CraftRegistry.getMinecraftRegistry(), BlockPos.ZERO, state, blockEntityTag);
    }
    
    public static BlockState getBlockState(final LevelReader level, final BlockPos blockPosition, final net.minecraft.world.level.block.state.BlockState state, @Nullable final CompoundTag blockEntityTag) {
        return getBlockState(level.registryAccess(), blockPosition, state, blockEntityTag);
    }
    
    public static BlockState getBlockState(final RegistryAccess registry, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, @Nullable final CompoundTag blockEntityTag) {
        Preconditions.checkNotNull(pos, (Object)"pos is null");
        Preconditions.checkNotNull(state, (Object)"state is null");
        final BlockEntity blockEntity = (blockEntityTag == null) ? null : BlockEntity.loadStatic(pos, state, blockEntityTag, registry);
        return getBlockState(null, pos, state, blockEntity);
    }
    
    public static CraftBlockState getBlockState(final World world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, final BlockEntity blockEntity) {
        final Material material = CraftBlockType.minecraftToBukkit(state.getBlock());
        BlockStateFactory<?> factory;
        if (world != null && blockEntity == null && isBlockEntityOptional(material)) {
            factory = CraftBlockStates.DEFAULT_FACTORY;
        }
        else {
            factory = getFactory(material, (blockEntity != null) ? blockEntity.getType() : null);
        }
        return (CraftBlockState)factory.createBlockState(world, pos, state, blockEntity);
    }
    
    public static boolean isBlockEntityOptional(final Material material) {
        return material == Material.MOVING_PISTON;
    }
    
    public static CraftBlockState getBlockState(final LevelAccessor world, final BlockPos pos) {
        return new CraftBlockState(CraftBlock.at(world, pos));
    }
    
    @Nullable
    public static BlockEntityType<?> getBlockEntityType(final Material material) {
        final BlockStateFactory<?> factory = CraftBlockStates.FACTORIES.get(material);
        BlockEntityType<?> blockEntityType;
        if (factory instanceof final BlockEntityStateFactory blockEntityStateFactory2) {
            final BlockEntityStateFactory<?, ?> blockEntityStateFactory = blockEntityStateFactory2;
            blockEntityType = blockEntityStateFactory.blockEntityType;
        }
        else {
            blockEntityType = null;
        }
        return blockEntityType;
    }
    
    private CraftBlockStates() {
    }
    
    static {
        FACTORIES = new HashMap<Material, BlockStateFactory<?>>();
        DEFAULT_FACTORY = new BlockStateFactory<CraftBlockState>() {
            @Override
            public CraftBlockState createBlockState(final World world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, final BlockEntity blockEntity) {
                Preconditions.checkState(blockEntity == null, "Unexpected BlockState for %s", CraftBlockType.minecraftToBukkit(state.getBlock()));
                return new CraftBlockState(world, pos, state);
            }
        };
        FACTORIES_BY_BLOCK_ENTITY_TYPE = new HashMap<BlockEntityType<?>, BlockStateFactory<?>>();
        register(BlockEntityType.BANNER, CraftBanner.class, CraftBanner::new);
        register(BlockEntityType.BARREL, CraftBarrel.class, CraftBarrel::new);
        register(BlockEntityType.BEACON, CraftBeacon.class, CraftBeacon::new);
        register(BlockEntityType.BED, CraftBed.class, CraftBed::new);
        register(BlockEntityType.BEEHIVE, CraftBeehive.class, CraftBeehive::new);
        register(BlockEntityType.BELL, CraftBell.class, CraftBell::new);
        register(BlockEntityType.BLAST_FURNACE, CraftBlastFurnace.class, CraftBlastFurnace::new);
        register(BlockEntityType.BREWING_STAND, CraftBrewingStand.class, CraftBrewingStand::new);
        register(BlockEntityType.BRUSHABLE_BLOCK, CraftBrushableBlock.class, CraftBrushableBlock::new);
        register(BlockEntityType.CALIBRATED_SCULK_SENSOR, CraftCalibratedSculkSensor.class, CraftCalibratedSculkSensor::new);
        register(BlockEntityType.CAMPFIRE, CraftCampfire.class, CraftCampfire::new);
        register(BlockEntityType.CHEST, CraftChest.class, CraftChest::new);
        register(BlockEntityType.CHISELED_BOOKSHELF, CraftChiseledBookshelf.class, CraftChiseledBookshelf::new);
        register(BlockEntityType.COMMAND_BLOCK, CraftCommandBlock.class, CraftCommandBlock::new);
        register(BlockEntityType.COMPARATOR, CraftComparator.class, CraftComparator::new);
        register(BlockEntityType.CONDUIT, CraftConduit.class, CraftConduit::new);
        register(BlockEntityType.COPPER_GOLEM_STATUE, CraftCopperGolemStatue.class, CraftCopperGolemStatue::new);
        register(BlockEntityType.CRAFTER, CraftCrafter.class, CraftCrafter::new);
        register(BlockEntityType.CREAKING_HEART, CraftCreakingHeart.class, CraftCreakingHeart::new);
        register(BlockEntityType.DAYLIGHT_DETECTOR, CraftDaylightDetector.class, CraftDaylightDetector::new);
        register(BlockEntityType.DECORATED_POT, CraftDecoratedPot.class, CraftDecoratedPot::new);
        register(BlockEntityType.DISPENSER, CraftDispenser.class, CraftDispenser::new);
        register(BlockEntityType.DROPPER, CraftDropper.class, CraftDropper::new);
        register(BlockEntityType.ENCHANTING_TABLE, CraftEnchantingTable.class, CraftEnchantingTable::new);
        register(BlockEntityType.END_GATEWAY, CraftEndGateway.class, CraftEndGateway::new);
        register(BlockEntityType.END_PORTAL, CraftEndPortal.class, CraftEndPortal::new);
        register(BlockEntityType.ENDER_CHEST, CraftEnderChest.class, CraftEnderChest::new);
        register(BlockEntityType.FURNACE, CraftFurnaceFurnace.class, CraftFurnaceFurnace::new);
        register(BlockEntityType.HANGING_SIGN, CraftHangingSign.class, CraftHangingSign::new);
        register(BlockEntityType.HOPPER, CraftHopper.class, CraftHopper::new);
        register(BlockEntityType.JIGSAW, CraftJigsaw.class, CraftJigsaw::new);
        register(BlockEntityType.JUKEBOX, CraftJukebox.class, CraftJukebox::new);
        register(BlockEntityType.LECTERN, CraftLectern.class, CraftLectern::new);
        register(BlockEntityType.MOB_SPAWNER, CraftCreatureSpawner.class, CraftCreatureSpawner::new);
        register(BlockEntityType.PISTON, CraftMovingPiston.class, CraftMovingPiston::new);
        register(BlockEntityType.SCULK_CATALYST, CraftSculkCatalyst.class, CraftSculkCatalyst::new);
        register(BlockEntityType.SCULK_SENSOR, CraftSculkSensor.class, CraftSculkSensor::new);
        register(BlockEntityType.SCULK_SHRIEKER, CraftSculkShrieker.class, CraftSculkShrieker::new);
        register(BlockEntityType.SHELF, CraftShelf.class, CraftShelf::new);
        register(BlockEntityType.SHULKER_BOX, CraftShulkerBox.class, CraftShulkerBox::new);
        register(BlockEntityType.SIGN, CraftSign.class, CraftSign::new);
        register(BlockEntityType.SKULL, CraftSkull.class, CraftSkull::new);
        register(BlockEntityType.SMOKER, CraftSmoker.class, CraftSmoker::new);
        register(BlockEntityType.STRUCTURE_BLOCK, CraftStructureBlock.class, CraftStructureBlock::new);
        register(BlockEntityType.TEST_BLOCK, CraftTestBlock.class, CraftTestBlock::new);
        register(BlockEntityType.TEST_INSTANCE_BLOCK, CraftTestInstanceBlock.class, CraftTestInstanceBlock::new);
        register(BlockEntityType.TRAPPED_CHEST, CraftChest.class, CraftChest::new);
        register(BlockEntityType.TRIAL_SPAWNER, CraftTrialSpawner.class, CraftTrialSpawner::new);
        register(BlockEntityType.VAULT, CraftVault.class, CraftVault::new);
    }
    
    private abstract static class BlockStateFactory<B extends CraftBlockState>
    {
        public final Class<B> blockStateType;
        
        public BlockStateFactory(final Class<B> blockStateType) {
            this.blockStateType = blockStateType;
        }
        
        public abstract B createBlockState(final World p0, final BlockPos p1, final net.minecraft.world.level.block.state.BlockState p2, final BlockEntity p3);
    }
    
    private static class BlockEntityStateFactory<T extends BlockEntity, B extends CraftBlockEntityState<T>> extends BlockStateFactory<B>
    {
        private final BiFunction<World, T, B> blockStateConstructor;
        private final BlockEntityType<? extends T> blockEntityType;
        
        protected BlockEntityStateFactory(final Class<B> blockStateType, final BiFunction<World, T, B> blockStateConstructor, final BlockEntityType<? extends T> blockEntityType) {
            super(blockStateType);
            this.blockStateConstructor = blockStateConstructor;
            this.blockEntityType = blockEntityType;
        }
        
        @Override
        public final B createBlockState(final World world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state, BlockEntity blockEntity) {
            if (world != null) {
                Preconditions.checkState(blockEntity != null, "Block entity is null, asynchronous access? %s", CraftBlock.at(((CraftWorld)world).getHandle(), pos));
            }
            else if (blockEntity == null) {
                blockEntity = this.createBlockEntity(pos, state);
            }
            return this.createBlockState(world, blockEntity);
        }
        
        private T createBlockEntity(final BlockPos pos, final net.minecraft.world.level.block.state.BlockState state) {
            return (T)this.blockEntityType.create(pos, state);
        }
        
        private B createBlockState(final World world, final T blockEntity) {
            return this.blockStateConstructor.apply(world, blockEntity);
        }
    }
}
