package org.bukkit.craftbukkit.util;

import ca.spottedleaf.moonrise.common.PlatformHooks;
import com.destroystokyo.paper.util.VersionFetcher;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import com.google.common.io.Files;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.version.UniverseVersionFetcher;
import io.papermc.paper.adventure.AdventureCodecs;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.attribute.UnmodifiableAttributeMap;
import io.papermc.paper.entity.EntitySerializationFlag;
import io.papermc.paper.inventory.tooltip.TooltipContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEventManager;
import io.papermc.paper.pluginremap.reflect.ReflectionRemapper;
import io.papermc.paper.registry.RegistryKey;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.logging.Level;
import java.util.stream.Stream;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.SharedConstants;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.TreeNodePosition;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.RegionAccessor;
import org.bukkit.Registry;
import org.bukkit.Statistic;
import org.bukkit.UnsafeValues;
import org.bukkit.World;
import org.bukkit.advancement.Advancement;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.MemorySection;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftStatistic;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.damage.CraftDamageSourceBuilder;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.potion.CraftPotionType;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.CreativeCategory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.material.MaterialData;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public final class CraftMagicNumbers implements UnsafeValues {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final CraftMagicNumbers INSTANCE = new CraftMagicNumbers();
   public static final boolean DISABLE_OLD_API_SUPPORT = Boolean.getBoolean("paper.disableOldApiSupport");
   private final Commodore commodore = new Commodore();
   private static final Map<Block, Material> BLOCK_MATERIAL = new HashMap<>();
   private static final Map<Item, Material> ITEM_MATERIAL = new HashMap<>();
   private static final Map<Material, Item> MATERIAL_ITEM = new HashMap<>();
   private static final Map<Material, Block> MATERIAL_BLOCK = new HashMap<>();
   private static final TagParser<Tag> SNBT_REGISTRY_UNAWARE_PARSER;

   private CraftMagicNumbers() {
   }

   @Override
   public ComponentFlattener componentFlattener() {
      return PaperAdventure.FLATTENER;
   }

   @Override
   public GsonComponentSerializer colorDownsamplingGsonComponentSerializer() {
      return GsonComponentSerializer.colorDownsamplingGson();
   }

   @Override
   public GsonComponentSerializer gsonComponentSerializer() {
      return GsonComponentSerializer.gson();
   }

   @Override
   public PlainComponentSerializer plainComponentSerializer() {
      return PaperAdventure.PLAIN;
   }

   @Override
   public PlainTextComponentSerializer plainTextSerializer() {
      return PlainTextComponentSerializer.plainText();
   }

   @Override
   public LegacyComponentSerializer legacyComponentSerializer() {
      return LegacyComponentSerializer.legacySection();
   }

   @Override
   public net.kyori.adventure.text.Component resolveWithContext(
      net.kyori.adventure.text.Component component, CommandSender context, org.bukkit.entity.Entity scoreboardSubject, boolean bypassPermissions
   ) throws IOException {
      return PaperAdventure.resolveWithContext(component, context, scoreboardSubject, bypassPermissions);
   }

   public static BlockState getBlock(MaterialData material) {
      return getBlock(material.getItemType(), material.getData());
   }

   public static BlockState getBlock(Material material, byte data) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacyData(org.bukkit.craftbukkit.legacy.CraftLegacy.toLegacy(material), data);
   }

   public static MaterialData getMaterial(BlockState data) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.toLegacy(getMaterial(data.getBlock())).getNewData(toLegacyData(data));
   }

   public static Item getItem(Material material, short data) {
      return material.isLegacy()
         ? org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacyData(org.bukkit.craftbukkit.legacy.CraftLegacy.toLegacy(material), data)
         : getItem(material);
   }

   public static MaterialData getMaterialData(Item item) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.toLegacyData(getMaterial(item));
   }

   public static Material getMaterial(Block block) {
      return BLOCK_MATERIAL.get(block);
   }

   public static Material getMaterial(Item item) {
      return ITEM_MATERIAL.getOrDefault(item, Material.AIR);
   }

   public static Item getItem(Material material) {
      if (material != null && material.isLegacy()) {
         material = org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(material);
      }

      return MATERIAL_ITEM.get(material);
   }

   public static Block getBlock(Material material) {
      if (material != null && material.isLegacy()) {
         material = org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(material);
      }

      return MATERIAL_BLOCK.get(material);
   }

   public static byte toLegacyData(BlockState data) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.toLegacyData(data);
   }

   public Commodore getCommodore() {
      return this.commodore;
   }

   @Override
   public Material toLegacy(Material material) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.toLegacy(material);
   }

   @Override
   public Material fromLegacy(Material material) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(material);
   }

   @Override
   public Material fromLegacy(MaterialData material) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(material);
   }

   @Override
   public Material fromLegacy(MaterialData material, boolean itemPriority) {
      return org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(material, itemPriority);
   }

   @Override
   public BlockData fromLegacy(Material material, byte data) {
      return CraftBlockData.fromData(getBlock(material, data));
   }

   @Override
   public Material getMaterial(String material, int version) {
      Preconditions.checkArgument(material != null, "material == null");
      if (!UniverseConfig.disableDataVersionChecks) {
         Preconditions.checkArgument(version <= this.getDataVersion(), "Newer version! Server downgrades are not supported!");
      }

      if (version == this.getDataVersion()) {
         return Material.getMaterial(material);
      }

      Dynamic<Tag> name = new Dynamic<>(NbtOps.INSTANCE, StringTag.valueOf("minecraft:" + material.toLowerCase(Locale.ROOT)));
      Dynamic<Tag> converted = DataFixers.getDataFixer().update(References.ITEM_NAME, name, version, this.getDataVersion());
      if (name.equals(converted)) {
         converted = DataFixers.getDataFixer().update(References.BLOCK_NAME, name, version, this.getDataVersion());
      }

      return Material.matchMaterial(converted.asString(""));
   }

   @Deprecated(forRemoval = true, since = "1.21.6")
   public String getMappingsVersion() {
      throw new UnsupportedOperationException("Use ServerBuildInfo#minecraftVersionId instead.");
   }

   @Override
   public int getDataVersion() {
      return SharedConstants.getCurrentVersion().dataVersion().version();
   }

   @Override
   public ItemStack modifyItemStack(ItemStack stack, String arguments) {
      net.minecraft.world.item.ItemStack nmsStack = CraftItemStack.asNMSCopy(stack);

      try {
         nmsStack.applyComponents(
            new ItemParser(Commands.createValidationContext(CraftRegistry.getMinecraftRegistry())).parse(new StringReader(arguments)).components()
         );
      } catch (CommandSyntaxException ex) {
         LogUtils.getClassLogger().error("Exception modifying ItemStack", new Throwable(ex));
      }

      stack.setItemMeta(CraftItemStack.getItemMeta(nmsStack));
      return stack;
   }

   private static File getBukkitDataPackFolder() {
      return new File(MinecraftServer.getServer().getWorldPath(LevelResource.DATAPACK_DIR).toFile(), "bukkit");
   }

   @Override
   public Advancement loadAdvancement(NamespacedKey key, String advancement) {
      Preconditions.checkArgument(Bukkit.getAdvancement(key) == null, "Advancement %s already exists", key);
      Identifier resourceKey = CraftNamespacedKey.toMinecraft(key);
      JsonElement jsonelement = JsonParser.parseString(advancement);
      RegistryOps<JsonElement> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext(JsonOps.INSTANCE);
      net.minecraft.advancements.Advancement nms = net.minecraft.advancements.Advancement.CODEC.parse(ops, jsonelement).getOrThrow(JsonParseException::new);
      if (nms != null) {
         ImmutableMap.Builder<Identifier, AdvancementHolder> mapBuilder = ImmutableMap.builder();
         mapBuilder.putAll(MinecraftServer.getServer().getAdvancements().advancements);
         AdvancementHolder holder = new AdvancementHolder(resourceKey, nms);
         mapBuilder.put(resourceKey, holder);
         MinecraftServer.getServer().getAdvancements().advancements = mapBuilder.build();
         AdvancementTree tree = MinecraftServer.getServer().getAdvancements().tree();
         tree.addAll(List.of(holder));
         AdvancementNode node = tree.get(resourceKey);
         if (node != null) {
            AdvancementNode root = node.root();
            if (root.holder().value().display().isPresent()) {
               TreeNodePosition.run(root);
            }
         }

         Advancement bukkit = Bukkit.getAdvancement(key);
         if (bukkit != null) {
            File file = new File(
               getBukkitDataPackFolder(),
               "data" + File.separator + key.getNamespace() + File.separator + "advancements" + File.separator + key.getKey() + ".json"
            );
            file.getParentFile().mkdirs();

            try {
               Files.write(advancement, file, StandardCharsets.UTF_8);
            } catch (IOException ex) {
               Bukkit.getLogger().log(Level.SEVERE, "Error saving advancement " + key, ex);
            }

            MinecraftServer.getServer().getPlayerList().getPlayers().forEach(player -> {
               player.getAdvancements().reload(MinecraftServer.getServer().getAdvancements());
               player.getAdvancements().flushDirty(player, false);
            });
            return bukkit;
         }
      }

      return null;
   }

   @Override
   public boolean removeAdvancement(NamespacedKey key) {
      File file = new File(
         getBukkitDataPackFolder(), "data" + File.separator + key.getNamespace() + File.separator + "advancements" + File.separator + key.getKey() + ".json"
      );
      return file.delete();
   }

   @Override
   public void checkSupported(PluginDescriptionFile descriptionFile) throws InvalidPluginException {
      ApiVersion toCheck = ApiVersion.getOrCreateVersion(descriptionFile.getAPIVersion());
      ApiVersion minimumVersion = MinecraftServer.getServer().server.minimumAPI;
      if (toCheck.isNewerThan(ApiVersion.CURRENT)) {
         throw new InvalidPluginException("Unsupported API version " + descriptionFile.getAPIVersion());
      }

      if (toCheck.isOlderThan(minimumVersion)) {
         throw new InvalidPluginException(
            "Plugin API version " + descriptionFile.getAPIVersion() + " is lower than the minimum allowed version. Please update or replace it."
         );
      }

      if (!DISABLE_OLD_API_SUPPORT && toCheck.isOlderThan(ApiVersion.FLATTENING)) {
         org.bukkit.craftbukkit.legacy.CraftLegacy.init();
      }

      if (toCheck == ApiVersion.NONE) {
         Bukkit.getLogger().log(Level.WARNING, "Legacy plugin " + descriptionFile.getFullName() + " does not specify an api-version.");
      }
   }

   public static boolean isLegacy(PluginDescriptionFile pdf) {
      return pdf.getAPIVersion() == null;
   }

   @Override
   public byte[] processClass(PluginDescriptionFile pdf, String path, byte[] clazz) {
      if (DISABLE_OLD_API_SUPPORT) {
         return ReflectionRemapper.processClass(clazz);
      }

      try {
         clazz = this.commodore
            .convert(clazz, pdf.getName(), ApiVersion.getOrCreateVersion(pdf.getAPIVersion()), ((CraftServer)Bukkit.getServer()).activeCompatibilities);
      } catch (Exception ex) {
         Bukkit.getLogger().log(Level.SEVERE, "Fatal error trying to convert " + pdf.getFullName() + ":" + path, ex);
      }

      return clazz;
   }

   @Override
   public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(Material material, EquipmentSlot slot) {
      ItemType item = material.asItemType();
      Preconditions.checkArgument(item != null, material + " is not an item and does not have default attributes");
      return item.getDefaultAttributeModifiers(slot);
   }

   @Override
   public CreativeCategory getCreativeCategory(Material material) {
      return material.getCreativeCategory();
   }

   @Override
   public String getBlockTranslationKey(Material material) {
      return material.getBlockTranslationKey();
   }

   @Override
   public String getItemTranslationKey(Material material) {
      return material.getItemTranslationKey();
   }

   @Override
   public String getTranslationKey(org.bukkit.entity.EntityType entityType) {
      Preconditions.checkArgument(entityType.getName() != null, "Invalid name of EntityType %s for translation key", entityType);
      return EntityType.byString(entityType.getName()).map(EntityType::getDescriptionId).orElseThrow();
   }

   @Override
   public String getTranslationKey(ItemStack itemStack) {
      net.minecraft.world.item.ItemStack nmsItemStack = CraftItemStack.asNMSCopy(itemStack);
      return nmsItemStack.getItem().getDescriptionId();
   }

   @Override
   public boolean isSupportedApiVersion(String apiVersion) {
      if (apiVersion == null) {
         return false;
      }

      ApiVersion toCheck = ApiVersion.getOrCreateVersion(apiVersion);
      ApiVersion minimumVersion = MinecraftServer.getServer().server.minimumAPI;
      return !toCheck.isNewerThan(ApiVersion.CURRENT) && !toCheck.isOlderThan(minimumVersion);
   }

   @Override
   public String getTranslationKey(Attribute attribute) {
      return attribute.getTranslationKey();
   }

   @Override
   public PotionType.InternalPotionData getInternalPotionData(NamespacedKey namespacedKey) {
      Potion potionRegistry = CraftRegistry.getMinecraftRegistry(Registries.POTION).getOptional(CraftNamespacedKey.toMinecraft(namespacedKey)).orElseThrow();
      return new CraftPotionType(namespacedKey, potionRegistry);
   }

   @Override
   public DamageSource.Builder createDamageSourceBuilder(DamageType damageType) {
      return new CraftDamageSourceBuilder(damageType);
   }

   @Override
   public String get(Class<?> aClass, String s) {
      return aClass == Enchantment.class ? FieldRename.convertEnchantmentName(ApiVersion.CURRENT, s) : s;
   }

   @Override
   public <B extends Keyed> B get(RegistryKey<B> registry, NamespacedKey namespacedKey) {
      return CraftRegistry.get(registry, namespacedKey, ApiVersion.CURRENT);
   }

   @Override
   public VersionFetcher getVersionFetcher() {
      return new UniverseVersionFetcher();
   }

   @Override
   public byte[] serializeItem(ItemStack item) {
      Preconditions.checkNotNull(item, "null cannot be serialized");
      Preconditions.checkArgument(!item.isEmpty(), "Empty itemstack cannot be serialized");
      return this.serializeNbtToBytes(
         (CompoundTag)net.minecraft.world.item.ItemStack.CODEC
            .encodeStart(MinecraftServer.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE), CraftItemStack.unwrap(item))
            .getOrThrow()
      );
   }

   @Override
   public ItemStack deserializeItem(byte[] data) {
      Preconditions.checkNotNull(data, "null cannot be deserialized");
      Preconditions.checkArgument(data.length > 0, "cannot deserialize nothing");
      CompoundTag compound = this.deserializeNbtFromBytes(data);
      return this.deserializeItem(compound);
   }

   private ItemStack deserializeItem(CompoundTag compound) {
      int dataVersion = compound.getIntOr("DataVersion", 0);
      compound = PlatformHooks.get().convertNBT(References.ITEM_STACK, DataFixers.getDataFixer(), compound, dataVersion, this.getDataVersion());
      return compound.getStringOr("id", "minecraft:air").equals("minecraft:air")
         ? CraftItemStack.asCraftMirror(net.minecraft.world.item.ItemStack.EMPTY)
         : CraftItemStack.asCraftMirror(
            net.minecraft.world.item.ItemStack.CODEC
               .parse(CraftRegistry.getMinecraftRegistry().createSerializationContext(NbtOps.INSTANCE), compound)
               .getOrThrow()
         );
   }

   @NotNull
   @Override
   public Map<String, Object> serializeStack(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return Map.of("id", "minecraft:air", "DataVersion", this.getDataVersion(), "schema_version", 1);
      }

      CompoundTag tag = (CompoundTag)net.minecraft.world.item.ItemStack.CODEC
         .encodeStart(CraftRegistry.getMinecraftRegistry().createSerializationContext(NbtOps.INSTANCE), CraftItemStack.asNMSCopy(itemStack))
         .getOrThrow();
      NbtUtils.addCurrentDataVersion(tag);
      Map<String, Object> ret = new LinkedHashMap<>();
      tag.asCompound().get().forEach((key, value) -> {
         switch (key) {
            case "id":
               ret.put("id", value.asString().get());
               break;
            case "count":
               ret.put("count", value.asInt().get());
               break;
            case "components":
               Map<String, Object> components = new LinkedHashMap<>();
               value.asCompound().ifPresent(compoundTag -> compoundTag.forEach((componentKey, componentTag) -> {
                  String serializedComponent = componentTag.toString();
                  components.put(componentKey, serializedComponent);
               }));
               ret.put("components", components);
               break;
            case "DataVersion":
               ret.put("DataVersion", value.asInt().get());
               break;
            default:
               throw new IllegalStateException("Unexpected value: " + key);
         }
      });
      ret.put("schema_version", 1);
      return ret;
   }

   @NotNull
   @Override
   public ItemStack deserializeStack(@NotNull Map<String, Object> args) {
      int version = args.getOrDefault("schema_version", 1) instanceof Number val ? val.intValue() : -1;
      CompoundTag tag = new CompoundTag();
      args.forEach((key, value) -> {
         switch (key) {
            case "id":
               tag.putString("id", (String)value);
               break;
            case "count":
               tag.putInt("count", ((Number)value).intValue());
               break;
            case "components":
               if (version != 1) {
                  throw new IllegalStateException("Unexpected version: " + version);
               }

               if (!(value instanceof Map<String, String> componentMap)) {
                  if (!(value instanceof MemorySection memory)) {
                     throw new IllegalArgumentException("components must be a Map");
                  }

                  componentMap = new HashMap<>();

                  for (String memoryKey : memory.getKeys(false)) {
                     componentMap.put(memoryKey, memory.getString(memoryKey));
                  }
               }

               CompoundTag componentsTag = new CompoundTag();
               componentMap.forEach((componentKey, componentString) -> {
                  Tag componentTag;
                  try {
                     componentTag = SNBT_REGISTRY_UNAWARE_PARSER.parseFully(componentString);
                  } catch (CommandSyntaxException e) {
                     throw new RuntimeException("Error parsing item stack data components", e);
                  }

                  componentsTag.put(componentKey, componentTag);
               });
               tag.put("components", componentsTag);
               break;
            case "DataVersion":
               tag.putInt("DataVersion", ((Number)value).intValue());
            case "==":
            case "schema_version":
               break;
            default:
               throw new IllegalStateException("Unexpected value: " + key);
         }
      });
      return this.deserializeItem(tag);
   }

   @Override
   public JsonObject serializeItemAsJson(ItemStack itemStack) {
      Preconditions.checkNotNull(itemStack, "Cannot serialize empty ItemStack");
      Preconditions.checkArgument(!itemStack.isEmpty(), "Cannot serialize empty ItemStack");
      RegistryAccess.Frozen reg = MinecraftServer.getServer().registryAccess();
      DynamicOps<JsonElement> ops = reg.createSerializationContext(JsonOps.INSTANCE);
      CustomData.SERIALIZE_CUSTOM_AS_SNBT.set(true);

      JsonObject item;
      try {
         item = net.minecraft.world.item.ItemStack.CODEC.encodeStart(ops, CraftItemStack.unwrap(itemStack)).getOrThrow().getAsJsonObject();
      } finally {
         CustomData.SERIALIZE_CUSTOM_AS_SNBT.set(false);
      }

      item.addProperty("DataVersion", this.getDataVersion());
      return item;
   }

   @Override
   public ItemStack deserializeItemFromJson(JsonObject data) throws IllegalArgumentException {
      Preconditions.checkNotNull(data, "null cannot be deserialized");
      int dataVersion = data.get("DataVersion").getAsInt();
      int currentVersion = INSTANCE.getDataVersion();
      data = (JsonObject)MinecraftServer.getServer()
         .fixerUpper
         .update(References.ITEM_STACK, new Dynamic<>(JsonOps.INSTANCE, data), dataVersion, currentVersion)
         .getValue();
      DynamicOps<JsonElement> ops = MinecraftServer.getServer().registryAccess().createSerializationContext(JsonOps.INSTANCE);
      return CraftItemStack.asCraftMirror(net.minecraft.world.item.ItemStack.CODEC.parse(ops, data).getOrThrow(IllegalArgumentException::new));
   }

   @Override
   public byte[] serializeEntity(org.bukkit.entity.Entity entity, EntitySerializationFlag... serializationFlags) {
      Preconditions.checkNotNull(entity, "null cannot be serialized");
      Preconditions.checkArgument(entity instanceof CraftEntity, "Only CraftEntities can be serialized");
      Set<EntitySerializationFlag> flags = Set.of(serializationFlags);
      boolean serializePassengers = flags.contains(EntitySerializationFlag.PASSENGERS);
      boolean forceSerialization = flags.contains(EntitySerializationFlag.FORCE);
      boolean allowPlayerSerialization = flags.contains(EntitySerializationFlag.PLAYER);
      boolean allowMiscSerialization = flags.contains(EntitySerializationFlag.MISC);
      boolean includeNonSaveable = allowPlayerSerialization || allowMiscSerialization;
      Entity nmsEntity = ((CraftEntity)entity).getHandle();
      (serializePassengers ? nmsEntity.getSelfAndPassengers() : Stream.of(nmsEntity))
         .forEach(
            e -> {
               Preconditions.checkArgument(
                  e.getBukkitEntity().isValid() && e.getBukkitEntity().isPersistent() || forceSerialization,
                  "Cannot serialize invalid or non-persistent entity %s(%s) without the FORCE flag",
                  e.getType().toShortString(),
                  e.getStringUUID()
               );
               if (e instanceof Player) {
                  Preconditions.checkArgument(allowPlayerSerialization, "Cannot serialize player(%s) without the PLAYER flag", e.getStringUUID());
               } else {
                  Preconditions.checkArgument(
                     nmsEntity.getType().canSerialize() || allowMiscSerialization,
                     "Cannot serialize misc non-saveable entity %s(%s) without the MISC flag",
                     e.getType().toShortString(),
                     e.getStringUUID()
                  );
               }
            }
         );

      try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "serialiseEntity@" + entity.getUniqueId(), LOGGER)) {
         TagValueOutput output = TagValueOutput.createWithContext(problemReporter, nmsEntity.registryAccess());
         if (serializePassengers) {
            if (!nmsEntity.saveAsPassenger(output, true, includeNonSaveable, forceSerialization)) {
               throw new IllegalArgumentException("Couldn't serialize entity");
            }
         } else {
            List<Entity> pass = new ArrayList<>(nmsEntity.getPassengers());
            nmsEntity.passengers = ImmutableList.of();
            boolean serialized = nmsEntity.saveAsPassenger(output, true, includeNonSaveable, forceSerialization);
            nmsEntity.passengers = ImmutableList.copyOf(pass);
            if (!serialized) {
               throw new IllegalArgumentException("Couldn't serialize entity");
            }
         }

         return this.serializeNbtToBytes(output.buildResult());
      }
   }

   @Override
   public org.bukkit.entity.Entity deserializeEntity(byte[] data, World world, boolean preserveUUID, boolean preservePassengers) {
      Preconditions.checkNotNull(data, "null cannot be deserialized");
      Preconditions.checkArgument(data.length > 0, "Cannot deserialize empty data");
      CompoundTag compound = this.deserializeNbtFromBytes(data);
      int dataVersion = compound.getIntOr("DataVersion", 0);
      compound = PlatformHooks.get().convertNBT(References.ENTITY, MinecraftServer.getServer().fixerUpper, compound, dataVersion, this.getDataVersion());
      if (!preservePassengers) {
         compound.remove("Passengers");
      }

      Entity nmsEntity = this.deserializeEntity(compound, ((CraftWorld)world).getHandle(), preserveUUID);
      return nmsEntity.getBukkitEntity();
   }

   private Entity deserializeEntity(CompoundTag compound, ServerLevel world, boolean preserveUUID) {
      if (!preserveUUID) {
         compound.remove("UUID");
      }

      Entity nmsEntity;
      try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "deserialiseEntity", LOGGER)) {
         nmsEntity = EntityType.create(TagValueInput.create(problemReporter, world.registryAccess(), compound), world, EntitySpawnReason.LOAD)
            .orElseThrow(() -> new IllegalArgumentException("An ID was not found for the data. Did you downgrade?"));
      }

      compound.getList("Passengers").ifPresent(passengers -> {
         for (Tag tag : passengers) {
            if (tag instanceof CompoundTag serializedPassenger) {
               Entity passengerEntity = this.deserializeEntity(serializedPassenger, world, preserveUUID);
               passengerEntity.startRiding(nmsEntity, true, true);
            }
         }
      });
      return nmsEntity;
   }

   private byte[] serializeNbtToBytes(CompoundTag compound) {
      compound.putInt("DataVersion", this.getDataVersion());
      ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

      try {
         NbtIo.writeCompressed(compound, outputStream);
      } catch (IOException ex) {
         throw new RuntimeException(ex);
      }

      return outputStream.toByteArray();
   }

   private CompoundTag deserializeNbtFromBytes(byte[] data) {
      CompoundTag compound;
      try {
         compound = NbtIo.readCompressed(new ByteArrayInputStream(data), NbtAccounter.unlimitedHeap());
      } catch (IOException ex) {
         throw new RuntimeException(ex);
      }

      int dataVersion = compound.getIntOr("DataVersion", 0);
      if (!UniverseConfig.disableDataVersionChecks) {
         Preconditions.checkArgument(dataVersion <= this.getDataVersion(), "Newer version! Server downgrades are not supported!");
      }

      return compound;
   }

   @Override
   public int nextEntityId() {
      return Entity.nextEntityId();
   }

   @Override
   public String getMainLevelName() {
      return ((DedicatedServer)MinecraftServer.getServer()).getProperties().levelName;
   }

   @Override
   public int getProtocolVersion() {
      return SharedConstants.getCurrentVersion().protocolVersion();
   }

   @Override
   public boolean isValidRepairItemStack(ItemStack itemToBeRepaired, ItemStack repairMaterial) {
      return itemToBeRepaired.getType().isItem() && repairMaterial.getType().isItem()
         ? CraftItemStack.unwrap(itemToBeRepaired).isValidRepairItem(CraftItemStack.unwrap(repairMaterial))
         : false;
   }

   @Override
   public boolean hasDefaultEntityAttributes(NamespacedKey entityKey) {
      return DefaultAttributes.hasSupplier(BuiltInRegistries.ENTITY_TYPE.getValue(CraftNamespacedKey.toMinecraft(entityKey)));
   }

   @Override
   public Attributable getDefaultEntityAttributes(NamespacedKey entityKey) {
      Preconditions.checkArgument(this.hasDefaultEntityAttributes(entityKey), entityKey + " doesn't have default attributes");
      AttributeSupplier supplier = DefaultAttributes.getSupplier(
         (EntityType<? extends LivingEntity>)BuiltInRegistries.ENTITY_TYPE.getValue(CraftNamespacedKey.toMinecraft(entityKey))
      );
      return new UnmodifiableAttributeMap(supplier);
   }

   @Override
   public NamespacedKey getBiomeKey(RegionAccessor accessor, int x, int y, int z) {
      return accessor.getBiome(x, y, z).getKey();
   }

   @Override
   public void setBiomeKey(RegionAccessor accessor, int x, int y, int z, NamespacedKey biomeKey) {
      accessor.setBiome(x, y, z, Registry.BIOME.getOrThrow(biomeKey));
   }

   @Override
   public String getStatisticCriteriaKey(Statistic statistic) {
      return statistic.getType() != Statistic.Type.UNTYPED
         ? "minecraft.custom:minecraft." + statistic.getKey().getKey()
         : CraftStatistic.getNMSStatistic(statistic).getName();
   }

   @Override
   public List<net.kyori.adventure.text.Component> computeTooltipLines(ItemStack itemStack, TooltipContext tooltipContext, org.bukkit.entity.Player player) {
      Preconditions.checkArgument(tooltipContext != null, "tooltipContext cannot be null");
      TooltipFlag.Default flag = tooltipContext.isAdvanced() ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
      if (tooltipContext.isCreative()) {
         flag = flag.asCreative();
      }

      List<Component> lines = CraftItemStack.asNMSCopy(itemStack)
         .getTooltipLines(
            Item.TooltipContext.of(player == null ? CraftRegistry.getMinecraftRegistry() : ((CraftPlayer)player).getHandle().level().registryAccess()),
            player == null ? null : ((CraftPlayer)player).getHandle(),
            flag
         );
      return lines.stream().map(PaperAdventure::asAdventure).toList();
   }

   @Override
   public Color getSpawnEggLayerColor(org.bukkit.entity.EntityType entityType, int layer) {
      EntityType<?> nmsType = CraftEntityType.bukkitToMinecraft(entityType);
      SpawnEggItem eggItem = SpawnEggItem.byId(nmsType);
      if (eggItem != null) {
         throw new UnsupportedOperationException();
      } else {
         return null;
      }
   }

   @Override
   public LifecycleEventManager<Plugin> createPluginLifecycleEventManager(JavaPlugin plugin, BooleanSupplier registrationCheck) {
      return new PaperLifecycleEventManager<>(plugin, registrationCheck);
   }

   @Override
   public ItemStack createEmptyStack() {
      return CraftItemStack.asCraftMirror(null);
   }

   @Override
   public ItemStack deserializeItemHover(HoverEvent.ShowItem itemHover) {
      RegistryOps<Object> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext(JavaOps.INSTANCE);
      Object encoded = AdventureCodecs.SHOW_ITEM_CODEC.codec().encodeStart(ops, HoverEvent.showItem(itemHover)).getOrThrow(IllegalStateException::new);
      return CraftItemStack.asBukkitCopy(
         net.minecraft.network.chat.HoverEvent.ShowItem.CODEC.codec().parse(ops, encoded).getOrThrow(IllegalStateException::new).item()
      );
   }

   static {
      for (Block block : BuiltInRegistries.BLOCK) {
         BLOCK_MATERIAL.put(block, Material.getMaterial(BuiltInRegistries.BLOCK.getKey(block).getPath().toUpperCase(Locale.ROOT)));
      }

      for (Item item : BuiltInRegistries.ITEM) {
         ITEM_MATERIAL.put(item, Material.getMaterial(BuiltInRegistries.ITEM.getKey(item).getPath().toUpperCase(Locale.ROOT)));
      }

      for (Material material : Material.values()) {
         if (!material.isLegacy()) {
            Identifier key = CraftNamespacedKey.toMinecraft(material.getKey());
            BuiltInRegistries.ITEM.getOptional(key).ifPresent(itemx -> MATERIAL_ITEM.put(material, itemx));
            BuiltInRegistries.BLOCK.getOptional(key).ifPresent(block -> MATERIAL_BLOCK.put(material, block));
         }
      }

      SNBT_REGISTRY_UNAWARE_PARSER = TagParser.create(NbtOps.INSTANCE);
   }
}
