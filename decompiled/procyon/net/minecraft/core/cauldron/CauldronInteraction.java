// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.cauldron;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.Block;
import org.bukkit.event.player.PlayerBucketEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import org.bukkit.event.block.CauldronLevelChangeEvent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import com.mojang.serialization.Codec;
import java.util.Map;

public interface CauldronInteraction
{
    public static final Map<String, InteractionMap> INTERACTIONS = new Object2ObjectArrayMap<String, InteractionMap>();
    public static final Codec<InteractionMap> CODEC = Codec.stringResolver((Function<InteractionMap, String>)toString, (Function<String, InteractionMap>)interactions::get);
    public static final InteractionMap EMPTY = newInteractionMap("empty");
    public static final InteractionMap WATER = newInteractionMap("water");
    public static final InteractionMap LAVA = newInteractionMap("lava");
    public static final InteractionMap POWDER_SNOW = newInteractionMap("powder_snow");
    
    default InteractionMap newInteractionMap(final String name) {
        final Object2ObjectOpenHashMap<Item, CauldronInteraction> map = new Object2ObjectOpenHashMap<Item, CauldronInteraction>();
        map.defaultReturnValue((state, level, pos, player, hand, stack, hitDirection) -> InteractionResult.TRY_WITH_EMPTY_HAND);
        final InteractionMap interactionMap = new InteractionMap(name, map);
        CauldronInteraction.INTERACTIONS.put(name, interactionMap);
        return interactionMap;
    }
    
    InteractionResult interact(final BlockState p0, final Level p1, final BlockPos p2, final Player p3, final InteractionHand p4, final ItemStack p5, final Direction p6);
    
    default void bootStrap() {
        final Map<Item, CauldronInteraction> map = CauldronInteraction.EMPTY.map();
        addDefaultInteractions(map);
        map.put(Items.POTION, (state, level, pos, player, hand, stack, hitDirection) -> {
            final PotionContents potionContents = stack.get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS);
            if (potionContents != null && potionContents.is(Potions.WATER)) {
                if (!level.isClientSide()) {
                    if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.WATER_CAULDRON.defaultBlockState(), player, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) {
                        return InteractionResult.SUCCESS;
                    }
                    else {
                        final Item item = stack.getItem();
                        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                        player.awardStat(Stats.USE_CAULDRON);
                        player.awardStat(Stats.ITEM_USED.get(item));
                        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
                        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                    }
                }
                return InteractionResult.SUCCESS;
            }
            else {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
        });
        final Map<Item, CauldronInteraction> map2 = CauldronInteraction.WATER.map();
        addDefaultInteractions(map2);
        map2.put(Items.BUCKET, (state, level, pos, player, hand, stack, hitDirection) -> fillBucket(state, level, pos, player, hand, stack, new ItemStack(Items.WATER_BUCKET), blockState -> blockState.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) == 3, SoundEvents.BUCKET_FILL, hitDirection));
        map2.put(Items.GLASS_BOTTLE, (state, level, pos, player, hand, stack, hitDirection) -> {
            if (!level.isClientSide()) {
                if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, CauldronLevelChangeEvent.ChangeReason.BOTTLE_FILL)) {
                    return InteractionResult.SUCCESS;
                }
                else {
                    final Item item2 = stack.getItem();
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
                    player.awardStat(Stats.USE_CAULDRON);
                    player.awardStat(Stats.ITEM_USED.get(item2));
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                    level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
                }
            }
            return InteractionResult.SUCCESS;
        });
        map2.put(Items.POTION, (state, level, pos, player, hand, stack, hitDirection) -> {
            if (state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) == 3) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            else {
                final PotionContents potionContents2 = stack.get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS);
                if (potionContents2 != null && potionContents2.is(Potions.WATER)) {
                    if (!level.isClientSide()) {
                        if (!LayeredCauldronBlock.changeLevel(level, pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)LayeredCauldronBlock.LEVEL), player, CauldronLevelChangeEvent.ChangeReason.BOTTLE_EMPTY, false)) {
                            return InteractionResult.SUCCESS;
                        }
                        else {
                            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                            player.awardStat(Stats.USE_CAULDRON);
                            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
                            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
                else {
                    return InteractionResult.TRY_WITH_EMPTY_HAND;
                }
            }
        });
        map2.put(Items.LEATHER_BOOTS, CauldronInteraction::dyedItemIteration);
        map2.put(Items.LEATHER_LEGGINGS, CauldronInteraction::dyedItemIteration);
        map2.put(Items.LEATHER_CHESTPLATE, CauldronInteraction::dyedItemIteration);
        map2.put(Items.LEATHER_HELMET, CauldronInteraction::dyedItemIteration);
        map2.put(Items.LEATHER_HORSE_ARMOR, CauldronInteraction::dyedItemIteration);
        map2.put(Items.WOLF_ARMOR, CauldronInteraction::dyedItemIteration);
        map2.put(Items.WHITE_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.GRAY_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.BLACK_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.BLUE_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.BROWN_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.CYAN_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.GREEN_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.LIGHT_BLUE_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.LIGHT_GRAY_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.LIME_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.MAGENTA_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.ORANGE_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.PINK_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.PURPLE_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.RED_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.YELLOW_BANNER, CauldronInteraction::bannerInteraction);
        map2.put(Items.WHITE_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.GRAY_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.BLACK_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.BLUE_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.BROWN_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.CYAN_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.GREEN_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.LIGHT_BLUE_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.LIGHT_GRAY_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.LIME_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.MAGENTA_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.ORANGE_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.PINK_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.PURPLE_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.RED_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        map2.put(Items.YELLOW_SHULKER_BOX, CauldronInteraction::shulkerBoxInteraction);
        final Map<Item, CauldronInteraction> map3 = CauldronInteraction.LAVA.map();
        map3.put(Items.BUCKET, (state, level, pos, player, hand, stack, hitDirection) -> fillBucket(state, level, pos, player, hand, stack, new ItemStack(Items.LAVA_BUCKET), blockState -> 1, SoundEvents.BUCKET_FILL_LAVA, hitDirection));
        addDefaultInteractions(map3);
        final Map<Item, CauldronInteraction> map4 = CauldronInteraction.POWDER_SNOW.map();
        map4.put(Items.BUCKET, (state, level, pos, player, hand, stack, hitDirection) -> fillBucket(state, level, pos, player, hand, stack, new ItemStack(Items.POWDER_SNOW_BUCKET), blockState -> blockState.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) == 3, SoundEvents.BUCKET_FILL_POWDER_SNOW, hitDirection));
        addDefaultInteractions(map4);
    }
    
    default void addDefaultInteractions(final Map<Item, CauldronInteraction> interactionsMap) {
        interactionsMap.put(Items.LAVA_BUCKET, CauldronInteraction::fillLavaInteraction);
        interactionsMap.put(Items.WATER_BUCKET, CauldronInteraction::fillWaterInteraction);
        interactionsMap.put(Items.POWDER_SNOW_BUCKET, CauldronInteraction::fillPowderSnowInteraction);
    }
    
    default InteractionResult fillBucket(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack emptyStack, final ItemStack filledStack, final Predicate<BlockState> statePredicate, final SoundEvent fillSound) {
        return fillBucket(state, level, pos, player, hand, emptyStack, filledStack, statePredicate, fillSound, null);
    }
    
    default InteractionResult fillBucket(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack emptyStack, ItemStack filledStack, final Predicate<BlockState> statePredicate, final SoundEvent fillSound, @Nullable final Direction hitDirection) {
        if (!statePredicate.test(state)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            if (hitDirection != null) {
                final PlayerBucketEvent event = CraftEventFactory.callPlayerBucketFillEvent(level, player, pos, pos, hitDirection, emptyStack, filledStack.getItem(), hand);
                if (event.isCancelled()) {
                    return InteractionResult.PASS;
                }
                filledStack = ((event.getItemStack() != null) ? CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY);
            }
            if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.CAULDRON.defaultBlockState(), player, CauldronLevelChangeEvent.ChangeReason.BUCKET_FILL, false)) {
                return InteractionResult.SUCCESS;
            }
            final Item item = emptyStack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(emptyStack, player, filledStack));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            level.playSound(null, pos, fillSound, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        }
        return InteractionResult.SUCCESS;
    }
    
    default InteractionResult emptyBucket(final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack filledStack, final BlockState state, final SoundEvent emptySound) {
        return emptyBucket(level, pos, player, hand, filledStack, state, emptySound, null);
    }
    
    default InteractionResult emptyBucket(final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack filledStack, final BlockState state, final SoundEvent emptySound, @Nullable final Direction hitDirection) {
        if (!level.isClientSide()) {
            ItemStack output = new ItemStack(Items.BUCKET);
            if (hitDirection != null) {
                final PlayerBucketEvent event = CraftEventFactory.callPlayerBucketEmptyEvent(level, player, pos, pos, hitDirection, filledStack, hand);
                if (event.isCancelled()) {
                    return InteractionResult.PASS;
                }
                output = ((event.getItemStack() != null) ? CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY);
            }
            if (!LayeredCauldronBlock.changeLevel(level, pos, state, player, CauldronLevelChangeEvent.ChangeReason.BUCKET_EMPTY, false)) {
                return InteractionResult.SUCCESS;
            }
            final Item item = filledStack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(filledStack, player, output));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            level.playSound(null, pos, emptySound, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
        return InteractionResult.SUCCESS;
    }
    
    default InteractionResult fillWaterInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack filledStack, final Direction hitDirection) {
        return emptyBucket(level, pos, player, hand, filledStack, ((StateHolder<O, BlockState>)Blocks.WATER_CAULDRON.defaultBlockState()).setValue((Property<Comparable>)LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY, hitDirection);
    }
    
    default InteractionResult fillLavaInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack filledStack, final Direction hitDirection) {
        return isUnderWater(level, pos) ? InteractionResult.CONSUME : emptyBucket(level, pos, player, hand, filledStack, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA, hitDirection);
    }
    
    default InteractionResult fillPowderSnowInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack filledStack, final Direction hitDirection) {
        return isUnderWater(level, pos) ? InteractionResult.CONSUME : emptyBucket(level, pos, player, hand, filledStack, ((StateHolder<O, BlockState>)Blocks.POWDER_SNOW_CAULDRON.defaultBlockState()).setValue((Property<Comparable>)LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY_POWDER_SNOW, hitDirection);
    }
    
    default InteractionResult shulkerBoxInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack stack, final Direction hitDirection) {
        final Block block = Block.byItem(stack.getItem());
        if (!(block instanceof ShulkerBoxBlock)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, CauldronLevelChangeEvent.ChangeReason.SHULKER_WASH)) {
                return InteractionResult.SUCCESS;
            }
            final ItemStack itemStack = stack.transmuteCopy(Blocks.SHULKER_BOX, 1);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, itemStack, false));
            player.awardStat(Stats.CLEAN_SHULKER_BOX);
        }
        return InteractionResult.SUCCESS;
    }
    
    default InteractionResult bannerInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack stack, final Direction hitDirection) {
        final BannerPatternLayers bannerPatternLayers = stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        if (bannerPatternLayers.layers().isEmpty()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, CauldronLevelChangeEvent.ChangeReason.BANNER_WASH)) {
                return InteractionResult.SUCCESS;
            }
            final ItemStack itemStack = stack.copyWithCount(1);
            itemStack.set(DataComponents.BANNER_PATTERNS, bannerPatternLayers.removeLast());
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, itemStack, false));
            player.awardStat(Stats.CLEAN_BANNER);
        }
        return InteractionResult.SUCCESS;
    }
    
    default InteractionResult dyedItemIteration(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack stack, final Direction hitDirection) {
        if (!stack.is(ItemTags.DYEABLE)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!stack.has(DataComponents.DYED_COLOR)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            if (!LayeredCauldronBlock.lowerFillLevel(state, level, pos, player, CauldronLevelChangeEvent.ChangeReason.ARMOR_WASH)) {
                return InteractionResult.SUCCESS;
            }
            stack.remove((DataComponentType<?>)DataComponents.DYED_COLOR);
            player.awardStat(Stats.CLEAN_ARMOR);
        }
        return InteractionResult.SUCCESS;
    }
    
    default boolean isUnderWater(final Level level, final BlockPos pos) {
        final FluidState fluidState = level.getFluidState(pos.above());
        return fluidState.is(FluidTags.WATER);
    }
    
    default static {
        final Function<E, String> toString = InteractionMap::name;
        final Map<String, InteractionMap> interactions = CauldronInteraction.INTERACTIONS;
        Objects.requireNonNull(interactions);
    }
    
    record InteractionMap(String name, Map<Item, CauldronInteraction> map) {}
}
