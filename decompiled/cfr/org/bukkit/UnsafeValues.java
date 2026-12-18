/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import com.destroystokyo.paper.util.VersionFetcher;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import io.papermc.paper.entity.EntitySerializationFlag;
import io.papermc.paper.inventory.tooltip.TooltipContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.registry.RegistryKey;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.RegionAccessor;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.advancement.Advancement;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.CommandSender;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.CreativeCategory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.MaterialData;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(since="1.7.2")
public interface UnsafeValues {
    public ComponentFlattener componentFlattener();

    @Deprecated(forRemoval=true)
    public PlainComponentSerializer plainComponentSerializer();

    @Deprecated(forRemoval=true)
    public PlainTextComponentSerializer plainTextSerializer();

    @Deprecated(forRemoval=true)
    public GsonComponentSerializer gsonComponentSerializer();

    @Deprecated(forRemoval=true)
    public GsonComponentSerializer colorDownsamplingGsonComponentSerializer();

    @Deprecated(forRemoval=true)
    public LegacyComponentSerializer legacyComponentSerializer();

    public Component resolveWithContext(Component var1, CommandSender var2, Entity var3, boolean var4) throws IOException;

    public Material toLegacy(Material var1);

    public Material fromLegacy(Material var1);

    public Material fromLegacy(MaterialData var1);

    public Material fromLegacy(MaterialData var1, boolean var2);

    public BlockData fromLegacy(Material var1, byte var2);

    public Material getMaterial(String var1, int var2);

    public int getDataVersion();

    public ItemStack modifyItemStack(ItemStack var1, String var2);

    public void checkSupported(PluginDescriptionFile var1) throws InvalidPluginException;

    public byte[] processClass(PluginDescriptionFile var1, String var2, byte[] var3);

    public Advancement loadAdvancement(NamespacedKey var1, String var2);

    public boolean removeAdvancement(NamespacedKey var1);

    @Deprecated(since="1.21", forRemoval=true)
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(Material var1, EquipmentSlot var2);

    @Deprecated(since="1.21", forRemoval=true)
    public CreativeCategory getCreativeCategory(Material var1);

    @Deprecated(since="1.21", forRemoval=true)
    public String getBlockTranslationKey(Material var1);

    @Deprecated(since="1.21", forRemoval=true)
    public String getItemTranslationKey(Material var1);

    public String getTranslationKey(EntityType var1);

    public String getTranslationKey(ItemStack var1);

    @Deprecated(since="1.21.3", forRemoval=true)
    public String getTranslationKey(Attribute var1);

    @Deprecated(since="1.20.2", forRemoval=true)
    @ApiStatus.Internal
    public PotionType.InternalPotionData getInternalPotionData(NamespacedKey var1);

    @ApiStatus.Internal
    @NotNull
    public DamageSource.Builder createDamageSourceBuilder(@NotNull DamageType var1);

    @ApiStatus.Internal
    public String get(Class<?> var1, String var2);

    @ApiStatus.Internal
    public <B extends Keyed> B get(RegistryKey<B> var1, NamespacedKey var2);

    @Deprecated(forRemoval=true)
    public boolean isSupportedApiVersion(String var1);

    @Deprecated(forRemoval=true)
    public static boolean isLegacyPlugin(Plugin plugin) {
        return !Bukkit.getUnsafe().isSupportedApiVersion(plugin.getDescription().getAPIVersion());
    }

    default public VersionFetcher getVersionFetcher() {
        return new VersionFetcher.DummyVersionFetcher();
    }

    public byte[] serializeItem(ItemStack var1);

    public ItemStack deserializeItem(byte[] var1);

    @NotNull
    public JsonObject serializeItemAsJson(@NotNull ItemStack var1);

    @NotNull
    public ItemStack deserializeItemFromJson(@NotNull JsonObject var1) throws IllegalArgumentException;

    default public byte @NotNull [] serializeEntity(@NotNull Entity entity) {
        return this.serializeEntity(entity, new EntitySerializationFlag[0]);
    }

    public byte @NotNull [] serializeEntity(@NotNull Entity var1, EntitySerializationFlag ... var2);

    @NotNull
    default public Entity deserializeEntity(byte @NotNull [] data, @NotNull World world) {
        return this.deserializeEntity(data, world, false);
    }

    @NotNull
    default public Entity deserializeEntity(byte @NotNull [] data, @NotNull World world, boolean preserveUUID) {
        return this.deserializeEntity(data, world, preserveUUID, false);
    }

    @NotNull
    public Entity deserializeEntity(byte @NotNull [] var1, @NotNull World var2, boolean var3, boolean var4);

    public int nextEntityId();

    @NotNull
    public String getMainLevelName();

    public int getProtocolVersion();

    public boolean isValidRepairItemStack(@NotNull ItemStack var1, @NotNull ItemStack var2);

    public boolean hasDefaultEntityAttributes(@NotNull NamespacedKey var1);

    @NotNull
    public Attributable getDefaultEntityAttributes(@NotNull NamespacedKey var1);

    @Deprecated(since="1.21.3", forRemoval=true)
    @NotNull
    public NamespacedKey getBiomeKey(RegionAccessor var1, int var2, int var3, int var4);

    @Deprecated(since="1.21.3", forRemoval=true)
    public void setBiomeKey(RegionAccessor var1, int var2, int var3, int var4, NamespacedKey var5);

    public String getStatisticCriteriaKey(@NotNull Statistic var1);

    @Deprecated(since="1.21.4")
    @Nullable
    public Color getSpawnEggLayerColor(EntityType var1, int var2);

    @ApiStatus.Internal
    public LifecycleEventManager<Plugin> createPluginLifecycleEventManager(JavaPlugin var1, BooleanSupplier var2);

    @NotNull
    public List<Component> computeTooltipLines(@NotNull ItemStack var1, @NotNull TooltipContext var2, @Nullable Player var3);

    public ItemStack createEmptyStack();

    @NotNull
    public Map<String, Object> serializeStack(ItemStack var1);

    @NotNull
    public ItemStack deserializeStack(@NotNull Map<String, Object> var1);

    @NotNull
    public ItemStack deserializeItemHover(@NotNull HoverEvent.ShowItem var1);
}

