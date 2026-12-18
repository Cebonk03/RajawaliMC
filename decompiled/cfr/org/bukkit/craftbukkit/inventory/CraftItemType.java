/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.PaperDataComponentType;
import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.FuelValues;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.BlockType;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.attribute.CraftAttribute;
import org.bukkit.craftbukkit.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.inventory.CraftItemMetas;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.inventory.CraftMetaItem;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.inventory.CreativeCategory;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class CraftItemType<M extends ItemMeta>
extends HolderableBase<Item>
implements ItemType.Typed<M>,
PaperFeatureDependent<Item> {
    private final Supplier<CraftItemMetas.ItemMetaData<M>> itemMetaData = Suppliers.memoize(() -> CraftItemMetas.getItemMetaData(this));
    private static transient /* synthetic */ String NpDsVnktRh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Material minecraftToBukkit(Item item) {
        return CraftMagicNumbers.getMaterial(item);
    }

    public static Item bukkitToMinecraft(Material material) {
        return CraftMagicNumbers.getItem(material);
    }

    public static ItemType minecraftToBukkitNew(Item minecraft) {
        return (ItemType)CraftRegistry.minecraftToBukkit(minecraft, Registries.ITEM);
    }

    public static Item bukkitToMinecraftNew(ItemType bukkit) {
        return (Item)CraftRegistry.bukkitToMinecraft(bukkit);
    }

    public CraftItemType(Holder<Item> holder) {
        super(holder);
    }

    @Override
    public ItemType.Typed<ItemMeta> typed() {
        return this.typed((Class)ItemMeta.class);
    }

    public <Other extends ItemMeta> ItemType.Typed<Other> typed(Class<Other> itemMetaType) {
        if (itemMetaType.isAssignableFrom(this.itemMetaData.get().metaClass())) {
            return this;
        }
        throw new IllegalArgumentException("Cannot type item type " + String.valueOf(this) + " to meta type " + itemMetaType.getSimpleName());
    }

    @Override
    public ItemStack createItemStack() {
        return this.createItemStack(1, null);
    }

    @Override
    public ItemStack createItemStack(int amount) {
        return this.createItemStack(amount, null);
    }

    @Override
    public ItemStack createItemStack(@Nullable Consumer<? super M> metaConfigurator) {
        return this.createItemStack(1, metaConfigurator);
    }

    @Override
    public ItemStack createItemStack(int amount, @Nullable Consumer<? super M> metaConfigurator) {
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack((ItemLike)this.getHandle(), amount);
        CraftItemStack mirror = CraftItemStack.asCraftMirror(stack);
        if (metaConfigurator != null) {
            mirror.editMeta(this.getItemMetaClass(), metaConfigurator);
        }
        return mirror;
    }

    public M getItemMeta(net.minecraft.world.item.ItemStack itemStack, Set<DataComponentType<?>> extraHandledDcts) {
        return (M)((ItemMeta)this.itemMetaData.get().fromItemStack().apply(itemStack, extraHandledDcts));
    }

    public M getItemMeta(ItemMeta itemMeta) {
        return (M)((ItemMeta)this.itemMetaData.get().fromItemMeta().apply(this, (CraftMetaItem)itemMeta));
    }

    @Override
    public boolean hasBlockType() {
        return this.getHandle() instanceof BlockItem;
    }

    @Override
    public BlockType getBlockType() {
        Object m = this.getHandle();
        if (!(m instanceof BlockItem)) {
            throw new IllegalStateException("The item type " + String.valueOf(this.getKey()) + " has no corresponding block type");
        }
        BlockItem block = (BlockItem)m;
        return CraftBlockType.minecraftToBukkitNew(block.getBlock());
    }

    @Override
    public Class<M> getItemMetaClass() {
        if (this == ItemType.AIR) {
            throw new UnsupportedOperationException("Air does not have ItemMeta");
        }
        return this.itemMetaData.get().metaClass();
    }

    @Override
    public int getMaxStackSize() {
        return ((Item)this.getHandle()).components().getOrDefault(DataComponents.MAX_STACK_SIZE, 64);
    }

    @Override
    public short getMaxDurability() {
        return ((Item)this.getHandle()).components().getOrDefault(DataComponents.MAX_DAMAGE, 0).shortValue();
    }

    @Override
    public boolean isEdible() {
        return ((Item)this.getHandle()).components().has(DataComponents.FOOD) && ((Item)this.getHandle()).components().has(DataComponents.CONSUMABLE);
    }

    @Override
    public boolean isRecord() {
        return ((Item)this.getHandle()).components().has(DataComponents.JUKEBOX_PLAYABLE);
    }

    @Override
    public boolean isFuel() {
        return MinecraftServer.getServer().fuelValues().isFuel(new net.minecraft.world.item.ItemStack((ItemLike)this.getHandle()));
    }

    @Override
    public int getBurnDuration() {
        net.minecraft.world.item.ItemStack stack;
        FuelValues fuelValues = MinecraftServer.getServer().fuelValues();
        if (!fuelValues.isFuel(stack = new net.minecraft.world.item.ItemStack((ItemLike)this.getHandle()))) {
            return 0;
        }
        return fuelValues.burnDuration(stack);
    }

    @Override
    public boolean isCompostable() {
        return ComposterBlock.COMPOSTABLES.containsKey(this.getHandle());
    }

    @Override
    public float getCompostChance() {
        Preconditions.checkArgument(this.isCompostable(), "The item type " + String.valueOf(this.getKey()) + " is not compostable");
        return ComposterBlock.COMPOSTABLES.getFloat(this.getHandle());
    }

    @Override
    public @Nullable ItemType getCraftingRemainingItem() {
        net.minecraft.world.item.ItemStack expectedItem = ((Item)this.getHandle()).getCraftingRemainder();
        return expectedItem.isEmpty() ? null : CraftItemType.minecraftToBukkitNew(expectedItem.getItem());
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers() {
        return this.getDefaultAttributeModifiers((EquipmentSlotGroup sg) -> true);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(org.bukkit.inventory.EquipmentSlot slot) {
        EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
        return this.getDefaultAttributeModifiers((EquipmentSlotGroup sg) -> sg.test(nmsSlot));
    }

    private Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(Predicate<EquipmentSlotGroup> slotPredicate) {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> defaultAttributes = ImmutableMultimap.builder();
        ItemAttributeModifiers nmsDefaultAttributes = ((Item)this.getHandle()).components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry entry : nmsDefaultAttributes.modifiers()) {
            if (!slotPredicate.test(entry.slot())) continue;
            Attribute attribute = CraftAttribute.minecraftHolderToBukkit(entry.attribute());
            AttributeModifier modifier = CraftAttributeInstance.convert(entry.modifier(), entry.slot());
            defaultAttributes.put(attribute, modifier);
        }
        return defaultAttributes.build();
    }

    @Override
    public CreativeCategory getCreativeCategory() {
        return CreativeCategory.BUILDING_BLOCKS;
    }

    @Override
    public boolean isEnabledByFeature(World world) {
        Preconditions.checkArgument(world != null, "World cannot be null");
        return ((Item)this.getHandle()).isEnabled(((CraftWorld)world).getHandle().enabledFeatures());
    }

    @Override
    public String getTranslationKey() {
        return ((Item)this.getHandle()).getDescriptionId();
    }

    @Override
    public @Nullable Material asMaterial() {
        return Registry.MATERIAL.get(this.getKey());
    }

    @Override
    public String translationKey() {
        return ((Item)this.getHandle()).getDescriptionId();
    }

    @Override
    public @Nullable ItemRarity getItemRarity() {
        Rarity rarity = ((Item)this.getHandle()).components().get(DataComponents.RARITY);
        return rarity == null ? null : ItemRarity.valueOf(rarity.name());
    }

    @Override
    public <T> @Nullable T getDefaultData(DataComponentType.Valued<T> type) {
        return (T)PaperDataComponentType.convertDataComponentValue(((Item)this.getHandle()).components(), (PaperDataComponentType.ValuedImpl)type);
    }

    @Override
    public boolean hasDefaultData(io.papermc.paper.datacomponent.DataComponentType type) {
        return ((Item)this.getHandle()).components().has(PaperDataComponentType.bukkitToMinecraft(type));
    }

    @Override
    public Set<io.papermc.paper.datacomponent.DataComponentType> getDefaultDataTypes() {
        return PaperDataComponentType.minecraftToBukkit(((Item)this.getHandle()).components().keySet());
    }
}

