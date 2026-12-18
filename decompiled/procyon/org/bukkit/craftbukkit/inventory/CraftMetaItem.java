// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.craftbukkit.tag.CraftTag;
import java.util.Comparator;
import java.util.TreeMap;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import io.papermc.paper.persistence.PersistentDataContainerView;
import com.destroystokyo.paper.NamespacedTag;
import com.destroystokyo.paper.Namespaced;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.core.HolderSet;
import java.util.stream.Stream;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import java.util.LinkedHashMap;
import net.minecraft.core.component.DataComponents;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.util.Objects;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.craftbukkit.inventory.tags.DeprecatedCustomTagContainer;
import org.bukkit.inventory.meta.tags.CustomItemTagContainer;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import java.util.StringJoiner;
import com.google.common.collect.ImmutableList;
import javax.annotation.Nonnull;
import com.google.common.collect.SetMultimap;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.JukeboxSongs;
import java.util.Collections;
import org.bukkit.craftbukkit.tag.CraftDamageTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.block.data.BlockData;
import com.google.common.collect.Lists;
import java.util.EnumSet;
import com.google.common.collect.ImmutableMap;
import java.util.SortedMap;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.base.Preconditions;
import net.md_5.bungee.api.chat.BaseComponent;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.Material;
import org.bukkit.craftbukkit.Overridden;
import com.google.common.base.Strings;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.Locale;
import java.util.function.Function;
import org.bukkit.craftbukkit.attribute.CraftAttributeMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import org.bukkit.craftbukkit.CraftRegistry;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import org.bukkit.inventory.meta.components.JukeboxPlayableComponent;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.inventory.meta.components.UseCooldownComponent;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.util.CraftNBTTagConfigSerializer;
import java.util.HashMap;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import net.minecraft.world.entity.EquipmentSlotGroup;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.attribute.CraftAttribute;
import org.bukkit.craftbukkit.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import net.minecraft.core.Holder;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.nbt.Tag;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import java.util.SequencedSet;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import com.google.common.collect.LinkedHashMultimap;
import org.bukkit.enchantments.Enchantment;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import com.google.common.collect.Sets;
import org.jetbrains.annotations.VisibleForTesting;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.bukkit.inventory.ItemFlag;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.advancements.criterion.BlockPredicate;
import org.bukkit.craftbukkit.inventory.components.CraftJukeboxComponent;
import org.bukkit.craftbukkit.inventory.components.CraftEquippableComponent;
import org.bukkit.craftbukkit.inventory.components.CraftToolComponent;
import org.bukkit.craftbukkit.inventory.components.CraftFoodComponent;
import org.bukkit.craftbukkit.inventory.components.CraftUseCooldownComponent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemRarity;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.tags.TagKey;
import org.bukkit.NamespacedKey;
import javax.annotation.Nullable;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import com.google.common.collect.Multimap;
import java.util.Map;
import org.bukkit.craftbukkit.inventory.components.CraftCustomModelDataComponent;
import java.util.List;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.util.Unit;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.BlockDataMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaItem implements ItemMeta, Damageable, Repairable, BlockDataMeta
{
    static final Logger LOGGER;
    static final ItemMetaKeyType<Component> NAME;
    static final ItemMetaKeyType<Component> ITEM_NAME;
    static final ItemMetaKeyType<ItemLore> LORE;
    static final ItemMetaKeyType<CustomModelData> CUSTOM_MODEL_DATA;
    static final ItemMetaKeyType<Enchantable> ENCHANTABLE;
    static final ItemMetaKeyType<ItemEnchantments> ENCHANTMENTS;
    static final ItemMetaKeyType<Integer> REPAIR;
    static final ItemMetaKeyType<ItemAttributeModifiers> ATTRIBUTES;
    static final ItemMetaKey ATTRIBUTES_IDENTIFIER;
    static final ItemMetaKey ATTRIBUTES_SLOT;
    static final ItemMetaKey HIDEFLAGS;
    static final ItemMetaKeyType<TooltipDisplay> TOOLTIP_DISPLAY;
    static final ItemMetaKeyType<Identifier> TOOLTIP_STYLE;
    static final ItemMetaKeyType<Identifier> ITEM_MODEL;
    static final ItemMetaKeyType<Unit> UNBREAKABLE;
    static final ItemMetaKeyType<Boolean> ENCHANTMENT_GLINT_OVERRIDE;
    static final ItemMetaKeyType<Unit> GLIDER;
    static final ItemMetaKeyType<DamageResistant> DAMAGE_RESISTANT;
    static final ItemMetaKeyType<Integer> MAX_STACK_SIZE;
    static final ItemMetaKeyType<Rarity> RARITY;
    static final ItemMetaKeyType<UseRemainder> USE_REMAINDER;
    static final ItemMetaKeyType<UseCooldown> USE_COOLDOWN;
    static final ItemMetaKeyType<FoodProperties> FOOD;
    static final ItemMetaKeyType<Tool> TOOL;
    static final ItemMetaKeyType<Equippable> EQUIPPABLE;
    static final ItemMetaKeyType<JukeboxPlayable> JUKEBOX_PLAYABLE;
    static final ItemMetaKeyType<Integer> DAMAGE;
    static final ItemMetaKeyType<Integer> MAX_DAMAGE;
    static final ItemMetaKeyType<BlockItemStateProperties> BLOCK_DATA;
    static final ItemMetaKeyType<AdventureModePredicate> CAN_PLACE_ON;
    static final ItemMetaKeyType<AdventureModePredicate> CAN_BREAK;
    static final ItemMetaKey BUKKIT_CUSTOM_TAG;
    static final ItemMetaKeyType<CustomData> CUSTOM_DATA;
    private Component displayName;
    private Component itemName;
    private List<Component> lore;
    private CraftCustomModelDataComponent customModelData;
    private Integer enchantableValue;
    private Map<String, String> blockData;
    private EnchantmentMap enchantments;
    private Multimap<Attribute, AttributeModifier> attributeModifiers;
    private int repairCost;
    @Nullable
    private TooltipDisplay tooltipDisplay;
    private NamespacedKey tooltipStyle;
    private NamespacedKey itemModel;
    private boolean unbreakable;
    private Boolean enchantmentGlintOverride;
    private boolean glider;
    private TagKey<DamageType> damageResistant;
    private Integer maxStackSize;
    private ItemRarity rarity;
    private ItemStack useRemainder;
    private CraftUseCooldownComponent useCooldown;
    private CraftFoodComponent food;
    private CraftToolComponent tool;
    private CraftEquippableComponent equippable;
    private CraftJukeboxComponent jukebox;
    private Integer damage;
    private Integer maxDamage;
    private List<BlockPredicate> canPlaceOnPredicates;
    private List<BlockPredicate> canBreakPredicates;
    private static final Set<DataComponentType<?>> HIDDEN_COMPONENTS_PREVIOUSLY;
    private static final Map<ItemFlag, Set<DataComponentType<?>>> ITEM_FLAG_EQUIVALENTS;
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    public CompoundTag customTag;
    public DataComponentPatch.Builder unhandledTags;
    public Set<DataComponentType<?>> removedTags;
    private CraftPersistentDataContainer persistentDataContainer;
    private int version;
    @VisibleForTesting
    public static final Map<Class<? extends CraftMetaItem>, Set<DataComponentType<?>>> HANDLED_DCTS_PER_TYPE;
    protected static final Set<DataComponentType<?>> DEFAULT_HANDLED_DCTS;
    
    CraftMetaItem(final CraftMetaItem meta) {
        this.unhandledTags = DataComponentPatch.builder();
        this.removedTags = (Set<DataComponentType<?>>)Sets.newHashSet();
        this.persistentDataContainer = new CraftPersistentDataContainer(CraftMetaItem.DATA_TYPE_REGISTRY);
        this.version = CraftMagicNumbers.INSTANCE.getDataVersion();
        if (meta == null) {
            return;
        }
        this.displayName = meta.displayName;
        this.itemName = meta.itemName;
        if (meta.lore != null) {
            this.lore = new ArrayList<Component>(meta.lore);
        }
        if (meta.hasCustomModelDataComponent()) {
            this.customModelData = new CraftCustomModelDataComponent(meta.customModelData);
        }
        this.enchantableValue = meta.enchantableValue;
        this.blockData = meta.blockData;
        if (meta.enchantments != null) {
            this.enchantments = new EnchantmentMap((Map<Enchantment, Integer>)meta.enchantments);
        }
        if (meta.attributeModifiers != null) {
            this.attributeModifiers = (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create((Multimap<?, ?>)meta.attributeModifiers);
        }
        this.repairCost = meta.repairCost;
        if (meta.tooltipDisplay != null) {
            this.tooltipDisplay = new TooltipDisplay(meta.tooltipDisplay.hideTooltip(), new ReferenceLinkedOpenHashSet<DataComponentType<?>>(meta.tooltipDisplay.hiddenComponents()));
        }
        this.tooltipStyle = meta.tooltipStyle;
        this.itemModel = meta.itemModel;
        this.unbreakable = meta.unbreakable;
        this.enchantmentGlintOverride = meta.enchantmentGlintOverride;
        this.glider = meta.glider;
        this.damageResistant = meta.damageResistant;
        this.maxStackSize = meta.maxStackSize;
        this.rarity = meta.rarity;
        if (meta.hasUseRemainder()) {
            this.useRemainder = meta.useRemainder.clone();
        }
        if (meta.hasUseCooldown()) {
            this.useCooldown = new CraftUseCooldownComponent(meta.useCooldown);
        }
        if (meta.hasFood()) {
            this.food = new CraftFoodComponent(meta.food);
        }
        if (meta.hasTool()) {
            this.tool = new CraftToolComponent(meta.tool);
        }
        if (meta.hasEquippable()) {
            this.equippable = new CraftEquippableComponent(meta.equippable);
        }
        if (meta.hasJukeboxPlayable()) {
            this.jukebox = new CraftJukeboxComponent(meta.jukebox);
        }
        this.damage = meta.damage;
        this.maxDamage = meta.maxDamage;
        this.unhandledTags.copy(meta.unhandledTags.build());
        this.removedTags.addAll(meta.removedTags);
        this.persistentDataContainer.putAll(meta.persistentDataContainer.getTagsCloned());
        this.canPlaceOnPredicates = meta.canPlaceOnPredicates;
        this.canBreakPredicates = meta.canBreakPredicates;
        this.customTag = meta.customTag;
        this.version = meta.version;
    }
    
    CraftMetaItem(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledTags) {
        this.unhandledTags = DataComponentPatch.builder();
        this.removedTags = (Set<DataComponentType<?>>)Sets.newHashSet();
        this.persistentDataContainer = new CraftPersistentDataContainer(CraftMetaItem.DATA_TYPE_REGISTRY);
        this.version = CraftMagicNumbers.INSTANCE.getDataVersion();
        this.updateFromPatch(tag, extraHandledTags);
    }
    
    protected final void updateFromPatch(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledTags) {
        getOrEmpty(tag, CraftMetaItem.NAME).ifPresent(component -> this.displayName = component);
        getOrEmpty(tag, CraftMetaItem.ITEM_NAME).ifPresent(component -> this.itemName = component);
        getOrEmpty(tag, CraftMetaItem.LORE).ifPresent(l -> this.lore = new ArrayList<Component>(l.lines()));
        getOrEmpty(tag, CraftMetaItem.CUSTOM_MODEL_DATA).ifPresent(i -> this.customModelData = new CraftCustomModelDataComponent(i));
        getOrEmpty(tag, CraftMetaItem.ENCHANTABLE).ifPresent(i -> this.enchantableValue = i.value());
        getOrEmpty(tag, CraftMetaItem.BLOCK_DATA).ifPresent(t -> this.blockData = t.properties());
        getOrEmpty(tag, CraftMetaItem.ENCHANTMENTS).ifPresent(en -> this.enchantments = buildEnchantments(en));
        getOrEmpty(tag, CraftMetaItem.ATTRIBUTES).ifPresent(en -> this.attributeModifiers = buildModifiers(en));
        getOrEmpty(tag, CraftMetaItem.REPAIR).ifPresent(i -> this.repairCost = i);
        getOrEmpty(tag, CraftMetaItem.TOOLTIP_DISPLAY).ifPresent(en -> {
            new TooltipDisplay(en.hideTooltip(), new ReferenceLinkedOpenHashSet<DataComponentType<?>>(en.hiddenComponents()));
            final TooltipDisplay tooltipDisplay;
            this.tooltipDisplay = tooltipDisplay;
            return;
        });
        Map.Entry<DataComponentType<?>, Optional<?>> key = null;
        getOrEmpty(tag, CraftMetaItem.TOOLTIP_STYLE).ifPresent(key -> this.tooltipStyle = CraftNamespacedKey.fromMinecraft(key));
        getOrEmpty(tag, CraftMetaItem.ITEM_MODEL).ifPresent(key -> this.itemModel = CraftNamespacedKey.fromMinecraft(key));
        getOrEmpty(tag, CraftMetaItem.UNBREAKABLE).ifPresent(u -> this.unbreakable = true);
        getOrEmpty(tag, CraftMetaItem.ENCHANTMENT_GLINT_OVERRIDE).ifPresent(override -> this.enchantmentGlintOverride = override);
        getOrEmpty(tag, CraftMetaItem.GLIDER).ifPresent(u -> this.glider = true);
        getOrEmpty(tag, CraftMetaItem.DAMAGE_RESISTANT).ifPresent(tags -> this.damageResistant = tags.types());
        getOrEmpty(tag, CraftMetaItem.MAX_STACK_SIZE).ifPresent(i -> this.maxStackSize = i);
        getOrEmpty(tag, CraftMetaItem.RARITY).ifPresent(enumItemRarity -> this.rarity = ItemRarity.valueOf(enumItemRarity.name()));
        getOrEmpty(tag, CraftMetaItem.USE_REMAINDER).ifPresent(remainder -> this.useRemainder = CraftItemStack.asCraftMirror(remainder.convertInto()));
        getOrEmpty(tag, CraftMetaItem.USE_COOLDOWN).ifPresent(cooldown -> this.useCooldown = new CraftUseCooldownComponent(cooldown));
        getOrEmpty(tag, CraftMetaItem.FOOD).ifPresent(foodInfo -> this.food = new CraftFoodComponent(foodInfo));
        getOrEmpty(tag, CraftMetaItem.TOOL).ifPresent(toolInfo -> this.tool = new CraftToolComponent(toolInfo));
        getOrEmpty(tag, CraftMetaItem.EQUIPPABLE).ifPresent(equippableInfo -> this.equippable = new CraftEquippableComponent(equippableInfo));
        getOrEmpty(tag, CraftMetaItem.JUKEBOX_PLAYABLE).ifPresent(jukeboxPlayable -> this.jukebox = new CraftJukeboxComponent(jukeboxPlayable));
        getOrEmpty(tag, CraftMetaItem.DAMAGE).ifPresent(i -> this.damage = i);
        getOrEmpty(tag, CraftMetaItem.MAX_DAMAGE).ifPresent(i -> this.maxDamage = i);
        getOrEmpty(tag, CraftMetaItem.CUSTOM_DATA).ifPresent(customData -> {
            this.customTag = customData.copyTag();
            final CompoundTag customDataTag = this.customTag.getCompoundOrEmpty(CraftMetaItem.BUKKIT_CUSTOM_TAG.NBT);
            if (!customDataTag.isEmpty()) {
                customDataTag.entrySet().iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final Map.Entry<String, Tag> entry = iterator2.next();
                    this.persistentDataContainer.put(entry.getKey(), entry.getValue().copy());
                }
                this.customTag.remove(CraftMetaItem.BUKKIT_CUSTOM_TAG.NBT);
            }
            if (this.customTag.isEmpty()) {
                this.customTag = null;
            }
            return;
        });
        getOrEmpty(tag, CraftMetaItem.CAN_PLACE_ON.TYPE).ifPresent(data -> this.canPlaceOnPredicates = List.copyOf((Collection<? extends BlockPredicate>)data.predicates));
        getOrEmpty(tag, CraftMetaItem.CAN_BREAK).ifPresent(data -> this.canBreakPredicates = List.copyOf((Collection<? extends BlockPredicate>)data.predicates));
        Set<DataComponentType<?>> handledTags = getTopLevelHandledDcts(this.getClass());
        if (extraHandledTags != null) {
            extraHandledTags.addAll(handledTags);
            handledTags = extraHandledTags;
        }
        final Set<Map.Entry<DataComponentType<?>, Optional<?>>> keys = tag.entrySet();
        final Iterator<Map.Entry<DataComponentType<?>, Optional<?>>> iterator = keys.iterator();
        while (iterator.hasNext()) {
            key = iterator.next();
            if (!handledTags.contains(key.getKey())) {
                key.getValue().ifPresent(value -> this.unhandledTags.set(key.getKey(), value));
            }
            if (key.getValue().isEmpty()) {
                this.removedTags.add(key.getKey());
            }
        }
    }
    
    static EnchantmentMap buildEnchantments(final ItemEnchantments tag) {
        final EnchantmentMap enchantments = new EnchantmentMap();
        tag.entrySet().forEach(entry -> {
            final Holder id = (Holder)entry.getKey();
            final int level = entry.getIntValue();
            final Enchantment enchant = CraftEnchantment.minecraftHolderToBukkit(id);
            if (enchant != null) {
                enchantments.put(enchant, level);
            }
            return;
        });
        return enchantments;
    }
    
    static Multimap<Attribute, AttributeModifier> buildModifiers(final ItemAttributeModifiers tag) {
        final Multimap<Attribute, AttributeModifier> modifiers = (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create();
        final List<ItemAttributeModifiers.Entry> mods = tag.modifiers();
        for (int size = mods.size(), i = 0; i < size; ++i) {
            final ItemAttributeModifiers.Entry entry = mods.get(i);
            final net.minecraft.world.entity.ai.attributes.AttributeModifier nmsModifier = entry.modifier();
            AttributeModifier attribMod = CraftAttributeInstance.convert(nmsModifier);
            final Attribute attribute = CraftAttribute.minecraftHolderToBukkit(entry.attribute());
            if (attribute != null) {
                final EquipmentSlotGroup slotName = entry.slot();
                org.bukkit.inventory.EquipmentSlotGroup slot = null;
                try {
                    slot = CraftEquipmentSlot.getSlotGroup(slotName);
                }
                catch (final IllegalArgumentException ex) {}
                if (slot == null) {
                    modifiers.put(attribute, attribMod);
                }
                else {
                    attribMod = new AttributeModifier(attribMod.getKey(), attribMod.getAmount(), attribMod.getOperation(), slot);
                    modifiers.put(attribute, attribMod);
                }
            }
        }
        return modifiers;
    }
    
    CraftMetaItem(final Map<String, Object> map) {
        this.unhandledTags = DataComponentPatch.builder();
        this.removedTags = (Set<DataComponentType<?>>)Sets.newHashSet();
        this.persistentDataContainer = new CraftPersistentDataContainer(CraftMetaItem.DATA_TYPE_REGISTRY);
        this.version = CraftMagicNumbers.INSTANCE.getDataVersion();
        this.displayName = CraftChatMessage.fromJSONOrString(SerializableMeta.getString(map, CraftMetaItem.NAME.BUKKIT, true), true, false);
        this.itemName = CraftChatMessage.fromJSONOrNull(SerializableMeta.getString(map, CraftMetaItem.ITEM_NAME.BUKKIT, true));
        final Iterable<?> lore = SerializableMeta.getObject(Iterable.class, map, CraftMetaItem.LORE.BUKKIT, true);
        if (lore != null) {
            safelyAdd(lore, this.lore = new ArrayList<Component>(), true);
        }
        final Object customModelData = SerializableMeta.getObject(Object.class, map, CraftMetaItem.CUSTOM_MODEL_DATA.BUKKIT, true);
        if (customModelData instanceof final CustomModelDataComponent component) {
            this.setCustomModelDataComponent(component);
        }
        else {
            this.setCustomModelData((Integer)customModelData);
        }
        final Integer enchantmentValue = SerializableMeta.getObject(Integer.class, map, CraftMetaItem.ENCHANTABLE.BUKKIT, true);
        if (enchantmentValue != null) {
            this.setEnchantable(enchantmentValue);
        }
        final Object blockData = SerializableMeta.getObject(Object.class, map, CraftMetaItem.BLOCK_DATA.BUKKIT, true);
        if (blockData != null) {
            final Map<String, String> mapBlockData = new HashMap<String, String>();
            if (blockData instanceof Map) {
                for (final Map.Entry<?, ?> entry : ((Map)blockData).entrySet()) {
                    mapBlockData.put(entry.getKey().toString(), entry.getValue().toString());
                }
            }
            else {
                final CompoundTag blockDataTag = (CompoundTag)CraftNBTTagConfigSerializer.deserialize(blockData);
                for (final String key : blockDataTag.keySet()) {
                    mapBlockData.put(key, blockDataTag.getString(key).orElseThrow());
                }
            }
            this.blockData = mapBlockData;
        }
        this.enchantments = buildEnchantments(map, CraftMetaItem.ENCHANTMENTS);
        this.attributeModifiers = buildModifiers(map, CraftMetaItem.ATTRIBUTES);
        final Integer repairCost = SerializableMeta.getObject(Integer.class, map, CraftMetaItem.REPAIR.BUKKIT, true);
        if (repairCost != null) {
            this.setRepairCost(repairCost);
        }
        final Iterable<?> hideFlags = SerializableMeta.getObject(Iterable.class, map, CraftMetaItem.HIDEFLAGS.BUKKIT, true);
        if (hideFlags != null) {
            for (final Object hideFlagObject : hideFlags) {
                final String hideFlagString = (String)hideFlagObject;
                try {
                    final ItemFlag hideFlatEnum = CraftItemFlag.stringToBukkit(hideFlagString);
                    this.addItemFlags(hideFlatEnum);
                }
                catch (final IllegalArgumentException ex4) {}
            }
        }
        final String tooltipStyle = SerializableMeta.getString(map, CraftMetaItem.TOOLTIP_STYLE.BUKKIT, true);
        if (tooltipStyle != null) {
            this.setTooltipStyle(NamespacedKey.fromString(tooltipStyle));
        }
        final String itemModel = SerializableMeta.getString(map, CraftMetaItem.ITEM_MODEL.BUKKIT, true);
        if (itemModel != null) {
            this.setItemModel(NamespacedKey.fromString(itemModel));
        }
        final Boolean unbreakable = SerializableMeta.getObject(Boolean.class, map, CraftMetaItem.UNBREAKABLE.BUKKIT, true);
        if (unbreakable != null) {
            this.setUnbreakable(unbreakable);
        }
        final Boolean enchantmentGlintOverride = SerializableMeta.getObject(Boolean.class, map, CraftMetaItem.ENCHANTMENT_GLINT_OVERRIDE.BUKKIT, true);
        if (enchantmentGlintOverride != null) {
            this.setEnchantmentGlintOverride(enchantmentGlintOverride);
        }
        final Boolean glider = SerializableMeta.getObject(Boolean.class, map, CraftMetaItem.GLIDER.BUKKIT, true);
        if (glider != null) {
            this.setGlider(glider);
        }
        final String damageResistant = SerializableMeta.getString(map, CraftMetaItem.DAMAGE_RESISTANT.BUKKIT, true);
        if (damageResistant != null) {
            final org.bukkit.Tag<org.bukkit.damage.DamageType> tag = Bukkit.getTag("damage_types", NamespacedKey.fromString(damageResistant), org.bukkit.damage.DamageType.class);
            if (tag != null) {
                this.setDamageResistant(tag);
            }
        }
        final Integer maxStackSize = SerializableMeta.getObject(Integer.class, map, CraftMetaItem.MAX_STACK_SIZE.BUKKIT, true);
        if (maxStackSize != null) {
            this.setMaxStackSize(maxStackSize);
        }
        final String rarity = SerializableMeta.getString(map, CraftMetaItem.RARITY.BUKKIT, true);
        if (rarity != null) {
            this.setRarity(ItemRarity.valueOf(rarity));
        }
        final ItemStack remainder = SerializableMeta.getObject(ItemStack.class, map, CraftMetaItem.USE_REMAINDER.BUKKIT, true);
        if (remainder != null) {
            this.setUseRemainder(remainder);
        }
        final CraftUseCooldownComponent cooldown = SerializableMeta.getObject(CraftUseCooldownComponent.class, map, CraftMetaItem.USE_COOLDOWN.BUKKIT, true);
        if (cooldown != null) {
            this.setUseCooldown(cooldown);
        }
        final CraftFoodComponent food = SerializableMeta.getObject(CraftFoodComponent.class, map, CraftMetaItem.FOOD.BUKKIT, true);
        if (food != null) {
            this.setFood(food);
        }
        final CraftToolComponent tool = SerializableMeta.getObject(CraftToolComponent.class, map, CraftMetaItem.TOOL.BUKKIT, true);
        if (tool != null) {
            this.setTool(tool);
        }
        final CraftEquippableComponent equippable = SerializableMeta.getObject(CraftEquippableComponent.class, map, CraftMetaItem.EQUIPPABLE.BUKKIT, true);
        if (equippable != null) {
            this.setEquippable(equippable);
        }
        final CraftJukeboxComponent jukeboxPlayable = SerializableMeta.getObject(CraftJukeboxComponent.class, map, CraftMetaItem.JUKEBOX_PLAYABLE.BUKKIT, true);
        if (jukeboxPlayable != null) {
            this.setJukeboxPlayable(jukeboxPlayable);
        }
        final Integer damage = SerializableMeta.getObject(Integer.class, map, CraftMetaItem.DAMAGE.BUKKIT, true);
        if (damage != null) {
            this.setDamage(damage);
        }
        final Integer maxDamage = SerializableMeta.getObject(Integer.class, map, CraftMetaItem.MAX_DAMAGE.BUKKIT, true);
        if (maxDamage != null) {
            this.setMaxDamage(maxDamage);
        }
        final String internal = SerializableMeta.getString(map, "internal", true);
        if (internal != null) {
            final ByteArrayInputStream buf = new ByteArrayInputStream(Base64.getDecoder().decode(internal));
            try {
                final CompoundTag internalTag = NbtIo.readCompressed(buf, NbtAccounter.unlimitedHeap());
                this.deserializeInternal(internalTag, map);
            }
            catch (final IOException ex) {
                CraftMetaItem.LOGGER.error("Failed to read internal tag from object", ex);
            }
        }
        final String unhandled = SerializableMeta.getString(map, "unhandled", true);
        if (unhandled != null) {
            final ByteArrayInputStream buf2 = new ByteArrayInputStream(Base64.getDecoder().decode(unhandled));
            try {
                final CompoundTag unhandledTag = NbtIo.readCompressed(buf2, NbtAccounter.unlimitedHeap());
                final DataComponentPatch unhandledPatch = DataComponentPatch.CODEC.parse(CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), unhandledTag).result().get();
                getOrEmpty(unhandledPatch, CraftMetaItem.CAN_PLACE_ON).ifPresent(data -> this.canPlaceOnPredicates = List.copyOf((Collection<? extends BlockPredicate>)data.predicates));
                getOrEmpty(unhandledPatch, CraftMetaItem.CAN_BREAK).ifPresent(data -> this.canBreakPredicates = List.copyOf((Collection<? extends BlockPredicate>)data.predicates));
                this.unhandledTags.copy(unhandledPatch.forget(type -> type == CraftMetaItem.CAN_PLACE_ON.TYPE || type == CraftMetaItem.CAN_BREAK.TYPE));
                for (final Map.Entry<DataComponentType<?>, Optional<?>> entry2 : unhandledPatch.entrySet()) {
                    if (entry2.getValue().isEmpty()) {
                        final DataComponentType<?> key2 = entry2.getKey();
                        this.unhandledTags.clear(key2);
                        this.removedTags.add(key2);
                    }
                }
            }
            catch (final IOException ex2) {
                CraftMetaItem.LOGGER.error("Failed to read unhandled tag for item", ex2);
            }
        }
        final Iterable<?> removed = SerializableMeta.getObject(Iterable.class, map, "removed", true);
        if (removed != null) {
            final RegistryAccess registryAccess = CraftRegistry.getMinecraftRegistry();
            final Registry<DataComponentType<?>> componentTypeRegistry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends DataComponentType<?>>>)Registries.DATA_COMPONENT_TYPE);
            for (final Object removedObject : removed) {
                final String removedString = (String)removedObject;
                final DataComponentType<?> component2 = componentTypeRegistry.getValue(Identifier.parse(removedString));
                if (component2 != null) {
                    this.removedTags.add(component2);
                }
            }
        }
        final Object nbtMap = SerializableMeta.getObject(Object.class, map, CraftMetaItem.BUKKIT_CUSTOM_TAG.BUKKIT, true);
        if (nbtMap != null) {
            this.persistentDataContainer.putAll((CompoundTag)CraftNBTTagConfigSerializer.deserialize(nbtMap));
        }
        final String custom = SerializableMeta.getString(map, "custom", true);
        if (custom != null) {
            final ByteArrayInputStream buf3 = new ByteArrayInputStream(Base64.getDecoder().decode(custom));
            try {
                this.customTag = NbtIo.readCompressed(buf3, NbtAccounter.unlimitedHeap());
            }
            catch (final IOException ex3) {
                CraftMetaItem.LOGGER.error("Failed to read custom tag for item", ex3);
            }
        }
    }
    
    void deserializeInternal(final CompoundTag tag, final Object context) {
        if (tag.getList(CraftMetaItem.ATTRIBUTES.NBT).isPresent()) {
            this.attributeModifiers = buildModifiersLegacy(tag, CraftMetaItem.ATTRIBUTES);
        }
    }
    
    private static Multimap<Attribute, AttributeModifier> buildModifiersLegacy(final CompoundTag tag, final ItemMetaKey key) {
        final Multimap<Attribute, AttributeModifier> modifiers = (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create();
        final ListTag mods = tag.getListOrEmpty(key.NBT);
        for (int i = 0, size = mods.size(); i < size; ++i) {
            final CompoundTag entry = mods.getCompoundOrEmpty(i);
            if (!entry.isEmpty()) {
                final net.minecraft.world.entity.ai.attributes.AttributeModifier nmsModifier = net.minecraft.world.entity.ai.attributes.AttributeModifier.CODEC.parse((DynamicOps<CompoundTag>)NbtOps.INSTANCE, entry).resultOrPartial().orElse(null);
                if (nmsModifier != null) {
                    AttributeModifier attribMod = CraftAttributeInstance.convert(nmsModifier);
                    final String attributeName = entry.getString(CraftMetaItem.ATTRIBUTES_IDENTIFIER.NBT).map((Function<? super String, ? extends String>)CraftAttributeMap::convertIfNeeded).orElse(null);
                    if (attributeName != null) {
                        if (!attributeName.isEmpty()) {
                            final Attribute attribute = CraftAttribute.stringToBukkit(attributeName);
                            if (attribute != null) {
                                final Optional<String> attributeSlot = entry.getString(CraftMetaItem.ATTRIBUTES_SLOT.NBT);
                                if (attributeSlot.isPresent()) {
                                    final String slotName = attributeSlot.get();
                                    if (slotName.isEmpty()) {
                                        modifiers.put(attribute, attribMod);
                                        continue;
                                    }
                                    org.bukkit.inventory.EquipmentSlot slot = null;
                                    try {
                                        slot = CraftEquipmentSlot.getSlot(EquipmentSlot.byName(slotName.toLowerCase(Locale.ROOT)));
                                    }
                                    catch (final IllegalArgumentException ex) {}
                                    if (slot == null) {
                                        modifiers.put(attribute, attribMod);
                                        continue;
                                    }
                                    attribMod = new AttributeModifier(attribMod.getKey(), attribMod.getAmount(), attribMod.getOperation(), slot.getGroup());
                                }
                                modifiers.put(attribute, attribMod);
                            }
                        }
                    }
                }
            }
        }
        return modifiers;
    }
    
    static EnchantmentMap buildEnchantments(final Map<String, Object> map, final ItemMetaKey key) {
        final Map<?, ?> ench = SerializableMeta.getObject(Map.class, map, key.BUKKIT, true);
        if (ench == null) {
            return null;
        }
        final EnchantmentMap enchantments = new EnchantmentMap();
        for (final Map.Entry<?, ?> entry : ench.entrySet()) {
            final Enchantment enchantment = CraftEnchantment.stringToBukkit(entry.getKey().toString());
            if (enchantment != null && entry.getValue() instanceof Integer) {
                enchantments.put(enchantment, (Integer)entry.getValue());
            }
        }
        return enchantments;
    }
    
    static Multimap<Attribute, AttributeModifier> buildModifiers(final Map<String, Object> map, final ItemMetaKey key) {
        final Map<?, ?> mods = SerializableMeta.getObject(Map.class, map, key.BUKKIT, true);
        final Multimap<Attribute, AttributeModifier> result = (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create();
        if (mods == null) {
            return null;
        }
        for (final Object obj : mods.keySet()) {
            if (obj instanceof final String attributeName) {
                if (Strings.isNullOrEmpty(attributeName)) {
                    continue;
                }
                final List<?> list = SerializableMeta.getObject(List.class, mods, attributeName, true);
                if (list == null || list.isEmpty()) {
                    return result;
                }
                for (final Object o : list) {
                    if (o instanceof final AttributeModifier modifier) {
                        final Attribute attribute = CraftAttribute.stringToBukkit(attributeName);
                        if (attribute == null) {
                            continue;
                        }
                        result.put(attribute, modifier);
                    }
                }
            }
        }
        return result;
    }
    
    @Overridden
    void applyToItem(final Applicator tag) {
        if (this.hasDisplayName()) {
            tag.put(CraftMetaItem.NAME, this.displayName);
        }
        if (this.hasItemName()) {
            tag.put(CraftMetaItem.ITEM_NAME, this.itemName);
        }
        if (this.lore != null) {
            tag.put(CraftMetaItem.LORE, new ItemLore(this.lore));
        }
        if (this.hasCustomModelDataComponent()) {
            tag.put(CraftMetaItem.CUSTOM_MODEL_DATA, this.customModelData.getHandle());
        }
        if (this.hasEnchantable()) {
            tag.put(CraftMetaItem.ENCHANTABLE, new Enchantable(this.enchantableValue));
        }
        if (this.hasBlockData()) {
            tag.put(CraftMetaItem.BLOCK_DATA, new BlockItemStateProperties(this.blockData));
        }
        this.applyEnchantments(this.enchantments, tag, CraftMetaItem.ENCHANTMENTS);
        this.applyModifiers(this.attributeModifiers, tag);
        if (this.hasRepairCost()) {
            tag.put(CraftMetaItem.REPAIR, this.repairCost);
        }
        if (this.tooltipDisplay != null) {
            tag.put(CraftMetaItem.TOOLTIP_DISPLAY, new TooltipDisplay(this.tooltipDisplay.hideTooltip(), new ReferenceLinkedOpenHashSet<DataComponentType<?>>(this.tooltipDisplay.hiddenComponents())));
        }
        if (this.hasTooltipStyle()) {
            tag.put(CraftMetaItem.TOOLTIP_STYLE, CraftNamespacedKey.toMinecraft(this.getTooltipStyle()));
        }
        if (this.hasItemModel()) {
            tag.put(CraftMetaItem.ITEM_MODEL, CraftNamespacedKey.toMinecraft(this.getItemModel()));
        }
        if (this.isUnbreakable()) {
            tag.put(CraftMetaItem.UNBREAKABLE, Unit.INSTANCE);
        }
        if (this.hasEnchantmentGlintOverride()) {
            tag.put(CraftMetaItem.ENCHANTMENT_GLINT_OVERRIDE, this.getEnchantmentGlintOverride());
        }
        if (this.isGlider()) {
            tag.put(CraftMetaItem.GLIDER, Unit.INSTANCE);
        }
        if (this.hasDamageResistant()) {
            tag.put(CraftMetaItem.DAMAGE_RESISTANT, new DamageResistant(this.damageResistant));
        }
        if (this.hasMaxStackSize()) {
            tag.put(CraftMetaItem.MAX_STACK_SIZE, this.maxStackSize);
        }
        if (this.hasRarity()) {
            tag.put(CraftMetaItem.RARITY, Rarity.valueOf(this.rarity.name()));
        }
        if (this.hasUseRemainder()) {
            tag.put(CraftMetaItem.USE_REMAINDER, new UseRemainder(CraftItemStack.asNMSCopy(this.useRemainder)));
        }
        if (this.hasUseCooldown()) {
            tag.put(CraftMetaItem.USE_COOLDOWN, this.useCooldown.getHandle());
        }
        if (this.hasFood()) {
            tag.put(CraftMetaItem.FOOD, this.food.getHandle());
        }
        if (this.hasTool()) {
            tag.put(CraftMetaItem.TOOL, this.tool.getHandle());
        }
        if (this.hasEquippable()) {
            tag.put(CraftMetaItem.EQUIPPABLE, this.equippable.getHandle());
        }
        if (this.hasJukeboxPlayable()) {
            tag.put(CraftMetaItem.JUKEBOX_PLAYABLE, this.jukebox.getHandle());
        }
        if (this.hasDamageValue()) {
            tag.put(CraftMetaItem.DAMAGE, this.damage);
        }
        if (this.hasMaxDamage()) {
            tag.put(CraftMetaItem.MAX_DAMAGE, this.maxDamage);
        }
        if (this.canPlaceOnPredicates != null && !this.canPlaceOnPredicates.isEmpty()) {
            tag.put(CraftMetaItem.CAN_PLACE_ON, new AdventureModePredicate(this.canPlaceOnPredicates));
        }
        if (this.canBreakPredicates != null && !this.canBreakPredicates.isEmpty()) {
            tag.put(CraftMetaItem.CAN_BREAK, new AdventureModePredicate(this.canBreakPredicates));
        }
        for (final Map.Entry<DataComponentType<?>, Optional<?>> e : this.unhandledTags.build().entrySet()) {
            e.getValue().ifPresent(value -> tag.builder.set(e.getKey(), value));
        }
        for (final DataComponentType<?> removed : this.removedTags) {
            if (!tag.builder.isSet(removed)) {
                tag.builder.remove(removed);
            }
        }
        CompoundTag customTag = (this.customTag != null) ? this.customTag.copy() : null;
        if (!this.persistentDataContainer.isEmpty()) {
            final CompoundTag pdcTag = new CompoundTag();
            final Map<String, Tag> rawPublicMap = this.persistentDataContainer.getRaw();
            for (final Map.Entry<String, Tag> entry : rawPublicMap.entrySet()) {
                pdcTag.put(entry.getKey(), entry.getValue());
            }
            if (customTag == null) {
                customTag = new CompoundTag();
            }
            customTag.put(CraftMetaItem.BUKKIT_CUSTOM_TAG.BUKKIT, pdcTag);
        }
        if (customTag != null) {
            tag.put(CraftMetaItem.CUSTOM_DATA, CustomData.of(customTag));
        }
    }
    
    void applyEnchantments(final Map<Enchantment, Integer> enchantments, final Applicator tag, final ItemMetaKeyType<ItemEnchantments> key) {
        if (enchantments == null) {
            return;
        }
        final ItemEnchantments.Mutable list = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (final Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
            list.set(CraftEnchantment.bukkitToMinecraftHolder(entry.getKey()), entry.getValue());
        }
        tag.put(key, list.toImmutable());
    }
    
    void applyModifiers(final Multimap<Attribute, AttributeModifier> modifiers, final Applicator tag) {
        if (modifiers == null) {
            return;
        }
        final ItemAttributeModifiers.Builder list = ItemAttributeModifiers.builder();
        for (final Map.Entry<Attribute, AttributeModifier> entry : modifiers.entries()) {
            if (entry.getKey() != null) {
                if (entry.getValue() == null) {
                    continue;
                }
                final net.minecraft.world.entity.ai.attributes.AttributeModifier nmsModifier = CraftAttributeInstance.convert(entry.getValue());
                final Holder<net.minecraft.world.entity.ai.attributes.Attribute> name = CraftAttribute.bukkitToMinecraftHolder(entry.getKey());
                if (name == null) {
                    continue;
                }
                final EquipmentSlotGroup group = CraftEquipmentSlot.getNMSGroup(entry.getValue().getSlotGroup());
                list.add(name, nmsModifier, group);
            }
        }
        tag.put(CraftMetaItem.ATTRIBUTES, list.build());
    }
    
    boolean applicableTo(final Material type) {
        return type != Material.AIR && type.isItem() && (this.getClass() == CraftMetaItem.class || type.asItemType().getItemMetaClass() == this.getClass().getInterfaces()[0]);
    }
    
    @Overridden
    boolean isEmpty() {
        return !this.hasDisplayName() && !this.hasItemName() && !this.hasLocalizedName() && !this.hasEnchants() && this.lore == null && !this.hasCustomModelDataComponent() && !this.hasEnchantable() && !this.hasBlockData() && !this.hasRepairCost() && this.unhandledTags.build().isEmpty() && this.removedTags.isEmpty() && this.persistentDataContainer.isEmpty() && !this.hasAnyItemFlag() && !this.isHideTooltip() && !this.hasTooltipStyle() && !this.hasItemModel() && !this.isUnbreakable() && !this.hasEnchantmentGlintOverride() && !this.isGlider() && !this.hasDamageResistant() && !this.hasMaxStackSize() && !this.hasRarity() && !this.hasUseRemainder() && !this.hasUseCooldown() && !this.hasFood() && !this.hasTool() && !this.hasJukeboxPlayable() && !this.hasEquippable() && !this.hasDamageValue() && !this.hasMaxDamage() && !this.hasAttributeModifiers() && this.customTag == null && this.canPlaceOnPredicates == null && this.canBreakPredicates == null;
    }
    
    @Override
    public net.kyori.adventure.text.Component customName() {
        return (this.displayName == null) ? null : PaperAdventure.asAdventure(this.displayName);
    }
    
    @Override
    public void customName(final net.kyori.adventure.text.Component customName) {
        this.displayName = ((customName == null) ? null : PaperAdventure.asVanilla(customName));
    }
    
    @Override
    public String getDisplayName() {
        return CraftChatMessage.fromComponent(this.displayName);
    }
    
    @Override
    public BaseComponent[] getDisplayNameComponent() {
        return (this.displayName == null) ? new BaseComponent[0] : CraftChatMessage.vanillaToBungee(this.displayName);
    }
    
    @Override
    public final void setDisplayName(final String name) {
        this.displayName = CraftChatMessage.fromStringOrNull(name);
    }
    
    @Override
    public void setDisplayNameComponent(final BaseComponent[] component) {
        this.displayName = CraftChatMessage.bungeeToVanilla(component);
    }
    
    @Override
    public boolean hasCustomName() {
        return this.displayName != null;
    }
    
    @Override
    public String getItemName() {
        return CraftChatMessage.fromComponent(this.itemName);
    }
    
    @Override
    public final void setItemName(final String name) {
        this.itemName = CraftChatMessage.fromStringOrNull(name);
    }
    
    @Override
    public boolean hasItemName() {
        return this.itemName != null;
    }
    
    @Override
    public net.kyori.adventure.text.Component itemName() {
        return PaperAdventure.asAdventure(this.itemName);
    }
    
    @Override
    public void itemName(final net.kyori.adventure.text.Component name) {
        this.itemName = PaperAdventure.asVanilla(name);
    }
    
    @Override
    public String getLocalizedName() {
        return this.getDisplayName();
    }
    
    @Override
    public void setLocalizedName(final String name) {
    }
    
    @Override
    public boolean hasLocalizedName() {
        return false;
    }
    
    @Override
    public boolean hasLore() {
        return this.lore != null && !this.lore.isEmpty();
    }
    
    @Override
    public List<net.kyori.adventure.text.Component> lore() {
        return (this.lore != null) ? PaperAdventure.asAdventure(this.lore) : null;
    }
    
    @Override
    public void lore(final List<? extends net.kyori.adventure.text.Component> lore) {
        if (lore == null) {
            this.lore = null;
            return;
        }
        Preconditions.checkArgument(lore.size() <= 256, "lore cannot have more than %s lines", 256);
        for (int i = 0; i < lore.size(); ++i) {
            Preconditions.checkArgument(lore.get(i) != null, "lore contains null entry at index: %s", i);
        }
        this.lore = PaperAdventure.asVanilla(lore);
    }
    
    @Override
    public boolean hasRepairCost() {
        return this.repairCost > 0;
    }
    
    @Override
    public boolean hasEnchant(final Enchantment enchant) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        return this.hasEnchants() && this.enchantments.containsKey(enchant);
    }
    
    @Override
    public int getEnchantLevel(final Enchantment enchant) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        final Integer level = this.hasEnchants() ? ((TreeMap<K, Integer>)this.enchantments).get(enchant) : null;
        if (level == null) {
            return 0;
        }
        return level;
    }
    
    @Override
    public Map<Enchantment, Integer> getEnchants() {
        return (Map<Enchantment, Integer>)(this.hasEnchants() ? ImmutableSortedMap.copyOfSorted((SortedMap<Object, ?>)this.enchantments) : ImmutableMap.of());
    }
    
    @Override
    public boolean addEnchant(final Enchantment enchant, final int level, final boolean ignoreRestrictions) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        if (this.enchantments == null) {
            this.enchantments = new EnchantmentMap();
        }
        if (ignoreRestrictions || (level >= enchant.getStartLevel() && level <= enchant.getMaxLevel())) {
            final Integer old = this.enchantments.put(enchant, level);
            return old == null || old != level;
        }
        return false;
    }
    
    @Override
    public boolean removeEnchant(final Enchantment enchant) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        final boolean enchantmentRemoved = this.hasEnchants() && this.enchantments.remove(enchant) != null;
        if (enchantmentRemoved && this.enchantments.isEmpty()) {
            this.enchantments = null;
        }
        return enchantmentRemoved;
    }
    
    @Override
    public void removeEnchantments() {
        if (this.hasEnchants()) {
            this.enchantments = null;
        }
    }
    
    @Override
    public boolean hasEnchants() {
        return this.enchantments != null && !this.enchantments.isEmpty();
    }
    
    @Override
    public boolean hasConflictingEnchant(final Enchantment enchant) {
        return checkConflictingEnchants(this.enchantments, enchant);
    }
    
    @Override
    public void addItemFlags(final ItemFlag... hideFlags) {
        if (this.tooltipDisplay == null) {
            this.tooltipDisplay = new TooltipDisplay(false, new ReferenceLinkedOpenHashSet<DataComponentType<?>>());
        }
        for (final ItemFlag f : hideFlags) {
            this.tooltipDisplay.hiddenComponents().addAll((Collection<?>)CraftMetaItem.ITEM_FLAG_EQUIVALENTS.get(f));
        }
    }
    
    @Override
    public void removeItemFlags(final ItemFlag... hideFlags) {
        if (this.tooltipDisplay == null) {
            return;
        }
        for (final ItemFlag f : hideFlags) {
            final Set<DataComponentType<?>> dataComponentTypes = CraftMetaItem.ITEM_FLAG_EQUIVALENTS.get(f);
            if (this.tooltipDisplay.hiddenComponents().containsAll(dataComponentTypes)) {
                this.tooltipDisplay.hiddenComponents().removeAll(dataComponentTypes);
            }
        }
    }
    
    @Override
    public Set<ItemFlag> getItemFlags() {
        final Set<ItemFlag> currentFlags = EnumSet.noneOf(ItemFlag.class);
        for (final ItemFlag f : ItemFlag.values()) {
            if (this.hasItemFlag(f)) {
                currentFlags.add(f);
            }
        }
        return currentFlags;
    }
    
    @Override
    public boolean hasItemFlag(final ItemFlag flag) {
        return this.tooltipDisplay != null && this.tooltipDisplay.hiddenComponents().containsAll(CraftMetaItem.ITEM_FLAG_EQUIVALENTS.get(flag));
    }
    
    private boolean hasAnyItemFlag() {
        return this.tooltipDisplay != null && !this.tooltipDisplay.hiddenComponents().isEmpty();
    }
    
    @Override
    public List<String> getLore() {
        return (this.lore == null) ? null : new ArrayList<String>((Collection<? extends String>)Lists.transform(this.lore, (com.google.common.base.Function<? super Component, ?>)CraftChatMessage::fromComponent));
    }
    
    @Override
    public List<BaseComponent[]> getLoreComponents() {
        return (this.lore == null) ? null : new ArrayList<BaseComponent[]>((Collection<? extends BaseComponent[]>)Lists.transform(this.lore, (com.google.common.base.Function<? super Component, ?>)CraftChatMessage::vanillaToBungee));
    }
    
    @Override
    public void setLore(final List<String> lore) {
        Preconditions.checkArgument(lore == null || lore.size() <= 256, "lore cannot have more than %s lines", 256);
        if (lore == null || lore.isEmpty()) {
            this.lore = null;
        }
        else {
            if (this.lore == null) {
                this.lore = new ArrayList<Component>(lore.size());
            }
            else {
                this.lore.clear();
            }
            safelyAdd(lore, this.lore, false);
        }
    }
    
    @Override
    public void setLoreComponents(final List<BaseComponent[]> lore) {
        Preconditions.checkArgument(lore == null || lore.size() <= 256, "lore cannot have more than %s lines", 256);
        if (lore == null) {
            this.lore = null;
        }
        else if (this.lore == null) {
            safelyAdd(lore, this.lore = new ArrayList<Component>(lore.size()), false);
        }
        else {
            this.lore.clear();
            safelyAdd(lore, this.lore, false);
        }
    }
    
    @Override
    public boolean hasCustomModelData() {
        if (this.customModelData != null) {
            final List<Float> floats = this.customModelData.getFloats();
            return !floats.isEmpty();
        }
        return false;
    }
    
    @Override
    public int getCustomModelData() {
        Preconditions.checkState(this.hasCustomModelData(), (Object)"We don't have CustomModelData! Check hasCustomModelData first!");
        return this.customModelData.getFloats().get(0).intValue();
    }
    
    @Override
    public boolean hasCustomModelDataComponent() {
        return this.customModelData != null;
    }
    
    @Override
    public CustomModelDataComponent getCustomModelDataComponent() {
        return this.hasCustomModelDataComponent() ? new CraftCustomModelDataComponent(this.customModelData) : new CraftCustomModelDataComponent(new CustomModelData(List.of(), List.of(), List.of(), List.of()));
    }
    
    @Override
    public void setCustomModelData(final Integer data) {
        this.customModelData = ((data == null) ? null : new CraftCustomModelDataComponent(new CustomModelData(List.of((float)data), List.of(), List.of(), List.of())));
    }
    
    @Override
    public void setCustomModelDataComponent(final CustomModelDataComponent customModelData) {
        this.customModelData = ((customModelData == null) ? null : new CraftCustomModelDataComponent((CraftCustomModelDataComponent)customModelData));
    }
    
    @Override
    public boolean hasEnchantable() {
        return this.enchantableValue != null;
    }
    
    @Override
    public int getEnchantable() {
        Preconditions.checkState(this.hasEnchantable(), (Object)"We don't have Enchantable! Check hasEnchantable first!");
        return this.enchantableValue;
    }
    
    @Override
    public void setEnchantable(final Integer data) {
        Preconditions.checkArgument(data == null || data > 0, (Object)"Enchantability must be positive");
        this.enchantableValue = data;
    }
    
    @Override
    public boolean hasBlockData() {
        return this.blockData != null;
    }
    
    @Override
    public BlockData getBlockData(final Material material) {
        final BlockState defaultData = CraftBlockType.bukkitToMinecraft(material).defaultBlockState();
        return CraftBlockData.fromData(this.hasBlockData() ? new BlockItemStateProperties(this.blockData).apply(defaultData) : defaultData);
    }
    
    @Override
    public void setBlockData(final BlockData blockData) {
        this.blockData = ((blockData == null) ? null : ((CraftBlockData)blockData).toStates(true));
    }
    
    @Override
    public int getRepairCost() {
        return this.repairCost;
    }
    
    @Override
    public void setRepairCost(final int cost) {
        this.repairCost = cost;
    }
    
    @Override
    public boolean isHideTooltip() {
        return this.tooltipDisplay != null && this.tooltipDisplay.hideTooltip();
    }
    
    @Override
    public void setHideTooltip(final boolean hideTooltip) {
        if (this.tooltipDisplay == null) {
            this.tooltipDisplay = new TooltipDisplay(hideTooltip, new ReferenceLinkedOpenHashSet<DataComponentType<?>>());
        }
        else {
            this.tooltipDisplay = new TooltipDisplay(hideTooltip, this.tooltipDisplay.hiddenComponents());
        }
    }
    
    @Override
    public boolean hasTooltipStyle() {
        return this.tooltipStyle != null;
    }
    
    @Override
    public NamespacedKey getTooltipStyle() {
        return this.tooltipStyle;
    }
    
    @Override
    public void setTooltipStyle(final NamespacedKey tooltipStyle) {
        this.tooltipStyle = tooltipStyle;
    }
    
    @Override
    public boolean hasItemModel() {
        return this.itemModel != null;
    }
    
    @Override
    public NamespacedKey getItemModel() {
        return this.itemModel;
    }
    
    @Override
    public void setItemModel(final NamespacedKey itemModel) {
        this.itemModel = itemModel;
    }
    
    @Override
    public boolean isUnbreakable() {
        return this.unbreakable;
    }
    
    @Override
    public void setUnbreakable(final boolean unbreakable) {
        this.unbreakable = unbreakable;
    }
    
    @Override
    public boolean hasEnchantmentGlintOverride() {
        return this.enchantmentGlintOverride != null;
    }
    
    @Override
    public Boolean getEnchantmentGlintOverride() {
        Preconditions.checkState(this.hasEnchantmentGlintOverride(), (Object)"We don't have enchantment_glint_override! Check hasEnchantmentGlintOverride first!");
        return this.enchantmentGlintOverride;
    }
    
    @Override
    public void setEnchantmentGlintOverride(final Boolean override) {
        this.enchantmentGlintOverride = override;
    }
    
    @Override
    public boolean isGlider() {
        return this.glider;
    }
    
    @Override
    public void setGlider(final boolean glider) {
        this.glider = glider;
    }
    
    @Override
    public boolean isFireResistant() {
        return this.hasDamageResistant() && this.damageResistant == DamageTypeTags.IS_FIRE;
    }
    
    @Override
    public void setFireResistant(final boolean fireResistant) {
        this.damageResistant = DamageTypeTags.IS_FIRE;
    }
    
    @Override
    public boolean hasDamageResistant() {
        return this.damageResistant != null;
    }
    
    @Override
    public org.bukkit.Tag<org.bukkit.damage.DamageType> getDamageResistant() {
        return this.hasDamageResistant() ? Bukkit.getTag("damage_types", CraftNamespacedKey.fromMinecraft(this.damageResistant.location()), org.bukkit.damage.DamageType.class) : null;
    }
    
    @Override
    public void setDamageResistant(final org.bukkit.Tag<org.bukkit.damage.DamageType> tag) {
        this.damageResistant = ((tag != null) ? ((CraftTag<DamageType, B>)tag).getHandle().key() : null);
    }
    
    @Override
    public boolean hasMaxStackSize() {
        return this.maxStackSize != null;
    }
    
    @Override
    public int getMaxStackSize() {
        Preconditions.checkState(this.hasMaxStackSize(), (Object)"We don't have max_stack_size! Check hasMaxStackSize first!");
        return this.maxStackSize;
    }
    
    @Override
    public void setMaxStackSize(final Integer max) {
        Preconditions.checkArgument(max == null || max > 0, (Object)"max_stack_size must be > 0");
        Preconditions.checkArgument(max == null || max <= 99, (Object)"max_stack_size must be <= 99");
        this.maxStackSize = max;
    }
    
    @Override
    public boolean hasRarity() {
        return this.rarity != null;
    }
    
    @Override
    public ItemRarity getRarity() {
        Preconditions.checkState(this.hasRarity(), (Object)"We don't have rarity! Check hasRarity first!");
        return this.rarity;
    }
    
    @Override
    public void setRarity(final ItemRarity rarity) {
        this.rarity = rarity;
    }
    
    @Override
    public boolean hasUseRemainder() {
        return this.useRemainder != null;
    }
    
    @Override
    public ItemStack getUseRemainder() {
        return this.useRemainder;
    }
    
    @Override
    public void setUseRemainder(final ItemStack useRemainder) {
        Preconditions.checkArgument(useRemainder == null || !useRemainder.isEmpty(), (Object)"Item cannot be empty");
        this.useRemainder = useRemainder;
    }
    
    @Override
    public boolean hasUseCooldown() {
        return this.useCooldown != null;
    }
    
    @Override
    public UseCooldownComponent getUseCooldown() {
        return this.hasUseCooldown() ? new CraftUseCooldownComponent(this.useCooldown) : new CraftUseCooldownComponent(new UseCooldown(1.0f));
    }
    
    @Override
    public void setUseCooldown(final UseCooldownComponent cooldown) {
        this.useCooldown = ((cooldown == null) ? null : new CraftUseCooldownComponent((CraftUseCooldownComponent)cooldown));
    }
    
    @Override
    public boolean hasFood() {
        return this.food != null;
    }
    
    @Override
    public FoodComponent getFood() {
        return this.hasFood() ? new CraftFoodComponent(this.food) : new CraftFoodComponent(new FoodProperties(0, 0.0f, false));
    }
    
    @Override
    public void setFood(final FoodComponent food) {
        this.food = ((food == null) ? null : new CraftFoodComponent((CraftFoodComponent)food));
    }
    
    @Override
    public boolean hasTool() {
        return this.tool != null;
    }
    
    @Override
    public ToolComponent getTool() {
        return this.hasTool() ? new CraftToolComponent(this.tool) : new CraftToolComponent(new Tool(Collections.emptyList(), 1.0f, 0, true));
    }
    
    @Override
    public void setTool(final ToolComponent tool) {
        this.tool = ((tool == null) ? null : new CraftToolComponent((CraftToolComponent)tool));
    }
    
    @Override
    public boolean hasEquippable() {
        return this.equippable != null;
    }
    
    @Override
    public EquippableComponent getEquippable() {
        return this.hasEquippable() ? new CraftEquippableComponent(this.equippable) : new CraftEquippableComponent(Equippable.builder(EquipmentSlot.HEAD).build());
    }
    
    @Override
    public void setEquippable(final EquippableComponent equippable) {
        this.equippable = ((equippable == null) ? null : new CraftEquippableComponent((CraftEquippableComponent)equippable));
    }
    
    @Override
    public boolean hasJukeboxPlayable() {
        return this.jukebox != null;
    }
    
    @Override
    public JukeboxPlayableComponent getJukeboxPlayable() {
        CraftJukeboxComponent craftJukeboxComponent;
        if (this.hasJukeboxPlayable()) {
            craftJukeboxComponent = new CraftJukeboxComponent(this.jukebox);
        }
        else {
            final JukeboxPlayable jukebox;
            craftJukeboxComponent = new CraftJukeboxComponent(jukebox);
            jukebox = new JukeboxPlayable(new EitherHolder<JukeboxSong>(JukeboxSongs.THIRTEEN));
        }
        return craftJukeboxComponent;
    }
    
    @Override
    public void setJukeboxPlayable(final JukeboxPlayableComponent jukeboxPlayable) {
        this.jukebox = ((jukeboxPlayable == null) ? null : new CraftJukeboxComponent((CraftJukeboxComponent)jukeboxPlayable));
    }
    
    @Override
    public boolean hasAttributeModifiers() {
        return this.attributeModifiers != null && !this.attributeModifiers.isEmpty();
    }
    
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers() {
        return (Multimap<Attribute, AttributeModifier>)(this.hasAttributeModifiers() ? ImmutableMultimap.copyOf((Multimap<?, ?>)this.attributeModifiers) : null);
    }
    
    private void checkAttributeList() {
        if (this.attributeModifiers == null) {
            this.attributeModifiers = (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create();
        }
    }
    
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(@Nullable final org.bukkit.inventory.EquipmentSlot slot) {
        if (this.attributeModifiers == null) {
            return (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create();
        }
        final SetMultimap<Attribute, AttributeModifier> result = (SetMultimap<Attribute, AttributeModifier>)LinkedHashMultimap.create();
        for (final Map.Entry<Attribute, AttributeModifier> entry : this.attributeModifiers.entries()) {
            if (entry.getValue().getSlotGroup().test(slot)) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }
    
    @Override
    public Collection<AttributeModifier> getAttributeModifiers(@Nonnull final Attribute attribute) {
        Preconditions.checkArgument(attribute != null, (Object)"Attribute cannot be null");
        if (this.attributeModifiers == null) {
            return null;
        }
        return (Collection<AttributeModifier>)(this.attributeModifiers.containsKey(attribute) ? ImmutableList.copyOf((Collection<?>)this.attributeModifiers.get(attribute)) : null);
    }
    
    @Override
    public boolean addAttributeModifier(@Nonnull final Attribute attribute, @Nonnull final AttributeModifier modifier) {
        Preconditions.checkArgument(attribute != null, (Object)"Attribute cannot be null");
        Preconditions.checkArgument(modifier != null, (Object)"AttributeModifier cannot be null");
        if (this.attributeModifiers != null) {
            for (final Map.Entry<Attribute, AttributeModifier> entry : this.attributeModifiers.entries()) {
                Preconditions.checkArgument(!entry.getValue().getKey().equals(modifier.getKey()) || entry.getKey() != attribute, "Cannot register AttributeModifier. Modifier is already applied! %s", modifier);
            }
        }
        this.checkAttributeList();
        return this.attributeModifiers.put(attribute, modifier);
    }
    
    @Override
    public void setAttributeModifiers(@Nullable final Multimap<Attribute, AttributeModifier> attributeModifiers) {
        if (attributeModifiers == null) {
            this.attributeModifiers = null;
            return;
        }
        if (attributeModifiers.isEmpty()) {
            this.attributeModifiers = (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create();
            return;
        }
        if (this.attributeModifiers != null) {
            this.attributeModifiers.clear();
        }
        final Iterator<Map.Entry<Attribute, AttributeModifier>> iterator = attributeModifiers.entries().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<Attribute, AttributeModifier> next = iterator.next();
            if (next.getKey() == null || next.getValue() == null) {
                iterator.remove();
            }
            else {
                this.checkAttributeList();
                this.attributeModifiers.put(next.getKey(), next.getValue());
            }
        }
    }
    
    @Override
    public boolean removeAttributeModifier(@Nonnull final Attribute attribute) {
        Preconditions.checkArgument(attribute != null, (Object)"Attribute cannot be null");
        return this.attributeModifiers != null && !this.attributeModifiers.removeAll(attribute).isEmpty();
    }
    
    @Override
    public boolean removeAttributeModifier(@Nonnull final org.bukkit.inventory.EquipmentSlot slot) {
        if (this.attributeModifiers == null) {
            return false;
        }
        int removed = 0;
        final Iterator<Map.Entry<Attribute, AttributeModifier>> iter = this.attributeModifiers.entries().iterator();
        while (iter.hasNext()) {
            final Map.Entry<Attribute, AttributeModifier> entry = iter.next();
            if (entry.getValue().getSlotGroup().test(slot)) {
                iter.remove();
                ++removed;
            }
        }
        return removed > 0;
    }
    
    @Override
    public boolean removeAttributeModifier(@Nonnull final Attribute attribute, @Nonnull final AttributeModifier modifier) {
        Preconditions.checkArgument(attribute != null, (Object)"Attribute cannot be null");
        Preconditions.checkArgument(modifier != null, (Object)"AttributeModifier cannot be null");
        if (this.attributeModifiers == null) {
            return false;
        }
        int removed = 0;
        final Iterator<Map.Entry<Attribute, AttributeModifier>> iter = this.attributeModifiers.entries().iterator();
        while (iter.hasNext()) {
            final Map.Entry<Attribute, AttributeModifier> entry = iter.next();
            if (entry.getKey() == null || entry.getValue() == null) {
                iter.remove();
                ++removed;
            }
            else {
                if (entry.getKey() != attribute || !entry.getValue().getKey().equals(modifier.getKey())) {
                    continue;
                }
                iter.remove();
                ++removed;
            }
        }
        return removed > 0;
    }
    
    @Override
    public String getAsString() {
        final Applicator tag = new Applicator(this) {};
        this.applyToItem(tag);
        final DataComponentPatch patch = tag.build();
        final Tag nbt = DataComponentPatch.CODEC.encodeStart((DynamicOps<Tag>)CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), patch).getOrThrow();
        return nbt.toString();
    }
    
    @Override
    public String getAsComponentString() {
        final Applicator tag = new Applicator(this) {};
        this.applyToItem(tag);
        final DataComponentPatch patch = tag.build();
        final RegistryAccess registryAccess = CraftRegistry.getMinecraftRegistry();
        final DynamicOps<Tag> ops = (DynamicOps<Tag>)registryAccess.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE);
        final Registry<DataComponentType<?>> componentTypeRegistry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends DataComponentType<?>>>)Registries.DATA_COMPONENT_TYPE);
        final StringJoiner componentString = new StringJoiner(",", "[", "]");
        for (Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
            final DataComponentType<?> componentType = entry.getKey();
            final Optional<?> componentValue = entry.getValue();
            final String componentKey = componentTypeRegistry.getResourceKey(componentType).orElseThrow().identifier().toString();
            if (componentValue.isPresent()) {
                final Tag componentValueAsNBT = componentType.codecOrThrow().encodeStart(ops, componentValue.get()).getOrThrow();
                final String componentValueAsNBTString = new SnbtPrinterTagVisitor("", 0, new ArrayList<String>()).visit(componentValueAsNBT);
                componentString.add(componentKey + "=" + componentValueAsNBTString);
            }
            else {
                componentString.add("!" + componentKey);
            }
        }
        return componentString.toString();
    }
    
    @Override
    public CustomItemTagContainer getCustomTagContainer() {
        return new DeprecatedCustomTagContainer(this.getPersistentDataContainer());
    }
    
    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return this.persistentDataContainer;
    }
    
    private static boolean compareModifiers(final Multimap<Attribute, AttributeModifier> first, final Multimap<Attribute, AttributeModifier> second) {
        if (first == null || second == null) {
            return false;
        }
        if (first.isEmpty() && second.isEmpty()) {
            return true;
        }
        for (final Map.Entry<Attribute, AttributeModifier> entry : first.entries()) {
            if (!second.containsEntry(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        for (final Map.Entry<Attribute, AttributeModifier> entry : second.entries()) {
            if (!first.containsEntry(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean hasDamage() {
        return this.damage != null && this.damage > 0;
    }
    
    @Override
    public int getDamage() {
        return (this.damage == null) ? 0 : this.damage;
    }
    
    @Override
    public void setDamage(final int damage) {
        Preconditions.checkArgument(damage >= 0, (Object)"Damage cannot be negative");
        Preconditions.checkArgument(!this.hasMaxDamage() || damage <= this.maxDamage, (Object)"Damage cannot exceed max damage");
        this.damage = damage;
    }
    
    @Override
    public boolean hasDamageValue() {
        return this.damage != null;
    }
    
    @Override
    public void resetDamage() {
        this.damage = null;
    }
    
    @Override
    public boolean hasMaxDamage() {
        return this.maxDamage != null;
    }
    
    @Override
    public int getMaxDamage() {
        Preconditions.checkState(this.hasMaxDamage(), (Object)"We don't have max_damage! Check hasMaxDamage first!");
        return this.maxDamage;
    }
    
    @Override
    public void setMaxDamage(final Integer maxDamage) {
        Preconditions.checkArgument(maxDamage == null || maxDamage > 0, (Object)"Max damage should be positive");
        this.maxDamage = maxDamage;
    }
    
    @Override
    public final boolean equals(final Object object) {
        return object != null && (object == this || (object instanceof CraftMetaItem && CraftItemFactory.instance().equals(this, (ItemMeta)object)));
    }
    
    @Overridden
    boolean equalsCommon(final CraftMetaItem meta) {
        if (this.hasDisplayName()) {
            if (!meta.hasDisplayName() || !this.displayName.equals(meta.displayName)) {
                return false;
            }
        }
        else if (meta.hasDisplayName()) {
            return false;
        }
        if (this.hasItemName()) {
            if (!meta.hasItemName() || !this.itemName.equals(meta.itemName)) {
                return false;
            }
        }
        else if (meta.hasItemName()) {
            return false;
        }
        if (this.hasEnchants()) {
            if (!meta.hasEnchants() || !this.enchantments.equals(meta.enchantments)) {
                return false;
            }
        }
        else if (meta.hasEnchants()) {
            return false;
        }
        if (Objects.equals(this.lore, meta.lore)) {
            if (this.hasCustomModelDataComponent()) {
                if (!meta.hasCustomModelDataComponent() || !this.customModelData.equals(meta.customModelData)) {
                    return false;
                }
            }
            else if (meta.hasCustomModelDataComponent()) {
                return false;
            }
            if (this.hasEnchantable()) {
                if (!meta.hasEnchantable() || !this.enchantableValue.equals(meta.enchantableValue)) {
                    return false;
                }
            }
            else if (meta.hasEnchantable()) {
                return false;
            }
            if (this.hasBlockData()) {
                if (!meta.hasBlockData() || !this.blockData.equals(meta.blockData)) {
                    return false;
                }
            }
            else if (meta.hasBlockData()) {
                return false;
            }
            if (this.hasRepairCost()) {
                if (!meta.hasRepairCost() || this.repairCost != meta.repairCost) {
                    return false;
                }
            }
            else if (meta.hasRepairCost()) {
                return false;
            }
            if (this.attributeModifiers != null) {
                if (meta.attributeModifiers == null || !compareModifiers(this.attributeModifiers, meta.attributeModifiers)) {
                    return false;
                }
            }
            else if (meta.attributeModifiers != null) {
                return false;
            }
            if (this.unhandledTags.equals(meta.unhandledTags) && this.removedTags.equals(meta.removedTags) && Objects.equals(this.customTag, meta.customTag) && this.persistentDataContainer.equals(meta.persistentDataContainer) && Objects.equals(this.tooltipDisplay, meta.tooltipDisplay) && this.isHideTooltip() == meta.isHideTooltip()) {
                if (this.hasTooltipStyle()) {
                    if (!meta.hasTooltipStyle() || !this.tooltipStyle.equals(meta.tooltipStyle)) {
                        return false;
                    }
                }
                else if (meta.hasTooltipStyle()) {
                    return false;
                }
                if (this.hasItemModel()) {
                    if (!meta.hasItemModel() || !this.itemModel.equals(meta.itemModel)) {
                        return false;
                    }
                }
                else if (meta.hasItemModel()) {
                    return false;
                }
                if (this.isUnbreakable() == meta.isUnbreakable()) {
                    if (this.hasEnchantmentGlintOverride()) {
                        if (!meta.hasEnchantmentGlintOverride() || !this.enchantmentGlintOverride.equals(meta.enchantmentGlintOverride)) {
                            return false;
                        }
                    }
                    else if (meta.hasEnchantmentGlintOverride()) {
                        return false;
                    }
                    if (this.glider == meta.glider) {
                        if (this.hasDamageResistant()) {
                            if (!meta.hasDamageResistant() || !this.damageResistant.equals(meta.damageResistant)) {
                                return false;
                            }
                        }
                        else if (meta.hasDamageResistant()) {
                            return false;
                        }
                        if (this.hasMaxStackSize()) {
                            if (!meta.hasMaxStackSize() || !this.maxStackSize.equals(meta.maxStackSize)) {
                                return false;
                            }
                        }
                        else if (meta.hasMaxStackSize()) {
                            return false;
                        }
                        if (this.rarity == meta.rarity) {
                            if (this.hasUseRemainder()) {
                                if (!meta.hasUseRemainder() || !this.useRemainder.equals(meta.useRemainder)) {
                                    return false;
                                }
                            }
                            else if (meta.hasUseRemainder()) {
                                return false;
                            }
                            if (this.hasUseCooldown()) {
                                if (!meta.hasUseCooldown() || !this.useCooldown.equals(meta.useCooldown)) {
                                    return false;
                                }
                            }
                            else if (meta.hasUseCooldown()) {
                                return false;
                            }
                            if (this.hasFood()) {
                                if (!meta.hasFood() || !this.food.equals(meta.food)) {
                                    return false;
                                }
                            }
                            else if (meta.hasFood()) {
                                return false;
                            }
                            if (this.hasTool()) {
                                if (!meta.hasTool() || !this.tool.equals(meta.tool)) {
                                    return false;
                                }
                            }
                            else if (meta.hasTool()) {
                                return false;
                            }
                            if (this.hasEquippable()) {
                                if (!meta.hasEquippable() || !this.equippable.equals(meta.equippable)) {
                                    return false;
                                }
                            }
                            else if (meta.hasEquippable()) {
                                return false;
                            }
                            if (this.hasJukeboxPlayable()) {
                                if (!meta.hasJukeboxPlayable() || !this.jukebox.equals(meta.jukebox)) {
                                    return false;
                                }
                            }
                            else if (meta.hasJukeboxPlayable()) {
                                return false;
                            }
                            if (Objects.equals(this.damage, meta.damage)) {
                                if (this.hasMaxDamage()) {
                                    if (!meta.hasMaxDamage() || !this.maxDamage.equals(meta.maxDamage)) {
                                        return false;
                                    }
                                }
                                else if (meta.hasMaxDamage()) {
                                    return false;
                                }
                                if (this.canPlaceOnPredicates != null) {
                                    if (meta.canPlaceOnPredicates == null || !this.canPlaceOnPredicates.equals(meta.canPlaceOnPredicates)) {
                                        return false;
                                    }
                                }
                                else if (meta.canPlaceOnPredicates != null) {
                                    return false;
                                }
                                if (this.canBreakPredicates != null) {
                                    if (meta.canBreakPredicates == null || !this.canBreakPredicates.equals(meta.canBreakPredicates)) {
                                        return false;
                                    }
                                }
                                else if (meta.canBreakPredicates != null) {
                                    return false;
                                }
                                if (this.version == meta.version) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    
    @Overridden
    boolean notUncommon(final CraftMetaItem meta) {
        return true;
    }
    
    @Override
    public final int hashCode() {
        return this.applyHash();
    }
    
    @Overridden
    int applyHash() {
        int hash = 3;
        hash = 61 * hash + (this.hasDisplayName() ? this.displayName.hashCode() : 0);
        hash = 61 * hash + (this.hasItemName() ? this.itemName.hashCode() : 0);
        hash = 61 * hash + ((this.lore != null) ? this.lore.hashCode() : 0);
        hash = 61 * hash + (this.hasCustomModelDataComponent() ? this.customModelData.hashCode() : 0);
        hash = 61 * hash + (this.hasEnchantable() ? this.enchantableValue.hashCode() : 0);
        hash = 61 * hash + (this.hasBlockData() ? this.blockData.hashCode() : 0);
        hash = 61 * hash + (this.hasEnchants() ? this.enchantments.hashCode() : 0);
        hash = 61 * hash + (this.hasRepairCost() ? this.repairCost : 0);
        hash = 61 * hash + this.unhandledTags.hashCode();
        hash = 61 * hash + this.removedTags.hashCode();
        hash = 61 * hash + ((this.customTag != null) ? this.customTag.hashCode() : 0);
        hash = 61 * hash + (this.persistentDataContainer.isEmpty() ? 0 : this.persistentDataContainer.hashCode());
        hash = 61 * hash + ((this.tooltipDisplay != null) ? this.tooltipDisplay.hashCode() : 0);
        hash = 61 * hash + (this.isHideTooltip() ? 1231 : 1237);
        hash = 61 * hash + (this.hasTooltipStyle() ? this.tooltipStyle.hashCode() : 0);
        hash = 61 * hash + (this.hasItemModel() ? this.itemModel.hashCode() : 0);
        hash = 61 * hash + (this.isUnbreakable() ? 1231 : 1237);
        hash = 61 * hash + (this.hasEnchantmentGlintOverride() ? this.enchantmentGlintOverride.hashCode() : 0);
        hash = 61 * hash + (this.isGlider() ? 1231 : 1237);
        hash = 61 * hash + (this.hasDamageResistant() ? this.damageResistant.hashCode() : 0);
        hash = 61 * hash + (this.hasMaxStackSize() ? this.maxStackSize.hashCode() : 0);
        hash = 61 * hash + (this.hasRarity() ? this.rarity.hashCode() : 0);
        hash = 61 * hash + (this.hasUseRemainder() ? this.useRemainder.hashCode() : 0);
        hash = 61 * hash + (this.hasUseCooldown() ? this.useCooldown.hashCode() : 0);
        hash = 61 * hash + (this.hasFood() ? this.food.hashCode() : 0);
        hash = 61 * hash + (this.hasTool() ? this.tool.hashCode() : 0);
        hash = 61 * hash + (this.hasJukeboxPlayable() ? this.jukebox.hashCode() : 0);
        hash = 61 * hash + (this.hasEquippable() ? this.equippable.hashCode() : 0);
        hash = 61 * hash + (this.hasDamageValue() ? this.damage : -1);
        hash = 61 * hash + (this.hasMaxDamage() ? this.maxDamage.hashCode() : 0);
        hash = 61 * hash + ((this.attributeModifiers != null) ? this.attributeModifiers.hashCode() : 0);
        hash = 61 * hash + ((this.canPlaceOnPredicates != null) ? this.canPlaceOnPredicates.hashCode() : 0);
        hash = 61 * hash + ((this.canBreakPredicates != null) ? this.canBreakPredicates.hashCode() : 0);
        hash = 61 * hash + this.version;
        return hash;
    }
    
    @Overridden
    @Override
    public CraftMetaItem clone() {
        try {
            final CraftMetaItem clone = (CraftMetaItem)super.clone();
            if (this.lore != null) {
                clone.lore = new ArrayList<Component>(this.lore);
            }
            if (this.hasCustomModelDataComponent()) {
                clone.customModelData = new CraftCustomModelDataComponent(this.customModelData);
            }
            clone.enchantableValue = this.enchantableValue;
            clone.blockData = this.blockData;
            if (this.enchantments != null) {
                clone.enchantments = new EnchantmentMap((Map<Enchantment, Integer>)this.enchantments);
            }
            if (this.attributeModifiers != null) {
                clone.attributeModifiers = (Multimap<Attribute, AttributeModifier>)LinkedHashMultimap.create((Multimap<?, ?>)this.attributeModifiers);
            }
            if (this.customTag != null) {
                clone.customTag = this.customTag.copy();
            }
            clone.removedTags = (Set<DataComponentType<?>>)Sets.newHashSet((Iterable<?>)this.removedTags);
            clone.persistentDataContainer = new CraftPersistentDataContainer(this.persistentDataContainer.getTagsCloned(), CraftMetaItem.DATA_TYPE_REGISTRY);
            if (this.tooltipDisplay != null) {
                clone.tooltipDisplay = new TooltipDisplay(this.tooltipDisplay.hideTooltip(), new ReferenceLinkedOpenHashSet<DataComponentType<?>>(this.tooltipDisplay.hiddenComponents()));
            }
            clone.tooltipStyle = this.tooltipStyle;
            clone.itemModel = this.itemModel;
            clone.unbreakable = this.unbreakable;
            clone.enchantmentGlintOverride = this.enchantmentGlintOverride;
            clone.glider = this.glider;
            clone.damageResistant = this.damageResistant;
            clone.maxStackSize = this.maxStackSize;
            clone.rarity = this.rarity;
            if (this.hasUseRemainder()) {
                clone.useRemainder = this.useRemainder.clone();
            }
            if (this.hasUseCooldown()) {
                clone.useCooldown = new CraftUseCooldownComponent(this.useCooldown);
            }
            if (this.hasFood()) {
                clone.food = new CraftFoodComponent(this.food);
            }
            if (this.hasTool()) {
                clone.tool = new CraftToolComponent(this.tool);
            }
            if (this.hasEquippable()) {
                clone.equippable = new CraftEquippableComponent(this.equippable);
            }
            if (this.hasJukeboxPlayable()) {
                clone.jukebox = new CraftJukeboxComponent(this.jukebox);
            }
            clone.damage = this.damage;
            clone.maxDamage = this.maxDamage;
            clone.version = this.version;
            if (this.canPlaceOnPredicates != null) {
                clone.canPlaceOnPredicates = List.copyOf((Collection<? extends BlockPredicate>)this.canPlaceOnPredicates);
            }
            if (this.canBreakPredicates != null) {
                clone.canBreakPredicates = List.copyOf((Collection<? extends BlockPredicate>)this.canBreakPredicates);
            }
            return clone;
        }
        catch (final CloneNotSupportedException e) {
            throw new Error(e);
        }
    }
    
    @Override
    public final Map<String, Object> serialize() {
        final ImmutableMap.Builder<String, Object> map = ImmutableMap.builder();
        map.put("meta-type", SerializableMeta.classMap.get(this.getClass()));
        this.serialize(map);
        return map.build();
    }
    
    @Overridden
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        if (this.hasDisplayName()) {
            builder.put(CraftMetaItem.NAME.BUKKIT, CraftChatMessage.toJSON(this.displayName));
        }
        if (this.hasItemName()) {
            builder.put(CraftMetaItem.ITEM_NAME.BUKKIT, CraftChatMessage.toJSON(this.itemName));
        }
        if (this.hasLore()) {
            final List<String> jsonLore = new ArrayList<String>();
            for (final Component component : this.lore) {
                jsonLore.add(CraftChatMessage.toJSON(component));
            }
            builder.put(CraftMetaItem.LORE.BUKKIT, jsonLore);
        }
        if (this.hasCustomModelDataComponent()) {
            builder.put(CraftMetaItem.CUSTOM_MODEL_DATA.BUKKIT, this.customModelData);
        }
        if (this.hasEnchantable()) {
            builder.put(CraftMetaItem.ENCHANTABLE.BUKKIT, this.enchantableValue);
        }
        if (this.hasBlockData()) {
            builder.put(CraftMetaItem.BLOCK_DATA.BUKKIT, this.blockData);
        }
        serializeEnchantments(this.enchantments, builder, CraftMetaItem.ENCHANTMENTS);
        serializeModifiers(this.attributeModifiers, builder, CraftMetaItem.ATTRIBUTES);
        if (this.hasRepairCost()) {
            builder.put(CraftMetaItem.REPAIR.BUKKIT, this.repairCost);
        }
        final List<String> hideFlags = new ArrayList<String>();
        for (final ItemFlag hideFlagEnum : this.getItemFlags()) {
            hideFlags.add(CraftItemFlag.bukkitToString(hideFlagEnum));
        }
        if (!hideFlags.isEmpty()) {
            builder.put(CraftMetaItem.HIDEFLAGS.BUKKIT, hideFlags);
        }
        if (this.hasTooltipStyle()) {
            builder.put(CraftMetaItem.TOOLTIP_STYLE.BUKKIT, this.tooltipStyle.toString());
        }
        if (this.hasItemModel()) {
            builder.put(CraftMetaItem.ITEM_MODEL.BUKKIT, this.itemModel.toString());
        }
        if (this.isUnbreakable()) {
            builder.put(CraftMetaItem.UNBREAKABLE.BUKKIT, this.unbreakable);
        }
        if (this.hasEnchantmentGlintOverride()) {
            builder.put(CraftMetaItem.ENCHANTMENT_GLINT_OVERRIDE.BUKKIT, this.enchantmentGlintOverride);
        }
        if (this.isGlider()) {
            builder.put(CraftMetaItem.GLIDER.BUKKIT, this.glider);
        }
        if (this.hasDamageResistant()) {
            builder.put(CraftMetaItem.DAMAGE_RESISTANT.BUKKIT, this.damageResistant.location().toString());
        }
        if (this.hasMaxStackSize()) {
            builder.put(CraftMetaItem.MAX_STACK_SIZE.BUKKIT, this.maxStackSize);
        }
        if (this.hasRarity()) {
            builder.put(CraftMetaItem.RARITY.BUKKIT, this.rarity.name());
        }
        if (this.hasUseRemainder()) {
            builder.put(CraftMetaItem.USE_REMAINDER.BUKKIT, this.useRemainder);
        }
        if (this.hasUseCooldown()) {
            builder.put(CraftMetaItem.USE_COOLDOWN.BUKKIT, this.useCooldown);
        }
        if (this.hasFood()) {
            builder.put(CraftMetaItem.FOOD.BUKKIT, this.food);
        }
        if (this.hasTool()) {
            builder.put(CraftMetaItem.TOOL.BUKKIT, this.tool);
        }
        if (this.hasEquippable()) {
            builder.put(CraftMetaItem.EQUIPPABLE.BUKKIT, this.equippable);
        }
        if (this.hasJukeboxPlayable()) {
            builder.put(CraftMetaItem.JUKEBOX_PLAYABLE.BUKKIT, this.jukebox);
        }
        if (this.hasDamageValue()) {
            builder.put(CraftMetaItem.DAMAGE.BUKKIT, this.damage);
        }
        if (this.hasMaxDamage()) {
            builder.put(CraftMetaItem.MAX_DAMAGE.BUKKIT, this.maxDamage);
        }
        final Map<String, Tag> internalTags = new HashMap<String, Tag>();
        this.serializeInternal(internalTags);
        if (!internalTags.isEmpty()) {
            final CompoundTag internal = new CompoundTag();
            for (final Map.Entry<String, Tag> e : internalTags.entrySet()) {
                internal.put(e.getKey(), e.getValue());
            }
            try {
                final ByteArrayOutputStream buf = new ByteArrayOutputStream();
                NbtIo.writeCompressed(internal, buf);
                builder.put("internal", Base64.getEncoder().encodeToString(buf.toByteArray()));
            }
            catch (final IOException ex) {
                CraftMetaItem.LOGGER.error("Failed to write internal tag for item", ex);
            }
        }
        final boolean canBreakAddToUnhandled = this.canBreakPredicates != null && !this.canBreakPredicates.isEmpty();
        if (canBreakAddToUnhandled) {
            this.unhandledTags.set(DataComponents.CAN_BREAK, new AdventureModePredicate(this.canBreakPredicates));
        }
        final boolean canPlaceOnAddToUnhandled = this.canPlaceOnPredicates != null && !this.canPlaceOnPredicates.isEmpty();
        if (canPlaceOnAddToUnhandled) {
            this.unhandledTags.set(DataComponents.CAN_PLACE_ON, new AdventureModePredicate(this.canPlaceOnPredicates));
        }
        if (!this.unhandledTags.isEmpty()) {
            final Tag unhandled = DataComponentPatch.CODEC.encodeStart((DynamicOps<Tag>)CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), this.unhandledTags.build()).getOrThrow(IllegalStateException::new);
            try {
                final ByteArrayOutputStream buf2 = new ByteArrayOutputStream();
                NbtIo.writeCompressed((CompoundTag)unhandled, buf2);
                builder.put("unhandled", Base64.getEncoder().encodeToString(buf2.toByteArray()));
            }
            catch (final IOException ex2) {
                CraftMetaItem.LOGGER.error("Failed to write unhandled tag for item", ex2);
            }
        }
        if (canBreakAddToUnhandled) {
            this.unhandledTags.clear(DataComponents.CAN_BREAK);
        }
        if (canPlaceOnAddToUnhandled) {
            this.unhandledTags.clear(DataComponents.CAN_PLACE_ON);
        }
        if (!this.removedTags.isEmpty()) {
            final RegistryAccess registryAccess = CraftRegistry.getMinecraftRegistry();
            final Registry<DataComponentType<?>> componentTypeRegistry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends DataComponentType<?>>>)Registries.DATA_COMPONENT_TYPE);
            final List<String> removedTags = new ArrayList<String>();
            for (final DataComponentType<?> removed : this.removedTags) {
                final String componentKey = componentTypeRegistry.getResourceKey(removed).orElseThrow().identifier().toString();
                removedTags.add(componentKey);
            }
            builder.put("removed", removedTags);
        }
        if (!this.persistentDataContainer.isEmpty()) {
            builder.put(CraftMetaItem.BUKKIT_CUSTOM_TAG.BUKKIT, this.persistentDataContainer.serialize());
        }
        if (this.customTag != null) {
            try {
                final ByteArrayOutputStream buf3 = new ByteArrayOutputStream();
                NbtIo.writeCompressed(this.customTag, buf3);
                builder.put("custom", Base64.getEncoder().encodeToString(buf3.toByteArray()));
            }
            catch (final IOException ex3) {
                CraftMetaItem.LOGGER.error("Failed to write custom tag for item", ex3);
            }
        }
        return builder;
    }
    
    void serializeInternal(final Map<String, Tag> unhandledTags) {
    }
    
    static void serializeEnchantments(final Map<Enchantment, Integer> enchantments, final ImmutableMap.Builder<String, Object> builder, final ItemMetaKey key) {
        if (enchantments == null || enchantments.isEmpty()) {
            return;
        }
        final ImmutableMap.Builder<String, Integer> enchants = ImmutableMap.builder();
        for (final Map.Entry<? extends Enchantment, Integer> enchant : enchantments.entrySet()) {
            enchants.put(CraftEnchantment.bukkitToString((Enchantment)enchant.getKey()), enchant.getValue());
        }
        builder.put(key.BUKKIT, enchants.build());
    }
    
    static void serializeModifiers(final Multimap<Attribute, AttributeModifier> modifiers, final ImmutableMap.Builder<String, Object> builder, final ItemMetaKey key) {
        if (modifiers == null) {
            return;
        }
        final Map<String, List<Object>> mods = new LinkedHashMap<String, List<Object>>();
        for (final Map.Entry<Attribute, AttributeModifier> entry : modifiers.entries()) {
            if (entry.getKey() == null) {
                continue;
            }
            final Collection<AttributeModifier> modCollection = modifiers.get(entry.getKey());
            if (modCollection == null) {
                continue;
            }
            if (modCollection.isEmpty()) {
                continue;
            }
            mods.put(CraftAttribute.bukkitToString(entry.getKey()), new ArrayList<Object>(modCollection));
        }
        builder.put(key.BUKKIT, mods);
    }
    
    static void safelyAdd(final Iterable<?> addFrom, final Collection<Component> addTo, final boolean possiblyJsonInput) {
        if (addFrom == null) {
            return;
        }
        for (final Object object : addFrom) {
            if (object instanceof final BaseComponent[]baseComponentArr) {
                addTo.add(CraftChatMessage.bungeeToVanilla(baseComponentArr));
            }
            else if (!(object instanceof String)) {
                if (object != null) {
                    throw new IllegalArgumentException(String.valueOf(addFrom) + " cannot contain non-string " + object.getClass().getName());
                }
                addTo.add(Component.empty());
            }
            else {
                final String entry = object.toString();
                final Component component = possiblyJsonInput ? CraftChatMessage.fromJSONOrString(entry) : CraftChatMessage.fromStringOrNull(entry);
                if (component != null) {
                    addTo.add(component);
                }
                else {
                    addTo.add(Component.empty());
                }
            }
        }
    }
    
    static boolean checkConflictingEnchants(final Map<Enchantment, Integer> enchantments, final Enchantment ench) {
        if (enchantments == null || enchantments.isEmpty()) {
            return false;
        }
        for (final Enchantment enchant : enchantments.keySet()) {
            if (enchant.conflictsWith(ench)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public final String toString() {
        return (String)SerializableMeta.classMap.get(this.getClass()) + "_META:" + String.valueOf(this.serialize());
    }
    
    public int getVersion() {
        return this.version;
    }
    
    @Override
    public void setVersion(final int version) {
        this.version = version;
    }
    
    public static Set<DataComponentType<?>> getTopLevelHandledDcts(final Class<? extends CraftMetaItem> clazz) {
        synchronized (CraftMetaItem.HANDLED_DCTS_PER_TYPE) {
            if (CraftMetaItem.HANDLED_DCTS_PER_TYPE.isEmpty()) {
                final Map<Class<? extends CraftMetaItem>, Set<DataComponentType<?>>> map = new HashMap<Class<? extends CraftMetaItem>, Set<DataComponentType<?>>>();
                map.put(CraftMetaArmor.class, (Set<DataComponentType<?>>)Set.of(CraftMetaArmor.TRIM.TYPE));
                map.put(CraftMetaArmorStand.class, (Set<DataComponentType<?>>)Set.of(CraftMetaArmorStand.ENTITY_TAG.TYPE));
                map.put(CraftMetaAxolotlBucket.class, (Set<DataComponentType<?>>)Set.of(CraftMetaAxolotlBucket.ENTITY_TAG.TYPE, (DataComponentType<TypedEntityData<EntityType<?>>>)CraftMetaAxolotlBucket.BUCKET_ENTITY_TAG.TYPE));
                map.put(CraftMetaBanner.class, (Set<DataComponentType<?>>)Set.of(CraftMetaBanner.PATTERNS.TYPE));
                map.put(CraftMetaShield.class, (Set<DataComponentType<?>>)Set.of(CraftMetaShield.BASE_COLOR.TYPE, (DataComponentType<DyeColor>)CraftMetaBanner.PATTERNS.TYPE));
                map.put(CraftMetaBlockState.class, (Set<DataComponentType<?>>)Set.of(CraftMetaBlockState.BLOCK_ENTITY_TAG.TYPE));
                map.put(CraftMetaBook.class, (Set<DataComponentType<?>>)Set.of(CraftMetaBook.BOOK_CONTENT.TYPE));
                map.put(CraftMetaBookSigned.class, (Set<DataComponentType<?>>)Set.of(CraftMetaBookSigned.BOOK_CONTENT.TYPE));
                map.put(CraftMetaBundle.class, (Set<DataComponentType<?>>)Set.of(CraftMetaBundle.ITEMS.TYPE));
                map.put(CraftMetaCharge.class, (Set<DataComponentType<?>>)Set.of(CraftMetaCharge.EXPLOSION.TYPE));
                map.put(CraftMetaColorableArmor.class, (Set<DataComponentType<?>>)Set.of(CraftMetaArmor.TRIM.TYPE, (DataComponentType<ArmorTrim>)CraftMetaLeatherArmor.COLOR.TYPE));
                map.put(CraftMetaCompass.class, (Set<DataComponentType<?>>)Set.of(CraftMetaCompass.LODESTONE_TARGET.TYPE));
                map.put(CraftMetaCrossbow.class, (Set<DataComponentType<?>>)Set.of(CraftMetaCrossbow.CHARGED_PROJECTILES.TYPE));
                map.put(CraftMetaEnchantedBook.class, (Set<DataComponentType<?>>)Set.of(CraftMetaEnchantedBook.STORED_ENCHANTMENTS.TYPE));
                map.put(CraftMetaEntityTag.class, (Set<DataComponentType<?>>)Set.of(CraftMetaEntityTag.ENTITY_TAG.TYPE));
                map.put(CraftMetaFirework.class, (Set<DataComponentType<?>>)Set.of(CraftMetaFirework.FIREWORKS.TYPE));
                map.put(CraftMetaKnowledgeBook.class, (Set<DataComponentType<?>>)Set.of(CraftMetaKnowledgeBook.BOOK_RECIPES.TYPE));
                map.put(CraftMetaLeatherArmor.class, (Set<DataComponentType<?>>)Set.of(CraftMetaLeatherArmor.COLOR.TYPE));
                map.put(CraftMetaMap.class, (Set<DataComponentType<?>>)Set.of(CraftMetaMap.MAP_COLOR.TYPE, (DataComponentType<MapItemColor>)CraftMetaMap.MAP_POST_PROCESSING.TYPE, (DataComponentType<MapItemColor>)CraftMetaMap.MAP_ID.TYPE));
                map.put(CraftMetaMusicInstrument.class, (Set<DataComponentType<?>>)Set.of(CraftMetaMusicInstrument.GOAT_HORN_INSTRUMENT.TYPE));
                map.put(CraftMetaOminousBottle.class, (Set<DataComponentType<?>>)Set.of(CraftMetaOminousBottle.OMINOUS_BOTTLE_AMPLIFIER.TYPE));
                map.put(CraftMetaPotion.class, (Set<DataComponentType<?>>)Set.of(CraftMetaPotion.POTION_CONTENTS.TYPE));
                map.put(CraftMetaSkull.class, (Set<DataComponentType<?>>)Set.of(CraftMetaSkull.SKULL_PROFILE.TYPE, (DataComponentType<ResolvableProfile>)CraftMetaSkull.NOTE_BLOCK_SOUND.TYPE));
                map.put(CraftMetaSpawnEgg.class, (Set<DataComponentType<?>>)Set.of(CraftMetaSpawnEgg.ENTITY_TAG.TYPE));
                map.put(CraftMetaSuspiciousStew.class, (Set<DataComponentType<?>>)Set.of(CraftMetaSuspiciousStew.EFFECTS.TYPE));
                map.put(CraftMetaTropicalFishBucket.class, (Set<DataComponentType<?>>)Set.of(CraftMetaTropicalFishBucket.ENTITY_TAG.TYPE, (DataComponentType<TypedEntityData<EntityType<?>>>)CraftMetaTropicalFishBucket.BUCKET_ENTITY_TAG.TYPE));
                for (final Map.Entry<Class<? extends CraftMetaItem>, Set<DataComponentType<?>>> entry : map.entrySet()) {
                    final ArrayList<DataComponentType<?>> topLevelTags = new ArrayList<DataComponentType<?>>(entry.getValue());
                    topLevelTags.addAll(CraftMetaItem.DEFAULT_HANDLED_DCTS);
                    CraftMetaItem.HANDLED_DCTS_PER_TYPE.put(entry.getKey(), Set.copyOf((Collection<? extends DataComponentType<?>>)topLevelTags));
                }
            }
            return CraftMetaItem.HANDLED_DCTS_PER_TYPE.getOrDefault(clazz, CraftMetaItem.DEFAULT_HANDLED_DCTS);
        }
    }
    
    protected static <T> Optional<? extends T> getOrEmpty(final DataComponentPatch tag, final ItemMetaKeyType<T> type) {
        return getOrEmpty(tag, type.TYPE);
    }
    
    protected static <T> Optional<? extends T> getOrEmpty(final DataComponentPatch tag, final DataComponentType<T> type) {
        final Optional<? extends T> result = (Optional<? extends T>)tag.get((DataComponentType<?>)type);
        return (result != null) ? result : Optional.empty();
    }
    
    @Override
    public Set<Material> getCanDestroy() {
        return this.hasDestroyableKeys() ? convertToLegacyMaterial(this.canBreakPredicates) : Collections.emptySet();
    }
    
    @Override
    public void setCanDestroy(final Set<Material> canDestroy) {
        Preconditions.checkArgument(canDestroy != null, (Object)"Cannot replace with null set!");
        this.canBreakPredicates = convertFromLegacyMaterial(canDestroy);
    }
    
    @Override
    public Set<Material> getCanPlaceOn() {
        return this.hasPlaceableKeys() ? convertToLegacyMaterial(this.canPlaceOnPredicates) : Collections.emptySet();
    }
    
    @Override
    public void setCanPlaceOn(final Set<Material> canPlaceOn) {
        Preconditions.checkArgument(canPlaceOn != null, (Object)"Cannot replace with null set!");
        this.canPlaceOnPredicates = convertFromLegacyMaterial(canPlaceOn);
    }
    
    private static List<BlockPredicate> convertFromLegacyMaterial(final Collection<Material> materials) {
        final Registry<Block> blockRegistry = CraftRegistry.getMinecraftRegistry().lookupOrThrow((ResourceKey<? extends Registry<? extends Block>>)Registries.BLOCK);
        return materials.stream().map(m -> BlockPredicate.Builder.block().of(blockRegistry, CraftBlockType.bukkitToMinecraft(m)).build()).toList();
    }
    
    private static Set<Material> convertToLegacyMaterial(final List<BlockPredicate> predicates) {
        return predicates.stream().flatMap(p -> p.blocks().map((Function<? super HolderSet<Block>, ? extends Stream<Object>>)HolderSet::stream).orElse(Stream.empty())).map(holder -> CraftBlockType.minecraftToBukkit(holder.value())).collect((Collector<? super Object, ?, Set<Material>>)Collectors.toSet());
    }
    
    @Override
    public Set<Namespaced> getDestroyableKeys() {
        return this.hasDestroyableKeys() ? convertToLegacyNamespaced(this.canBreakPredicates) : Collections.emptySet();
    }
    
    @Override
    public void setDestroyableKeys(final Collection<Namespaced> canDestroy) {
        Preconditions.checkArgument(canDestroy != null, (Object)"Cannot replace with null collection!");
        Preconditions.checkArgument(ofAcceptableType(canDestroy), (Object)"Can only use NamespacedKey or NamespacedTag objects!");
        this.canBreakPredicates = convertFromLegacyNamespaced(canDestroy);
    }
    
    @Override
    public Set<Namespaced> getPlaceableKeys() {
        return this.hasPlaceableKeys() ? convertToLegacyNamespaced(this.canPlaceOnPredicates) : Collections.emptySet();
    }
    
    @Override
    public void setPlaceableKeys(final Collection<Namespaced> canPlaceOn) {
        Preconditions.checkArgument(canPlaceOn != null, (Object)"Cannot replace with null collection!");
        Preconditions.checkArgument(ofAcceptableType(canPlaceOn), (Object)"Can only use NamespacedKey or NamespacedTag objects!");
        this.canPlaceOnPredicates = convertFromLegacyNamespaced(canPlaceOn);
    }
    
    private static List<BlockPredicate> convertFromLegacyNamespaced(final Collection<Namespaced> namespaceds) {
        final List<BlockPredicate> predicates = new ArrayList<BlockPredicate>();
        final Registry<Block> blockRegistry = CraftRegistry.getMinecraftRegistry().lookupOrThrow((ResourceKey<? extends Registry<? extends Block>>)Registries.BLOCK);
        for (final Namespaced namespaced : namespaceds) {
            if (namespaced instanceof final NamespacedKey key) {
                predicates.add(BlockPredicate.Builder.block().of(blockRegistry, CraftBlockType.bukkitToMinecraft(Objects.requireNonNull(org.bukkit.Registry.MATERIAL.get(key)))).build());
            }
            else {
                if (!(namespaced instanceof NamespacedTag)) {
                    continue;
                }
                final NamespacedTag tag = (NamespacedTag)namespaced;
                predicates.add(BlockPredicate.Builder.block().of(blockRegistry, TagKey.create((ResourceKey<? extends Registry<Block>>)Registries.BLOCK, Identifier.fromNamespaceAndPath(tag.getNamespace(), tag.getKey()))).build());
            }
        }
        return predicates;
    }
    
    private static Set<Namespaced> convertToLegacyNamespaced(final Collection<BlockPredicate> predicates) {
        final Set<Namespaced> namespaceds = (Set<Namespaced>)Sets.newHashSet();
        for (final BlockPredicate predicate : predicates) {
            if (predicate.blocks().isEmpty()) {
                continue;
            }
            final HolderSet<Block> holders = predicate.blocks().get();
            if (holders instanceof final HolderSet.Named named2) {
                final HolderSet.Named<Block> named = named2;
                namespaceds.add(new NamespacedTag(named.key().location().getNamespace(), named.key().location().getPath()));
            }
            else {
                holders.forEach(h -> h.unwrapKey().ifPresent(key -> namespaceds.add(new NamespacedKey(key.identifier().getNamespace(), key.identifier().getPath()))));
            }
        }
        return namespaceds;
    }
    
    @Override
    public boolean hasPlaceableKeys() {
        return this.canPlaceOnPredicates != null;
    }
    
    @Override
    public boolean hasDestroyableKeys() {
        return this.canBreakPredicates != null;
    }
    
    private static boolean ofAcceptableType(final Collection<Namespaced> namespacedResources) {
        for (final Namespaced resource : namespacedResources) {
            if (!(resource instanceof NamespacedKey) && !(resource instanceof NamespacedTag)) {
                return false;
            }
        }
        return true;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        NAME = new ItemMetaKeyType<Component>(DataComponents.CUSTOM_NAME, "display-name");
        ITEM_NAME = new ItemMetaKeyType<Component>(DataComponents.ITEM_NAME, "item-name");
        LORE = new ItemMetaKeyType<ItemLore>(DataComponents.LORE, "lore");
        CUSTOM_MODEL_DATA = new ItemMetaKeyType<CustomModelData>(DataComponents.CUSTOM_MODEL_DATA, "custom-model-data");
        ENCHANTABLE = new ItemMetaKeyType<Enchantable>(DataComponents.ENCHANTABLE, "enchantable");
        ENCHANTMENTS = new ItemMetaKeyType<ItemEnchantments>(DataComponents.ENCHANTMENTS, "enchants");
        REPAIR = new ItemMetaKeyType<Integer>(DataComponents.REPAIR_COST, "repair-cost");
        ATTRIBUTES = new ItemMetaKeyType<ItemAttributeModifiers>(DataComponents.ATTRIBUTE_MODIFIERS, "attribute-modifiers");
        ATTRIBUTES_IDENTIFIER = new ItemMetaKey("AttributeName");
        ATTRIBUTES_SLOT = new ItemMetaKey("Slot");
        HIDEFLAGS = new ItemMetaKey("ItemFlags");
        TOOLTIP_DISPLAY = new ItemMetaKeyType<TooltipDisplay>(DataComponents.TOOLTIP_DISPLAY, "tool-tip-display");
        TOOLTIP_STYLE = new ItemMetaKeyType<Identifier>(DataComponents.TOOLTIP_STYLE, "tool-tip-style");
        ITEM_MODEL = new ItemMetaKeyType<Identifier>(DataComponents.ITEM_MODEL, "item-model");
        UNBREAKABLE = new ItemMetaKeyType<Unit>(DataComponents.UNBREAKABLE, "Unbreakable");
        ENCHANTMENT_GLINT_OVERRIDE = new ItemMetaKeyType<Boolean>(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, "enchantment-glint-override");
        GLIDER = new ItemMetaKeyType<Unit>(DataComponents.GLIDER, "glider");
        DAMAGE_RESISTANT = new ItemMetaKeyType<DamageResistant>(DataComponents.DAMAGE_RESISTANT, "damage-resistant");
        MAX_STACK_SIZE = new ItemMetaKeyType<Integer>(DataComponents.MAX_STACK_SIZE, "max-stack-size");
        RARITY = new ItemMetaKeyType<Rarity>(DataComponents.RARITY, "rarity");
        USE_REMAINDER = new ItemMetaKeyType<UseRemainder>(DataComponents.USE_REMAINDER, "use-remainder");
        USE_COOLDOWN = new ItemMetaKeyType<UseCooldown>(DataComponents.USE_COOLDOWN, "use-cooldown");
        FOOD = new ItemMetaKeyType<FoodProperties>(DataComponents.FOOD, "food");
        TOOL = new ItemMetaKeyType<Tool>(DataComponents.TOOL, "tool");
        EQUIPPABLE = new ItemMetaKeyType<Equippable>(DataComponents.EQUIPPABLE, "equippable");
        JUKEBOX_PLAYABLE = new ItemMetaKeyType<JukeboxPlayable>(DataComponents.JUKEBOX_PLAYABLE, "jukebox-playable");
        DAMAGE = new ItemMetaKeyType<Integer>(DataComponents.DAMAGE, "Damage");
        MAX_DAMAGE = new ItemMetaKeyType<Integer>(DataComponents.MAX_DAMAGE, "max-damage");
        BLOCK_DATA = new ItemMetaKeyType<BlockItemStateProperties>(DataComponents.BLOCK_STATE, "BlockStateTag");
        CAN_PLACE_ON = new ItemMetaKeyType<AdventureModePredicate>(DataComponents.CAN_PLACE_ON);
        CAN_BREAK = new ItemMetaKeyType<AdventureModePredicate>(DataComponents.CAN_BREAK);
        BUKKIT_CUSTOM_TAG = new ItemMetaKey("PublicBukkitValues");
        CUSTOM_DATA = new ItemMetaKeyType<CustomData>(DataComponents.CUSTOM_DATA);
        HIDDEN_COMPONENTS_PREVIOUSLY = Set.of((DataComponentType[])new DataComponentType[] { DataComponents.BANNER_PATTERNS, DataComponents.BEES, DataComponents.BLOCK_ENTITY_DATA, DataComponents.BLOCK_STATE, DataComponents.BUNDLE_CONTENTS, DataComponents.CHARGED_PROJECTILES, DataComponents.CONTAINER, DataComponents.CONTAINER_LOOT, DataComponents.FIREWORK_EXPLOSION, DataComponents.FIREWORKS, DataComponents.INSTRUMENT, DataComponents.JUKEBOX_PLAYABLE, DataComponents.MAP_ID, DataComponents.PAINTING_VARIANT, DataComponents.POT_DECORATIONS, DataComponents.POTION_CONTENTS, DataComponents.TROPICAL_FISH_PATTERN, DataComponents.WRITTEN_BOOK_CONTENT });
        ITEM_FLAG_EQUIVALENTS = ImmutableMap.builder().put(ItemFlag.HIDE_ATTRIBUTES, Set.of(DataComponents.ATTRIBUTE_MODIFIERS)).put(ItemFlag.HIDE_ENCHANTS, Set.of((DataComponentType<ItemAttributeModifiers>)DataComponents.ENCHANTMENTS)).put(ItemFlag.HIDE_STORED_ENCHANTS, Set.of((DataComponentType<ItemAttributeModifiers>)DataComponents.STORED_ENCHANTMENTS)).put(ItemFlag.HIDE_UNBREAKABLE, Set.of((DataComponentType<ItemAttributeModifiers>)DataComponents.UNBREAKABLE)).put(ItemFlag.HIDE_DYE, Set.of((DataComponentType<ItemAttributeModifiers>)DataComponents.DYED_COLOR)).put(ItemFlag.HIDE_ARMOR_TRIM, Set.of((DataComponentType<ItemAttributeModifiers>)DataComponents.TRIM)).put(ItemFlag.HIDE_PLACED_ON, Set.of((DataComponentType<ItemAttributeModifiers>)DataComponents.CAN_PLACE_ON)).put(ItemFlag.HIDE_DESTROYS, Set.of((DataComponentType<ItemAttributeModifiers>)DataComponents.CAN_BREAK)).put(ItemFlag.HIDE_ADDITIONAL_TOOLTIP, (Set<DataComponentType<ItemAttributeModifiers>>)CraftMetaItem.HIDDEN_COMPONENTS_PREVIOUSLY).buildOrThrow();
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
        HANDLED_DCTS_PER_TYPE = new HashMap<Class<? extends CraftMetaItem>, Set<DataComponentType<?>>>();
        DEFAULT_HANDLED_DCTS = Set.of((DataComponentType[])new DataComponentType[] { CraftMetaItem.NAME.TYPE, CraftMetaItem.ITEM_NAME.TYPE, CraftMetaItem.LORE.TYPE, CraftMetaItem.CUSTOM_MODEL_DATA.TYPE, CraftMetaItem.ENCHANTABLE.TYPE, CraftMetaItem.BLOCK_DATA.TYPE, CraftMetaItem.REPAIR.TYPE, CraftMetaItem.ENCHANTMENTS.TYPE, CraftMetaItem.TOOLTIP_DISPLAY.TYPE, CraftMetaItem.TOOLTIP_STYLE.TYPE, CraftMetaItem.ITEM_MODEL.TYPE, CraftMetaItem.UNBREAKABLE.TYPE, CraftMetaItem.ENCHANTMENT_GLINT_OVERRIDE.TYPE, CraftMetaItem.GLIDER.TYPE, CraftMetaItem.DAMAGE_RESISTANT.TYPE, CraftMetaItem.MAX_STACK_SIZE.TYPE, CraftMetaItem.RARITY.TYPE, CraftMetaItem.USE_REMAINDER.TYPE, CraftMetaItem.USE_COOLDOWN.TYPE, CraftMetaItem.FOOD.TYPE, CraftMetaItem.TOOL.TYPE, CraftMetaItem.EQUIPPABLE.TYPE, CraftMetaItem.JUKEBOX_PLAYABLE.TYPE, CraftMetaItem.DAMAGE.TYPE, CraftMetaItem.MAX_DAMAGE.TYPE, CraftMetaItem.CUSTOM_DATA.TYPE, CraftMetaItem.ATTRIBUTES.TYPE, CraftMetaItem.CAN_PLACE_ON.TYPE, CraftMetaItem.CAN_BREAK.TYPE });
    }
    
    static class ItemMetaKey
    {
        final String BUKKIT;
        final String NBT;
        
        ItemMetaKey(final String both) {
            this(both, both);
        }
        
        ItemMetaKey(final String nbt, final String bukkit) {
            this.NBT = nbt;
            this.BUKKIT = bukkit;
        }
        
        @Retention(RetentionPolicy.SOURCE)
        @Target({ ElementType.FIELD })
        @interface Specific {
            To value();
            
            public enum To
            {
                BUKKIT, 
                NBT;
            }
        }
    }
    
    static final class ItemMetaKeyType<T> extends ItemMetaKey
    {
        final DataComponentType<T> TYPE;
        
        ItemMetaKeyType(final DataComponentType<T> type) {
            this(type, null, null);
        }
        
        ItemMetaKeyType(final DataComponentType<T> type, final String both) {
            this(type, both, both);
        }
        
        ItemMetaKeyType(final DataComponentType<T> type, final String nbt, final String bukkit) {
            super(nbt, bukkit);
            this.TYPE = type;
        }
    }
    
    abstract static class Applicator
    {
        final DataComponentPatch.Builder builder;
        
        Applicator() {
            this.builder = DataComponentPatch.builder();
        }
        
        void skullCallback(final ResolvableProfile resolvableProfile) {
        }
        
         <T> Applicator put(final ItemMetaKeyType<T> key, final T value) {
            this.builder.set(key.TYPE, value);
            return this;
        }
        
        DataComponentPatch build() {
            return this.builder.build();
        }
    }
    
    private static class EnchantmentMap extends TreeMap<Enchantment, Integer>
    {
        private EnchantmentMap(final Map<Enchantment, Integer> enchantments) {
            this();
            this.putAll(enchantments);
        }
        
        private EnchantmentMap() {
            super(Comparator.comparing(o -> o.getKey().toString()));
        }
        
        @Override
        public EnchantmentMap clone() {
            return (EnchantmentMap)super.clone();
        }
    }
}
