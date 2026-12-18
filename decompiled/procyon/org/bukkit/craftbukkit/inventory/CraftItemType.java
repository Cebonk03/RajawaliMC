// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import io.papermc.paper.datacomponent.PaperDataComponentType;
import net.minecraft.world.item.Rarity;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.World;
import org.bukkit.inventory.CreativeCategory;
import java.util.Iterator;
import org.bukkit.craftbukkit.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.attribute.CraftAttribute;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.world.entity.EquipmentSlotGroup;
import java.util.function.Predicate;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import com.google.common.collect.Multimap;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.component.DataComponents;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.block.BlockType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.world.level.ItemLike;
import java.util.function.Consumer;
import org.bukkit.inventory.ItemStack;
import com.google.common.base.Suppliers;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.Material;
import java.util.function.Supplier;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import org.bukkit.inventory.ItemType;
import net.minecraft.world.item.Item;
import io.papermc.paper.registry.HolderableBase;
import org.bukkit.inventory.meta.ItemMeta;

@NullMarked
public class CraftItemType<M extends ItemMeta> extends HolderableBase<Item> implements ItemType.Typed<M>, PaperFeatureDependent<Item>
{
    private final Supplier<CraftItemMetas.ItemMetaData<M>> itemMetaData;
    
    public static Material minecraftToBukkit(final Item item) {
        return CraftMagicNumbers.getMaterial(item);
    }
    
    public static Item bukkitToMinecraft(final Material material) {
        return CraftMagicNumbers.getItem(material);
    }
    
    public static ItemType minecraftToBukkitNew(final Item minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.ITEM);
    }
    
    public static Item bukkitToMinecraftNew(final ItemType bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    public CraftItemType(final Holder<Item> holder) {
        super(holder);
        this.itemMetaData = (Supplier<CraftItemMetas.ItemMetaData<M>>)Suppliers.memoize(() -> CraftItemMetas.getItemMetaData(this));
    }
    
    @Override
    public ItemType.Typed<ItemMeta> typed() {
        return this.typed(ItemMeta.class);
    }
    
    @Override
    public <Other extends ItemMeta> ItemType.Typed<Other> typed(final Class<Other> itemMetaType) {
        if (itemMetaType.isAssignableFrom(this.itemMetaData.get().metaClass())) {
            return (ItemType.Typed<Other>)this;
        }
        throw new IllegalArgumentException("Cannot type item type " + String.valueOf(this) + " to meta type " + itemMetaType.getSimpleName());
    }
    
    @Override
    public ItemStack createItemStack() {
        return this.createItemStack(1, null);
    }
    
    @Override
    public ItemStack createItemStack(final int amount) {
        return this.createItemStack(amount, null);
    }
    
    @Override
    public ItemStack createItemStack(final Consumer<? super M> metaConfigurator) {
        return this.createItemStack(1, metaConfigurator);
    }
    
    @Override
    public ItemStack createItemStack(final int amount, final Consumer<? super M> metaConfigurator) {
        final net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(this.getHandle(), amount);
        final CraftItemStack mirror = CraftItemStack.asCraftMirror(stack);
        if (metaConfigurator != null) {
            mirror.editMeta(this.getItemMetaClass(), (Consumer<? super ItemMeta>)metaConfigurator);
        }
        return mirror;
    }
    
    public M getItemMeta(final net.minecraft.world.item.ItemStack itemStack, final Set<DataComponentType<?>> extraHandledDcts) {
        return this.itemMetaData.get().fromItemStack().apply(itemStack, extraHandledDcts);
    }
    
    public M getItemMeta(final ItemMeta itemMeta) {
        return this.itemMetaData.get().fromItemMeta().apply(this, (CraftMetaItem)itemMeta);
    }
    
    @Override
    public boolean hasBlockType() {
        return this.getHandle() instanceof BlockItem;
    }
    
    @Override
    public BlockType getBlockType() {
        final BlockItem handle = this.getHandle();
        if (handle instanceof BlockItem) {
            final BlockItem block = handle;
            return CraftBlockType.minecraftToBukkitNew(block.getBlock());
        }
        throw new IllegalStateException("The item type " + String.valueOf(this.getKey()) + " has no corresponding block type");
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
        return this.getHandle().components().getOrDefault(DataComponents.MAX_STACK_SIZE, 64);
    }
    
    @Override
    public short getMaxDurability() {
        return this.getHandle().components().getOrDefault(DataComponents.MAX_DAMAGE, 0).shortValue();
    }
    
    @Override
    public boolean isEdible() {
        return this.getHandle().components().has(DataComponents.FOOD) && this.getHandle().components().has(DataComponents.CONSUMABLE);
    }
    
    @Override
    public boolean isRecord() {
        return this.getHandle().components().has(DataComponents.JUKEBOX_PLAYABLE);
    }
    
    @Override
    public boolean isFuel() {
        return MinecraftServer.getServer().fuelValues().isFuel(new net.minecraft.world.item.ItemStack(this.getHandle()));
    }
    
    @Override
    public int getBurnDuration() {
        final FuelValues fuelValues = MinecraftServer.getServer().fuelValues();
        final net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(this.getHandle());
        if (!fuelValues.isFuel(stack)) {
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
    public ItemType getCraftingRemainingItem() {
        final net.minecraft.world.item.ItemStack expectedItem = this.getHandle().getCraftingRemainder();
        return expectedItem.isEmpty() ? null : minecraftToBukkitNew(expectedItem.getItem());
    }
    
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers() {
        return this.getDefaultAttributeModifiers(sg -> true);
    }
    
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(final EquipmentSlot slot) {
        final net.minecraft.world.entity.EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
        return this.getDefaultAttributeModifiers(sg -> sg.test(nmsSlot));
    }
    
    private Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(final Predicate<EquipmentSlotGroup> slotPredicate) {
        final ImmutableMultimap.Builder<Attribute, AttributeModifier> defaultAttributes = ImmutableMultimap.builder();
        final ItemAttributeModifiers nmsDefaultAttributes = this.getHandle().components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (final ItemAttributeModifiers.Entry entry : nmsDefaultAttributes.modifiers()) {
            if (!slotPredicate.test(entry.slot())) {
                continue;
            }
            final Attribute attribute = CraftAttribute.minecraftHolderToBukkit(entry.attribute());
            final AttributeModifier modifier = CraftAttributeInstance.convert(entry.modifier(), entry.slot());
            defaultAttributes.put(attribute, modifier);
        }
        return defaultAttributes.build();
    }
    
    @Override
    public CreativeCategory getCreativeCategory() {
        return CreativeCategory.BUILDING_BLOCKS;
    }
    
    @Override
    public boolean isEnabledByFeature(final World world) {
        Preconditions.checkArgument(world != null, (Object)"World cannot be null");
        return this.getHandle().isEnabled(((CraftWorld)world).getHandle().enabledFeatures());
    }
    
    @Override
    public String getTranslationKey() {
        return this.getHandle().getDescriptionId();
    }
    
    @Override
    public Material asMaterial() {
        return org.bukkit.Registry.MATERIAL.get(this.getKey());
    }
    
    @Override
    public String translationKey() {
        return this.getHandle().getDescriptionId();
    }
    
    @Override
    public ItemRarity getItemRarity() {
        final Rarity rarity = this.getHandle().components().get((DataComponentType<? extends Rarity>)DataComponents.RARITY);
        return (rarity == null) ? null : ItemRarity.valueOf(rarity.name());
    }
    
    @Override
    public <T> T getDefaultData(final io.papermc.paper.datacomponent.DataComponentType.Valued<T> type) {
        return PaperDataComponentType.convertDataComponentValue(this.getHandle().components(), (PaperDataComponentType.ValuedImpl<T, Object>)(PaperDataComponentType.ValuedImpl)type);
    }
    
    @Override
    public boolean hasDefaultData(final io.papermc.paper.datacomponent.DataComponentType type) {
        return this.getHandle().components().has(PaperDataComponentType.bukkitToMinecraft(type));
    }
    
    @Override
    public Set<io.papermc.paper.datacomponent.DataComponentType> getDefaultDataTypes() {
        return PaperDataComponentType.minecraftToBukkit(this.getHandle().components().keySet());
    }
}
