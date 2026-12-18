// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.Blocks;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import java.util.Set;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.slf4j.Logger;

public class BlockEntityType<T extends BlockEntity>
{
    private static final Logger LOGGER;
    public static final BlockEntityType<FurnaceBlockEntity> FURNACE;
    public static final BlockEntityType<ChestBlockEntity> CHEST;
    public static final BlockEntityType<TrappedChestBlockEntity> TRAPPED_CHEST;
    public static final BlockEntityType<EnderChestBlockEntity> ENDER_CHEST;
    public static final BlockEntityType<JukeboxBlockEntity> JUKEBOX;
    public static final BlockEntityType<DispenserBlockEntity> DISPENSER;
    public static final BlockEntityType<DropperBlockEntity> DROPPER;
    public static final BlockEntityType<SignBlockEntity> SIGN;
    public static final BlockEntityType<HangingSignBlockEntity> HANGING_SIGN;
    public static final BlockEntityType<SpawnerBlockEntity> MOB_SPAWNER;
    public static final BlockEntityType<CreakingHeartBlockEntity> CREAKING_HEART;
    public static final BlockEntityType<PistonMovingBlockEntity> PISTON;
    public static final BlockEntityType<BrewingStandBlockEntity> BREWING_STAND;
    public static final BlockEntityType<EnchantingTableBlockEntity> ENCHANTING_TABLE;
    public static final BlockEntityType<TheEndPortalBlockEntity> END_PORTAL;
    public static final BlockEntityType<BeaconBlockEntity> BEACON;
    public static final BlockEntityType<SkullBlockEntity> SKULL;
    public static final BlockEntityType<DaylightDetectorBlockEntity> DAYLIGHT_DETECTOR;
    public static final BlockEntityType<HopperBlockEntity> HOPPER;
    public static final BlockEntityType<ComparatorBlockEntity> COMPARATOR;
    public static final BlockEntityType<BannerBlockEntity> BANNER;
    public static final BlockEntityType<StructureBlockEntity> STRUCTURE_BLOCK;
    public static final BlockEntityType<TheEndGatewayBlockEntity> END_GATEWAY;
    public static final BlockEntityType<CommandBlockEntity> COMMAND_BLOCK;
    public static final BlockEntityType<ShulkerBoxBlockEntity> SHULKER_BOX;
    public static final BlockEntityType<BedBlockEntity> BED;
    public static final BlockEntityType<ConduitBlockEntity> CONDUIT;
    public static final BlockEntityType<BarrelBlockEntity> BARREL;
    public static final BlockEntityType<SmokerBlockEntity> SMOKER;
    public static final BlockEntityType<BlastFurnaceBlockEntity> BLAST_FURNACE;
    public static final BlockEntityType<LecternBlockEntity> LECTERN;
    public static final BlockEntityType<BellBlockEntity> BELL;
    public static final BlockEntityType<JigsawBlockEntity> JIGSAW;
    public static final BlockEntityType<CampfireBlockEntity> CAMPFIRE;
    public static final BlockEntityType<BeehiveBlockEntity> BEEHIVE;
    public static final BlockEntityType<SculkSensorBlockEntity> SCULK_SENSOR;
    public static final BlockEntityType<CalibratedSculkSensorBlockEntity> CALIBRATED_SCULK_SENSOR;
    public static final BlockEntityType<SculkCatalystBlockEntity> SCULK_CATALYST;
    public static final BlockEntityType<SculkShriekerBlockEntity> SCULK_SHRIEKER;
    public static final BlockEntityType<ChiseledBookShelfBlockEntity> CHISELED_BOOKSHELF;
    public static final BlockEntityType<ShelfBlockEntity> SHELF;
    public static final BlockEntityType<BrushableBlockEntity> BRUSHABLE_BLOCK;
    public static final BlockEntityType<DecoratedPotBlockEntity> DECORATED_POT;
    public static final BlockEntityType<CrafterBlockEntity> CRAFTER;
    public static final BlockEntityType<TrialSpawnerBlockEntity> TRIAL_SPAWNER;
    public static final BlockEntityType<VaultBlockEntity> VAULT;
    public static final BlockEntityType<TestBlockEntity> TEST_BLOCK;
    public static final BlockEntityType<TestInstanceBlockEntity> TEST_INSTANCE_BLOCK;
    public static final BlockEntityType<CopperGolemStatueBlockEntity> COPPER_GOLEM_STATUE;
    private static final Set<BlockEntityType<?>> OP_ONLY_CUSTOM_DATA;
    private final BlockEntitySupplier<? extends T> factory;
    public final Set<Block> validBlocks;
    private final Holder.Reference<BlockEntityType<?>> builtInRegistryHolder;
    
    public static Identifier getKey(final BlockEntityType<?> type) {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
    }
    
    private static <T extends BlockEntity> BlockEntityType<T> register(final String name, final BlockEntitySupplier<? extends T> factory, final Block... validBlocks) {
        if (validBlocks.length == 0) {
            BlockEntityType.LOGGER.warn("Block entity type {} requires at least one valid block to be defined!", name);
        }
        Util.fetchChoiceType(References.BLOCK_ENTITY, name);
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, name, new BlockEntityType<T>(factory, Set.of(validBlocks)));
    }
    
    private BlockEntityType(final BlockEntitySupplier<? extends T> factory, final Set<Block> validBlocks) {
        this.builtInRegistryHolder = BuiltInRegistries.BLOCK_ENTITY_TYPE.createIntrusiveHolder(this);
        this.factory = factory;
        this.validBlocks = validBlocks;
    }
    
    public T create(final BlockPos pos, final BlockState state) {
        return (T)this.factory.create(pos, state);
    }
    
    public boolean isValid(final BlockState state) {
        return this.validBlocks.contains(state.getBlock());
    }
    
    @Deprecated
    public Holder.Reference<BlockEntityType<?>> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }
    
    public T getBlockEntity(final BlockGetter level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return (T)((blockEntity != null && blockEntity.getType() == this) ? blockEntity : null);
    }
    
    public boolean onlyOpCanSetNbt() {
        return BlockEntityType.OP_ONLY_CUSTOM_DATA.contains(this);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        FURNACE = register("furnace", (BlockEntitySupplier<? extends FurnaceBlockEntity>)FurnaceBlockEntity::new, new Block[] { Blocks.FURNACE });
        CHEST = register("chest", (BlockEntitySupplier<? extends ChestBlockEntity>)ChestBlockEntity::new, new Block[] { Blocks.CHEST, Blocks.COPPER_CHEST, Blocks.EXPOSED_COPPER_CHEST, Blocks.WEATHERED_COPPER_CHEST, Blocks.OXIDIZED_COPPER_CHEST, Blocks.WAXED_COPPER_CHEST, Blocks.WAXED_EXPOSED_COPPER_CHEST, Blocks.WAXED_WEATHERED_COPPER_CHEST, Blocks.WAXED_OXIDIZED_COPPER_CHEST });
        TRAPPED_CHEST = register("trapped_chest", (BlockEntitySupplier<? extends TrappedChestBlockEntity>)TrappedChestBlockEntity::new, new Block[] { Blocks.TRAPPED_CHEST });
        ENDER_CHEST = register("ender_chest", (BlockEntitySupplier<? extends EnderChestBlockEntity>)EnderChestBlockEntity::new, new Block[] { Blocks.ENDER_CHEST });
        JUKEBOX = register("jukebox", (BlockEntitySupplier<? extends JukeboxBlockEntity>)JukeboxBlockEntity::new, new Block[] { Blocks.JUKEBOX });
        DISPENSER = register("dispenser", (BlockEntitySupplier<? extends DispenserBlockEntity>)DispenserBlockEntity::new, new Block[] { Blocks.DISPENSER });
        DROPPER = register("dropper", (BlockEntitySupplier<? extends DropperBlockEntity>)DropperBlockEntity::new, new Block[] { Blocks.DROPPER });
        SIGN = register("sign", (BlockEntitySupplier<? extends SignBlockEntity>)SignBlockEntity::new, new Block[] { Blocks.OAK_SIGN, Blocks.SPRUCE_SIGN, Blocks.BIRCH_SIGN, Blocks.ACACIA_SIGN, Blocks.CHERRY_SIGN, Blocks.JUNGLE_SIGN, Blocks.DARK_OAK_SIGN, Blocks.PALE_OAK_SIGN, Blocks.OAK_WALL_SIGN, Blocks.SPRUCE_WALL_SIGN, Blocks.BIRCH_WALL_SIGN, Blocks.ACACIA_WALL_SIGN, Blocks.CHERRY_WALL_SIGN, Blocks.JUNGLE_WALL_SIGN, Blocks.DARK_OAK_WALL_SIGN, Blocks.PALE_OAK_WALL_SIGN, Blocks.CRIMSON_SIGN, Blocks.CRIMSON_WALL_SIGN, Blocks.WARPED_SIGN, Blocks.WARPED_WALL_SIGN, Blocks.MANGROVE_SIGN, Blocks.MANGROVE_WALL_SIGN, Blocks.BAMBOO_SIGN, Blocks.BAMBOO_WALL_SIGN });
        HANGING_SIGN = register("hanging_sign", (BlockEntitySupplier<? extends HangingSignBlockEntity>)HangingSignBlockEntity::new, new Block[] { Blocks.OAK_HANGING_SIGN, Blocks.SPRUCE_HANGING_SIGN, Blocks.BIRCH_HANGING_SIGN, Blocks.ACACIA_HANGING_SIGN, Blocks.CHERRY_HANGING_SIGN, Blocks.JUNGLE_HANGING_SIGN, Blocks.DARK_OAK_HANGING_SIGN, Blocks.PALE_OAK_HANGING_SIGN, Blocks.CRIMSON_HANGING_SIGN, Blocks.WARPED_HANGING_SIGN, Blocks.MANGROVE_HANGING_SIGN, Blocks.BAMBOO_HANGING_SIGN, Blocks.OAK_WALL_HANGING_SIGN, Blocks.SPRUCE_WALL_HANGING_SIGN, Blocks.BIRCH_WALL_HANGING_SIGN, Blocks.ACACIA_WALL_HANGING_SIGN, Blocks.CHERRY_WALL_HANGING_SIGN, Blocks.JUNGLE_WALL_HANGING_SIGN, Blocks.DARK_OAK_WALL_HANGING_SIGN, Blocks.PALE_OAK_WALL_HANGING_SIGN, Blocks.CRIMSON_WALL_HANGING_SIGN, Blocks.WARPED_WALL_HANGING_SIGN, Blocks.MANGROVE_WALL_HANGING_SIGN, Blocks.BAMBOO_WALL_HANGING_SIGN });
        MOB_SPAWNER = register("mob_spawner", (BlockEntitySupplier<? extends SpawnerBlockEntity>)SpawnerBlockEntity::new, new Block[] { Blocks.SPAWNER });
        CREAKING_HEART = register("creaking_heart", (BlockEntitySupplier<? extends CreakingHeartBlockEntity>)CreakingHeartBlockEntity::new, new Block[] { Blocks.CREAKING_HEART });
        PISTON = register("piston", (BlockEntitySupplier<? extends PistonMovingBlockEntity>)PistonMovingBlockEntity::new, new Block[] { Blocks.MOVING_PISTON });
        BREWING_STAND = register("brewing_stand", (BlockEntitySupplier<? extends BrewingStandBlockEntity>)BrewingStandBlockEntity::new, new Block[] { Blocks.BREWING_STAND });
        ENCHANTING_TABLE = register("enchanting_table", (BlockEntitySupplier<? extends EnchantingTableBlockEntity>)EnchantingTableBlockEntity::new, new Block[] { Blocks.ENCHANTING_TABLE });
        END_PORTAL = register("end_portal", (BlockEntitySupplier<? extends TheEndPortalBlockEntity>)TheEndPortalBlockEntity::new, new Block[] { Blocks.END_PORTAL });
        BEACON = register("beacon", (BlockEntitySupplier<? extends BeaconBlockEntity>)BeaconBlockEntity::new, new Block[] { Blocks.BEACON });
        SKULL = register("skull", (BlockEntitySupplier<? extends SkullBlockEntity>)SkullBlockEntity::new, new Block[] { Blocks.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL, Blocks.CREEPER_HEAD, Blocks.CREEPER_WALL_HEAD, Blocks.DRAGON_HEAD, Blocks.DRAGON_WALL_HEAD, Blocks.ZOMBIE_HEAD, Blocks.ZOMBIE_WALL_HEAD, Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL, Blocks.PLAYER_HEAD, Blocks.PLAYER_WALL_HEAD, Blocks.PIGLIN_HEAD, Blocks.PIGLIN_WALL_HEAD });
        DAYLIGHT_DETECTOR = register("daylight_detector", (BlockEntitySupplier<? extends DaylightDetectorBlockEntity>)DaylightDetectorBlockEntity::new, new Block[] { Blocks.DAYLIGHT_DETECTOR });
        HOPPER = register("hopper", (BlockEntitySupplier<? extends HopperBlockEntity>)HopperBlockEntity::new, new Block[] { Blocks.HOPPER });
        COMPARATOR = register("comparator", (BlockEntitySupplier<? extends ComparatorBlockEntity>)ComparatorBlockEntity::new, new Block[] { Blocks.COMPARATOR });
        BANNER = register("banner", (BlockEntitySupplier<? extends BannerBlockEntity>)BannerBlockEntity::new, new Block[] { Blocks.WHITE_BANNER, Blocks.ORANGE_BANNER, Blocks.MAGENTA_BANNER, Blocks.LIGHT_BLUE_BANNER, Blocks.YELLOW_BANNER, Blocks.LIME_BANNER, Blocks.PINK_BANNER, Blocks.GRAY_BANNER, Blocks.LIGHT_GRAY_BANNER, Blocks.CYAN_BANNER, Blocks.PURPLE_BANNER, Blocks.BLUE_BANNER, Blocks.BROWN_BANNER, Blocks.GREEN_BANNER, Blocks.RED_BANNER, Blocks.BLACK_BANNER, Blocks.WHITE_WALL_BANNER, Blocks.ORANGE_WALL_BANNER, Blocks.MAGENTA_WALL_BANNER, Blocks.LIGHT_BLUE_WALL_BANNER, Blocks.YELLOW_WALL_BANNER, Blocks.LIME_WALL_BANNER, Blocks.PINK_WALL_BANNER, Blocks.GRAY_WALL_BANNER, Blocks.LIGHT_GRAY_WALL_BANNER, Blocks.CYAN_WALL_BANNER, Blocks.PURPLE_WALL_BANNER, Blocks.BLUE_WALL_BANNER, Blocks.BROWN_WALL_BANNER, Blocks.GREEN_WALL_BANNER, Blocks.RED_WALL_BANNER, Blocks.BLACK_WALL_BANNER });
        STRUCTURE_BLOCK = register("structure_block", (BlockEntitySupplier<? extends StructureBlockEntity>)StructureBlockEntity::new, new Block[] { Blocks.STRUCTURE_BLOCK });
        END_GATEWAY = register("end_gateway", (BlockEntitySupplier<? extends TheEndGatewayBlockEntity>)TheEndGatewayBlockEntity::new, new Block[] { Blocks.END_GATEWAY });
        COMMAND_BLOCK = register("command_block", (BlockEntitySupplier<? extends CommandBlockEntity>)CommandBlockEntity::new, new Block[] { Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.REPEATING_COMMAND_BLOCK });
        SHULKER_BOX = register("shulker_box", (BlockEntitySupplier<? extends ShulkerBoxBlockEntity>)ShulkerBoxBlockEntity::new, new Block[] { Blocks.SHULKER_BOX, Blocks.BLACK_SHULKER_BOX, Blocks.BLUE_SHULKER_BOX, Blocks.BROWN_SHULKER_BOX, Blocks.CYAN_SHULKER_BOX, Blocks.GRAY_SHULKER_BOX, Blocks.GREEN_SHULKER_BOX, Blocks.LIGHT_BLUE_SHULKER_BOX, Blocks.LIGHT_GRAY_SHULKER_BOX, Blocks.LIME_SHULKER_BOX, Blocks.MAGENTA_SHULKER_BOX, Blocks.ORANGE_SHULKER_BOX, Blocks.PINK_SHULKER_BOX, Blocks.PURPLE_SHULKER_BOX, Blocks.RED_SHULKER_BOX, Blocks.WHITE_SHULKER_BOX, Blocks.YELLOW_SHULKER_BOX });
        BED = register("bed", (BlockEntitySupplier<? extends BedBlockEntity>)BedBlockEntity::new, new Block[] { Blocks.RED_BED, Blocks.BLACK_BED, Blocks.BLUE_BED, Blocks.BROWN_BED, Blocks.CYAN_BED, Blocks.GRAY_BED, Blocks.GREEN_BED, Blocks.LIGHT_BLUE_BED, Blocks.LIGHT_GRAY_BED, Blocks.LIME_BED, Blocks.MAGENTA_BED, Blocks.ORANGE_BED, Blocks.PINK_BED, Blocks.PURPLE_BED, Blocks.WHITE_BED, Blocks.YELLOW_BED });
        CONDUIT = register("conduit", (BlockEntitySupplier<? extends ConduitBlockEntity>)ConduitBlockEntity::new, new Block[] { Blocks.CONDUIT });
        BARREL = register("barrel", (BlockEntitySupplier<? extends BarrelBlockEntity>)BarrelBlockEntity::new, new Block[] { Blocks.BARREL });
        SMOKER = register("smoker", (BlockEntitySupplier<? extends SmokerBlockEntity>)SmokerBlockEntity::new, new Block[] { Blocks.SMOKER });
        BLAST_FURNACE = register("blast_furnace", (BlockEntitySupplier<? extends BlastFurnaceBlockEntity>)BlastFurnaceBlockEntity::new, new Block[] { Blocks.BLAST_FURNACE });
        LECTERN = register("lectern", (BlockEntitySupplier<? extends LecternBlockEntity>)LecternBlockEntity::new, new Block[] { Blocks.LECTERN });
        BELL = register("bell", (BlockEntitySupplier<? extends BellBlockEntity>)BellBlockEntity::new, new Block[] { Blocks.BELL });
        JIGSAW = register("jigsaw", (BlockEntitySupplier<? extends JigsawBlockEntity>)JigsawBlockEntity::new, new Block[] { Blocks.JIGSAW });
        CAMPFIRE = register("campfire", (BlockEntitySupplier<? extends CampfireBlockEntity>)CampfireBlockEntity::new, new Block[] { Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE });
        BEEHIVE = register("beehive", (BlockEntitySupplier<? extends BeehiveBlockEntity>)BeehiveBlockEntity::new, new Block[] { Blocks.BEE_NEST, Blocks.BEEHIVE });
        SCULK_SENSOR = register("sculk_sensor", (BlockEntitySupplier<? extends SculkSensorBlockEntity>)SculkSensorBlockEntity::new, new Block[] { Blocks.SCULK_SENSOR });
        CALIBRATED_SCULK_SENSOR = register("calibrated_sculk_sensor", (BlockEntitySupplier<? extends CalibratedSculkSensorBlockEntity>)CalibratedSculkSensorBlockEntity::new, new Block[] { Blocks.CALIBRATED_SCULK_SENSOR });
        SCULK_CATALYST = register("sculk_catalyst", (BlockEntitySupplier<? extends SculkCatalystBlockEntity>)SculkCatalystBlockEntity::new, new Block[] { Blocks.SCULK_CATALYST });
        SCULK_SHRIEKER = register("sculk_shrieker", (BlockEntitySupplier<? extends SculkShriekerBlockEntity>)SculkShriekerBlockEntity::new, new Block[] { Blocks.SCULK_SHRIEKER });
        CHISELED_BOOKSHELF = register("chiseled_bookshelf", (BlockEntitySupplier<? extends ChiseledBookShelfBlockEntity>)ChiseledBookShelfBlockEntity::new, new Block[] { Blocks.CHISELED_BOOKSHELF });
        SHELF = register("shelf", (BlockEntitySupplier<? extends ShelfBlockEntity>)ShelfBlockEntity::new, new Block[] { Blocks.ACACIA_SHELF, Blocks.BAMBOO_SHELF, Blocks.BIRCH_SHELF, Blocks.CHERRY_SHELF, Blocks.CRIMSON_SHELF, Blocks.DARK_OAK_SHELF, Blocks.JUNGLE_SHELF, Blocks.MANGROVE_SHELF, Blocks.OAK_SHELF, Blocks.PALE_OAK_SHELF, Blocks.SPRUCE_SHELF, Blocks.WARPED_SHELF });
        BRUSHABLE_BLOCK = register("brushable_block", (BlockEntitySupplier<? extends BrushableBlockEntity>)BrushableBlockEntity::new, new Block[] { Blocks.SUSPICIOUS_SAND, Blocks.SUSPICIOUS_GRAVEL });
        DECORATED_POT = register("decorated_pot", (BlockEntitySupplier<? extends DecoratedPotBlockEntity>)DecoratedPotBlockEntity::new, new Block[] { Blocks.DECORATED_POT });
        CRAFTER = register("crafter", (BlockEntitySupplier<? extends CrafterBlockEntity>)CrafterBlockEntity::new, new Block[] { Blocks.CRAFTER });
        TRIAL_SPAWNER = register("trial_spawner", (BlockEntitySupplier<? extends TrialSpawnerBlockEntity>)TrialSpawnerBlockEntity::new, new Block[] { Blocks.TRIAL_SPAWNER });
        VAULT = register("vault", (BlockEntitySupplier<? extends VaultBlockEntity>)VaultBlockEntity::new, new Block[] { Blocks.VAULT });
        TEST_BLOCK = register("test_block", (BlockEntitySupplier<? extends TestBlockEntity>)TestBlockEntity::new, new Block[] { Blocks.TEST_BLOCK });
        TEST_INSTANCE_BLOCK = register("test_instance_block", (BlockEntitySupplier<? extends TestInstanceBlockEntity>)TestInstanceBlockEntity::new, new Block[] { Blocks.TEST_INSTANCE_BLOCK });
        COPPER_GOLEM_STATUE = register("copper_golem_statue", (BlockEntitySupplier<? extends CopperGolemStatueBlockEntity>)CopperGolemStatueBlockEntity::new, new Block[] { Blocks.COPPER_GOLEM_STATUE, Blocks.EXPOSED_COPPER_GOLEM_STATUE, Blocks.WEATHERED_COPPER_GOLEM_STATUE, Blocks.OXIDIZED_COPPER_GOLEM_STATUE, Blocks.WAXED_COPPER_GOLEM_STATUE, Blocks.WAXED_EXPOSED_COPPER_GOLEM_STATUE, Blocks.WAXED_WEATHERED_COPPER_GOLEM_STATUE, Blocks.WAXED_OXIDIZED_COPPER_GOLEM_STATUE });
        OP_ONLY_CUSTOM_DATA = Set.of(BlockEntityType.COMMAND_BLOCK, (BlockEntityType<CommandBlockEntity>)BlockEntityType.LECTERN, (BlockEntityType<CommandBlockEntity>)BlockEntityType.SIGN, (BlockEntityType<CommandBlockEntity>)BlockEntityType.HANGING_SIGN, (BlockEntityType<CommandBlockEntity>)BlockEntityType.MOB_SPAWNER, (BlockEntityType<CommandBlockEntity>)BlockEntityType.TRIAL_SPAWNER);
    }
    
    @FunctionalInterface
    interface BlockEntitySupplier<T extends BlockEntity>
    {
        T create(final BlockPos p0, final BlockState p1);
    }
}
