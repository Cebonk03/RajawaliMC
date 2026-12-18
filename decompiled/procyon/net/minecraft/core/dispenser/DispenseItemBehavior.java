// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.Optional;
import net.minecraft.world.item.HoneycombItem;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Blocks;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.world.StructureGrowEvent;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.item.BoneMealItem;
import org.bukkit.event.block.TNTPrimeEvent;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.item.Item;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.util.DummyGeneratorAccess;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.bukkit.craftbukkit.util.CraftVector;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.SlotAccess;
import java.util.Iterator;
import org.bukkit.event.block.BlockDispenseArmorEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import org.bukkit.block.Block;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

public interface DispenseItemBehavior
{
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DispenseItemBehavior NOOP = (blockSource, item) -> item;
    
    ItemStack dispense(final BlockSource p0, final ItemStack p1);
    
    default void bootStrap() {
        DispenserBlock.registerProjectileBehavior(Items.ARROW);
        DispenserBlock.registerProjectileBehavior(Items.TIPPED_ARROW);
        DispenserBlock.registerProjectileBehavior(Items.SPECTRAL_ARROW);
        DispenserBlock.registerProjectileBehavior(Items.EGG);
        DispenserBlock.registerProjectileBehavior(Items.BLUE_EGG);
        DispenserBlock.registerProjectileBehavior(Items.BROWN_EGG);
        DispenserBlock.registerProjectileBehavior(Items.SNOWBALL);
        DispenserBlock.registerProjectileBehavior(Items.EXPERIENCE_BOTTLE);
        DispenserBlock.registerProjectileBehavior(Items.SPLASH_POTION);
        DispenserBlock.registerProjectileBehavior(Items.LINGERING_POTION);
        DispenserBlock.registerProjectileBehavior(Items.FIREWORK_ROCKET);
        DispenserBlock.registerProjectileBehavior(Items.FIRE_CHARGE);
        DispenserBlock.registerProjectileBehavior(Items.WIND_CHARGE);
        final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior() {
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
                EntityType<?> type = ((SpawnEggItem)item.getItem()).getType(item);
                if (type == null) {
                    return item;
                }
                final ServerLevel serverLevel = blockSource.level();
                ItemStack singleItemStack = item.copyWithCount(1);
                final Block block = CraftBlock.at(serverLevel, blockSource.pos());
                final CraftItemStack craftItem = CraftItemStack.asCraftMirror(singleItemStack);
                final BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new Vector(0, 0, 0));
                serverLevel.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return item;
                }
                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                    final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                        dispenseBehavior.dispense(blockSource, eventStack);
                        return item;
                    }
                    singleItemStack = CraftItemStack.unwrap(event.getItem());
                    type = ((SpawnEggItem)singleItemStack.getItem()).getType(singleItemStack);
                }
                try {
                    type.spawn(blockSource.level(), singleItemStack, null, blockSource.pos().relative(direction), EntitySpawnReason.DISPENSER, direction != Direction.UP, false);
                }
                catch (final Exception var6) {
                    DispenseItemBehavior$1.LOGGER.error("Error while dispensing spawn egg from dispenser at {}", blockSource.pos(), var6);
                    return ItemStack.EMPTY;
                }
                if (shrink) {
                    item.shrink(1);
                }
                blockSource.level().gameEvent(null, GameEvent.ENTITY_PLACE, blockSource.pos());
                return item;
            }
        };
        for (final SpawnEggItem spawnEggItem : SpawnEggItem.eggs()) {
            DispenserBlock.registerBehavior(spawnEggItem, defaultDispenseItemBehavior);
        }
        DispenserBlock.registerBehavior(Items.ARMOR_STAND, new DefaultDispenseItemBehavior() {
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
                final BlockPos blockPos = blockSource.pos().relative(direction);
                final ServerLevel serverLevel = blockSource.level();
                final ItemStack singleItemStack = item.copyWithCount(1);
                final Block block = CraftBlock.at(serverLevel, blockSource.pos());
                final CraftItemStack craftItem = CraftItemStack.asCraftMirror(singleItemStack);
                final BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new Vector(0, 0, 0));
                serverLevel.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return item;
                }
                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                    final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                        dispenseBehavior.dispense(blockSource, eventStack);
                        return item;
                    }
                }
                final ItemStack newStack = CraftItemStack.unwrap(event.getItem());
                final Consumer<ArmorStand> consumer = EntityType.appendDefaultStackConfig(armorStand1 -> armorStand1.setYRot(direction.toYRot()), serverLevel, newStack, null);
                final ArmorStand armorStand = EntityType.ARMOR_STAND.spawn(serverLevel, consumer, blockPos, EntitySpawnReason.DISPENSER, false, false);
                if (armorStand != null && shrink) {
                    item.shrink(1);
                }
                return item;
            }
        });
        DispenserBlock.registerBehavior(Items.CHEST, new OptionalDispenseItemBehavior() {
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                for (final AbstractChestedHorse abstractChestedHorse : blockSource.level().getEntitiesOfClass(AbstractChestedHorse.class, new AABB(blockPos), abstractChestedHorse1 -> abstractChestedHorse1.isAlive() && !abstractChestedHorse1.hasChest())) {
                    if (abstractChestedHorse.isTamed()) {
                        final SlotAccess slot = abstractChestedHorse.getSlot(499);
                        if (slot == null) {
                            continue;
                        }
                        final ItemStack singleCopy = item.copyWithCount(1);
                        final ServerLevel world = blockSource.level();
                        final Block block = CraftBlock.at(world, blockSource.pos());
                        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(singleCopy);
                        final BlockDispenseArmorEvent event = new BlockDispenseArmorEvent(block, craftItem.clone(), abstractChestedHorse.getBukkitLivingEntity());
                        world.getCraftServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            this.setSuccess(false);
                            return item;
                        }
                        boolean shrink = true;
                        if (!event.getItem().equals(craftItem)) {
                            shrink = false;
                            final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
                            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                                dispenseBehavior.dispense(blockSource, eventStack);
                                return item;
                            }
                        }
                        slot.set(CraftItemStack.asNMSCopy(event.getItem()));
                        if (shrink) {
                            item.shrink(1);
                        }
                        this.setSuccess(true);
                        return item;
                    }
                }
                return super.execute(blockSource, item);
            }
        });
        DispenserBlock.registerBehavior(Items.OAK_BOAT, new BoatDispenseItemBehavior(EntityType.OAK_BOAT));
        DispenserBlock.registerBehavior(Items.SPRUCE_BOAT, new BoatDispenseItemBehavior(EntityType.SPRUCE_BOAT));
        DispenserBlock.registerBehavior(Items.BIRCH_BOAT, new BoatDispenseItemBehavior(EntityType.BIRCH_BOAT));
        DispenserBlock.registerBehavior(Items.JUNGLE_BOAT, new BoatDispenseItemBehavior(EntityType.JUNGLE_BOAT));
        DispenserBlock.registerBehavior(Items.DARK_OAK_BOAT, new BoatDispenseItemBehavior(EntityType.DARK_OAK_BOAT));
        DispenserBlock.registerBehavior(Items.ACACIA_BOAT, new BoatDispenseItemBehavior(EntityType.ACACIA_BOAT));
        DispenserBlock.registerBehavior(Items.CHERRY_BOAT, new BoatDispenseItemBehavior(EntityType.CHERRY_BOAT));
        DispenserBlock.registerBehavior(Items.MANGROVE_BOAT, new BoatDispenseItemBehavior(EntityType.MANGROVE_BOAT));
        DispenserBlock.registerBehavior(Items.PALE_OAK_BOAT, new BoatDispenseItemBehavior(EntityType.PALE_OAK_BOAT));
        DispenserBlock.registerBehavior(Items.BAMBOO_RAFT, new BoatDispenseItemBehavior(EntityType.BAMBOO_RAFT));
        DispenserBlock.registerBehavior(Items.OAK_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.OAK_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.SPRUCE_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.SPRUCE_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.BIRCH_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.BIRCH_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.JUNGLE_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.JUNGLE_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.DARK_OAK_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.DARK_OAK_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.ACACIA_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.ACACIA_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.CHERRY_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.CHERRY_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.MANGROVE_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.MANGROVE_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.PALE_OAK_CHEST_BOAT, new BoatDispenseItemBehavior(EntityType.PALE_OAK_CHEST_BOAT));
        DispenserBlock.registerBehavior(Items.BAMBOO_CHEST_RAFT, new BoatDispenseItemBehavior(EntityType.BAMBOO_CHEST_RAFT));
        final DispenseItemBehavior dispenseItemBehavior = new DefaultDispenseItemBehavior() {
            private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
            
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                DispensibleContainerItem dispensibleContainerItem = (DispensibleContainerItem)item.getItem();
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final Level level = blockSource.level();
                final BlockState state = level.getBlockState(blockPos);
                ItemStack dispensedItem = item;
                final boolean willEmptyContentsSolidBucketItem = dispensibleContainerItem instanceof SolidBucketItem && level.isInWorldBounds(blockPos) && state.isAir();
                boolean b = false;
                Label_0174: {
                    Label_0173: {
                        if (dispensibleContainerItem instanceof final BucketItem bucketItem) {
                            if (bucketItem.content instanceof FlowingFluid) {
                                if (!state.isAir() && !state.canBeReplaced(bucketItem.content)) {
                                    final net.minecraft.world.level.block.Block block2 = state.getBlock();
                                    if (!(block2 instanceof LiquidBlockContainer)) {
                                        break Label_0173;
                                    }
                                    final LiquidBlockContainer liquidBlockContainer = (LiquidBlockContainer)block2;
                                    if (!liquidBlockContainer.canPlaceLiquid(null, level, blockPos, state, bucketItem.content)) {
                                        break Label_0173;
                                    }
                                }
                                b = true;
                                break Label_0174;
                            }
                        }
                    }
                    b = false;
                }
                final boolean willEmptyBucketItem = b;
                if (willEmptyContentsSolidBucketItem || willEmptyBucketItem) {
                    final Block block = CraftBlock.at(level, blockSource.pos());
                    final CraftItemStack craftItem = CraftItemStack.asCraftMirror(item.copyWithCount(1));
                    final BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), CraftVector.toBukkit(blockPos));
                    level.getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return item;
                    }
                    if (!event.getItem().equals(craftItem)) {
                        final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                        final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
                        if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                            dispenseBehavior.dispense(blockSource, eventStack);
                            return item;
                        }
                    }
                    dispensedItem = CraftItemStack.unwrap(event.getItem());
                    dispensibleContainerItem = (DispensibleContainerItem)dispensedItem.getItem();
                }
                if (dispensibleContainerItem.emptyContents(null, level, blockPos, null)) {
                    dispensibleContainerItem.checkExtraContent(null, level, dispensedItem, blockPos);
                    return this.consumeWithRemainder(blockSource, item, new ItemStack(Items.BUCKET));
                }
                return this.defaultDispenseItemBehavior.dispense(blockSource, item);
            }
        };
        DispenserBlock.registerBehavior(Items.LAVA_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.WATER_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.POWDER_SNOW_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.SALMON_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.COD_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.PUFFERFISH_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.TROPICAL_FISH_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.AXOLOTL_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.TADPOLE_BUCKET, dispenseItemBehavior);
        DispenserBlock.registerBehavior(Items.BUCKET, new DefaultDispenseItemBehavior() {
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final LevelAccessor levelAccessor = blockSource.level();
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final BlockState blockState = levelAccessor.getBlockState(blockPos);
                final net.minecraft.world.level.block.Block block = blockState.getBlock();
                if (!(block instanceof BucketPickup)) {
                    return super.execute(blockSource, item);
                }
                final BucketPickup bucketPickup = (BucketPickup)block;
                ItemStack itemStack = bucketPickup.pickupBlock(null, DummyGeneratorAccess.INSTANCE, blockPos, blockState);
                if (itemStack.isEmpty()) {
                    return super.execute(blockSource, item);
                }
                levelAccessor.gameEvent(null, GameEvent.FLUID_PICKUP, blockPos);
                final Item item2 = itemStack.getItem();
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                if (result != null) {
                    return result;
                }
                itemStack = bucketPickup.pickupBlock(null, levelAccessor, blockPos, blockState);
                return this.consumeWithRemainder(blockSource, item, new ItemStack(item2));
            }
        });
        DispenserBlock.registerBehavior(Items.FLINT_AND_STEEL, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final ServerLevel serverLevel = blockSource.level();
                this.setSuccess(true);
                final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
                final BlockPos blockPos = blockSource.pos().relative(direction);
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                if (result != null) {
                    this.setSuccess(false);
                    return result;
                }
                final BlockState blockState = serverLevel.getBlockState(blockPos);
                if (BaseFireBlock.canBePlacedAt(serverLevel, blockPos, direction)) {
                    if (!CraftEventFactory.callBlockIgniteEvent(serverLevel, blockPos, blockSource.pos()).isCancelled()) {
                        serverLevel.setBlockAndUpdate(blockPos, BaseFireBlock.getState(serverLevel, blockPos));
                        serverLevel.gameEvent(null, GameEvent.BLOCK_PLACE, blockPos);
                    }
                }
                else if (CampfireBlock.canLight(blockState) || CandleBlock.canLight(blockState) || CandleCakeBlock.canLight(blockState)) {
                    serverLevel.setBlockAndUpdate(blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.LIT, true));
                    serverLevel.gameEvent(null, GameEvent.BLOCK_CHANGE, blockPos);
                }
                else if (blockState.getBlock() instanceof TntBlock) {
                    if (TntBlock.prime(serverLevel, blockPos, () -> CraftEventFactory.callTNTPrimeEvent(serverLevel, blockPos, TNTPrimeEvent.PrimeCause.DISPENSER, null, blockSource.pos()))) {
                        serverLevel.removeBlock(blockPos, false);
                    }
                    else {
                        this.setSuccess(false);
                    }
                }
                else {
                    this.setSuccess(false);
                }
                if (this.isSuccess()) {
                    item.hurtAndBreak(1, serverLevel, null, item1 -> {});
                }
                return item;
            }
        });
        DispenserBlock.registerBehavior(Items.BONE_MEAL, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                this.setSuccess(true);
                final Level level = blockSource.level();
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                if (result != null) {
                    this.setSuccess(false);
                    return result;
                }
                level.captureTreeGeneration = true;
                if (!BoneMealItem.growCrop(item, level, blockPos) && !BoneMealItem.growWaterPlant(item, level, blockPos, null)) {
                    this.setSuccess(false);
                }
                else if (!level.isClientSide()) {
                    level.levelEvent(1505, blockPos, 15);
                }
                level.captureTreeGeneration = false;
                if (!level.capturedBlockStates.isEmpty()) {
                    final TreeType treeType = SaplingBlock.treeType;
                    SaplingBlock.treeType = null;
                    final Location location = CraftLocation.toBukkit(blockPos, level);
                    final List<org.bukkit.block.BlockState> states = new ArrayList<org.bukkit.block.BlockState>(level.capturedBlockStates.values());
                    level.capturedBlockStates.clear();
                    StructureGrowEvent structureEvent = null;
                    if (treeType != null) {
                        structureEvent = new StructureGrowEvent(location, treeType, false, null, states);
                        Bukkit.getPluginManager().callEvent(structureEvent);
                    }
                    final BlockFertilizeEvent fertilizeEvent = new BlockFertilizeEvent(location.getBlock(), null, states);
                    fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
                    Bukkit.getPluginManager().callEvent(fertilizeEvent);
                    if (!fertilizeEvent.isCancelled()) {
                        for (final org.bukkit.block.BlockState state : states) {
                            final CraftBlockState craftBlockState = (CraftBlockState)state;
                            craftBlockState.place(craftBlockState.getFlags());
                            blockSource.level().checkCapturedTreeStateForObserverNotify(blockPos, craftBlockState);
                        }
                    }
                }
                return item;
            }
        });
        DispenserBlock.registerBehavior(Blocks.TNT, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final ServerLevel serverLevel = blockSource.level();
                if (!serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
                    this.setSuccess(false);
                    return item;
                }
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final ItemStack singleItemStack = item.copyWithCount(1);
                final Block block = CraftBlock.at(serverLevel, blockSource.pos());
                final CraftItemStack craftItem = CraftItemStack.asCraftMirror(singleItemStack);
                final BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new Vector(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5));
                serverLevel.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return item;
                }
                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                    final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                        dispenseBehavior.dispense(blockSource, eventStack);
                        return item;
                    }
                }
                final PrimedTnt primedTnt = new PrimedTnt(serverLevel, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), null);
                serverLevel.addFreshEntity(primedTnt);
                serverLevel.playSound(null, primedTnt.getX(), primedTnt.getY(), primedTnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0f, 1.0f);
                serverLevel.gameEvent(null, GameEvent.ENTITY_PLACE, CraftVector.toBlockPos(event.getVelocity()));
                if (shrink) {
                    item.shrink(1);
                }
                this.setSuccess(true);
                return item;
            }
        });
        DispenserBlock.registerBehavior(Items.WITHER_SKELETON_SKULL, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final Level level = blockSource.level();
                final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
                final BlockPos blockPos = blockSource.pos().relative(direction);
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                if (result != null) {
                    this.setSuccess(false);
                    return result;
                }
                if (level.isEmptyBlock(blockPos) && WitherSkullBlock.canSpawnMob(level, blockPos, item)) {
                    level.setBlock(blockPos, ((StateHolder<O, BlockState>)Blocks.WITHER_SKELETON_SKULL.defaultBlockState()).setValue((Property<Comparable>)SkullBlock.ROTATION, RotationSegment.convertToSegment(direction)), 3);
                    level.gameEvent(null, GameEvent.BLOCK_PLACE, blockPos);
                    final BlockEntity blockEntity = level.getBlockEntity(blockPos);
                    if (blockEntity instanceof final SkullBlockEntity skullBlockEntity) {
                        WitherSkullBlock.checkSpawn(level, blockPos, skullBlockEntity);
                    }
                    item.shrink(1);
                    this.setSuccess(true);
                }
                else {
                    this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(blockSource, item, this));
                }
                return item;
            }
        });
        DispenserBlock.registerBehavior(Blocks.CARVED_PUMPKIN, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final Level level = blockSource.level();
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final CarvedPumpkinBlock carvedPumpkinBlock = (CarvedPumpkinBlock)Blocks.CARVED_PUMPKIN;
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                if (result != null) {
                    this.setSuccess(false);
                    return result;
                }
                if (level.isEmptyBlock(blockPos) && carvedPumpkinBlock.canSpawnGolem(level, blockPos)) {
                    if (!level.isClientSide()) {
                        level.setBlock(blockPos, carvedPumpkinBlock.defaultBlockState(), 3);
                        level.gameEvent(null, GameEvent.BLOCK_PLACE, blockPos);
                    }
                    item.shrink(1);
                    this.setSuccess(true);
                }
                else {
                    this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(blockSource, item, this));
                }
                return item;
            }
        });
        DispenserBlock.registerBehavior(Blocks.SHULKER_BOX.asItem(), new ShulkerBoxDispenseBehavior());
        for (final DyeColor dyeColor : DyeColor.values()) {
            DispenserBlock.registerBehavior(ShulkerBoxBlock.getBlockByColor(dyeColor).asItem(), new ShulkerBoxDispenseBehavior());
        }
        DispenserBlock.registerBehavior(Items.GLASS_BOTTLE.asItem(), new OptionalDispenseItemBehavior() {
            private ItemStack takeLiquid(final BlockSource blockSource, final ItemStack item, final ItemStack filledItem) {
                blockSource.level().gameEvent(null, GameEvent.FLUID_PICKUP, blockSource.pos());
                return this.consumeWithRemainder(blockSource, item, filledItem);
            }
            
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                this.setSuccess(false);
                final ServerLevel serverLevel = blockSource.level();
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final BlockState blockState = serverLevel.getBlockState(blockPos);
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                if (result != null) {
                    return result;
                }
                if (blockState.is(BlockTags.BEEHIVES, blockStateBase -> blockStateBase.hasProperty(BeehiveBlock.HONEY_LEVEL) && blockStateBase.getBlock() instanceof BeehiveBlock) && blockState.getValue((Property<Integer>)BeehiveBlock.HONEY_LEVEL) >= 5) {
                    ((BeehiveBlock)blockState.getBlock()).releaseBeesAndResetHoneyLevel(serverLevel, blockState, blockPos, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
                    this.setSuccess(true);
                    return this.takeLiquid(blockSource, item, new ItemStack(Items.HONEY_BOTTLE));
                }
                if (serverLevel.getFluidState(blockPos).is(FluidTags.WATER)) {
                    this.setSuccess(true);
                    return this.takeLiquid(blockSource, item, PotionContents.createItemStack(Items.POTION, Potions.WATER));
                }
                return super.execute(blockSource, item);
            }
        });
        DispenserBlock.registerBehavior(Items.GLOWSTONE, new OptionalDispenseItemBehavior() {
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
                final BlockPos blockPos = blockSource.pos().relative(direction);
                final Level level = blockSource.level();
                final BlockState blockState = level.getBlockState(blockPos);
                this.setSuccess(true);
                if (blockState.is(Blocks.RESPAWN_ANCHOR)) {
                    if (blockState.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) != 4) {
                        final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                        if (result != null) {
                            this.setSuccess(false);
                            return result;
                        }
                        RespawnAnchorBlock.charge(null, level, blockPos, blockState);
                        item.shrink(1);
                    }
                    else {
                        this.setSuccess(false);
                    }
                    return item;
                }
                return super.execute(blockSource, item);
            }
        });
        DispenserBlock.registerBehavior(Items.SHEARS.asItem(), new ShearsDispenseItemBehavior());
        DispenserBlock.registerBehavior(Items.BRUSH.asItem(), new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final ServerLevel serverLevel = blockSource.level();
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final List<Armadillo> entitiesOfClass = serverLevel.getEntitiesOfClass(Armadillo.class, new AABB(blockPos), (Predicate<? super Armadillo>)EntitySelector.NO_SPECTATORS);
                if (entitiesOfClass.isEmpty()) {
                    this.setSuccess(false);
                    return item;
                }
                final Block block = CraftBlock.at(serverLevel, blockSource.pos());
                final CraftItemStack craftItem = CraftItemStack.asCraftMirror(item);
                final BlockDispenseEvent event = new BlockDispenseArmorEvent(block, craftItem.clone(), entitiesOfClass.get(0).getBukkitLivingEntity());
                serverLevel.getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    this.setSuccess(false);
                    return item;
                }
                if (!event.getItem().equals(craftItem)) {
                    final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                    final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                        dispenseBehavior.dispense(blockSource, eventStack);
                        return item;
                    }
                }
                for (final Armadillo armadillo : entitiesOfClass) {
                    if (armadillo.brushOffScute(null, item)) {
                        item.hurtAndBreak(16, serverLevel, null, item1 -> {});
                        return item;
                    }
                }
                this.setSuccess(false);
                return item;
            }
        });
        DispenserBlock.registerBehavior(Items.HONEYCOMB, new OptionalDispenseItemBehavior() {
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                final Level level = blockSource.level();
                final BlockState blockState = level.getBlockState(blockPos);
                final Optional<BlockState> waxed = HoneycombItem.getWaxed(blockState);
                if (!waxed.isPresent()) {
                    return super.execute(blockSource, item);
                }
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos, item, this);
                if (result != null) {
                    this.setSuccess(false);
                    return result;
                }
                level.setBlockAndUpdate(blockPos, waxed.get());
                level.levelEvent(3003, blockPos, 0);
                item.shrink(1);
                this.setSuccess(true);
                return item;
            }
        });
        DispenserBlock.registerBehavior(Items.POTION, new DefaultDispenseItemBehavior() {
            private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
            
            public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
                final PotionContents potionContents = item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                if (!potionContents.is(Potions.WATER)) {
                    return this.defaultDispenseItemBehavior.dispense(blockSource, item);
                }
                final ServerLevel serverLevel = blockSource.level();
                final BlockPos blockPos = blockSource.pos();
                final BlockPos blockPos2 = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
                if (!serverLevel.getBlockState(blockPos2).is(BlockTags.CONVERTABLE_TO_MUD)) {
                    return this.defaultDispenseItemBehavior.dispense(blockSource, item);
                }
                final ItemStack result = CraftEventFactory.handleBlockDispenseEvent(blockSource, blockPos2, item, this);
                if (result != null) {
                    return result;
                }
                if (!serverLevel.isClientSide()) {
                    for (int i = 0; i < 5; ++i) {
                        serverLevel.sendParticles(ParticleTypes.SPLASH, blockPos.getX() + serverLevel.random.nextDouble(), blockPos.getY() + 1, blockPos.getZ() + serverLevel.random.nextDouble(), 1, 0.0, 0.0, 0.0, 1.0);
                    }
                }
                serverLevel.playSound(null, blockPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
                serverLevel.gameEvent(null, GameEvent.FLUID_PLACE, blockPos);
                serverLevel.setBlockAndUpdate(blockPos2, Blocks.MUD.defaultBlockState());
                return this.consumeWithRemainder(blockSource, item, new ItemStack(Items.GLASS_BOTTLE));
            }
        });
        DispenserBlock.registerBehavior(Items.MINECART, new MinecartDispenseItemBehavior(EntityType.MINECART));
        DispenserBlock.registerBehavior(Items.CHEST_MINECART, new MinecartDispenseItemBehavior(EntityType.CHEST_MINECART));
        DispenserBlock.registerBehavior(Items.FURNACE_MINECART, new MinecartDispenseItemBehavior(EntityType.FURNACE_MINECART));
        DispenserBlock.registerBehavior(Items.TNT_MINECART, new MinecartDispenseItemBehavior(EntityType.TNT_MINECART));
        DispenserBlock.registerBehavior(Items.HOPPER_MINECART, new MinecartDispenseItemBehavior(EntityType.HOPPER_MINECART));
        DispenserBlock.registerBehavior(Items.COMMAND_BLOCK_MINECART, new MinecartDispenseItemBehavior(EntityType.COMMAND_BLOCK_MINECART));
    }
}
