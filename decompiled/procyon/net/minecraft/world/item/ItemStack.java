// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import com.mojang.logging.LogUtils;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.NonNullList;
import io.netty.handler.codec.EncoderException;
import java.util.function.Function;
import com.mojang.datafixers.util.Function3;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.network.chat.Style;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.core.HolderLookup;
import java.util.function.Supplier;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ComponentUtils;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.apache.commons.lang3.function.TriConsumer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.apache.commons.lang3.mutable.MutableBoolean;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.component.TypedEntityData;
import com.google.common.collect.Lists;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.component.WrittenBookContent;
import java.util.function.UnaryOperator;
import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import io.papermc.paper.event.entity.EntityDamageItemEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.Consumer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;
import org.bukkit.event.block.BlockPlaceEvent;
import net.minecraft.world.InteractionHand;
import org.bukkit.Location;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import java.util.Map;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import java.util.Objects;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockFertilizeEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.block.BlockState;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.entity.Player;
import java.util.Collection;
import org.bukkit.craftbukkit.block.CraftBlockState;
import java.util.ArrayList;
import net.minecraft.world.level.block.SaplingBlock;
import org.bukkit.TreeType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import java.util.stream.Stream;
import net.minecraft.core.HolderSet;
import java.util.function.Predicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import java.util.Iterator;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import java.util.Optional;
import net.minecraft.resources.RegistryOps;
import io.netty.handler.codec.DecoderException;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.NullOps;
import io.papermc.paper.util.SafeAutoClosable;
import net.minecraft.network.chat.ComponentSerialization;
import io.papermc.paper.util.sanitizer.ItemComponentSanitizer;
import io.papermc.paper.util.sanitizer.ItemObfuscationSession;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.util.Unit;
import com.mojang.serialization.DataResult;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import java.util.List;
import net.minecraft.core.component.PatchedDataComponentMap;
import com.universeprojects.util.ChangeSubscriber;
import com.universeprojects.util.ChangePublisher;
import net.minecraft.core.component.DataComponentHolder;

public class ItemStack implements DataComponentHolder, ChangePublisher<ItemStack>, ChangeSubscriber<PatchedDataComponentMap>
{
    private static final List<Component> OP_NBT_WARNING;
    private static final Component UNBREAKABLE_TOOLTIP;
    private static final Component INTANGIBLE_TOOLTIP;
    public static final MapCodec<ItemStack> MAP_CODEC;
    public static final Codec<ItemStack> CODEC;
    public static final Codec<ItemStack> SINGLE_ITEM_CODEC;
    public static final Codec<ItemStack> STRICT_CODEC;
    public static final Codec<ItemStack> STRICT_SINGLE_ITEM_CODEC;
    public static final Codec<ItemStack> OPTIONAL_CODEC;
    public static final Codec<ItemStack> SIMPLE_ITEM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_UNTRUSTED_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> OPTIONAL_LIST_STREAM_CODEC;
    private static final Logger LOGGER;
    public static final ItemStack EMPTY;
    private static final Component DISABLED_ITEM_TOOLTIP;
    private int count;
    private int popTime;
    @Deprecated
    private Item item;
    PatchedDataComponentMap components;
    private Entity entityRepresentation;
    private ChangeSubscriber<ItemStack> subscriber;
    private int subscriberData;
    private CraftItemStack bukkitStack;
    
    public static DataResult<ItemStack> validateStrict(final ItemStack stack) {
        final DataResult<Unit> dataResult = validateComponents(stack.getComponents());
        if (dataResult.isError()) {
            return dataResult.map(unit -> stack);
        }
        return (stack.getCount() > stack.getMaxStackSize()) ? DataResult.error(() -> "Item stack with stack size of " + stack.getCount() + " was larger than maximum: " + stack.getMaxStackSize()) : DataResult.success(stack);
    }
    
    private static StreamCodec<RegistryFriendlyByteBuf, ItemStack> createOptionalStreamCodec(final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> codec) {
        return new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() {
            @Override
            public ItemStack decode(final RegistryFriendlyByteBuf buffer) {
                final int varInt = buffer.readVarInt();
                if (varInt <= 0) {
                    return ItemStack.EMPTY;
                }
                final Holder<Item> holder = Item.STREAM_CODEC.decode(buffer);
                final DataComponentPatch dataComponentPatch = (DataComponentPatch)codec.decode(buffer);
                return new ItemStack(holder, varInt, dataComponentPatch);
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final ItemStack value) {
                if (value.isEmpty() || value.getItem() == null) {
                    buffer.writeVarInt(0);
                }
                else {
                    buffer.writeVarInt(ItemComponentSanitizer.sanitizeCount(ItemObfuscationSession.currentSession(), value, value.getCount()));
                    Item.STREAM_CODEC.encode(buffer, value.getItemHolder());
                    final boolean prev = ComponentSerialization.DONT_RENDER_TRANSLATABLES.get();
                    try (final SafeAutoClosable ignored = ItemObfuscationSession.withContext(c -> c.itemStack(value))) {
                        ComponentSerialization.DONT_RENDER_TRANSLATABLES.set(true);
                        codec.encode(buffer, value.components.asPatch());
                    }
                    finally {
                        ComponentSerialization.DONT_RENDER_TRANSLATABLES.set(prev);
                    }
                }
            }
        };
    }
    
    public static StreamCodec<RegistryFriendlyByteBuf, ItemStack> validatedStreamCodec(final StreamCodec<RegistryFriendlyByteBuf, ItemStack> codec) {
        return new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() {
            @Override
            public ItemStack decode(final RegistryFriendlyByteBuf buffer) {
                final ItemStack itemStack = (ItemStack)codec.decode(buffer);
                if (!itemStack.isEmpty()) {
                    final RegistryOps<Unit> registryOps = buffer.registryAccess().createSerializationContext((DynamicOps<Unit>)NullOps.INSTANCE);
                    ItemStack.CODEC.encodeStart(registryOps, itemStack).getOrThrow(DecoderException::new);
                }
                return itemStack;
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final ItemStack value) {
                codec.encode(buffer, value);
            }
        };
    }
    
    public Optional<TooltipComponent> getTooltipImage() {
        return this.getItem().getTooltipImage(this);
    }
    
    @Override
    public DataComponentMap getComponents() {
        return this.isEmpty() ? DataComponentMap.EMPTY : this.components;
    }
    
    public DataComponentMap getPrototype() {
        return this.isEmpty() ? DataComponentMap.EMPTY : this.getItem().components();
    }
    
    public DataComponentPatch getComponentsPatch() {
        return this.isEmpty() ? DataComponentPatch.EMPTY : this.components.asPatch();
    }
    
    public DataComponentMap immutableComponents() {
        return this.isEmpty() ? DataComponentMap.EMPTY : this.components.toImmutableMap();
    }
    
    public boolean hasNonDefault(final DataComponentType<?> component) {
        return !this.isEmpty() && this.components.hasNonDefault(component);
    }
    
    public ItemStack(final ItemLike item) {
        this(item, 1);
    }
    
    public ItemStack(final Holder<Item> tag) {
        this(tag.value(), 1);
    }
    
    public ItemStack(final Holder<Item> tag, final int count, final DataComponentPatch components) {
        this(tag.value(), count, PatchedDataComponentMap.fromPatch(tag.value().components(), components));
    }
    
    public ItemStack(final Holder<Item> item, final int count) {
        this(item.value(), count);
    }
    
    public ItemStack(final ItemLike item, final int count) {
        this(item, count, new PatchedDataComponentMap(item.asItem().components()));
    }
    
    private ItemStack(final ItemLike item, final int count, final PatchedDataComponentMap components) {
        this.item = item.asItem();
        this.count = count;
        this.components = components;
    }
    
    private ItemStack(final Void unused) {
        this.item = null;
        this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
    }
    
    public static DataResult<Unit> validateComponents(final DataComponentMap components) {
        if (components.has(DataComponents.MAX_DAMAGE) && components.getOrDefault(DataComponents.MAX_STACK_SIZE, 1) > 1) {
            return DataResult.error(() -> "Item cannot be both damageable and stackable");
        }
        final ItemContainerContents itemContainerContents = components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        for (final ItemStack itemStack : itemContainerContents.nonEmptyItems()) {
            final int count = itemStack.getCount();
            final int maxStackSize = itemStack.getMaxStackSize();
            if (count > maxStackSize) {
                return DataResult.error(() -> "Item stack with count of " + count + " was larger than maximum: " + maxStackSize);
            }
        }
        return DataResult.success(Unit.INSTANCE);
    }
    
    public boolean isEmpty() {
        return this.item == Items.AIR || this.count <= 0;
    }
    
    public boolean isItemEnabled(final FeatureFlagSet enabledFlags) {
        return this.isEmpty() || this.getItem().isEnabled(enabledFlags);
    }
    
    public ItemStack split(final int amount) {
        final int min = Math.min(amount, this.getCount());
        final ItemStack itemStack = this.copyWithCount(min);
        this.shrink(min);
        return itemStack;
    }
    
    public ItemStack copyAndClear() {
        if (this.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = this.copy();
        this.setCount(0);
        return itemStack;
    }
    
    public Item getItem() {
        return this.isEmpty() ? Items.AIR : this.item;
    }
    
    public Holder<Item> getItemHolder() {
        return this.getItem().builtInRegistryHolder();
    }
    
    public boolean is(final TagKey<Item> tag) {
        return this.getItem().builtInRegistryHolder().is(tag);
    }
    
    public boolean is(final Item item) {
        return this.getItem() == item;
    }
    
    public boolean is(final Predicate<Holder<Item>> item) {
        return item.test(this.getItem().builtInRegistryHolder());
    }
    
    public boolean is(final Holder<Item> item) {
        return this.getItem().builtInRegistryHolder() == item;
    }
    
    public boolean is(final HolderSet<Item> item) {
        return item.contains(this.getItemHolder());
    }
    
    public Stream<TagKey<Item>> getTags() {
        return this.getItem().builtInRegistryHolder().tags();
    }
    
    public InteractionResult useOn(final UseOnContext context) {
        final net.minecraft.world.entity.player.Player player = context.getPlayer();
        final BlockPos clickedPos = context.getClickedPos();
        if (player != null && !player.getAbilities().mayBuild && !this.canPlaceOnBlockInAdventureMode(new BlockInWorld(context.getLevel(), clickedPos, false))) {
            return InteractionResult.PASS;
        }
        final Item item = this.getItem();
        final DataComponentPatch previousPatch = this.components.asPatch();
        final int oldCount = this.getCount();
        final ServerLevel serverLevel = (ServerLevel)context.getLevel();
        if (!(item instanceof BucketItem)) {
            serverLevel.captureBlockStates = true;
            if (item == Items.BONE_MEAL) {
                serverLevel.captureTreeGeneration = true;
            }
        }
        InteractionResult interactionResult;
        try {
            interactionResult = item.useOn(context);
        }
        finally {
            serverLevel.captureBlockStates = false;
        }
        final DataComponentPatch newPatch = this.components.asPatch();
        final int newCount = this.getCount();
        this.setCount(oldCount);
        this.restorePatch(previousPatch);
        if (interactionResult.consumesAction() && serverLevel.captureTreeGeneration && !serverLevel.capturedBlockStates.isEmpty()) {
            serverLevel.captureTreeGeneration = false;
            final Location location = CraftLocation.toBukkit(clickedPos, serverLevel);
            final TreeType treeType = UniverseConfig.enableParallelWorldTicking ? SaplingBlock.treeTypeLocal.get() : SaplingBlock.treeType;
            if (UniverseConfig.enableParallelWorldTicking) {
                SaplingBlock.treeTypeLocal.set(null);
            }
            else {
                SaplingBlock.treeType = null;
            }
            final List<CraftBlockState> blocks = new ArrayList<CraftBlockState>(serverLevel.capturedBlockStates.values());
            serverLevel.capturedBlockStates.clear();
            StructureGrowEvent structureEvent = null;
            if (treeType != null) {
                final boolean isBonemeal = this.getItem() == Items.BONE_MEAL;
                structureEvent = new StructureGrowEvent(location, treeType, isBonemeal, (Player)player.getBukkitEntity(), (List<BlockState>)blocks);
                Bukkit.getPluginManager().callEvent(structureEvent);
            }
            final BlockFertilizeEvent fertilizeEvent = new BlockFertilizeEvent(CraftBlock.at(serverLevel, clickedPos), (Player)player.getBukkitEntity(), (List<BlockState>)blocks);
            fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
            Bukkit.getPluginManager().callEvent(fertilizeEvent);
            if (!fertilizeEvent.isCancelled()) {
                if (this.getCount() == oldCount && Objects.equals(this.components.asPatch(), previousPatch)) {
                    this.restorePatch(newPatch);
                    this.setCount(newCount);
                }
                for (final CraftBlockState snapshot : blocks) {
                    snapshot.place(snapshot.getFlags());
                    serverLevel.checkCapturedTreeStateForObserverNotify(clickedPos, snapshot);
                }
                player.awardStat(Stats.ITEM_USED.get(item));
            }
            SignItem.openSign = null;
            return interactionResult;
        }
        serverLevel.captureTreeGeneration = false;
        if (player != null && interactionResult instanceof InteractionResult.Success) {
            final InteractionResult.Success success = (InteractionResult.Success)interactionResult;
            if (success.wasItemInteraction()) {
                final InteractionHand hand = context.getHand();
                BlockPlaceEvent placeEvent = null;
                final List<BlockState> blocks2 = new ArrayList<BlockState>(serverLevel.capturedBlockStates.values());
                serverLevel.capturedBlockStates.clear();
                if (blocks2.size() > 1) {
                    placeEvent = CraftEventFactory.callBlockMultiPlaceEvent(serverLevel, player, hand, blocks2, clickedPos);
                }
                else if (blocks2.size() == 1 && item != Items.POWDER_SNOW_BUCKET) {
                    placeEvent = CraftEventFactory.callBlockPlaceEvent(serverLevel, player, hand, blocks2.getFirst(), clickedPos);
                }
                if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                    interactionResult = InteractionResult.FAIL;
                    player.containerMenu.forceHeldSlot(hand);
                    serverLevel.capturedTileEntities.clear();
                    for (final BlockState blockstate : blocks2) {
                        ((CraftBlockState)blockstate).revertPlace();
                    }
                    SignItem.openSign = null;
                }
                else {
                    if (this.getCount() == oldCount && Objects.equals(this.components.asPatch(), previousPatch)) {
                        this.restorePatch(newPatch);
                        this.setCount(newCount);
                    }
                    for (final Map.Entry<BlockPos, BlockEntity> e : serverLevel.capturedTileEntities.entrySet()) {
                        serverLevel.setBlockEntity(e.getValue());
                    }
                    for (final BlockState blockstate : blocks2) {
                        final int updateFlags = ((CraftBlockState)blockstate).getFlags();
                        final net.minecraft.world.level.block.state.BlockState oldBlock = ((CraftBlockState)blockstate).getHandle();
                        final BlockPos newPos = ((CraftBlockState)blockstate).getPosition();
                        final net.minecraft.world.level.block.state.BlockState block = serverLevel.getBlockState(newPos);
                        if (!(block.getBlock() instanceof BaseEntityBlock)) {
                            block.onPlace(serverLevel, newPos, oldBlock, true, context);
                        }
                        serverLevel.notifyAndUpdatePhysics(newPos, null, oldBlock, block, serverLevel.getBlockState(newPos), updateFlags, 512);
                    }
                    if (this.item == Items.WITHER_SKELETON_SKULL) {
                        BlockPos bp = clickedPos;
                        if (!serverLevel.getBlockState(clickedPos).canBeReplaced()) {
                            if (!serverLevel.getBlockState(clickedPos).isSolid()) {
                                bp = null;
                            }
                            else {
                                bp = bp.relative(context.getClickedFace());
                            }
                        }
                        if (bp != null) {
                            final BlockEntity te = serverLevel.getBlockEntity(bp);
                            if (te instanceof final SkullBlockEntity skullBlockEntity) {
                                WitherSkullBlock.checkSpawn(serverLevel, bp, skullBlockEntity);
                            }
                        }
                    }
                    if (this.item instanceof SignItem && SignItem.openSign != null) {
                        try {
                            final BlockEntity blockEntity2 = serverLevel.getBlockEntity(SignItem.openSign);
                            if (blockEntity2 instanceof final SignBlockEntity blockEntity) {
                                final net.minecraft.world.level.block.Block block2 = serverLevel.getBlockState(SignItem.openSign).getBlock();
                                if (block2 instanceof final SignBlock signBlock) {
                                    signBlock.openTextEdit(player, blockEntity, true, PlayerOpenSignEvent.Cause.PLACE);
                                }
                            }
                        }
                        finally {
                            SignItem.openSign = null;
                        }
                    }
                    if (placeEvent != null && this.item instanceof BedItem) {
                        final BlockPos pos = ((CraftBlock)placeEvent.getBlock()).getPosition();
                        final net.minecraft.world.level.block.state.BlockState state = serverLevel.getBlockState(pos);
                        if (state.getBlock() instanceof BedBlock) {
                            serverLevel.updateNeighborsAt(pos, Blocks.AIR);
                            state.updateNeighbourShapes(serverLevel, pos, 3);
                        }
                    }
                    if (this.item instanceof BlockItem && success.paperSuccessContext().placedBlockPosition() != null) {
                        final net.minecraft.world.level.block.state.BlockState state2 = serverLevel.getBlockState(success.paperSuccessContext().placedBlockPosition());
                        final SoundType soundType = state2.getSoundType();
                        serverLevel.playSound(player, clickedPos, soundType.getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0f) / 2.0f, soundType.getPitch() * 0.8f);
                    }
                    player.awardStat(Stats.ITEM_USED.get(item));
                }
            }
        }
        serverLevel.capturedTileEntities.clear();
        serverLevel.capturedBlockStates.clear();
        return interactionResult;
    }
    
    public float getDestroySpeed(final net.minecraft.world.level.block.state.BlockState state) {
        return this.getItem().getDestroySpeed(this, state);
    }
    
    public InteractionResult use(final Level level, final net.minecraft.world.entity.player.Player player, final InteractionHand hand) {
        final ItemStack itemStack = this.copy();
        final boolean flag = this.getUseDuration(player) <= 0;
        final InteractionResult interactionResult = this.getItem().use(level, player, hand);
        InteractionResult heldItemTransformedTo;
        if (flag && interactionResult instanceof InteractionResult.Success) {
            final InteractionResult.Success success = (InteractionResult.Success)interactionResult;
            heldItemTransformedTo = success.heldItemTransformedTo((success.heldItemTransformedTo() == null) ? this.applyAfterUseComponentSideEffects(player, itemStack) : success.heldItemTransformedTo().applyAfterUseComponentSideEffects(player, itemStack));
        }
        else {
            heldItemTransformedTo = interactionResult;
        }
        return heldItemTransformedTo;
    }
    
    public ItemStack finishUsingItem(final Level level, final LivingEntity livingEntity) {
        final ItemStack itemStack = this.copy();
        final ItemStack itemStack2 = this.getItem().finishUsingItem(this, level, livingEntity);
        return itemStack2.applyAfterUseComponentSideEffects(livingEntity, itemStack);
    }
    
    private ItemStack applyAfterUseComponentSideEffects(final LivingEntity entity, final ItemStack stack) {
        final UseRemainder useRemainder = stack.get((DataComponentType<? extends UseRemainder>)DataComponents.USE_REMAINDER);
        final UseCooldown useCooldown = stack.get((DataComponentType<? extends UseCooldown>)DataComponents.USE_COOLDOWN);
        final int count = stack.getCount();
        ItemStack itemStack = this;
        if (useRemainder != null) {
            final UseRemainder useRemainder2 = useRemainder;
            final int count2 = count;
            final boolean hasInfiniteMaterials = entity.hasInfiniteMaterials();
            Objects.requireNonNull(entity);
            itemStack = useRemainder2.convertIntoRemainder(this, count2, hasInfiniteMaterials, entity::handleExtraItemsCreatedOnUse);
        }
        if (useCooldown != null) {
            useCooldown.apply(stack, entity);
        }
        return itemStack;
    }
    
    public int getMaxStackSize() {
        return this.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
    }
    
    public boolean isStackable() {
        return this.getMaxStackSize() > 1 && (!this.isDamageableItem() || !this.isDamaged());
    }
    
    public boolean isDamageableItem() {
        return this.has(DataComponents.MAX_DAMAGE) && !this.has(DataComponents.UNBREAKABLE) && this.has(DataComponents.DAMAGE);
    }
    
    public boolean isDamaged() {
        return this.isDamageableItem() && this.getDamageValue() > 0;
    }
    
    public int getDamageValue() {
        return Mth.clamp(this.getOrDefault(DataComponents.DAMAGE, 0), 0, this.getMaxDamage());
    }
    
    public void setDamageValue(final int damage) {
        this.set(DataComponents.DAMAGE, Mth.clamp(damage, 0, this.getMaxDamage()));
    }
    
    public int getMaxDamage() {
        return this.getOrDefault(DataComponents.MAX_DAMAGE, 0);
    }
    
    public boolean isBroken() {
        return this.isDamageableItem() && this.getDamageValue() >= this.getMaxDamage();
    }
    
    public boolean nextDamageWillBreak() {
        return this.isDamageableItem() && this.getDamageValue() >= this.getMaxDamage() - 1;
    }
    
    public void hurtAndBreak(final int damage, final ServerLevel level, final LivingEntity player, final Consumer<Item> onBreak) {
        this.hurtAndBreak(damage, level, player, onBreak, false);
    }
    
    public void hurtAndBreak(final int damage, final ServerLevel level, final LivingEntity player, final Consumer<Item> onBreak, final boolean force) {
        final int originalDamage = damage;
        int i = this.processDurabilityChange(damage, level, player, force);
        Label_0167: {
            Label_0109: {
                if (UniverseConfig.callItemDamageEventForZeroDamage) {
                    if (i < 0) {
                        break Label_0109;
                    }
                }
                else if (i <= 0) {
                    break Label_0109;
                }
                if (player instanceof final ServerPlayer serverPlayer) {
                    final PlayerItemDamageEvent event = new PlayerItemDamageEvent(serverPlayer.getBukkitEntity(), CraftItemStack.asCraftMirror(this), i, originalDamage);
                    event.getPlayer().getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    i = event.getDamage();
                    break Label_0167;
                }
            }
            if (UniverseConfig.callItemDamageEventForZeroDamage) {
                if (i < 0) {
                    break Label_0167;
                }
            }
            else if (i <= 0) {
                break Label_0167;
            }
            if (player != null) {
                final EntityDamageItemEvent event2 = new EntityDamageItemEvent(player.getBukkitLivingEntity(), CraftItemStack.asCraftMirror(this), i);
                if (!event2.callEvent()) {
                    return;
                }
                i = event2.getDamage();
            }
        }
        if (i != 0) {
            this.applyDamage(this.getDamageValue() + i, player, onBreak);
        }
    }
    
    private int processDurabilityChange(final int damage, final ServerLevel level, final LivingEntity player) {
        return this.processDurabilityChange(damage, level, player, false);
    }
    
    private int processDurabilityChange(final int damage, final ServerLevel level, final LivingEntity player, final boolean force) {
        if (!this.isDamageableItem()) {
            return 0;
        }
        if (player instanceof ServerPlayer && player.hasInfiniteMaterials() && !force) {
            return 0;
        }
        return (damage > 0) ? EnchantmentHelper.processDurabilityChange(level, this, damage) : damage;
    }
    
    private void applyDamage(final int damage, final LivingEntity player, final Consumer<Item> onBreak) {
        if (player instanceof final ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(serverPlayer, this, damage);
        }
        this.setDamageValue(damage);
        if (this.isBroken()) {
            final Item item = this.getItem();
            if (this.count == 1 && player instanceof ServerPlayer) {
                final ServerPlayer serverPlayer2 = (ServerPlayer)player;
                CraftEventFactory.callPlayerItemBreakEvent(serverPlayer2, this);
            }
            this.shrink(1);
            onBreak.accept(item);
        }
    }
    
    public void hurtWithoutBreaking(final int damage, final net.minecraft.world.entity.player.Player player) {
        if (player instanceof final ServerPlayer serverPlayer) {
            final int i = this.processDurabilityChange(damage, serverPlayer.level(), serverPlayer);
            if (i == 0) {
                return;
            }
            int min = Math.min(this.getDamageValue() + i, this.getMaxDamage() - 1);
            if (min - this.getDamageValue() > 0) {
                final PlayerItemDamageEvent event = new PlayerItemDamageEvent(serverPlayer.getBukkitEntity(), CraftItemStack.asCraftMirror(this), min - this.getDamageValue(), damage);
                if (!event.callEvent() || event.getDamage() == 0) {
                    return;
                }
                min = Math.min(this.getDamageValue() + event.getDamage(), this.getMaxDamage() - 1);
            }
            this.applyDamage(min, serverPlayer, item -> {});
        }
    }
    
    public void hurtAndBreak(final int amount, final LivingEntity entity, final InteractionHand hand) {
        this.hurtAndBreak(amount, entity, hand.asEquipmentSlot());
    }
    
    public void hurtAndBreak(final int amount, final LivingEntity entity, final EquipmentSlot slot) {
        this.hurtAndBreak(amount, entity, slot, false);
    }
    
    public void hurtAndBreak(final int amount, final LivingEntity entity, final EquipmentSlot slot, final boolean force) {
        final Level level = entity.level();
        if (level instanceof final ServerLevel serverLevel) {
            this.hurtAndBreak(amount, serverLevel, entity, item -> {
                if (slot != null) {
                    entity.onEquippedItemBroken(item, slot);
                }
            }, force);
        }
    }
    
    public ItemStack hurtAndConvertOnBreak(final int amount, final ItemLike item, final LivingEntity entity, final EquipmentSlot slot) {
        this.hurtAndBreak(amount, entity, slot);
        if (this.isEmpty()) {
            final ItemStack itemStack = this.transmuteCopyIgnoreEmpty(item, 1);
            if (itemStack.isDamageableItem()) {
                itemStack.setDamageValue(0);
            }
            return itemStack;
        }
        return this;
    }
    
    public boolean isBarVisible() {
        return this.getItem().isBarVisible(this);
    }
    
    public int getBarWidth() {
        return this.getItem().getBarWidth(this);
    }
    
    public int getBarColor() {
        return this.getItem().getBarColor(this);
    }
    
    public boolean overrideStackedOnOther(final Slot slot, final ClickAction action, final net.minecraft.world.entity.player.Player player) {
        return this.getItem().overrideStackedOnOther(this, slot, action, player);
    }
    
    public boolean overrideOtherStackedOnMe(final ItemStack stack, final Slot slot, final ClickAction action, final net.minecraft.world.entity.player.Player player, final SlotAccess access) {
        return this.getItem().overrideOtherStackedOnMe(this, stack, slot, action, player, access);
    }
    
    public boolean hurtEnemy(final LivingEntity enemy, final LivingEntity attacker) {
        final Item item = this.getItem();
        item.hurtEnemy(this, enemy, attacker);
        if (this.has(DataComponents.WEAPON)) {
            if (attacker instanceof final net.minecraft.world.entity.player.Player player) {
                player.awardStat(Stats.ITEM_USED.get(item));
            }
            return true;
        }
        return false;
    }
    
    public void postHurtEnemy(final LivingEntity enemy, final LivingEntity attacker) {
        this.getItem().postHurtEnemy(this, enemy, attacker);
        final Weapon weapon = this.get((DataComponentType<? extends Weapon>)DataComponents.WEAPON);
        if (weapon != null) {
            this.hurtAndBreak(weapon.itemDamagePerAttack(), attacker, EquipmentSlot.MAINHAND);
        }
    }
    
    public void mineBlock(final Level level, final net.minecraft.world.level.block.state.BlockState state, final BlockPos pos, final net.minecraft.world.entity.player.Player player) {
        final Item item = this.getItem();
        if (item.mineBlock(this, level, state, pos, player)) {
            player.awardStat(Stats.ITEM_USED.get(item));
        }
    }
    
    public boolean isCorrectToolForDrops(final net.minecraft.world.level.block.state.BlockState state) {
        return this.getItem().isCorrectToolForDrops(this, state);
    }
    
    public InteractionResult interactLivingEntity(final net.minecraft.world.entity.player.Player player, final LivingEntity entity, final InteractionHand usedHand) {
        final Equippable equippable = this.get((DataComponentType<? extends Equippable>)DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.equipOnInteract()) {
            final InteractionResult interactionResult = equippable.equipOnTarget(player, entity, this);
            if (interactionResult != InteractionResult.PASS) {
                return interactionResult;
            }
        }
        return this.getItem().interactLivingEntity(this, player, entity, usedHand);
    }
    
    public ItemStack copyForPacket() {
        if (this.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final Item item = this.getItem();
        final ItemStack stackCopy = new ItemStack(item, this.count, this.components.copy());
        stackCopy.setPopTime(this.getPopTime());
        item.modifyComponentsSentToClient(stackCopy.components);
        return stackCopy;
    }
    
    public ItemStack copy() {
        return this.copy(false);
    }
    
    public ItemStack copy(final boolean originalItem) {
        if (!originalItem && this.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = new ItemStack(originalItem ? this.item : this.getItem(), this.count, this.components.copy());
        itemStack.setPopTime(this.getPopTime());
        return itemStack;
    }
    
    public ItemStack copyWithCount(final int count) {
        if (this.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = this.copy();
        itemStack.setCount(count);
        return itemStack;
    }
    
    public ItemStack transmuteCopy(final ItemLike item) {
        return this.transmuteCopy(item, this.getCount());
    }
    
    public ItemStack transmuteCopy(final ItemLike item, final int count) {
        return this.isEmpty() ? ItemStack.EMPTY : this.transmuteCopyIgnoreEmpty(item, count);
    }
    
    private ItemStack transmuteCopyIgnoreEmpty(final ItemLike item, final int count) {
        return new ItemStack(item.asItem().builtInRegistryHolder(), count, this.components.asPatch());
    }
    
    public static boolean matches(final ItemStack stack, final ItemStack other) {
        return stack == other || (stack.getCount() == other.getCount() && isSameItemSameComponents(stack, other));
    }
    
    @Deprecated
    public static boolean listMatches(final List<ItemStack> list, final List<ItemStack> other) {
        if (list.size() != other.size()) {
            return false;
        }
        for (int i = 0; i < list.size(); ++i) {
            if (!matches(list.get(i), other.get(i))) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean isSameItem(final ItemStack stack, final ItemStack other) {
        return stack == other || stack.is(other.getItem());
    }
    
    public static boolean isSameItemSameComponents(final ItemStack stack, final ItemStack other) {
        return stack == other || (stack.is(other.getItem()) && ((stack.isEmpty() && other.isEmpty()) || Objects.equals(stack.components, other.components)));
    }
    
    public static boolean matchesIgnoringComponents(final ItemStack stack, final ItemStack other, final Predicate<DataComponentType<?>> ignoreType) {
        if (stack == other) {
            return true;
        }
        if (stack.getCount() != other.getCount()) {
            return false;
        }
        if (!stack.is(other.getItem())) {
            return false;
        }
        if (stack.isEmpty() && other.isEmpty()) {
            return true;
        }
        if (stack.components.size() != other.components.size()) {
            return false;
        }
        for (final DataComponentType<?> dataComponentType : stack.components.keySet()) {
            final Object object = stack.components.get(dataComponentType);
            final Object object2 = other.components.get(dataComponentType);
            if (object == null || object2 == null) {
                return false;
            }
            if (!Objects.equals(object, object2) && !ignoreType.test(dataComponentType)) {
                return false;
            }
        }
        return true;
    }
    
    public static MapCodec<ItemStack> lenientOptionalFieldOf(final String fieldName) {
        return ItemStack.CODEC.lenientOptionalFieldOf(fieldName).xmap(optional -> optional.orElse(ItemStack.EMPTY), itemStack -> itemStack.isEmpty() ? Optional.empty() : Optional.of(itemStack));
    }
    
    public static int hashItemAndComponents(final ItemStack stack) {
        if (stack != null) {
            final int i = 31 + stack.getItem().hashCode();
            return 31 * i + stack.getComponents().hashCode();
        }
        return 0;
    }
    
    @Deprecated
    public static int hashStackList(final List<ItemStack> list) {
        int i = 0;
        for (final ItemStack itemStack : list) {
            i = i * 31 + hashItemAndComponents(itemStack);
        }
        return i;
    }
    
    @Override
    public String toString() {
        return this.getCount() + " " + String.valueOf(this.getItem());
    }
    
    public void inventoryTick(final Level level, final Entity entity, final EquipmentSlot slot) {
        if (this.popTime > 0) {
            --this.popTime;
        }
        if (level instanceof final ServerLevel serverLevel) {
            this.getItem().inventoryTick(this, serverLevel, entity, slot);
        }
    }
    
    public void onCraftedBy(final net.minecraft.world.entity.player.Player player, final int amount) {
        player.awardStat(Stats.ITEM_CRAFTED.get(this.getItem()), amount);
        this.getItem().onCraftedBy(this, player);
    }
    
    public void onCraftedBySystem(final Level level) {
        this.getItem().onCraftedPostProcess(this, level);
    }
    
    public int getUseDuration(final LivingEntity entity) {
        return this.getItem().getUseDuration(this, entity);
    }
    
    public ItemUseAnimation getUseAnimation() {
        return this.getItem().getUseAnimation(this);
    }
    
    public void releaseUsing(final Level level, final LivingEntity livingEntity, final int timeLeft) {
        final ItemStack itemStack = this.copy();
        if (this.getItem().releaseUsing(this, level, livingEntity, timeLeft)) {
            final ItemStack itemStack2 = this.applyAfterUseComponentSideEffects(livingEntity, itemStack);
            if (itemStack2 != this) {
                livingEntity.setItemInHand(livingEntity.getUsedItemHand(), itemStack2);
            }
        }
    }
    
    public void causeUseVibration(final Entity causer, final Holder.Reference<GameEvent> event) {
        final UseEffects useEffects = this.get((DataComponentType<? extends UseEffects>)DataComponents.USE_EFFECTS);
        if (useEffects != null && useEffects.interactVibrations()) {
            causer.gameEvent(event);
        }
    }
    
    public boolean useOnRelease() {
        return this.getItem().useOnRelease(this);
    }
    
    public void restorePatch(final DataComponentPatch datacomponentpatch) {
        this.components.restorePatch(datacomponentpatch);
    }
    
    public <T> T set(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.ENCHANTMENTS) {
            final ChangeSubscriber<ItemStack> subscriber = this.subscriber;
            if (subscriber instanceof EnchantmentSubscriber) {
                final EnchantmentSubscriber<ItemStack> enchantmentSubscriber = (EnchantmentSubscriber<ItemStack>)subscriber;
                enchantmentSubscriber.notifyAfterEnchantmentChange(this, this.subscriberData);
            }
        }
        return this.components.set(component, value);
    }
    
    public <T> T set(final TypedDataComponent<T> component) {
        return this.components.set(component);
    }
    
    public <T> void copyFrom(final DataComponentType<T> componentType, final DataComponentGetter componentGetter) {
        this.set(componentType, componentGetter.get((DataComponentType<? extends T>)componentType));
    }
    
    public <T, U> T update(final DataComponentType<T> component, final T defaultValue, final U updateValue, final BiFunction<T, U, T> updater) {
        return this.set(component, updater.apply(this.getOrDefault((DataComponentType<? extends T>)component, defaultValue), updateValue));
    }
    
    public <T> T update(final DataComponentType<T> component, final T defaultValue, final UnaryOperator<T> updater) {
        final T orDefault = this.getOrDefault((DataComponentType<? extends T>)component, defaultValue);
        return this.set(component, updater.apply(orDefault));
    }
    
    public <T> T remove(final DataComponentType<? extends T> component) {
        return this.components.remove(component);
    }
    
    public void applyComponentsAndValidate(final DataComponentPatch components) {
        final DataComponentPatch patch = this.components.asPatch();
        this.components.applyPatch(components);
        final Optional<DataResult.Error<ItemStack>> optional = validateStrict(this).error();
        if (optional.isPresent()) {
            ItemStack.LOGGER.error("Failed to apply component patch '{}' to item: '{}'", components, optional.get().message());
            this.components.restorePatch(patch);
        }
    }
    
    public void applyComponents(final DataComponentPatch components) {
        this.components.applyPatch(components);
    }
    
    public void applyComponents(final DataComponentMap components) {
        this.components.setAll(components);
    }
    
    public org.bukkit.inventory.ItemStack asBukkitMirror() {
        return CraftItemStack.asCraftMirror(this);
    }
    
    public org.bukkit.inventory.ItemStack asBukkitCopy() {
        return CraftItemStack.asCraftMirror(this.copy());
    }
    
    public static ItemStack fromBukkitCopy(final org.bukkit.inventory.ItemStack itemstack) {
        return CraftItemStack.asNMSCopy(itemstack);
    }
    
    public org.bukkit.inventory.ItemStack getBukkitStack() {
        if (this.bukkitStack == null || this.bukkitStack.handle != this) {
            this.bukkitStack = CraftItemStack.asCraftMirror(this);
        }
        return this.bukkitStack;
    }
    
    public Component getHoverName() {
        final Component customName = this.getCustomName();
        return (customName != null) ? customName : this.getItemName();
    }
    
    public Component getCustomName() {
        final Component component = this.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME);
        if (component != null) {
            return component;
        }
        final WrittenBookContent writtenBookContent = this.get((DataComponentType<? extends WrittenBookContent>)DataComponents.WRITTEN_BOOK_CONTENT);
        if (writtenBookContent != null) {
            final String string = writtenBookContent.title().raw();
            if (!StringUtil.isBlank(string)) {
                return Component.literal(string);
            }
        }
        return null;
    }
    
    public Component getItemName() {
        return this.getItem().getName(this);
    }
    
    public Component getStyledHoverName() {
        final MutableComponent mutableComponent = Component.empty().append(this.getHoverName()).withStyle(this.getRarity().color());
        if (this.has(DataComponents.CUSTOM_NAME)) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }
        return mutableComponent;
    }
    
    public <T extends TooltipProvider> void addToTooltip(final DataComponentType<T> component, final Item.TooltipContext context, final TooltipDisplay tooltipDisplay, final Consumer<Component> tooltipAdder, final TooltipFlag tooltipFlag) {
        final T tooltipProvider = this.get((DataComponentType<? extends T>)component);
        if (tooltipProvider != null && tooltipDisplay.shows(component)) {
            tooltipProvider.addToTooltip(context, tooltipAdder, tooltipFlag, this.components);
        }
    }
    
    public List<Component> getTooltipLines(final Item.TooltipContext tooltipContext, final net.minecraft.world.entity.player.Player player, final TooltipFlag tooltipFlag) {
        final TooltipDisplay tooltipDisplay = this.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (!tooltipFlag.isCreative() && tooltipDisplay.hideTooltip()) {
            final boolean shouldPrintOpWarning = this.getItem().shouldPrintOpWarning(this, player);
            return shouldPrintOpWarning ? ItemStack.OP_NBT_WARNING : List.of();
        }
        final List<Component> list = (List<Component>)Lists.newArrayList();
        list.add(this.getStyledHoverName());
        final TooltipDisplay tooltipDisplay2 = tooltipDisplay;
        final List<Component> obj = list;
        Objects.requireNonNull(obj);
        this.addDetailsToTooltip(tooltipContext, tooltipDisplay2, player, tooltipFlag, (Consumer<Component>)obj::add);
        return list;
    }
    
    public void addDetailsToTooltip(final Item.TooltipContext context, final TooltipDisplay tooltipDisplay, final net.minecraft.world.entity.player.Player player, final TooltipFlag tooltipFlag, final Consumer<Component> tooltipAdder) {
        this.getItem().appendHoverText(this, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.TROPICAL_FISH_PATTERN, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.INSTRUMENT, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.MAP_ID, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.BEES, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.CONTAINER_LOOT, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.CONTAINER, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.BANNER_PATTERNS, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.POT_DECORATIONS, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.WRITTEN_BOOK_CONTENT, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.CHARGED_PROJECTILES, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.FIREWORKS, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.FIREWORK_EXPLOSION, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.POTION_CONTENTS, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.JUKEBOX_PLAYABLE, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.TRIM, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.STORED_ENCHANTMENTS, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.ENCHANTMENTS, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.DYED_COLOR, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.PROFILE, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.LORE, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addAttributeTooltips(tooltipAdder, tooltipDisplay, player);
        this.addUnitComponentToTooltip(DataComponents.INTANGIBLE_PROJECTILE, ItemStack.INTANGIBLE_TOOLTIP, tooltipDisplay, tooltipAdder);
        this.addUnitComponentToTooltip(DataComponents.UNBREAKABLE, ItemStack.UNBREAKABLE_TOOLTIP, tooltipDisplay, tooltipAdder);
        this.addToTooltip(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.SUSPICIOUS_STEW_EFFECTS, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.BLOCK_STATE, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        this.addToTooltip(DataComponents.ENTITY_DATA, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        if ((this.is(Items.SPAWNER) || this.is(Items.TRIAL_SPAWNER)) && tooltipDisplay.shows(DataComponents.BLOCK_ENTITY_DATA)) {
            final TypedEntityData<BlockEntityType<?>> typedEntityData = this.get((DataComponentType<? extends TypedEntityData<BlockEntityType<?>>>)DataComponents.BLOCK_ENTITY_DATA);
            Spawner.appendHoverText(typedEntityData, tooltipAdder, "SpawnData");
        }
        final AdventureModePredicate adventureModePredicate = this.get((DataComponentType<? extends AdventureModePredicate>)DataComponents.CAN_BREAK);
        if (adventureModePredicate != null && tooltipDisplay.shows(DataComponents.CAN_BREAK)) {
            tooltipAdder.accept(CommonComponents.EMPTY);
            tooltipAdder.accept(AdventureModePredicate.CAN_BREAK_HEADER);
            adventureModePredicate.addToTooltip(tooltipAdder);
        }
        final AdventureModePredicate adventureModePredicate2 = this.get((DataComponentType<? extends AdventureModePredicate>)DataComponents.CAN_PLACE_ON);
        if (adventureModePredicate2 != null && tooltipDisplay.shows(DataComponents.CAN_PLACE_ON)) {
            tooltipAdder.accept(CommonComponents.EMPTY);
            tooltipAdder.accept(AdventureModePredicate.CAN_PLACE_HEADER);
            adventureModePredicate2.addToTooltip(tooltipAdder);
        }
        if (tooltipFlag.isAdvanced()) {
            if (this.isDamaged() && tooltipDisplay.shows(DataComponents.DAMAGE)) {
                tooltipAdder.accept(Component.translatable("item.durability", this.getMaxDamage() - this.getDamageValue(), this.getMaxDamage()));
            }
            tooltipAdder.accept(Component.literal(BuiltInRegistries.ITEM.getKey(this.getItem()).toString()).withStyle(ChatFormatting.DARK_GRAY));
            final int size = this.components.size();
            if (size > 0) {
                tooltipAdder.accept(Component.translatable("item.components", size).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        if (player != null && !this.getItem().isEnabled(player.level().enabledFeatures())) {
            tooltipAdder.accept(ItemStack.DISABLED_ITEM_TOOLTIP);
        }
        final boolean shouldPrintOpWarning = this.getItem().shouldPrintOpWarning(this, player);
        if (shouldPrintOpWarning) {
            ItemStack.OP_NBT_WARNING.forEach(tooltipAdder);
        }
    }
    
    private void addUnitComponentToTooltip(final DataComponentType<?> type, final Component message, final TooltipDisplay tooltipDisplay, final Consumer<Component> tooltipAdder) {
        if (this.has(type) && tooltipDisplay.shows(type)) {
            tooltipAdder.accept(message);
        }
    }
    
    private void addAttributeTooltips(final Consumer<Component> tooltipAdder, final TooltipDisplay tooltipDisplay, final net.minecraft.world.entity.player.Player player) {
        if (tooltipDisplay.shows(DataComponents.ATTRIBUTE_MODIFIERS)) {
            for (EquipmentSlotGroup equipmentSlotGroup : EquipmentSlotGroup.values()) {
                final MutableBoolean mutableBoolean = new MutableBoolean(true);
                this.forEachModifier(equipmentSlotGroup, (holder, attributeModifier, display) -> {
                    if (display != ItemAttributeModifiers.Display.hidden()) {
                        if (mutableBoolean.isTrue()) {
                            tooltipAdder.accept(CommonComponents.EMPTY);
                            tooltipAdder.accept(Component.translatable("item.modifiers." + equipmentSlotGroup.getSerializedName()).withStyle(ChatFormatting.GRAY));
                            mutableBoolean.setFalse();
                        }
                        display.apply(tooltipAdder, player, holder, attributeModifier);
                    }
                    return;
                });
            }
        }
    }
    
    public boolean hasFoil() {
        final Boolean _boolean = this.get((DataComponentType<? extends Boolean>)DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        return (_boolean != null) ? _boolean : this.getItem().isFoil(this);
    }
    
    public Rarity getRarity() {
        final Rarity rarity = this.getOrDefault(DataComponents.RARITY, Rarity.COMMON);
        if (!this.isEnchanted()) {
            return rarity;
        }
        return switch (rarity) {
            case COMMON,  UNCOMMON -> Rarity.RARE;
            case RARE -> Rarity.EPIC;
            default -> rarity;
        };
    }
    
    public boolean isEnchantable() {
        if (!this.has(DataComponents.ENCHANTABLE)) {
            return false;
        }
        final ItemEnchantments itemEnchantments = this.get((DataComponentType<? extends ItemEnchantments>)DataComponents.ENCHANTMENTS);
        return itemEnchantments != null && itemEnchantments.isEmpty();
    }
    
    public void enchant(final Holder<Enchantment> enchantment, final int level) {
        EnchantmentHelper.updateEnchantments(this, mutable -> mutable.upgrade(enchantment, level));
    }
    
    public boolean isEnchanted() {
        return !this.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
    }
    
    public ItemEnchantments getEnchantments() {
        return this.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }
    
    public boolean isFramed() {
        return this.entityRepresentation instanceof ItemFrame;
    }
    
    public void setEntityRepresentation(final Entity entity) {
        if (!this.isEmpty()) {
            this.entityRepresentation = entity;
        }
    }
    
    public ItemFrame getFrame() {
        return (this.entityRepresentation instanceof ItemFrame) ? ((ItemFrame)this.getEntityRepresentation()) : null;
    }
    
    public Entity getEntityRepresentation() {
        return this.isEmpty() ? null : this.entityRepresentation;
    }
    
    public void forEachModifier(final EquipmentSlotGroup slot, final TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> action) {
        final ItemAttributeModifiers itemAttributeModifiers = this.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        itemAttributeModifiers.forEach(slot, action);
        EnchantmentHelper.forEachModifier(this, slot, (holder, attributeModifier) -> action.accept(holder, attributeModifier, ItemAttributeModifiers.Display.attributeModifiers()));
    }
    
    public void forEachModifier(final EquipmentSlot slot, final BiConsumer<Holder<Attribute>, AttributeModifier> action) {
        final ItemAttributeModifiers itemAttributeModifiers = this.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        itemAttributeModifiers.forEach(slot, action);
        EnchantmentHelper.forEachModifier(this, slot, action);
    }
    
    @Deprecated
    public void setItem(final Item item) {
        this.bukkitStack = null;
        this.item = item;
        final DataComponentPatch patch = this.getComponentsPatch();
        this.components = new PatchedDataComponentMap(this.item.components());
        this.applyComponents(patch);
    }
    
    public Component getDisplayName() {
        final MutableComponent mutableComponent = Component.empty().append(this.getHoverName());
        if (this.has(DataComponents.CUSTOM_NAME)) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }
        final MutableComponent mutableComponent2 = ComponentUtils.wrapInSquareBrackets(mutableComponent);
        if (!this.isEmpty()) {
            mutableComponent2.withStyle(this.getRarity().color()).withStyle(style -> style.withHoverEvent(new HoverEvent.ShowItem(this)));
        }
        return mutableComponent2;
    }
    
    public SwingAnimation getSwingAnimation() {
        return this.getOrDefault(DataComponents.SWING_ANIMATION, SwingAnimation.DEFAULT);
    }
    
    public boolean canPlaceOnBlockInAdventureMode(final BlockInWorld block) {
        final AdventureModePredicate adventureModePredicate = this.get((DataComponentType<? extends AdventureModePredicate>)DataComponents.CAN_PLACE_ON);
        return adventureModePredicate != null && adventureModePredicate.test(block);
    }
    
    public boolean canBreakBlockInAdventureMode(final BlockInWorld block) {
        final AdventureModePredicate adventureModePredicate = this.get((DataComponentType<? extends AdventureModePredicate>)DataComponents.CAN_BREAK);
        return adventureModePredicate != null && adventureModePredicate.test(block);
    }
    
    public int getPopTime() {
        return this.popTime;
    }
    
    public void setPopTime(final int popTime) {
        this.popTime = popTime;
    }
    
    public int getCount() {
        return this.isEmpty() ? 0 : this.count;
    }
    
    public void setCount(final int count) {
        if (count != this.count) {
            final ChangeSubscriber<ItemStack> subscriber = this.subscriber;
            if (subscriber instanceof CountChangeSubscriber) {
                final CountChangeSubscriber<ItemStack> countChangeSubscriber = (CountChangeSubscriber<ItemStack>)subscriber;
                countChangeSubscriber.notifyCount(this, this.subscriberData, count);
            }
            if (count == 0) {
                this.components.unsubscribe(this);
                if (this.subscriber != null) {
                    this.subscriber.forceUnsubscribe(this, this.subscriberData);
                    this.subscriber = null;
                    this.subscriberData = 0;
                }
            }
        }
        this.count = count;
    }
    
    @Override
    public void subscribe(final ChangeSubscriber<ItemStack> subscriber, final int subscriberData) {
        if (this.isEmpty()) {
            throw new IllegalStateException("Cannot subscribe to an empty ItemStack!");
        }
        if (this.subscriber == null) {
            this.startTrackingChanges();
        }
        this.subscriber = ChangeSubscriber.combine(this.subscriber, this.subscriberData, subscriber, subscriberData);
        if (this.subscriber instanceof Multi) {
            this.subscriberData = 0;
        }
        else {
            this.subscriberData = subscriberData;
        }
    }
    
    @Override
    public int unsubscribe(final ChangeSubscriber<ItemStack> subscriber) {
        if (this.isEmpty()) {
            throw new IllegalStateException("Cannot unsubscribe from an empty ItemStack!");
        }
        final int retval = ChangeSubscriber.dataOf(this.subscriber, subscriber, this.subscriberData);
        this.subscriberData = ChangeSubscriber.dataWithout(this.subscriber, subscriber, this.subscriberData);
        this.subscriber = ChangeSubscriber.without(this.subscriber, subscriber);
        if (this.subscriber == null) {
            this.components.unsubscribe(this);
        }
        return retval;
    }
    
    @Override
    public void unsubscribeWithData(final ChangeSubscriber<ItemStack> subscriber, final int subscriberData) {
        if (this.isEmpty()) {
            throw new IllegalStateException("Cannot unsubscribe from an empty ItemStack!");
        }
        this.subscriberData = ChangeSubscriber.dataWithout(this.subscriber, subscriber, this.subscriberData, subscriberData, true);
        this.subscriber = ChangeSubscriber.without(this.subscriber, subscriber, subscriberData, true);
        if (this.subscriber == null) {
            this.components.unsubscribe(this);
        }
    }
    
    @Override
    public boolean isSubscribedWithData(final ChangeSubscriber<ItemStack> subscriber, final int subscriberData) {
        if (this.isEmpty()) {
            throw new IllegalStateException("Cannot be subscribed to an empty ItemStack!");
        }
        return ChangeSubscriber.containsSubscriber(this.subscriber, this.subscriberData, subscriber, subscriberData);
    }
    
    @Override
    public void forceUnsubscribe(final PatchedDataComponentMap publisher, final int subscriberData) {
        if (publisher != this.components) {
            throw new IllegalStateException("Invalid publisher, expected " + String.valueOf(this.components) + " but got " + String.valueOf(publisher));
        }
        this.subscriber.forceUnsubscribe(this, this.subscriberData);
        this.subscriber = null;
        this.subscriberData = 0;
    }
    
    @Override
    public void notify(final PatchedDataComponentMap publisher, final int subscriberData) {
        if (publisher != this.components) {
            throw new IllegalStateException("Invalid publisher, expected " + String.valueOf(this.components) + " but got " + String.valueOf(publisher));
        }
        if (this.subscriber != null) {
            this.subscriber.notify(this, this.subscriberData);
        }
    }
    
    private void startTrackingChanges() {
        this.components.subscribe(this, 0);
    }
    
    public void limitSize(final int maxSize) {
        if (!this.isEmpty() && this.getCount() > maxSize) {
            this.setCount(maxSize);
        }
    }
    
    public void grow(final int increment) {
        this.setCount(this.getCount() + increment);
    }
    
    public void shrink(final int decrement) {
        this.grow(-decrement);
    }
    
    public void consume(final int amount, final LivingEntity entity) {
        if ((entity == null || !entity.hasInfiniteMaterials()) && this != ItemStack.EMPTY) {
            this.shrink(amount);
        }
    }
    
    public ItemStack consumeAndReturn(final int amount, final LivingEntity entity) {
        final ItemStack itemStack = this.copyWithCount(amount);
        this.consume(amount, entity);
        return itemStack;
    }
    
    public void onUseTick(final Level level, final LivingEntity livingEntity, final int remainingUseDuration) {
        final Consumable consumable = this.get((DataComponentType<? extends Consumable>)DataComponents.CONSUMABLE);
        if (consumable != null && consumable.shouldEmitParticlesAndSounds(remainingUseDuration)) {
            consumable.emitParticlesAndSounds(livingEntity.getRandom(), livingEntity, this, 5);
        }
        final KineticWeapon kineticWeapon = this.get((DataComponentType<? extends KineticWeapon>)DataComponents.KINETIC_WEAPON);
        if (kineticWeapon != null && !level.isClientSide()) {
            kineticWeapon.damageEntities(this, remainingUseDuration, livingEntity, livingEntity.getUsedItemHand().asEquipmentSlot());
        }
        else {
            this.getItem().onUseTick(level, livingEntity, this, remainingUseDuration);
        }
    }
    
    public void onDestroyed(final ItemEntity itemEntity) {
        this.getItem().onDestroyed(itemEntity);
    }
    
    public boolean canBeHurtBy(final DamageSource damageSource) {
        final DamageResistant damageResistant = this.get((DataComponentType<? extends DamageResistant>)DataComponents.DAMAGE_RESISTANT);
        return damageResistant == null || !damageResistant.isResistantTo(damageSource);
    }
    
    public boolean isValidRepairItem(final ItemStack item) {
        final Repairable repairable = this.get((DataComponentType<? extends Repairable>)DataComponents.REPAIRABLE);
        return repairable != null && repairable.isValidRepairItem(item);
    }
    
    public boolean canDestroyBlock(final net.minecraft.world.level.block.state.BlockState state, final Level level, final BlockPos pos, final net.minecraft.world.entity.player.Player player) {
        return this.getItem().canDestroyBlock(this, state, level, pos, player);
    }
    
    public DamageSource getDamageSource(final LivingEntity attacker, final Supplier<DamageSource> fallback) {
        return Optional.ofNullable((Object)this.get((DataComponentType<? extends T>)DataComponents.DAMAGE_TYPE)).flatMap(eitherHolder -> eitherHolder.unwrap(attacker.registryAccess())).map(holder -> new DamageSource(holder, attacker)).or(() -> Optional.ofNullable(this.getItem().getItemDamageSource(attacker))).orElseGet(fallback);
    }
    
    static {
        OP_NBT_WARNING = List.of(Component.translatable("item.op_warning.line1").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), Component.translatable("item.op_warning.line2").withStyle(ChatFormatting.RED), Component.translatable("item.op_warning.line3").withStyle(ChatFormatting.RED));
        UNBREAKABLE_TOOLTIP = Component.translatable("item.unbreakable").withStyle(ChatFormatting.BLUE);
        INTANGIBLE_TOOLTIP = Component.translatable("item.intangible").withStyle(ChatFormatting.GRAY);
        MAP_CODEC = MapCodec.recursive("ItemStack", codec -> RecordCodecBuilder.mapCodec(instance -> instance.group(Item.CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder), ExtraCodecs.intRange(1, 99).fieldOf("count").orElse(1).forGetter(ItemStack::getCount), DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(stack -> stack.components.asPatch())).apply(instance, ItemStack::new)));
        final MapCodec<ItemStack> map_CODEC = ItemStack.MAP_CODEC;
        Objects.requireNonNull(map_CODEC);
        CODEC = Codec.lazyInitialized((Supplier<Codec<ItemStack>>)map_CODEC::codec);
        SINGLE_ITEM_CODEC = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(Item.CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder), DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(stack -> stack.components.asPatch())).apply(instance, (item, components) -> new ItemStack(item, 1, components))));
        STRICT_CODEC = ItemStack.CODEC.validate(ItemStack::validateStrict);
        STRICT_SINGLE_ITEM_CODEC = ItemStack.SINGLE_ITEM_CODEC.validate(ItemStack::validateStrict);
        OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(ItemStack.CODEC).xmap(optional -> optional.orElse(ItemStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
        SIMPLE_ITEM_CODEC = Item.CODEC.xmap((Function<? super Holder<Item>, ? extends ItemStack>)ItemStack::new, (Function<? super ItemStack, ? extends Holder<Item>>)ItemStack::getItemHolder);
        OPTIONAL_STREAM_CODEC = createOptionalStreamCodec(DataComponentPatch.STREAM_CODEC);
        OPTIONAL_UNTRUSTED_STREAM_CODEC = createOptionalStreamCodec(DataComponentPatch.DELIMITED_STREAM_CODEC);
        STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() {
            @Override
            public ItemStack decode(final RegistryFriendlyByteBuf buffer) {
                final ItemStack itemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
                if (itemStack.isEmpty()) {
                    throw new DecoderException("Empty ItemStack not allowed");
                }
                return itemStack;
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final ItemStack value) {
                if (value.isEmpty()) {
                    throw new EncoderException("Empty ItemStack not allowed");
                }
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, value);
            }
        };
        OPTIONAL_LIST_STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, ItemStack, List<ItemStack>>)ByteBufCodecs.collection((IntFunction<O>)NonNullList::createWithCapacity));
        LOGGER = LogUtils.getLogger();
        EMPTY = new ItemStack() {
            @Override
            public boolean isEmpty() {
                return true;
            }
            
            @Override
            public int getCount() {
                return 0;
            }
            
            @Override
            public Item getItem() {
                return Items.AIR;
            }
            
            @Override
            public DataComponentMap getComponents() {
                return DataComponentMap.EMPTY;
            }
            
            @Override
            public DataComponentMap getPrototype() {
                return DataComponentMap.EMPTY;
            }
            
            @Override
            public DataComponentPatch getComponentsPatch() {
                return DataComponentPatch.EMPTY;
            }
            
            @Override
            public <T> T getOrDefault(final DataComponentType<? extends T> component, final T defaultValue) {
                return defaultValue;
            }
            
            @Override
            public boolean hasNonDefault(final DataComponentType<?> component) {
                return false;
            }
            
            @Override
            public int getMaxStackSize() {
                return 1;
            }
            
            @Override
            public boolean isStackable() {
                return false;
            }
            
            @Override
            public int getMaxDamage() {
                return 0;
            }
        };
        DISABLED_ITEM_TOOLTIP = Component.translatable("item.disabled").withStyle(ChatFormatting.RED);
    }
}
