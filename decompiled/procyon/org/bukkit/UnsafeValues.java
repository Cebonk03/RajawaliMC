// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import net.kyori.adventure.text.event.HoverEvent;
import java.util.Map;
import java.util.List;
import org.bukkit.entity.Player;
import io.papermc.paper.inventory.tooltip.TooltipContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import java.util.function.BooleanSupplier;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import org.bukkit.attribute.Attributable;
import io.papermc.paper.entity.EntitySerializationFlag;
import com.google.gson.JsonObject;
import com.destroystokyo.paper.util.VersionFetcher;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.damage.DamageSource;
import org.jetbrains.annotations.NotNull;
import org.bukkit.damage.DamageType;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.potion.PotionType;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.CreativeCategory;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import com.google.common.collect.Multimap;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.advancement.Advancement;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.data.BlockData;
import org.bukkit.material.MaterialData;
import java.io.IOException;
import org.bukkit.entity.Entity;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import net.kyori.adventure.text.flattener.ComponentFlattener;

@Deprecated(since = "1.7.2")
public interface UnsafeValues
{
    ComponentFlattener componentFlattener();
    
    @Deprecated(forRemoval = true)
    PlainComponentSerializer plainComponentSerializer();
    
    @Deprecated(forRemoval = true)
    PlainTextComponentSerializer plainTextSerializer();
    
    @Deprecated(forRemoval = true)
    GsonComponentSerializer gsonComponentSerializer();
    
    @Deprecated(forRemoval = true)
    GsonComponentSerializer colorDownsamplingGsonComponentSerializer();
    
    @Deprecated(forRemoval = true)
    LegacyComponentSerializer legacyComponentSerializer();
    
    Component resolveWithContext(final Component p0, final CommandSender p1, final Entity p2, final boolean p3) throws IOException;
    
    Material toLegacy(final Material p0);
    
    Material fromLegacy(final Material p0);
    
    Material fromLegacy(final MaterialData p0);
    
    Material fromLegacy(final MaterialData p0, final boolean p1);
    
    BlockData fromLegacy(final Material p0, final byte p1);
    
    Material getMaterial(final String p0, final int p1);
    
    int getDataVersion();
    
    ItemStack modifyItemStack(final ItemStack p0, final String p1);
    
    void checkSupported(final PluginDescriptionFile p0) throws InvalidPluginException;
    
    byte[] processClass(final PluginDescriptionFile p0, final String p1, final byte[] p2);
    
    Advancement loadAdvancement(final NamespacedKey p0, final String p1);
    
    boolean removeAdvancement(final NamespacedKey p0);
    
    @Deprecated(since = "1.21", forRemoval = true)
    Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(final Material p0, final EquipmentSlot p1);
    
    @Deprecated(since = "1.21", forRemoval = true)
    CreativeCategory getCreativeCategory(final Material p0);
    
    @Deprecated(since = "1.21", forRemoval = true)
    String getBlockTranslationKey(final Material p0);
    
    @Deprecated(since = "1.21", forRemoval = true)
    String getItemTranslationKey(final Material p0);
    
    String getTranslationKey(final EntityType p0);
    
    String getTranslationKey(final ItemStack p0);
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    String getTranslationKey(final Attribute p0);
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    @ApiStatus.Internal
    PotionType.InternalPotionData getInternalPotionData(final NamespacedKey p0);
    
    @ApiStatus.Internal
    @NotNull
    DamageSource.Builder createDamageSourceBuilder(@NotNull final DamageType p0);
    
    @ApiStatus.Internal
    String get(final Class<?> p0, final String p1);
    
    @ApiStatus.Internal
     <B extends Keyed> B get(final RegistryKey<B> p0, final NamespacedKey p1);
    
    @Deprecated(forRemoval = true)
    boolean isSupportedApiVersion(final String p0);
    
    @Deprecated(forRemoval = true)
    default boolean isLegacyPlugin(final Plugin plugin) {
        return !Bukkit.getUnsafe().isSupportedApiVersion(plugin.getDescription().getAPIVersion());
    }
    
    default VersionFetcher getVersionFetcher() {
        return new VersionFetcher.DummyVersionFetcher();
    }
    
    byte[] serializeItem(final ItemStack p0);
    
    ItemStack deserializeItem(final byte[] p0);
    
    @NotNull
    JsonObject serializeItemAsJson(@NotNull final ItemStack p0);
    
    @NotNull
    ItemStack deserializeItemFromJson(@NotNull final JsonObject p0) throws IllegalArgumentException;
    
    default byte[] serializeEntity(@NotNull final Entity entity) {
        return this.serializeEntity(entity, new EntitySerializationFlag[0]);
    }
    
    byte[] serializeEntity(@NotNull final Entity p0, @NotNull final EntitySerializationFlag... p1);
    
    @NotNull
    default Entity deserializeEntity(final byte[] data, @NotNull final World world) {
        return this.deserializeEntity(data, world, false);
    }
    
    @NotNull
    default Entity deserializeEntity(final byte[] data, @NotNull final World world, final boolean preserveUUID) {
        return this.deserializeEntity(data, world, preserveUUID, false);
    }
    
    @NotNull
    Entity deserializeEntity(final byte[] p0, @NotNull final World p1, final boolean p2, final boolean p3);
    
    int nextEntityId();
    
    @NotNull
    String getMainLevelName();
    
    int getProtocolVersion();
    
    boolean isValidRepairItemStack(@NotNull final ItemStack p0, @NotNull final ItemStack p1);
    
    boolean hasDefaultEntityAttributes(@NotNull final NamespacedKey p0);
    
    @NotNull
    Attributable getDefaultEntityAttributes(@NotNull final NamespacedKey p0);
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    @NotNull
    NamespacedKey getBiomeKey(final RegionAccessor p0, final int p1, final int p2, final int p3);
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    void setBiomeKey(final RegionAccessor p0, final int p1, final int p2, final int p3, final NamespacedKey p4);
    
    String getStatisticCriteriaKey(@NotNull final Statistic p0);
    
    @Deprecated(since = "1.21.4")
    @Nullable
    Color getSpawnEggLayerColor(final EntityType p0, final int p1);
    
    @ApiStatus.Internal
    LifecycleEventManager<Plugin> createPluginLifecycleEventManager(final JavaPlugin p0, final BooleanSupplier p1);
    
    @NotNull
    List<Component> computeTooltipLines(@NotNull final ItemStack p0, @NotNull final TooltipContext p1, @Nullable final Player p2);
    
    ItemStack createEmptyStack();
    
    @NotNull
    Map<String, Object> serializeStack(final ItemStack p0);
    
    @NotNull
    ItemStack deserializeStack(@NotNull final Map<String, Object> p0);
    
    @NotNull
    ItemStack deserializeItemHover(final HoverEvent.ShowItem p0);
}
