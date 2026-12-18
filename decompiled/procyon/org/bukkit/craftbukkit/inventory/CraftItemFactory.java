// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.craftbukkit.inventory.components.CraftUseCooldownComponent;
import org.bukkit.craftbukkit.inventory.components.CraftJukeboxComponent;
import org.bukkit.craftbukkit.inventory.components.CraftToolComponent;
import org.bukkit.craftbukkit.inventory.components.CraftFoodComponent;
import org.bukkit.craftbukkit.inventory.components.CraftEquippableComponent;
import org.bukkit.craftbukkit.inventory.components.CraftCustomModelDataComponent;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.component.DataComponents;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.minecraft.server.MinecraftServer;
import java.util.Random;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.apache.commons.lang3.StringUtils;
import net.md_5.bungee.api.chat.hover.content.Content;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.key.Keyed;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.event.HoverEvent;
import java.util.function.UnaryOperator;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.World;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import net.minecraft.world.item.SpawnEggItem;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.entity.EntityType;
import net.minecraft.core.component.DataComponentPatch;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderLookup;
import net.minecraft.commands.arguments.item.ItemParser;
import org.bukkit.craftbukkit.CraftRegistry;
import com.mojang.brigadier.StringReader;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.util.CraftLegacy;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import net.minecraft.util.RandomSource;
import org.bukkit.Color;
import org.bukkit.inventory.ItemFactory;

public final class CraftItemFactory implements ItemFactory
{
    static final Color DEFAULT_LEATHER_COLOR;
    private static final CraftItemFactory instance;
    private static final RandomSource randomSource;
    
    private CraftItemFactory() {
    }
    
    @Override
    public boolean isApplicable(final ItemMeta meta, final ItemStack itemstack) {
        return itemstack != null && this.isApplicable(meta, itemstack.getType());
    }
    
    @Override
    public boolean isApplicable(final ItemMeta meta, Material type) {
        type = CraftLegacy.fromLegacy(type);
        if (type == null || meta == null) {
            return false;
        }
        Preconditions.checkArgument(meta instanceof CraftMetaItem, "Meta of %s not created by %s", meta.getClass().toString(), CraftItemFactory.class.getName());
        return ((CraftMetaItem)meta).applicableTo(type);
    }
    
    @Override
    public ItemMeta getItemMeta(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        return this.getItemMeta(material, null);
    }
    
    private ItemMeta getItemMeta(Material material, final CraftMetaItem meta) {
        material = CraftLegacy.fromLegacy(material);
        if (!material.isItem()) {
            return new CraftMetaItem(meta);
        }
        return ((CraftItemType)material.asItemType()).getItemMeta(meta);
    }
    
    @Override
    public boolean equals(final ItemMeta meta1, final ItemMeta meta2) {
        if (meta1 == meta2) {
            return true;
        }
        if (meta1 == null) {
            return ((CraftMetaItem)meta2).isEmpty();
        }
        Preconditions.checkArgument(meta1 instanceof CraftMetaItem, "First meta of %s does not belong to %s", meta1.getClass().getName(), CraftItemFactory.class.getName());
        if (meta2 != null) {
            Preconditions.checkArgument(meta2 instanceof CraftMetaItem, "Second meta of %s does not belong to %s", meta2.getClass().getName(), CraftItemFactory.class.getName());
            return this.equals((CraftMetaItem)meta1, (CraftMetaItem)meta2);
        }
        return ((CraftMetaItem)meta1).isEmpty();
    }
    
    boolean equals(final CraftMetaItem meta1, final CraftMetaItem meta2) {
        return meta1.equalsCommon(meta2) && meta1.notUncommon(meta2) && meta2.notUncommon(meta1);
    }
    
    public static CraftItemFactory instance() {
        return CraftItemFactory.instance;
    }
    
    @Override
    public ItemMeta asMetaFor(final ItemMeta meta, final ItemStack stack) {
        Preconditions.checkArgument(stack != null, (Object)"ItemStack stack cannot be null");
        return this.asMetaFor(meta, stack.getType());
    }
    
    @Override
    public ItemMeta asMetaFor(final ItemMeta meta, final Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        Preconditions.checkArgument(meta instanceof CraftMetaItem, "ItemMeta of %s not created by %s", (meta != null) ? meta.getClass().toString() : "null", CraftItemFactory.class.getName());
        return this.getItemMeta(material, (CraftMetaItem)meta);
    }
    
    @Override
    public Color getDefaultLeatherColor() {
        return CraftItemFactory.DEFAULT_LEATHER_COLOR;
    }
    
    @Override
    public ItemStack createItemStack(final String input) throws IllegalArgumentException {
        try {
            final StringReader reader = new StringReader(input);
            final ItemParser.ItemResult arg = new ItemParser(CraftRegistry.getMinecraftRegistry()).parse(reader);
            Preconditions.checkArgument(!reader.canRead(), "Trailing input found when parsing ItemStack: %s", input);
            final Item item = arg.item().value();
            final net.minecraft.world.item.ItemStack nmsItemStack = new net.minecraft.world.item.ItemStack(item);
            final DataComponentPatch nbt = arg.components();
            if (nbt != null) {
                nmsItemStack.applyComponents(nbt);
            }
            return CraftItemStack.asCraftMirror(nmsItemStack);
        }
        catch (final CommandSyntaxException ex) {
            throw new IllegalArgumentException("Could not parse ItemStack: " + input, (Throwable)ex);
        }
    }
    
    @Override
    public Material getSpawnEgg(final EntityType type) {
        if (type == EntityType.UNKNOWN) {
            return null;
        }
        final net.minecraft.world.entity.EntityType<?> nmsType = CraftEntityType.bukkitToMinecraft(type);
        final Item nmsItem = SpawnEggItem.byId(nmsType);
        if (nmsItem == null) {
            return null;
        }
        return CraftItemType.minecraftToBukkit(nmsItem);
    }
    
    @Override
    public ItemStack enchantItem(final Entity entity, final ItemStack itemStack, final int level, final boolean allowTreasures) {
        Preconditions.checkArgument(entity != null, (Object)"The entity must not be null");
        return enchantItem(((CraftEntity)entity).getHandle().random, itemStack, level, allowTreasures);
    }
    
    @Override
    public ItemStack enchantItem(final World world, final ItemStack itemStack, final int level, final boolean allowTreasures) {
        Preconditions.checkArgument(world != null, (Object)"The world must not be null");
        return enchantItem(((CraftWorld)world).getHandle().random, itemStack, level, allowTreasures);
    }
    
    @Override
    public ItemStack enchantItem(final ItemStack itemStack, final int level, final boolean allowTreasures) {
        return enchantItem(CraftItemFactory.randomSource, itemStack, level, allowTreasures);
    }
    
    private static ItemStack enchantItem(final RandomSource source, ItemStack itemStack, final int level, final boolean allowTreasures) {
        Preconditions.checkArgument(itemStack != null, (Object)"ItemStack must not be null");
        Preconditions.checkArgument(!itemStack.getType().isAir(), (Object)"ItemStack must not be air");
        itemStack = CraftItemStack.asCraftCopy(itemStack);
        final CraftItemStack craft = (CraftItemStack)itemStack;
        final RegistryAccess registry = CraftRegistry.getMinecraftRegistry();
        final Optional<HolderSet.Named<Enchantment>> optional = allowTreasures ? Optional.empty() : registry.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE);
        return CraftItemStack.asCraftMirror(EnchantmentHelper.enchantItem(source, craft.handle, level, registry, optional));
    }
    
    @Override
    public HoverEvent<HoverEvent.ShowItem> asHoverEvent(final ItemStack item, final UnaryOperator<HoverEvent.ShowItem> op) {
        Preconditions.checkArgument(item.getAmount() > 0 && item.getAmount() <= 99, "ItemStack amount must be between 1 and %s but was %s", 99, item.getAmount());
        return HoverEvent.showItem(op.apply(HoverEvent.ShowItem.showItem(item.getType().getKey(), item.getAmount(), PaperAdventure.asAdventure(CraftItemStack.unwrap(item).getComponentsPatch()))));
    }
    
    @Override
    public Component displayName(@NotNull final ItemStack itemStack) {
        return PaperAdventure.asAdventure(CraftItemStack.asNMSCopy(itemStack).getDisplayName());
    }
    
    @Override
    public ItemStack ensureServerConversions(final ItemStack item) {
        return CraftItemStack.asCraftMirror(CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public String getI18NDisplayName(final ItemStack item) {
        net.minecraft.world.item.ItemStack nms = null;
        if (item instanceof final CraftItemStack craftItemStack) {
            nms = craftItemStack.handle;
        }
        if (nms == null) {
            nms = CraftItemStack.asNMSCopy(item);
        }
        return (nms != null) ? nms.getItem().getName(nms).getString() : null;
    }
    
    @Override
    public Content hoverContentOf(final ItemStack itemStack) {
        throw new UnsupportedOperationException("BungeeCord Chat API does not support data components");
    }
    
    @Override
    public Content hoverContentOf(final Entity entity) {
        return this.hoverContentOf(entity, StringUtils.isBlank(entity.getCustomName()) ? null : new TextComponent(entity.getCustomName()));
    }
    
    @Override
    public Content hoverContentOf(final Entity entity, final String customName) {
        return this.hoverContentOf(entity, StringUtils.isBlank(customName) ? null : new TextComponent(customName));
    }
    
    @Override
    public Content hoverContentOf(final Entity entity, final BaseComponent customName) {
        return new net.md_5.bungee.api.chat.hover.content.Entity(entity.getType().getKey().toString(), entity.getUniqueId().toString(), customName);
    }
    
    @Override
    public Content hoverContentOf(final Entity entity, final BaseComponent[] customName) {
        return new net.md_5.bungee.api.chat.hover.content.Entity(entity.getType().getKey().toString(), entity.getUniqueId().toString(), new TextComponent(customName));
    }
    
    @Deprecated
    public ItemStack getSpawnEgg0(final EntityType type) {
        if (type == null) {
            return null;
        }
        final String typeId = type.getKey().toString();
        final Identifier typeKey = Identifier.parse(typeId);
        final net.minecraft.world.entity.EntityType<?> nmsType = BuiltInRegistries.ENTITY_TYPE.getValue(typeKey);
        final SpawnEggItem eggItem = SpawnEggItem.byId(nmsType);
        return (eggItem == null) ? null : new net.minecraft.world.item.ItemStack(eggItem).asBukkitMirror();
    }
    
    @Override
    public ItemStack enchantWithLevels(final ItemStack itemStack, final int levels, final boolean allowTreasure, final Random random) {
        return this.enchantWithLevels(itemStack, levels, allowTreasure ? Optional.empty() : MinecraftServer.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE), random);
    }
    
    @Override
    public ItemStack enchantWithLevels(final ItemStack itemStack, final int levels, final RegistryKeySet<org.bukkit.enchantments.Enchantment> keySet, final Random random) {
        return this.enchantWithLevels(itemStack, levels, (Optional<? extends HolderSet<Enchantment>>)Optional.of(PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT, Conversions.global().lookup(), keySet)), random);
    }
    
    private ItemStack enchantWithLevels(final ItemStack itemStack, final int levels, final Optional<? extends HolderSet<Enchantment>> possibleEnchantments, final Random random) {
        Preconditions.checkArgument(itemStack != null, (Object)"Argument 'itemStack' must not be null");
        Preconditions.checkArgument(!itemStack.isEmpty(), (Object)"Argument 'itemStack' cannot be empty");
        Preconditions.checkArgument(random != null, (Object)"Argument 'random' must not be null");
        final net.minecraft.world.item.ItemStack internalStack = CraftItemStack.asNMSCopy(itemStack);
        if (internalStack.isEnchanted()) {
            internalStack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
        final RegistryAccess registryAccess = MinecraftServer.getServer().registryAccess();
        final net.minecraft.world.item.ItemStack enchanted = EnchantmentHelper.enchantItem(new RandomSourceWrapper(random), internalStack, levels, registryAccess, possibleEnchantments);
        return CraftItemStack.asCraftMirror(enchanted);
    }
    
    static {
        DEFAULT_LEATHER_COLOR = Color.fromRGB(10511680);
        randomSource = RandomSource.create();
        instance = new CraftItemFactory();
        ConfigurationSerialization.registerClass(SerializableMeta.class);
        ConfigurationSerialization.registerClass(CraftCustomModelDataComponent.class);
        ConfigurationSerialization.registerClass(CraftEquippableComponent.class);
        ConfigurationSerialization.registerClass(CraftFoodComponent.class);
        ConfigurationSerialization.registerClass(CraftToolComponent.class);
        ConfigurationSerialization.registerClass(CraftToolComponent.CraftToolRule.class);
        ConfigurationSerialization.registerClass(CraftJukeboxComponent.class);
        ConfigurationSerialization.registerClass(CraftUseCooldownComponent.class);
    }
}
