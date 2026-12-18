// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.Difficulty;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.Util;
import java.util.Objects;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.item.component.ProvidesTrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.HolderGetter;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.resources.DependantName;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.DataResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.network.chat.CommonComponents;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.Tool;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import java.util.Map;
import org.slf4j.Logger;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.flag.FeatureElement;

public class Item implements FeatureElement, ItemLike
{
    public static final Codec<Holder<Item>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Item>> STREAM_CODEC;
    private static final Logger LOGGER;
    public static final Map<Block, Item> BY_BLOCK;
    public static final Identifier BASE_ATTACK_DAMAGE_ID;
    public static final Identifier BASE_ATTACK_SPEED_ID;
    public static final int DEFAULT_MAX_STACK_SIZE = 64;
    public static final int ABSOLUTE_MAX_STACK_SIZE = 99;
    public static final int MAX_BAR_WIDTH = 13;
    protected static final int APPROXIMATELY_INFINITE_USE_DURATION = 72000;
    private final Holder.Reference<Item> builtInRegistryHolder;
    private final DataComponentMap components;
    private final Item craftingRemainingItem;
    protected final String descriptionId;
    private final FeatureFlagSet requiredFeatures;
    
    public static int getId(final Item item) {
        return (item == null) ? 0 : BuiltInRegistries.ITEM.getId(item);
    }
    
    public static Item byId(final int id) {
        return BuiltInRegistries.ITEM.byId(id);
    }
    
    @Deprecated
    public static Item byBlock(final Block block) {
        return Item.BY_BLOCK.getOrDefault(block, Items.AIR);
    }
    
    public Item(final Properties properties) {
        this.builtInRegistryHolder = BuiltInRegistries.ITEM.createIntrusiveHolder(this);
        this.descriptionId = properties.effectiveDescriptionId();
        this.components = properties.buildAndValidateComponents(Component.translatable(this.descriptionId), properties.effectiveModel());
        this.craftingRemainingItem = properties.craftingRemainingItem;
        this.requiredFeatures = properties.requiredFeatures;
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            final String simpleName = this.getClass().getSimpleName();
            if (!simpleName.endsWith("Item")) {
                Item.LOGGER.error("Item classes should end with Item and {} doesn't.", simpleName);
            }
        }
    }
    
    @Deprecated
    public Holder.Reference<Item> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }
    
    public void modifyComponentsSentToClient(final PatchedDataComponentMap components) {
    }
    
    public DataComponentMap components() {
        return this.components;
    }
    
    public int getDefaultMaxStackSize() {
        return this.components.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
    }
    
    public void onUseTick(final Level level, final LivingEntity livingEntity, final ItemStack stack, final int remainingUseDuration) {
    }
    
    public void onDestroyed(final ItemEntity itemEntity) {
    }
    
    public boolean canDestroyBlock(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final LivingEntity entity) {
        final Tool tool = stack.get((DataComponentType<? extends Tool>)DataComponents.TOOL);
        if (tool != null && !tool.canDestroyBlocksInCreative() && entity instanceof Player) {
            final Player player = (Player)entity;
            if (player.getAbilities().instabuild) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public Item asItem() {
        return this;
    }
    
    public InteractionResult useOn(final UseOnContext context) {
        return InteractionResult.PASS;
    }
    
    public float getDestroySpeed(final ItemStack stack, final BlockState state) {
        final Tool tool = stack.get((DataComponentType<? extends Tool>)DataComponents.TOOL);
        return (tool != null) ? tool.getMiningSpeed(state) : 1.0f;
    }
    
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final Consumable consumable = itemInHand.get((DataComponentType<? extends Consumable>)DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.startConsuming(player, itemInHand, hand);
        }
        final Equippable equippable = itemInHand.get((DataComponentType<? extends Equippable>)DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.swappable()) {
            return equippable.swapWithEquipmentSlot(itemInHand, player);
        }
        if (itemInHand.has(DataComponents.BLOCKS_ATTACKS)) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        final KineticWeapon kineticWeapon = itemInHand.get((DataComponentType<? extends KineticWeapon>)DataComponents.KINETIC_WEAPON);
        if (kineticWeapon != null) {
            player.startUsingItem(hand);
            kineticWeapon.makeSound(player);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
    
    public ItemStack finishUsingItem(final ItemStack stack, final Level level, final LivingEntity livingEntity) {
        final Consumable consumable = stack.get((DataComponentType<? extends Consumable>)DataComponents.CONSUMABLE);
        return (consumable != null) ? consumable.onConsume(level, livingEntity, stack) : stack;
    }
    
    public boolean isBarVisible(final ItemStack stack) {
        return stack.isDamaged();
    }
    
    public int getBarWidth(final ItemStack stack) {
        return Mth.clamp(Math.round(13.0f - stack.getDamageValue() * 13.0f / stack.getMaxDamage()), 0, 13);
    }
    
    public int getBarColor(final ItemStack stack) {
        final int maxDamage = stack.getMaxDamage();
        final float max = Math.max(0.0f, (maxDamage - (float)stack.getDamageValue()) / maxDamage);
        return Mth.hsvToRgb(max / 3.0f, 1.0f, 1.0f);
    }
    
    public boolean overrideStackedOnOther(final ItemStack stack, final Slot slot, final ClickAction action, final Player player) {
        return false;
    }
    
    public boolean overrideOtherStackedOnMe(final ItemStack stack, final ItemStack other, final Slot slot, final ClickAction action, final Player player, final SlotAccess access) {
        return false;
    }
    
    public float getAttackDamageBonus(final Entity target, final float damageAmount, final DamageSource damageSource) {
        return 0.0f;
    }
    
    @Deprecated
    public DamageSource getItemDamageSource(final LivingEntity entity) {
        return null;
    }
    
    public void hurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    }
    
    public void postHurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    }
    
    public boolean mineBlock(final ItemStack stack, final Level level, final BlockState state, final BlockPos pos, final LivingEntity miningEntity) {
        final Tool tool = stack.get((DataComponentType<? extends Tool>)DataComponents.TOOL);
        if (tool == null) {
            return false;
        }
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0f && tool.damagePerBlock() > 0) {
            stack.hurtAndBreak(tool.damagePerBlock(), miningEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }
    
    public boolean isCorrectToolForDrops(final ItemStack stack, final BlockState state) {
        final Tool tool = stack.get((DataComponentType<? extends Tool>)DataComponents.TOOL);
        return tool != null && tool.isCorrectForDrops(state);
    }
    
    public InteractionResult interactLivingEntity(final ItemStack stack, final Player player, final LivingEntity interactionTarget, final InteractionHand usedHand) {
        return InteractionResult.PASS;
    }
    
    @Override
    public String toString() {
        return BuiltInRegistries.ITEM.wrapAsHolder(this).getRegisteredName();
    }
    
    public final ItemStack getCraftingRemainder() {
        return (this.craftingRemainingItem == null) ? ItemStack.EMPTY : new ItemStack(this.craftingRemainingItem);
    }
    
    public void inventoryTick(final ItemStack stack, final ServerLevel level, final Entity entity, final EquipmentSlot slot) {
    }
    
    public void onCraftedBy(final ItemStack stack, final Player player) {
        this.onCraftedPostProcess(stack, player.level());
    }
    
    public void onCraftedPostProcess(final ItemStack stack, final Level level) {
    }
    
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        final Consumable consumable = stack.get((DataComponentType<? extends Consumable>)DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.animation();
        }
        if (stack.has(DataComponents.BLOCKS_ATTACKS)) {
            return ItemUseAnimation.BLOCK;
        }
        return stack.has(DataComponents.KINETIC_WEAPON) ? ItemUseAnimation.SPEAR : ItemUseAnimation.NONE;
    }
    
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        final Consumable consumable = stack.get((DataComponentType<? extends Consumable>)DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.consumeTicks();
        }
        return (!stack.has(DataComponents.BLOCKS_ATTACKS) && !stack.has(DataComponents.KINETIC_WEAPON)) ? 0 : 72000;
    }
    
    public boolean releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int timeLeft) {
        return false;
    }
    
    @Deprecated
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final TooltipDisplay tooltipDisplay, final Consumer<Component> tooltipAdder, final TooltipFlag flag) {
    }
    
    public Optional<TooltipComponent> getTooltipImage(final ItemStack stack) {
        return Optional.empty();
    }
    
    @VisibleForTesting
    public final String getDescriptionId() {
        return this.descriptionId;
    }
    
    public final Component getName() {
        return this.components.getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
    }
    
    public Component getName(final ItemStack stack) {
        return stack.getComponents().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
    }
    
    public boolean isFoil(final ItemStack stack) {
        return stack.isEnchanted();
    }
    
    protected static BlockHitResult getPlayerPOVHitResult(final Level level, final Player player, final ClipContext.Fluid fluidMode) {
        final Vec3 eyePosition = player.getEyePosition();
        final Vec3 vec3 = eyePosition.add(player.calculateViewVector(player.getXRot(), player.getYRot()).scale(player.blockInteractionRange()));
        return level.clip(new ClipContext(eyePosition, vec3, ClipContext.Block.OUTLINE, fluidMode, player));
    }
    
    public boolean useOnRelease(final ItemStack stack) {
        return false;
    }
    
    public ItemStack getDefaultInstance() {
        return new ItemStack(this);
    }
    
    public boolean canFitInsideContainerItems() {
        return true;
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }
    
    public boolean shouldPrintOpWarning(final ItemStack stack, final Player player) {
        return false;
    }
    
    static {
        CODEC = BuiltInRegistries.ITEM.holderByNameCodec().validate(holder -> holder.is(Items.AIR.builtInRegistryHolder()) ? DataResult.error(() -> "Item must not be minecraft:air") : DataResult.success(holder));
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Item>>)Registries.ITEM);
        LOGGER = LogUtils.getLogger();
        BY_BLOCK = Maps.newHashMap();
        BASE_ATTACK_DAMAGE_ID = Identifier.withDefaultNamespace("base_attack_damage");
        BASE_ATTACK_SPEED_ID = Identifier.withDefaultNamespace("base_attack_speed");
    }
    
    public static class Properties
    {
        private static final DependantName<Item, String> BLOCK_DESCRIPTION_ID;
        private static final DependantName<Item, String> ITEM_DESCRIPTION_ID;
        private final DataComponentMap.Builder components;
        Item craftingRemainingItem;
        FeatureFlagSet requiredFeatures;
        private ResourceKey<Item> id;
        private DependantName<Item, String> descriptionId;
        private final DependantName<Item, Identifier> model;
        
        public Properties() {
            this.components = DataComponentMap.builder().addAll(DataComponents.COMMON_ITEM_COMPONENTS);
            this.requiredFeatures = FeatureFlags.VANILLA_SET;
            this.descriptionId = Properties.ITEM_DESCRIPTION_ID;
            this.model = ResourceKey::identifier;
        }
        
        public Properties food(final FoodProperties food) {
            return this.food(food, Consumables.DEFAULT_FOOD);
        }
        
        public Properties food(final FoodProperties food, final Consumable consumable) {
            return this.component(DataComponents.FOOD, food).component(DataComponents.CONSUMABLE, consumable);
        }
        
        public Properties usingConvertsTo(final Item usingConvertsTo) {
            return this.component(DataComponents.USE_REMAINDER, new UseRemainder(new ItemStack(usingConvertsTo)));
        }
        
        public Properties useCooldown(final float useCooldown) {
            return this.component(DataComponents.USE_COOLDOWN, new UseCooldown(useCooldown));
        }
        
        public Properties stacksTo(final int maxStackSize) {
            return this.component(DataComponents.MAX_STACK_SIZE, maxStackSize);
        }
        
        public Properties durability(final int maxDamage) {
            this.component(DataComponents.MAX_DAMAGE, maxDamage);
            this.component(DataComponents.MAX_STACK_SIZE, 1);
            this.component(DataComponents.DAMAGE, 0);
            return this;
        }
        
        public Properties craftRemainder(final Item craftingRemainingItem) {
            this.craftingRemainingItem = craftingRemainingItem;
            return this;
        }
        
        public Properties rarity(final Rarity rarity) {
            return this.component(DataComponents.RARITY, rarity);
        }
        
        public Properties fireResistant() {
            return this.component(DataComponents.DAMAGE_RESISTANT, new DamageResistant(DamageTypeTags.IS_FIRE));
        }
        
        public Properties jukeboxPlayable(final ResourceKey<JukeboxSong> song) {
            return this.component(DataComponents.JUKEBOX_PLAYABLE, new JukeboxPlayable(new EitherHolder<JukeboxSong>(song)));
        }
        
        public Properties enchantable(final int enchantmentValue) {
            return this.component(DataComponents.ENCHANTABLE, new Enchantable(enchantmentValue));
        }
        
        public Properties repairable(final Item repairItem) {
            return this.component(DataComponents.REPAIRABLE, new Repairable((HolderSet<Item>)HolderSet.direct(repairItem.builtInRegistryHolder())));
        }
        
        public Properties repairable(final TagKey<Item> repairItems) {
            final HolderGetter<Item> holderGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ITEM);
            return this.component(DataComponents.REPAIRABLE, new Repairable(holderGetter.getOrThrow(repairItems)));
        }
        
        public Properties equippable(final EquipmentSlot slot) {
            return this.component(DataComponents.EQUIPPABLE, Equippable.builder(slot).build());
        }
        
        public Properties equippableUnswappable(final EquipmentSlot slot) {
            return this.component(DataComponents.EQUIPPABLE, Equippable.builder(slot).setSwappable(false).build());
        }
        
        public Properties tool(final ToolMaterial material, final TagKey<Block> mineableBlocks, final float attackDamage, final float attackSpeed, final float disableBlockingForSeconds) {
            return material.applyToolProperties(this, mineableBlocks, attackDamage, attackSpeed, disableBlockingForSeconds);
        }
        
        public Properties pickaxe(final ToolMaterial material, final float attackDamage, final float attackSpeed) {
            return this.tool(material, BlockTags.MINEABLE_WITH_PICKAXE, attackDamage, attackSpeed, 0.0f);
        }
        
        public Properties axe(final ToolMaterial material, final float attackDamage, final float attackSpeed) {
            return this.tool(material, BlockTags.MINEABLE_WITH_AXE, attackDamage, attackSpeed, 5.0f);
        }
        
        public Properties hoe(final ToolMaterial material, final float attackDamage, final float attackSpeed) {
            return this.tool(material, BlockTags.MINEABLE_WITH_HOE, attackDamage, attackSpeed, 0.0f);
        }
        
        public Properties shovel(final ToolMaterial material, final float attackDamage, final float attackSpeed) {
            return this.tool(material, BlockTags.MINEABLE_WITH_SHOVEL, attackDamage, attackSpeed, 0.0f);
        }
        
        public Properties sword(final ToolMaterial material, final float attackDamage, final float attackSpeed) {
            return material.applySwordProperties(this, attackDamage, attackSpeed);
        }
        
        public Properties spear(final ToolMaterial material, final float swingDurationSeconds, final float damageMultiplier, final float delaySeconds, final float dismountMaxDurationSeconds, final float dismountMinSpeed, final float knockbackMaxDurationSeconds, final float knockbackMinSpeed, final float damageMaxDurationSeconds, final float damageMinRelativeSpeed) {
            return this.durability(material.durability()).repairable(material.repairItems()).enchantable(material.enchantmentValue()).component(DataComponents.DAMAGE_TYPE, new EitherHolder<DamageType>(DamageTypes.SPEAR)).component(DataComponents.KINETIC_WEAPON, new KineticWeapon(10, (int)(delaySeconds * 20.0f), KineticWeapon.Condition.ofAttackerSpeed((int)(dismountMaxDurationSeconds * 20.0f), dismountMinSpeed), KineticWeapon.Condition.ofAttackerSpeed((int)(knockbackMaxDurationSeconds * 20.0f), knockbackMinSpeed), KineticWeapon.Condition.ofRelativeSpeed((int)(damageMaxDurationSeconds * 20.0f), damageMinRelativeSpeed), 0.38f, damageMultiplier, Optional.of((material == ToolMaterial.WOOD) ? SoundEvents.SPEAR_WOOD_USE : SoundEvents.SPEAR_USE), Optional.of((material == ToolMaterial.WOOD) ? SoundEvents.SPEAR_WOOD_HIT : SoundEvents.SPEAR_HIT))).component(DataComponents.PIERCING_WEAPON, new PiercingWeapon(true, false, Optional.of((material == ToolMaterial.WOOD) ? SoundEvents.SPEAR_WOOD_ATTACK : SoundEvents.SPEAR_ATTACK), Optional.of((material == ToolMaterial.WOOD) ? SoundEvents.SPEAR_WOOD_HIT : SoundEvents.SPEAR_HIT))).component(DataComponents.ATTACK_RANGE, new AttackRange(2.0f, 4.5f, 2.0f, 6.5f, 0.125f, 0.5f)).component(DataComponents.MINIMUM_ATTACK_CHARGE, 1.0f).component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, (int)(swingDurationSeconds * 20.0f))).attributes(ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 0.0f + material.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, 1.0f / swingDurationSeconds - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()).component(DataComponents.USE_EFFECTS, new UseEffects(true, false, 1.0f)).component(DataComponents.WEAPON, new Weapon(1));
        }
        
        public Properties spawnEgg(final EntityType<?> type) {
            return this.component(DataComponents.ENTITY_DATA, TypedEntityData.of(type, new CompoundTag()));
        }
        
        public Properties humanoidArmor(final ArmorMaterial material, final ArmorType type) {
            return this.durability(type.getDurability(material.durability())).attributes(material.createAttributes(type)).enchantable(material.enchantmentValue()).component(DataComponents.EQUIPPABLE, Equippable.builder(type.getSlot()).setEquipSound(material.equipSound()).setAsset(material.assetId()).build()).repairable(material.repairIngredient());
        }
        
        public Properties wolfArmor(final ArmorMaterial material) {
            return this.durability(ArmorType.BODY.getDurability(material.durability())).attributes(material.createAttributes(ArmorType.BODY)).repairable(material.repairIngredient()).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.BODY).setEquipSound(material.equipSound()).setAsset(material.assetId()).setAllowedEntities((HolderSet<EntityType<?>>)HolderSet.direct(EntityType.WOLF.builtInRegistryHolder())).setCanBeSheared(true).setShearingSound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARMOR_UNEQUIP_WOLF)).build()).component(DataComponents.BREAK_SOUND, SoundEvents.WOLF_ARMOR_BREAK).stacksTo(1);
        }
        
        public Properties horseArmor(final ArmorMaterial material) {
            final HolderGetter<EntityType<?>> holderGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ENTITY_TYPE);
            return this.attributes(material.createAttributes(ArmorType.BODY)).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.HORSE_ARMOR).setAsset(material.assetId()).setAllowedEntities(holderGetter.getOrThrow(EntityTypeTags.CAN_WEAR_HORSE_ARMOR)).setDamageOnHurt(false).setCanBeSheared(true).setShearingSound(SoundEvents.HORSE_ARMOR_UNEQUIP).build()).stacksTo(1);
        }
        
        public Properties nautilusArmor(final ArmorMaterial material) {
            final HolderGetter<EntityType<?>> holderGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ENTITY_TYPE);
            return this.attributes(material.createAttributes(ArmorType.BODY)).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.ARMOR_EQUIP_NAUTILUS).setAsset(material.assetId()).setAllowedEntities(holderGetter.getOrThrow(EntityTypeTags.CAN_WEAR_NAUTILUS_ARMOR)).setDamageOnHurt(false).setEquipOnInteract(true).setCanBeSheared(true).setShearingSound(SoundEvents.ARMOR_UNEQUIP_NAUTILUS).build()).stacksTo(1);
        }
        
        public Properties trimMaterial(final ResourceKey<TrimMaterial> trimMaterial) {
            return this.component(DataComponents.PROVIDES_TRIM_MATERIAL, new ProvidesTrimMaterial(trimMaterial));
        }
        
        public Properties requiredFeatures(final FeatureFlag... requiredFeatures) {
            this.requiredFeatures = FeatureFlags.REGISTRY.subset(requiredFeatures);
            return this;
        }
        
        public Properties setId(final ResourceKey<Item> id) {
            this.id = id;
            return this;
        }
        
        public Properties overrideDescription(final String description) {
            this.descriptionId = DependantName.fixed(description);
            return this;
        }
        
        public Properties useBlockDescriptionPrefix() {
            this.descriptionId = Properties.BLOCK_DESCRIPTION_ID;
            return this;
        }
        
        public Properties useItemDescriptionPrefix() {
            this.descriptionId = Properties.ITEM_DESCRIPTION_ID;
            return this;
        }
        
        protected String effectiveDescriptionId() {
            return this.descriptionId.get(Objects.requireNonNull(this.id, "Item id not set"));
        }
        
        public Identifier effectiveModel() {
            return this.model.get(Objects.requireNonNull(this.id, "Item id not set"));
        }
        
        public <T> Properties component(final DataComponentType<T> component, final T value) {
            this.components.set(component, value);
            return this;
        }
        
        public Properties attributes(final ItemAttributeModifiers attributes) {
            return this.component(DataComponents.ATTRIBUTE_MODIFIERS, attributes);
        }
        
        DataComponentMap buildAndValidateComponents(final Component itemName, final Identifier itemModel) {
            final DataComponentMap dataComponentMap = this.components.set(DataComponents.ITEM_NAME, itemName).set(DataComponents.ITEM_MODEL, itemModel).build();
            if (dataComponentMap.has(DataComponents.DAMAGE) && dataComponentMap.getOrDefault(DataComponents.MAX_STACK_SIZE, 1) > 1) {
                throw new IllegalStateException("Item cannot have both durability and be stackable");
            }
            return dataComponentMap;
        }
        
        static {
            BLOCK_DESCRIPTION_ID = (key -> Util.makeDescriptionId("block", key.identifier()));
            ITEM_DESCRIPTION_ID = (key -> Util.makeDescriptionId("item", key.identifier()));
        }
    }
    
    public interface TooltipContext
    {
        public static final TooltipContext EMPTY = new TooltipContext() {
            @Override
            public HolderLookup.Provider registries() {
                return null;
            }
            
            @Override
            public float tickRate() {
                return 20.0f;
            }
            
            @Override
            public MapItemSavedData mapData(final MapId mapId) {
                return null;
            }
            
            @Override
            public boolean isPeaceful() {
                return false;
            }
        };
        
        HolderLookup.Provider registries();
        
        float tickRate();
        
        MapItemSavedData mapData(final MapId p0);
        
        boolean isPeaceful();
        
        default TooltipContext of(final Level level) {
            return (level == null) ? TooltipContext.EMPTY : new TooltipContext() {
                @Override
                public HolderLookup.Provider registries() {
                    return level.registryAccess();
                }
                
                @Override
                public float tickRate() {
                    return level.tickRateManager().tickrate();
                }
                
                @Override
                public MapItemSavedData mapData(final MapId mapId) {
                    return level.getMapData(mapId);
                }
                
                @Override
                public boolean isPeaceful() {
                    return level.getDifficulty() == Difficulty.PEACEFUL;
                }
            };
        }
        
        default TooltipContext of(final HolderLookup.Provider registries) {
            return new TooltipContext() {
                @Override
                public HolderLookup.Provider registries() {
                    return registries;
                }
                
                @Override
                public float tickRate() {
                    return 20.0f;
                }
                
                @Override
                public MapItemSavedData mapData(final MapId mapId) {
                    return null;
                }
                
                @Override
                public boolean isPeaceful() {
                    return false;
                }
            };
        }
    }
}
