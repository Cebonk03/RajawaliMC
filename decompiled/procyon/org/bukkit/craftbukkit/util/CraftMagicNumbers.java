// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.server.level.ServerPlayer;
import java.util.LinkedHashMap;
import java.util.HashMap;
import org.bukkit.configuration.MemorySection;
import net.minecraft.nbt.ListTag;
import io.papermc.paper.adventure.AdventureCodecs;
import com.mojang.serialization.JavaOps;
import net.kyori.adventure.text.event.HoverEvent;
import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEventManager;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import java.util.function.BooleanSupplier;
import org.bukkit.plugin.java.JavaPlugin;
import net.minecraft.world.item.SpawnEggItem;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.Color;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.world.item.TooltipFlag;
import io.papermc.paper.inventory.tooltip.TooltipContext;
import org.bukkit.craftbukkit.CraftStatistic;
import org.bukkit.Statistic;
import org.bukkit.block.Biome;
import org.bukkit.RegionAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import io.papermc.paper.attribute.UnmodifiableAttributeMap;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.attribute.Attributable;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.dedicated.DedicatedServer;
import java.io.InputStream;
import net.minecraft.nbt.NbtAccounter;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import net.minecraft.nbt.NbtIo;
import java.io.ByteArrayOutputStream;
import java.util.Iterator;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.World;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import java.util.stream.Stream;
import java.util.Set;
import org.bukkit.craftbukkit.entity.CraftEntity;
import io.papermc.paper.entity.EntitySerializationFlag;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.component.CustomData;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.nbt.CompoundTag;
import com.universeprojects.version.UniverseVersionFetcher;
import com.destroystokyo.paper.util.VersionFetcher;
import org.bukkit.Keyed;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.craftbukkit.damage.CraftDamageSourceBuilder;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.craftbukkit.potion.CraftPotionType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.alchemy.Potion;
import org.bukkit.potion.PotionType;
import java.util.function.Function;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.CreativeCategory;
import org.bukkit.inventory.ItemType;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import com.google.common.collect.Multimap;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import io.papermc.paper.pluginremap.reflect.ReflectionRemapper;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.PluginDescriptionFile;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.resources.RegistryOps;
import java.util.logging.Level;
import com.google.common.io.Files;
import java.nio.charset.StandardCharsets;
import net.minecraft.advancements.TreeNodePosition;
import java.util.Collection;
import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.advancement.Advancement;
import org.bukkit.NamespacedKey;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.server.MinecraftServer;
import java.io.File;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.HolderLookup;
import net.minecraft.commands.Commands;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.SharedConstants;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.DataFixers;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.StringTag;
import java.util.Locale;
import net.minecraft.nbt.NbtOps;
import com.universeprojects.config.UniverseConfig;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.legacy.CraftLegacy;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.material.MaterialData;
import java.io.IOException;
import org.bukkit.entity.Entity;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.Item;
import org.bukkit.Material;
import net.minecraft.world.level.block.Block;
import java.util.Map;
import org.slf4j.Logger;
import org.bukkit.UnsafeValues;

public final class CraftMagicNumbers implements UnsafeValues
{
    private static final Logger LOGGER;
    public static final CraftMagicNumbers INSTANCE;
    public static final boolean DISABLE_OLD_API_SUPPORT;
    private final Commodore commodore;
    private static final Map<Block, Material> BLOCK_MATERIAL;
    private static final Map<Item, Material> ITEM_MATERIAL;
    private static final Map<Material, Item> MATERIAL_ITEM;
    private static final Map<Material, Block> MATERIAL_BLOCK;
    private static final TagParser<Tag> SNBT_REGISTRY_UNAWARE_PARSER;
    
    private CraftMagicNumbers() {
        this.commodore = new Commodore();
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
    public Component resolveWithContext(final Component component, final CommandSender context, final Entity scoreboardSubject, final boolean bypassPermissions) throws IOException {
        return PaperAdventure.resolveWithContext(component, context, scoreboardSubject, bypassPermissions);
    }
    
    public static BlockState getBlock(final MaterialData material) {
        return getBlock(material.getItemType(), material.getData());
    }
    
    public static BlockState getBlock(final Material material, final byte data) {
        return CraftLegacy.fromLegacyData(CraftLegacy.toLegacy(material), data);
    }
    
    public static MaterialData getMaterial(final BlockState data) {
        return CraftLegacy.toLegacy(getMaterial(data.getBlock())).getNewData(toLegacyData(data));
    }
    
    public static Item getItem(final Material material, final short data) {
        if (material.isLegacy()) {
            return CraftLegacy.fromLegacyData(CraftLegacy.toLegacy(material), data);
        }
        return getItem(material);
    }
    
    public static MaterialData getMaterialData(final Item item) {
        return CraftLegacy.toLegacyData(getMaterial(item));
    }
    
    public static Material getMaterial(final Block block) {
        return CraftMagicNumbers.BLOCK_MATERIAL.get(block);
    }
    
    public static Material getMaterial(final Item item) {
        return CraftMagicNumbers.ITEM_MATERIAL.getOrDefault(item, Material.AIR);
    }
    
    public static Item getItem(Material material) {
        if (material != null && material.isLegacy()) {
            material = CraftLegacy.fromLegacy(material);
        }
        return CraftMagicNumbers.MATERIAL_ITEM.get(material);
    }
    
    public static Block getBlock(Material material) {
        if (material != null && material.isLegacy()) {
            material = CraftLegacy.fromLegacy(material);
        }
        return CraftMagicNumbers.MATERIAL_BLOCK.get(material);
    }
    
    public static byte toLegacyData(final BlockState data) {
        return CraftLegacy.toLegacyData(data);
    }
    
    public Commodore getCommodore() {
        return this.commodore;
    }
    
    @Override
    public Material toLegacy(final Material material) {
        return CraftLegacy.toLegacy(material);
    }
    
    @Override
    public Material fromLegacy(final Material material) {
        return CraftLegacy.fromLegacy(material);
    }
    
    @Override
    public Material fromLegacy(final MaterialData material) {
        return CraftLegacy.fromLegacy(material);
    }
    
    @Override
    public Material fromLegacy(final MaterialData material, final boolean itemPriority) {
        return CraftLegacy.fromLegacy(material, itemPriority);
    }
    
    @Override
    public BlockData fromLegacy(final Material material, final byte data) {
        return CraftBlockData.fromData(getBlock(material, data));
    }
    
    @Override
    public Material getMaterial(final String material, final int version) {
        Preconditions.checkArgument(material != null, (Object)"material == null");
        if (!UniverseConfig.disableDataVersionChecks) {
            Preconditions.checkArgument(version <= this.getDataVersion(), (Object)"Newer version! Server downgrades are not supported!");
        }
        if (version == this.getDataVersion()) {
            return Material.getMaterial(material);
        }
        final Dynamic<Tag> name = new Dynamic<Tag>(NbtOps.INSTANCE, StringTag.valueOf("minecraft:" + material.toLowerCase(Locale.ROOT)));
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
    public ItemStack modifyItemStack(final ItemStack stack, final String arguments) {
        final net.minecraft.world.item.ItemStack nmsStack = CraftItemStack.asNMSCopy(stack);
        try {
            nmsStack.applyComponents(new ItemParser(Commands.createValidationContext(CraftRegistry.getMinecraftRegistry())).parse(new StringReader(arguments)).components());
        }
        catch (final CommandSyntaxException ex) {
            LogUtils.getClassLogger().error("Exception modifying ItemStack", new Throwable(ex));
        }
        stack.setItemMeta(CraftItemStack.getItemMeta(nmsStack));
        return stack;
    }
    
    private static File getBukkitDataPackFolder() {
        return new File(MinecraftServer.getServer().getWorldPath(LevelResource.DATAPACK_DIR).toFile(), "bukkit");
    }
    
    @Override
    public Advancement loadAdvancement(final NamespacedKey key, final String advancement) {
        Preconditions.checkArgument(Bukkit.getAdvancement(key) == null, "Advancement %s already exists", key);
        final Identifier resourceKey = CraftNamespacedKey.toMinecraft(key);
        final JsonElement jsonelement = JsonParser.parseString(advancement);
        final RegistryOps<JsonElement> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
        final net.minecraft.advancements.Advancement nms = net.minecraft.advancements.Advancement.CODEC.parse(ops, jsonelement).getOrThrow(JsonParseException::new);
        if (nms != null) {
            final ImmutableMap.Builder<Identifier, AdvancementHolder> mapBuilder = ImmutableMap.builder();
            mapBuilder.putAll(MinecraftServer.getServer().getAdvancements().advancements);
            final AdvancementHolder holder = new AdvancementHolder(resourceKey, nms);
            mapBuilder.put(resourceKey, holder);
            MinecraftServer.getServer().getAdvancements().advancements = mapBuilder.build();
            final AdvancementTree tree = MinecraftServer.getServer().getAdvancements().tree();
            tree.addAll(List.of(holder));
            final AdvancementNode node = tree.get(resourceKey);
            if (node != null) {
                final AdvancementNode root = node.root();
                if (root.holder().value().display().isPresent()) {
                    TreeNodePosition.run(root);
                }
            }
            final Advancement bukkit = Bukkit.getAdvancement(key);
            if (bukkit != null) {
                final File file = new File(getBukkitDataPackFolder(), "data" + File.separator + key.getNamespace() + File.separator + "advancements" + File.separator + key.getKey() + ".json");
                file.getParentFile().mkdirs();
                try {
                    Files.write(advancement, file, StandardCharsets.UTF_8);
                }
                catch (final IOException ex) {
                    Bukkit.getLogger().log(Level.SEVERE, "Error saving advancement " + String.valueOf(key), (Throwable)ex);
                }
                MinecraftServer.getServer().getPlayerList().getPlayers().forEach(player -> {
                    player.getAdvancements().reload(MinecraftServer.getServer().getAdvancements());
                    player.getAdvancements().flushDirty(player, false);
                    return;
                });
                return bukkit;
            }
        }
        return null;
    }
    
    @Override
    public boolean removeAdvancement(final NamespacedKey key) {
        final File file = new File(getBukkitDataPackFolder(), "data" + File.separator + key.getNamespace() + File.separator + "advancements" + File.separator + key.getKey() + ".json");
        return file.delete();
    }
    
    @Override
    public void checkSupported(final PluginDescriptionFile descriptionFile) throws InvalidPluginException {
        final ApiVersion toCheck = ApiVersion.getOrCreateVersion(descriptionFile.getAPIVersion());
        final ApiVersion minimumVersion = MinecraftServer.getServer().server.minimumAPI;
        if (toCheck.isNewerThan(ApiVersion.CURRENT)) {
            throw new InvalidPluginException("Unsupported API version " + descriptionFile.getAPIVersion());
        }
        if (toCheck.isOlderThan(minimumVersion)) {
            throw new InvalidPluginException("Plugin API version " + descriptionFile.getAPIVersion() + " is lower than the minimum allowed version. Please update or replace it.");
        }
        if (!CraftMagicNumbers.DISABLE_OLD_API_SUPPORT && toCheck.isOlderThan(ApiVersion.FLATTENING)) {
            CraftLegacy.init();
        }
        if (toCheck == ApiVersion.NONE) {
            Bukkit.getLogger().log(Level.WARNING, "Legacy plugin " + descriptionFile.getFullName() + " does not specify an api-version.");
        }
    }
    
    public static boolean isLegacy(final PluginDescriptionFile pdf) {
        return pdf.getAPIVersion() == null;
    }
    
    @Override
    public byte[] processClass(final PluginDescriptionFile pdf, final String path, byte[] clazz) {
        if (CraftMagicNumbers.DISABLE_OLD_API_SUPPORT) {
            return ReflectionRemapper.processClass(clazz);
        }
        try {
            clazz = this.commodore.convert(clazz, pdf.getName(), ApiVersion.getOrCreateVersion(pdf.getAPIVersion()), ((CraftServer)Bukkit.getServer()).activeCompatibilities);
        }
        catch (final Exception ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Fatal error trying to convert " + pdf.getFullName() + ":" + path, (Throwable)ex);
        }
        return clazz;
    }
    
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(final Material material, final EquipmentSlot slot) {
        final ItemType item = material.asItemType();
        Preconditions.checkArgument(item != null, String.valueOf(material) + " is not an item and does not have default attributes");
        return item.getDefaultAttributeModifiers(slot);
    }
    
    @Override
    public CreativeCategory getCreativeCategory(final Material material) {
        return material.getCreativeCategory();
    }
    
    @Override
    public String getBlockTranslationKey(final Material material) {
        return material.getBlockTranslationKey();
    }
    
    @Override
    public String getItemTranslationKey(final Material material) {
        return material.getItemTranslationKey();
    }
    
    @Override
    public String getTranslationKey(final EntityType entityType) {
        Preconditions.checkArgument(entityType.getName() != null, "Invalid name of EntityType %s for translation key", entityType);
        return net.minecraft.world.entity.EntityType.byString(entityType.getName()).map((Function<? super net.minecraft.world.entity.EntityType<?>, ? extends String>)net.minecraft.world.entity.EntityType::getDescriptionId).orElseThrow();
    }
    
    @Override
    public String getTranslationKey(final ItemStack itemStack) {
        final net.minecraft.world.item.ItemStack nmsItemStack = CraftItemStack.asNMSCopy(itemStack);
        return nmsItemStack.getItem().getDescriptionId();
    }
    
    @Override
    public boolean isSupportedApiVersion(final String apiVersion) {
        if (apiVersion == null) {
            return false;
        }
        final ApiVersion toCheck = ApiVersion.getOrCreateVersion(apiVersion);
        final ApiVersion minimumVersion = MinecraftServer.getServer().server.minimumAPI;
        return !toCheck.isNewerThan(ApiVersion.CURRENT) && !toCheck.isOlderThan(minimumVersion);
    }
    
    @Override
    public String getTranslationKey(final Attribute attribute) {
        return attribute.getTranslationKey();
    }
    
    @Override
    public PotionType.InternalPotionData getInternalPotionData(final NamespacedKey namespacedKey) {
        final Potion potionRegistry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<Potion>>)Registries.POTION).getOptional(CraftNamespacedKey.toMinecraft(namespacedKey)).orElseThrow();
        return new CraftPotionType(namespacedKey, potionRegistry);
    }
    
    @Override
    public DamageSource.Builder createDamageSourceBuilder(final DamageType damageType) {
        return new CraftDamageSourceBuilder(damageType);
    }
    
    @Override
    public String get(final Class<?> aClass, final String s) {
        if (aClass == Enchantment.class) {
            return FieldRename.convertEnchantmentName(ApiVersion.CURRENT, s);
        }
        return s;
    }
    
    @Override
    public <B extends Keyed> B get(final RegistryKey<B> registry, final NamespacedKey namespacedKey) {
        return CraftRegistry.get(registry, namespacedKey, ApiVersion.CURRENT);
    }
    
    @Override
    public VersionFetcher getVersionFetcher() {
        return new UniverseVersionFetcher();
    }
    
    @Override
    public byte[] serializeItem(final ItemStack item) {
        Preconditions.checkNotNull(item, (Object)"null cannot be serialized");
        Preconditions.checkArgument(!item.isEmpty(), (Object)"Empty itemstack cannot be serialized");
        return this.serializeNbtToBytes(net.minecraft.world.item.ItemStack.CODEC.encodeStart((DynamicOps<CompoundTag>)MinecraftServer.getServer().registryAccess().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), CraftItemStack.unwrap(item)).getOrThrow());
    }
    
    @Override
    public ItemStack deserializeItem(final byte[] data) {
        Preconditions.checkNotNull(data, (Object)"null cannot be deserialized");
        Preconditions.checkArgument(data.length > 0, (Object)"cannot deserialize nothing");
        final CompoundTag compound = this.deserializeNbtFromBytes(data);
        return this.deserializeItem(compound);
    }
    
    private ItemStack deserializeItem(CompoundTag compound) {
        final int dataVersion = compound.getIntOr("DataVersion", 0);
        compound = PlatformHooks.get().convertNBT(References.ITEM_STACK, DataFixers.getDataFixer(), compound, dataVersion, this.getDataVersion());
        if (compound.getStringOr("id", "minecraft:air").equals("minecraft:air")) {
            return CraftItemStack.asCraftMirror(net.minecraft.world.item.ItemStack.EMPTY);
        }
        return CraftItemStack.asCraftMirror(net.minecraft.world.item.ItemStack.CODEC.parse(CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), compound).getOrThrow());
    }
    
    @NotNull
    @Override
    public Map<String, Object> serializeStack(final ItemStack itemStack) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: invokevirtual   org/bukkit/inventory/ItemStack.isEmpty:()Z
        //     4: ifeq            34
        //     7: ldc_w           "id"
        //    10: ldc_w           "minecraft:air"
        //    13: ldc_w           "DataVersion"
        //    16: aload_0         /* this */
        //    17: invokevirtual   org/bukkit/craftbukkit/util/CraftMagicNumbers.getDataVersion:()I
        //    20: invokestatic    java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        //    23: ldc_w           "schema_version"
        //    26: iconst_1       
        //    27: invokestatic    java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        //    30: invokestatic    java/util/Map.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        //    33: areturn        
        //    34: getstatic       net/minecraft/world/item/ItemStack.CODEC:Lcom/mojang/serialization/Codec;
        //    37: invokestatic    org/bukkit/craftbukkit/CraftRegistry.getMinecraftRegistry:()Lnet/minecraft/core/RegistryAccess;
        //    40: getstatic       net/minecraft/nbt/NbtOps.INSTANCE:Lnet/minecraft/nbt/NbtOps;
        //    43: invokeinterface net/minecraft/core/RegistryAccess.createSerializationContext:(Lcom/mojang/serialization/DynamicOps;)Lnet/minecraft/resources/RegistryOps;
        //    48: aload_1         /* itemStack */
        //    49: invokestatic    org/bukkit/craftbukkit/inventory/CraftItemStack.asNMSCopy:(Lorg/bukkit/inventory/ItemStack;)Lnet/minecraft/world/item/ItemStack;
        //    52: invokeinterface com/mojang/serialization/Codec.encodeStart:(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;
        //    57: invokeinterface com/mojang/serialization/DataResult.getOrThrow:()Ljava/lang/Object;
        //    62: checkcast       Lnet/minecraft/nbt/CompoundTag;
        //    65: astore_2        /* tag */
        //    66: aload_2         /* tag */
        //    67: invokestatic    net/minecraft/nbt/NbtUtils.addCurrentDataVersion:(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;
        //    70: pop            
        //    71: new             Ljava/util/LinkedHashMap;
        //    74: dup            
        //    75: invokespecial   java/util/LinkedHashMap.<init>:()V
        //    78: astore_3        /* ret */
        //    79: aload_2         /* tag */
        //    80: invokevirtual   net/minecraft/nbt/CompoundTag.asCompound:()Ljava/util/Optional;
        //    83: invokevirtual   java/util/Optional.get:()Ljava/lang/Object;
        //    86: checkcast       Lnet/minecraft/nbt/CompoundTag;
        //    89: aload_3         /* ret */
        //    90: invokedynamic   BootstrapMethod #11, accept:(Ljava/util/Map;)Ljava/util/function/BiConsumer;
        //    95: invokevirtual   net/minecraft/nbt/CompoundTag.forEach:(Ljava/util/function/BiConsumer;)V
        //    98: aload_3         /* ret */
        //    99: ldc_w           "schema_version"
        //   102: iconst_1       
        //   103: invokestatic    java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        //   106: invokeinterface java/util/Map.put:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        //   111: pop            
        //   112: aload_3         /* ret */
        //   113: areturn        
        //    Signature:
        //  (Lorg/bukkit/inventory/ItemStack;)Ljava/util/Map<Ljava/lang/String;Ljava/lang/Object;>;
        //    RuntimeInvisibleTypeAnnotations: 00 01 14 00 04 5C 00 00
        //    StackMapTable: 00 01 22
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.getSimpleType()" because the return value of "com.strobel.decompiler.ast.Variable.getType()" is null
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.generateNameForVariable(NameVariables.java:252)
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.assignNamesToVariables(NameVariables.java:185)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.nameVariables(AstMethodBodyBuilder.java:1482)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.populateVariables(AstMethodBodyBuilder.java:1411)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:210)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    @NotNull
    @Override
    public ItemStack deserializeStack(@NotNull final Map<String, Object> args) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: ldc_w           "schema_version"
        //     4: iconst_1       
        //     5: invokestatic    java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        //     8: invokeinterface java/util/Map.getOrDefault:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        //    13: astore          4
        //    15: aload           4
        //    17: instanceof      Ljava/lang/Number;
        //    20: ifeq            36
        //    23: aload           4
        //    25: checkcast       Ljava/lang/Number;
        //    28: astore_3        /* val */
        //    29: aload_3         /* val */
        //    30: invokevirtual   java/lang/Number.intValue:()I
        //    33: goto            37
        //    36: iconst_m1      
        //    37: istore_2        /* version */
        //    38: new             Lnet/minecraft/nbt/CompoundTag;
        //    41: dup            
        //    42: invokespecial   net/minecraft/nbt/CompoundTag.<init>:()V
        //    45: astore_3        /* tag */
        //    46: aload_1         /* args */
        //    47: aload_3         /* tag */
        //    48: iload_2         /* version */
        //    49: invokedynamic   BootstrapMethod #12, accept:(Lnet/minecraft/nbt/CompoundTag;I)Ljava/util/function/BiConsumer;
        //    54: invokeinterface java/util/Map.forEach:(Ljava/util/function/BiConsumer;)V
        //    59: aload_0         /* this */
        //    60: aload_3         /* tag */
        //    61: invokevirtual   org/bukkit/craftbukkit/util/CraftMagicNumbers.deserializeItem:(Lnet/minecraft/nbt/CompoundTag;)Lorg/bukkit/inventory/ItemStack;
        //    64: areturn        
        //    Signature:
        //  (Ljava/util/Map<Ljava/lang/String;Ljava/lang/Object;>;)Lorg/bukkit/inventory/ItemStack;
        //    RuntimeInvisibleTypeAnnotations: 00 02 14 00 04 5C 00 00 16 00 00 04 5C 00 00
        //    StackMapTable: 00 02 24 40 01
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.getSimpleType()" because the return value of "com.strobel.decompiler.ast.Variable.getType()" is null
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.generateNameForVariable(NameVariables.java:252)
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.assignNamesToVariables(NameVariables.java:185)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.nameVariables(AstMethodBodyBuilder.java:1482)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.populateVariables(AstMethodBodyBuilder.java:1411)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:210)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    @Override
    public JsonObject serializeItemAsJson(final ItemStack itemStack) {
        Preconditions.checkNotNull(itemStack, (Object)"Cannot serialize empty ItemStack");
        Preconditions.checkArgument(!itemStack.isEmpty(), (Object)"Cannot serialize empty ItemStack");
        final RegistryAccess.Frozen reg = MinecraftServer.getServer().registryAccess();
        final DynamicOps<JsonElement> ops = (DynamicOps<JsonElement>)reg.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE);
        CustomData.SERIALIZE_CUSTOM_AS_SNBT.set(true);
        JsonObject item;
        try {
            item = net.minecraft.world.item.ItemStack.CODEC.encodeStart(ops, CraftItemStack.unwrap(itemStack)).getOrThrow().getAsJsonObject();
        }
        finally {
            CustomData.SERIALIZE_CUSTOM_AS_SNBT.set(false);
        }
        item.addProperty("DataVersion", this.getDataVersion());
        return item;
    }
    
    @Override
    public ItemStack deserializeItemFromJson(JsonObject data) throws IllegalArgumentException {
        Preconditions.checkNotNull(data, (Object)"null cannot be deserialized");
        final int dataVersion = data.get("DataVersion").getAsInt();
        final int currentVersion = CraftMagicNumbers.INSTANCE.getDataVersion();
        data = MinecraftServer.getServer().fixerUpper.update(References.ITEM_STACK, new Dynamic<JsonObject>((DynamicOps<JsonObject>)JsonOps.INSTANCE, data), dataVersion, currentVersion).getValue();
        final DynamicOps<JsonElement> ops = (DynamicOps<JsonElement>)MinecraftServer.getServer().registryAccess().createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE);
        return CraftItemStack.asCraftMirror(net.minecraft.world.item.ItemStack.CODEC.parse(ops, data).getOrThrow(IllegalArgumentException::new));
    }
    
    @Override
    public byte[] serializeEntity(final Entity entity, final EntitySerializationFlag... serializationFlags) {
        Preconditions.checkNotNull(entity, (Object)"null cannot be serialized");
        Preconditions.checkArgument(entity instanceof CraftEntity, (Object)"Only CraftEntities can be serialized");
        final Set<EntitySerializationFlag> flags = Set.of(serializationFlags);
        final boolean serializePassengers = flags.contains(EntitySerializationFlag.PASSENGERS);
        final boolean forceSerialization = flags.contains(EntitySerializationFlag.FORCE);
        final boolean allowPlayerSerialization = flags.contains(EntitySerializationFlag.PLAYER);
        final boolean allowMiscSerialization = flags.contains(EntitySerializationFlag.MISC);
        final boolean includeNonSaveable = allowPlayerSerialization || allowMiscSerialization;
        final net.minecraft.world.entity.Entity nmsEntity = ((CraftEntity)entity).getHandle();
        (serializePassengers ? nmsEntity.getSelfAndPassengers() : Stream.of(nmsEntity)).forEach(e -> {
            Preconditions.checkArgument((e.getBukkitEntity().isValid() && e.getBukkitEntity().isPersistent()) || forceSerialization, "Cannot serialize invalid or non-persistent entity %s(%s) without the FORCE flag", e.getType().toShortString(), e.getStringUUID());
            if (e instanceof Player) {
                Preconditions.checkArgument(allowPlayerSerialization, "Cannot serialize player(%s) without the PLAYER flag", e.getStringUUID());
            }
            else {
                Preconditions.checkArgument(nmsEntity.getType().canSerialize() || allowMiscSerialization, "Cannot serialize misc non-saveable entity %s(%s) without the MISC flag", e.getType().toShortString(), e.getStringUUID());
            }
            return;
        });
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "serialiseEntity@" + String.valueOf(entity.getUniqueId()), CraftMagicNumbers.LOGGER)) {
            final TagValueOutput output = TagValueOutput.createWithContext(problemReporter, nmsEntity.registryAccess());
            if (serializePassengers) {
                if (!nmsEntity.saveAsPassenger(output, true, includeNonSaveable, forceSerialization)) {
                    throw new IllegalArgumentException("Couldn't serialize entity");
                }
            }
            else {
                final List<net.minecraft.world.entity.Entity> pass = new ArrayList<net.minecraft.world.entity.Entity>(nmsEntity.getPassengers());
                nmsEntity.passengers = ImmutableList.of();
                final boolean serialized = nmsEntity.saveAsPassenger(output, true, includeNonSaveable, forceSerialization);
                nmsEntity.passengers = ImmutableList.copyOf((Collection<? extends net.minecraft.world.entity.Entity>)pass);
                if (!serialized) {
                    throw new IllegalArgumentException("Couldn't serialize entity");
                }
            }
            return this.serializeNbtToBytes(output.buildResult());
        }
    }
    
    @Override
    public Entity deserializeEntity(final byte[] data, final World world, final boolean preserveUUID, final boolean preservePassengers) {
        Preconditions.checkNotNull(data, (Object)"null cannot be deserialized");
        Preconditions.checkArgument(data.length > 0, (Object)"Cannot deserialize empty data");
        CompoundTag compound = this.deserializeNbtFromBytes(data);
        final int dataVersion = compound.getIntOr("DataVersion", 0);
        compound = PlatformHooks.get().convertNBT(References.ENTITY, MinecraftServer.getServer().fixerUpper, compound, dataVersion, this.getDataVersion());
        if (!preservePassengers) {
            compound.remove("Passengers");
        }
        final net.minecraft.world.entity.Entity nmsEntity = this.deserializeEntity(compound, ((CraftWorld)world).getHandle(), preserveUUID);
        return nmsEntity.getBukkitEntity();
    }
    
    private net.minecraft.world.entity.Entity deserializeEntity(final CompoundTag compound, final ServerLevel world, final boolean preserveUUID) {
        if (!preserveUUID) {
            compound.remove("UUID");
        }
        net.minecraft.world.entity.Entity nmsEntity;
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "deserialiseEntity", CraftMagicNumbers.LOGGER)) {
            nmsEntity = net.minecraft.world.entity.EntityType.create(TagValueInput.create(problemReporter, world.registryAccess(), compound), world, EntitySpawnReason.LOAD).orElseThrow(() -> new IllegalArgumentException("An ID was not found for the data. Did you downgrade?"));
        }
        compound.getList("Passengers").ifPresent(passengers -> {
            passengers.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Tag tag3 = iterator.next();
                if (tag3 instanceof final CompoundTag serializedPassenger) {
                    final net.minecraft.world.entity.Entity passengerEntity = this.deserializeEntity(serializedPassenger, world, preserveUUID);
                    passengerEntity.startRiding(nmsEntity, true, true);
                }
            }
            return;
        });
        return nmsEntity;
    }
    
    private byte[] serializeNbtToBytes(final CompoundTag compound) {
        compound.putInt("DataVersion", this.getDataVersion());
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            NbtIo.writeCompressed(compound, outputStream);
        }
        catch (final IOException ex) {
            throw new RuntimeException(ex);
        }
        return outputStream.toByteArray();
    }
    
    private CompoundTag deserializeNbtFromBytes(final byte[] data) {
        CompoundTag compound;
        try {
            compound = NbtIo.readCompressed(new ByteArrayInputStream(data), NbtAccounter.unlimitedHeap());
        }
        catch (final IOException ex) {
            throw new RuntimeException(ex);
        }
        final int dataVersion = compound.getIntOr("DataVersion", 0);
        if (!UniverseConfig.disableDataVersionChecks) {
            Preconditions.checkArgument(dataVersion <= this.getDataVersion(), (Object)"Newer version! Server downgrades are not supported!");
        }
        return compound;
    }
    
    @Override
    public int nextEntityId() {
        return net.minecraft.world.entity.Entity.nextEntityId();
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
    public boolean isValidRepairItemStack(final ItemStack itemToBeRepaired, final ItemStack repairMaterial) {
        return itemToBeRepaired.getType().isItem() && repairMaterial.getType().isItem() && CraftItemStack.unwrap(itemToBeRepaired).isValidRepairItem(CraftItemStack.unwrap(repairMaterial));
    }
    
    @Override
    public boolean hasDefaultEntityAttributes(final NamespacedKey entityKey) {
        return DefaultAttributes.hasSupplier(BuiltInRegistries.ENTITY_TYPE.getValue(CraftNamespacedKey.toMinecraft(entityKey)));
    }
    
    @Override
    public Attributable getDefaultEntityAttributes(final NamespacedKey entityKey) {
        Preconditions.checkArgument(this.hasDefaultEntityAttributes(entityKey), String.valueOf(entityKey) + " doesn't have default attributes");
        final AttributeSupplier supplier = DefaultAttributes.getSupplier(BuiltInRegistries.ENTITY_TYPE.getValue(CraftNamespacedKey.toMinecraft(entityKey)));
        return new UnmodifiableAttributeMap(supplier);
    }
    
    @Override
    public NamespacedKey getBiomeKey(final RegionAccessor accessor, final int x, final int y, final int z) {
        return accessor.getBiome(x, y, z).getKey();
    }
    
    @Override
    public void setBiomeKey(final RegionAccessor accessor, final int x, final int y, final int z, final NamespacedKey biomeKey) {
        accessor.setBiome(x, y, z, org.bukkit.Registry.BIOME.getOrThrow(biomeKey));
    }
    
    @Override
    public String getStatisticCriteriaKey(final Statistic statistic) {
        if (statistic.getType() != Statistic.Type.UNTYPED) {
            return "minecraft.custom:minecraft." + statistic.getKey().getKey();
        }
        return CraftStatistic.getNMSStatistic(statistic).getName();
    }
    
    @Override
    public List<Component> computeTooltipLines(final ItemStack itemStack, final TooltipContext tooltipContext, final org.bukkit.entity.Player player) {
        Preconditions.checkArgument(tooltipContext != null, (Object)"tooltipContext cannot be null");
        TooltipFlag.Default flag = tooltipContext.isAdvanced() ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
        if (tooltipContext.isCreative()) {
            flag = flag.asCreative();
        }
        final List<net.minecraft.network.chat.Component> lines = CraftItemStack.asNMSCopy(itemStack).getTooltipLines(Item.TooltipContext.of((player == null) ? CraftRegistry.getMinecraftRegistry() : ((CraftPlayer)player).getHandle().level().registryAccess()), (player == null) ? null : ((CraftPlayer)player).getHandle(), flag);
        return lines.stream().map((Function<? super Object, ? extends Component>)PaperAdventure::asAdventure).toList();
    }
    
    @Override
    public Color getSpawnEggLayerColor(final EntityType entityType, final int layer) {
        final net.minecraft.world.entity.EntityType<?> nmsType = CraftEntityType.bukkitToMinecraft(entityType);
        final SpawnEggItem eggItem = SpawnEggItem.byId(nmsType);
        if (eggItem != null) {
            throw new UnsupportedOperationException();
        }
        return null;
    }
    
    @Override
    public LifecycleEventManager<Plugin> createPluginLifecycleEventManager(final JavaPlugin plugin, final BooleanSupplier registrationCheck) {
        return new PaperLifecycleEventManager<Plugin>(plugin, registrationCheck);
    }
    
    @Override
    public ItemStack createEmptyStack() {
        return CraftItemStack.asCraftMirror(null);
    }
    
    @Override
    public ItemStack deserializeItemHover(final HoverEvent.ShowItem itemHover) {
        final RegistryOps<Object> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE);
        final Object encoded = AdventureCodecs.SHOW_ITEM_CODEC.codec().encodeStart(ops, HoverEvent.showItem(itemHover)).getOrThrow(IllegalStateException::new);
        return CraftItemStack.asBukkitCopy(net.minecraft.network.chat.HoverEvent.ShowItem.CODEC.codec().parse(ops, encoded).getOrThrow(IllegalStateException::new).item());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        INSTANCE = new CraftMagicNumbers();
        DISABLE_OLD_API_SUPPORT = Boolean.getBoolean("paper.disableOldApiSupport");
        BLOCK_MATERIAL = new HashMap<Block, Material>();
        ITEM_MATERIAL = new HashMap<Item, Material>();
        MATERIAL_ITEM = new HashMap<Material, Item>();
        MATERIAL_BLOCK = new HashMap<Material, Block>();
        final Iterator<Object> iterator = BuiltInRegistries.BLOCK.iterator();
        Block block = null;
        while (iterator.hasNext()) {
            block = iterator.next();
            CraftMagicNumbers.BLOCK_MATERIAL.put(block, Material.getMaterial(BuiltInRegistries.BLOCK.getKey(block).getPath().toUpperCase(Locale.ROOT)));
        }
        final Iterator<Object> iterator2 = BuiltInRegistries.ITEM.iterator();
        Item item = null;
        while (iterator2.hasNext()) {
            item = iterator2.next();
            CraftMagicNumbers.ITEM_MATERIAL.put(item, Material.getMaterial(BuiltInRegistries.ITEM.getKey(item).getPath().toUpperCase(Locale.ROOT)));
        }
        for (final Material material : Material.values()) {
            if (!material.isLegacy()) {
                final Identifier key = CraftNamespacedKey.toMinecraft(material.getKey());
                BuiltInRegistries.ITEM.getOptional(key).ifPresent(item -> CraftMagicNumbers.MATERIAL_ITEM.put(material, item));
                BuiltInRegistries.BLOCK.getOptional(key).ifPresent(block -> CraftMagicNumbers.MATERIAL_BLOCK.put(material, block));
            }
        }
        SNBT_REGISTRY_UNAWARE_PARSER = TagParser.create((DynamicOps<Tag>)NbtOps.INSTANCE);
    }
}
