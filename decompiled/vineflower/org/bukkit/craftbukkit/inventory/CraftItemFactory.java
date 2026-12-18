package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.Optional;
import java.util.Random;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Content;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.inventory.components.CraftCustomModelDataComponent;
import org.bukkit.craftbukkit.inventory.components.CraftEquippableComponent;
import org.bukkit.craftbukkit.inventory.components.CraftFoodComponent;
import org.bukkit.craftbukkit.inventory.components.CraftJukeboxComponent;
import org.bukkit.craftbukkit.inventory.components.CraftToolComponent;
import org.bukkit.craftbukkit.inventory.components.CraftUseCooldownComponent;
import org.bukkit.craftbukkit.util.CraftLegacy;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

public final class CraftItemFactory implements ItemFactory {
   static final Color DEFAULT_LEATHER_COLOR = Color.fromRGB(10511680);
   private static final CraftItemFactory instance = new CraftItemFactory();
   private static final RandomSource randomSource = RandomSource.create();

   private CraftItemFactory() {
   }

   @Override
   public boolean isApplicable(ItemMeta meta, ItemStack itemstack) {
      return itemstack == null ? false : this.isApplicable(meta, itemstack.getType());
   }

   @Override
   public boolean isApplicable(ItemMeta meta, Material type) {
      type = CraftLegacy.fromLegacy(type);
      if (type != null && meta != null) {
         Preconditions.checkArgument(
            meta instanceof CraftMetaItem, "Meta of %s not created by %s", meta.getClass().toString(), CraftItemFactory.class.getName()
         );
         return ((CraftMetaItem)meta).applicableTo(type);
      } else {
         return false;
      }
   }

   @Override
   public ItemMeta getItemMeta(Material material) {
      Preconditions.checkArgument(material != null, "Material cannot be null");
      return this.getItemMeta(material, null);
   }

   private ItemMeta getItemMeta(Material material, CraftMetaItem meta) {
      material = CraftLegacy.fromLegacy(material);
      return !material.isItem() ? new CraftMetaItem(meta) : ((CraftItemType)material.asItemType()).getItemMeta(meta);
   }

   @Override
   public boolean equals(ItemMeta meta1, ItemMeta meta2) {
      if (meta1 == meta2) {
         return true;
      }

      if (meta1 != null) {
         Preconditions.checkArgument(
            meta1 instanceof CraftMetaItem, "First meta of %s does not belong to %s", meta1.getClass().getName(), CraftItemFactory.class.getName()
         );
         if (meta2 != null) {
            Preconditions.checkArgument(
               meta2 instanceof CraftMetaItem, "Second meta of %s does not belong to %s", meta2.getClass().getName(), CraftItemFactory.class.getName()
            );
            return this.equals((CraftMetaItem)meta1, (CraftMetaItem)meta2);
         } else {
            return ((CraftMetaItem)meta1).isEmpty();
         }
      } else {
         return ((CraftMetaItem)meta2).isEmpty();
      }
   }

   boolean equals(CraftMetaItem meta1, CraftMetaItem meta2) {
      return meta1.equalsCommon(meta2) && meta1.notUncommon(meta2) && meta2.notUncommon(meta1);
   }

   public static CraftItemFactory instance() {
      return instance;
   }

   @Override
   public ItemMeta asMetaFor(ItemMeta meta, ItemStack stack) {
      Preconditions.checkArgument(stack != null, "ItemStack stack cannot be null");
      return this.asMetaFor(meta, stack.getType());
   }

   @Override
   public ItemMeta asMetaFor(ItemMeta meta, Material material) {
      Preconditions.checkArgument(material != null, "Material cannot be null");
      Preconditions.checkArgument(
         meta instanceof CraftMetaItem,
         "ItemMeta of %s not created by %s",
         meta != null ? meta.getClass().toString() : "null",
         CraftItemFactory.class.getName()
      );
      return this.getItemMeta(material, (CraftMetaItem)meta);
   }

   @Override
   public Color getDefaultLeatherColor() {
      return DEFAULT_LEATHER_COLOR;
   }

   @Override
   public ItemStack createItemStack(String input) throws IllegalArgumentException {
      try {
         StringReader reader = new StringReader(input);
         ItemParser.ItemResult arg = new ItemParser(CraftRegistry.getMinecraftRegistry()).parse(reader);
         Preconditions.checkArgument(!reader.canRead(), "Trailing input found when parsing ItemStack: %s", input);
         Item item = arg.item().value();
         net.minecraft.world.item.ItemStack nmsItemStack = new net.minecraft.world.item.ItemStack(item);
         DataComponentPatch nbt = arg.components();
         if (nbt != null) {
            nmsItemStack.applyComponents(nbt);
         }

         return CraftItemStack.asCraftMirror(nmsItemStack);
      } catch (CommandSyntaxException ex) {
         throw new IllegalArgumentException("Could not parse ItemStack: " + input, ex);
      }
   }

   @Override
   public Material getSpawnEgg(org.bukkit.entity.EntityType type) {
      if (type == org.bukkit.entity.EntityType.UNKNOWN) {
         return null;
      }

      EntityType<?> nmsType = CraftEntityType.bukkitToMinecraft(type);
      Item nmsItem = SpawnEggItem.byId(nmsType);
      return nmsItem == null ? null : CraftItemType.minecraftToBukkit(nmsItem);
   }

   @Override
   public ItemStack enchantItem(Entity entity, ItemStack itemStack, int level, boolean allowTreasures) {
      Preconditions.checkArgument(entity != null, "The entity must not be null");
      return enchantItem(((CraftEntity)entity).getHandle().random, itemStack, level, allowTreasures);
   }

   @Override
   public ItemStack enchantItem(World world, ItemStack itemStack, int level, boolean allowTreasures) {
      Preconditions.checkArgument(world != null, "The world must not be null");
      return enchantItem(((CraftWorld)world).getHandle().random, itemStack, level, allowTreasures);
   }

   @Override
   public ItemStack enchantItem(ItemStack itemStack, int level, boolean allowTreasures) {
      return enchantItem(randomSource, itemStack, level, allowTreasures);
   }

   private static ItemStack enchantItem(RandomSource source, ItemStack itemStack, int level, boolean allowTreasures) {
      Preconditions.checkArgument(itemStack != null, "ItemStack must not be null");
      Preconditions.checkArgument(!itemStack.getType().isAir(), "ItemStack must not be air");
      itemStack = CraftItemStack.asCraftCopy(itemStack);
      CraftItemStack craft = (CraftItemStack)itemStack;
      RegistryAccess registry = CraftRegistry.getMinecraftRegistry();
      Optional<HolderSet.Named<Enchantment>> optional = allowTreasures
         ? Optional.empty()
         : registry.lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE);
      return CraftItemStack.asCraftMirror(EnchantmentHelper.enchantItem(source, craft.handle, level, registry, optional));
   }

   @Override
   public HoverEvent<HoverEvent.ShowItem> asHoverEvent(ItemStack item, UnaryOperator<HoverEvent.ShowItem> op) {
      Preconditions.checkArgument(item.getAmount() > 0 && item.getAmount() <= 99, "ItemStack amount must be between 1 and %s but was %s", 99, item.getAmount());
      return HoverEvent.showItem(
         op.apply(
            HoverEvent.ShowItem.showItem(
               item.getType().getKey(), item.getAmount(), PaperAdventure.asAdventure(CraftItemStack.unwrap(item).getComponentsPatch())
            )
         )
      );
   }

   @Override
   public @NotNull Component displayName(@NotNull ItemStack itemStack) {
      return PaperAdventure.asAdventure(CraftItemStack.asNMSCopy(itemStack).getDisplayName());
   }

   @Override
   public ItemStack ensureServerConversions(ItemStack item) {
      return CraftItemStack.asCraftMirror(CraftItemStack.asNMSCopy(item));
   }

   @Override
   public String getI18NDisplayName(ItemStack item) {
      net.minecraft.world.item.ItemStack nms = null;
      if (item instanceof CraftItemStack) {
         nms = ((CraftItemStack)item).handle;
      }

      if (nms == null) {
         nms = CraftItemStack.asNMSCopy(item);
      }

      return nms != null ? nms.getItem().getName(nms).getString() : null;
   }

   @Override
   public Content hoverContentOf(ItemStack itemStack) {
      throw new UnsupportedOperationException("BungeeCord Chat API does not support data components");
   }

   @Override
   public Content hoverContentOf(Entity entity) {
      return this.hoverContentOf(entity, StringUtils.isBlank(entity.getCustomName()) ? null : new TextComponent(entity.getCustomName()));
   }

   @Override
   public Content hoverContentOf(Entity entity, String customName) {
      return this.hoverContentOf(entity, StringUtils.isBlank(customName) ? null : new TextComponent(customName));
   }

   @Override
   public Content hoverContentOf(Entity entity, BaseComponent customName) {
      return new net.md_5.bungee.api.chat.hover.content.Entity(entity.getType().getKey().toString(), entity.getUniqueId().toString(), customName);
   }

   @Override
   public Content hoverContentOf(Entity entity, BaseComponent[] customName) {
      return new net.md_5.bungee.api.chat.hover.content.Entity(
         entity.getType().getKey().toString(), entity.getUniqueId().toString(), new TextComponent(customName)
      );
   }

   @Deprecated
   public ItemStack getSpawnEgg0(org.bukkit.entity.EntityType type) {
      if (type == null) {
         return null;
      }

      String typeId = type.getKey().toString();
      Identifier typeKey = Identifier.parse(typeId);
      EntityType<?> nmsType = BuiltInRegistries.ENTITY_TYPE.getValue(typeKey);
      SpawnEggItem eggItem = SpawnEggItem.byId(nmsType);
      return eggItem == null ? null : new net.minecraft.world.item.ItemStack(eggItem).asBukkitMirror();
   }

   @Override
   public ItemStack enchantWithLevels(ItemStack itemStack, int levels, boolean allowTreasure, Random random) {
      return this.enchantWithLevels(
         itemStack,
         levels,
         allowTreasure
            ? Optional.empty()
            : MinecraftServer.getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE),
         random
      );
   }

   @Override
   public ItemStack enchantWithLevels(ItemStack itemStack, int levels, RegistryKeySet<org.bukkit.enchantments.Enchantment> keySet, Random random) {
      return this.enchantWithLevels(
         itemStack, levels, Optional.of(PaperRegistrySets.convertToNms(Registries.ENCHANTMENT, Conversions.global().lookup(), keySet)), random
      );
   }

   private ItemStack enchantWithLevels(ItemStack itemStack, int levels, Optional<? extends HolderSet<Enchantment>> possibleEnchantments, Random random) {
      Preconditions.checkArgument(itemStack != null, "Argument 'itemStack' must not be null");
      Preconditions.checkArgument(!itemStack.isEmpty(), "Argument 'itemStack' cannot be empty");
      Preconditions.checkArgument(random != null, "Argument 'random' must not be null");
      net.minecraft.world.item.ItemStack internalStack = CraftItemStack.asNMSCopy(itemStack);
      if (internalStack.isEnchanted()) {
         internalStack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
      }

      RegistryAccess registryAccess = MinecraftServer.getServer().registryAccess();
      net.minecraft.world.item.ItemStack enchanted = EnchantmentHelper.enchantItem(
         new RandomSourceWrapper(random), internalStack, levels, registryAccess, possibleEnchantments
      );
      return CraftItemStack.asCraftMirror(enchanted);
   }

   static {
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
