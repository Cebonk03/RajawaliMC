// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import java.util.Iterator;
import java.util.Collections;
import com.google.common.base.Preconditions;
import java.util.IdentityHashMap;
import io.papermc.paper.registry.data.dialog.PaperDialogRegistryEntry;
import io.papermc.paper.dialog.PaperDialog;
import net.minecraft.server.dialog.Dialog;
import io.papermc.paper.registry.data.PaperZombieNautilusVariantRegistryEntry;
import org.bukkit.craftbukkit.entity.CraftZombieNautilus;
import org.bukkit.entity.ZombieNautilus;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilusVariant;
import io.papermc.paper.registry.data.PaperPigVariantRegistryEntry;
import org.bukkit.craftbukkit.entity.CraftPig;
import org.bukkit.entity.Pig;
import net.minecraft.world.entity.animal.pig.PigVariant;
import io.papermc.paper.registry.data.PaperCowVariantRegistryEntry;
import org.bukkit.craftbukkit.entity.CraftCow;
import org.bukkit.entity.Cow;
import net.minecraft.world.entity.animal.cow.CowVariant;
import io.papermc.paper.registry.data.PaperChickenVariantRegistryEntry;
import org.bukkit.craftbukkit.entity.CraftChicken;
import org.bukkit.entity.Chicken;
import net.minecraft.world.entity.animal.chicken.ChickenVariant;
import io.papermc.paper.registry.data.PaperFrogVariantRegistryEntry;
import org.bukkit.craftbukkit.entity.CraftFrog;
import org.bukkit.entity.Frog;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import io.papermc.paper.registry.data.PaperCatTypeRegistryEntry;
import org.bukkit.craftbukkit.entity.CraftCat;
import org.bukkit.entity.Cat;
import net.minecraft.world.entity.animal.feline.CatVariant;
import io.papermc.paper.registry.data.PaperInstrumentRegistryEntry;
import org.bukkit.craftbukkit.CraftMusicInstrument;
import org.bukkit.MusicInstrument;
import net.minecraft.world.item.Instrument;
import io.papermc.paper.registry.data.PaperPaintingVariantRegistryEntry;
import org.bukkit.craftbukkit.CraftArt;
import org.bukkit.Art;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import io.papermc.paper.registry.data.PaperBannerPatternRegistryEntry;
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import org.bukkit.block.banner.PatternType;
import net.minecraft.world.level.block.entity.BannerPattern;
import io.papermc.paper.registry.data.PaperJukeboxSongRegistryEntry;
import org.bukkit.craftbukkit.CraftJukeboxSong;
import net.minecraft.world.item.JukeboxSong;
import io.papermc.paper.registry.data.PaperEnchantmentRegistryEntry;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import io.papermc.paper.registry.data.PaperWolfVariantRegistryEntry;
import org.bukkit.craftbukkit.entity.CraftWolf;
import org.bukkit.entity.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import io.papermc.paper.registry.data.PaperDamageTypeRegistryEntry;
import org.bukkit.craftbukkit.damage.CraftDamageType;
import net.minecraft.world.damagesource.DamageType;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimMaterial;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.craftbukkit.generator.structure.CraftStructure;
import org.bukkit.generator.structure.Structure;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.block.Biome;
import org.bukkit.craftbukkit.CraftGameRule;
import org.bukkit.GameRule;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.PaperDataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.registry.data.PaperSoundEventRegistryEntry;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.craftbukkit.CraftFluid;
import org.bukkit.Fluid;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.attribute.CraftAttribute;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.inventory.CraftMenuType;
import org.bukkit.inventory.MenuType;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.map.MapCursor;
import org.bukkit.craftbukkit.entity.CraftVillager;
import org.bukkit.entity.Villager;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.inventory.ItemType;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.block.BlockType;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.craftbukkit.generator.structure.CraftStructureType;
import org.bukkit.generator.structure.StructureType;
import io.papermc.paper.registry.data.PaperGameEventRegistryEntry;
import net.minecraft.core.Holder;
import java.util.function.Function;
import org.bukkit.craftbukkit.CraftGameEvent;
import net.minecraft.world.level.gameevent.GameEvent;
import io.papermc.paper.registry.entry.RegistryEntryBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.key.Key;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import java.util.Objects;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import org.bukkit.Keyed;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import io.papermc.paper.registry.entry.RegistryEntry;
import java.util.List;

public final class PaperRegistries
{
    static final List<RegistryEntry<?, ?>> REGISTRY_ENTRIES;
    private static final Map<RegistryKey<?>, RegistryEntry<?, ?>> BY_REGISTRY_KEY;
    private static final Map<ResourceKey<?>, RegistryEntry<?, ?>> BY_RESOURCE_KEY;
    
    public static <M, T extends Keyed> RegistryEntry<M, T> getEntry(final ResourceKey<? extends Registry<M>> resourceKey) {
        return (RegistryEntry)PaperRegistries.BY_RESOURCE_KEY.get(resourceKey);
    }
    
    public static <M, T extends Keyed> RegistryEntry<M, T> getEntry(final RegistryKey<? super T> registryKey) {
        return (RegistryEntry)PaperRegistries.BY_REGISTRY_KEY.get(registryKey);
    }
    
    public static <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> RegistryEntryMeta.Buildable<M, T, B> getBuildableMeta(final RegistryKey<T> registryKey) {
        final RegistryEntry<M, T> entry = getEntry((RegistryKey<? super T>)registryKey);
        if (entry == null) {
            throw new IllegalArgumentException("No registry entry for " + String.valueOf(registryKey));
        }
        final RegistryEntryMeta<M, T> meta = entry.meta();
        if (meta instanceof RegistryEntryMeta.Buildable) {
            final RegistryEntryMeta.Buildable<M, T, ?> buildableMeta = (RegistryEntryMeta.Buildable<M, T, ?>)meta;
            return (RegistryEntryMeta.Buildable<M, T, B>)buildableMeta;
        }
        throw new IllegalArgumentException("Registry entry for " + String.valueOf(registryKey) + " is not buildable");
    }
    
    public static <M, T> RegistryKey<T> registryFromNms(final ResourceKey<? extends Registry<M>> registryResourceKey) {
        return Objects.requireNonNull(PaperRegistries.BY_RESOURCE_KEY.get(registryResourceKey), () -> String.valueOf(registryResourceKey) + " doesn't have an api RegistryKey").apiKey();
    }
    
    public static <M, T> ResourceKey<? extends Registry<M>> registryToNms(final RegistryKey<T> registryKey) {
        return Objects.requireNonNull(PaperRegistries.BY_REGISTRY_KEY.get(registryKey), () -> String.valueOf(registryKey) + " doesn't have an mc registry ResourceKey").mcKey();
    }
    
    public static <M, T> TypedKey<T> fromNms(final ResourceKey<M> resourceKey) {
        return TypedKey.create(registryFromNms((ResourceKey<? extends Registry<Object>>)resourceKey.registryKey()), CraftNamespacedKey.fromMinecraft(resourceKey.identifier()));
    }
    
    public static <M, T> ResourceKey<M> toNms(final TypedKey<T> typedKey) {
        return ResourceKey.create((ResourceKey<? extends Registry<M>>)registryToNms(typedKey.registryKey()), PaperAdventure.asVanilla(typedKey.key()));
    }
    
    public static <M, T> io.papermc.paper.registry.tag.TagKey<T> fromNms(final TagKey<M> tagKey) {
        return io.papermc.paper.registry.tag.TagKey.create(registryFromNms((ResourceKey<? extends Registry<Object>>)tagKey.registry()), CraftNamespacedKey.fromMinecraft(tagKey.location()));
    }
    
    public static <M, T> TagKey<M> toNms(final io.papermc.paper.registry.tag.TagKey<T> tagKey) {
        return TagKey.create((ResourceKey<? extends Registry<M>>)registryToNms(tagKey.registryKey()), PaperAdventure.asVanilla(tagKey.key()));
    }
    
    private PaperRegistries() {
    }
    
    static {
        REGISTRY_ENTRIES = List.of((RegistryEntry[])new RegistryEntry[] { RegistryEntryBuilder.start((ResourceKey<? extends Registry<GameEvent>>)Registries.GAME_EVENT, RegistryKey.GAME_EVENT).craft(org.bukkit.GameEvent.class, CraftGameEvent::new).writable(PaperGameEventRegistryEntry.PaperBuilder::new), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE_TYPE, RegistryKey.STRUCTURE_TYPE).craft(StructureType.class, CraftStructureType::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.MOB_EFFECT, RegistryKey.MOB_EFFECT).craft(PotionEffectType.class, CraftPotionEffectType::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.BLOCK, RegistryKey.BLOCK).craft(BlockType.class, CraftBlockType::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.ITEM, RegistryKey.ITEM).craft(ItemType.class, CraftItemType::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.VILLAGER_PROFESSION, RegistryKey.VILLAGER_PROFESSION).craft(Villager.Profession.class, CraftVillager.CraftProfession::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.VILLAGER_TYPE, RegistryKey.VILLAGER_TYPE).craft(Villager.Type.class, CraftVillager.CraftType::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.MAP_DECORATION_TYPE, RegistryKey.MAP_DECORATION_TYPE).craft(MapCursor.Type.class, CraftMapCursor.CraftType::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.MENU, RegistryKey.MENU).craft(MenuType.class, CraftMenuType::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.ATTRIBUTE, RegistryKey.ATTRIBUTE).craft(Attribute.class, CraftAttribute::new).serializationUpdater(FieldRename.ATTRIBUTE_RENAME).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.FLUID, RegistryKey.FLUID).craft(Fluid.class, CraftFluid::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<SoundEvent>>)Registries.SOUND_EVENT, RegistryKey.SOUND_EVENT).craft(Sound.class, CraftSound::new, true).create(PaperSoundEventRegistryEntry.PaperBuilder::new, RegistryEntryMeta.RegistryModificationApiSupport.NONE), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.DATA_COMPONENT_TYPE, RegistryKey.DATA_COMPONENT_TYPE).craft(DataComponentTypes.class, PaperDataComponentType::of).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.GAME_RULE, RegistryKey.GAME_RULE).craft(GameRule.class, CraftGameRule::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.BIOME, RegistryKey.BIOME).craft(Biome.class, CraftBiome::new).build().delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE, RegistryKey.STRUCTURE).craft(Structure.class, CraftStructure::new).build().delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.TRIM_MATERIAL, RegistryKey.TRIM_MATERIAL).craft(TrimMaterial.class, CraftTrimMaterial::new, true).build().delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.TRIM_PATTERN, RegistryKey.TRIM_PATTERN).craft(TrimPattern.class, CraftTrimPattern::new, true).build().delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<DamageType>>)Registries.DAMAGE_TYPE, RegistryKey.DAMAGE_TYPE).craft(org.bukkit.damage.DamageType.class, CraftDamageType::new).writable(PaperDamageTypeRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<WolfVariant>>)Registries.WOLF_VARIANT, RegistryKey.WOLF_VARIANT).craft(Wolf.Variant.class, CraftWolf.CraftVariant::new).writable(PaperWolfVariantRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.WOLF_SOUND_VARIANT, RegistryKey.WOLF_SOUND_VARIANT).craft(Wolf.SoundVariant.class, CraftWolf.CraftSoundVariant::new).build(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Enchantment>>)Registries.ENCHANTMENT, RegistryKey.ENCHANTMENT).craft(org.bukkit.enchantments.Enchantment.class, CraftEnchantment::new).serializationUpdater(FieldRename.ENCHANTMENT_RENAME).writable(PaperEnchantmentRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<JukeboxSong>>)Registries.JUKEBOX_SONG, RegistryKey.JUKEBOX_SONG).craft(org.bukkit.JukeboxSong.class, CraftJukeboxSong::new).writable(PaperJukeboxSongRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<BannerPattern>>)Registries.BANNER_PATTERN, RegistryKey.BANNER_PATTERN).craft(PatternType.class, CraftPatternType::new, true).writable(PaperBannerPatternRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<PaintingVariant>>)Registries.PAINTING_VARIANT, RegistryKey.PAINTING_VARIANT).craft(Art.class, CraftArt::new).writable(PaperPaintingVariantRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Instrument>>)Registries.INSTRUMENT, RegistryKey.INSTRUMENT).craft(MusicInstrument.class, CraftMusicInstrument::new, true).writable(PaperInstrumentRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<CatVariant>>)Registries.CAT_VARIANT, RegistryKey.CAT_VARIANT).craft(Cat.Type.class, CraftCat.CraftType::new).writable(PaperCatTypeRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<FrogVariant>>)Registries.FROG_VARIANT, RegistryKey.FROG_VARIANT).craft(Frog.Variant.class, CraftFrog.CraftVariant::new).writable(PaperFrogVariantRegistryEntry.PaperBuilder::new).delayed(), RegistryEntryBuilder.start((ResourceKey<? extends Registry<ChickenVariant>>)Registries.CHICKEN_VARIANT, RegistryKey.CHICKEN_VARIANT).craft(Chicken.Variant.class, CraftChicken.CraftVariant::new).writable(PaperChickenVariantRegistryEntry.PaperBuilder::new), RegistryEntryBuilder.start((ResourceKey<? extends Registry<CowVariant>>)Registries.COW_VARIANT, RegistryKey.COW_VARIANT).craft(Cow.Variant.class, CraftCow.CraftVariant::new).writable(PaperCowVariantRegistryEntry.PaperBuilder::new), RegistryEntryBuilder.start((ResourceKey<? extends Registry<PigVariant>>)Registries.PIG_VARIANT, RegistryKey.PIG_VARIANT).craft(Pig.Variant.class, CraftPig.CraftVariant::new).writable(PaperPigVariantRegistryEntry.PaperBuilder::new), RegistryEntryBuilder.start((ResourceKey<? extends Registry<ZombieNautilusVariant>>)Registries.ZOMBIE_NAUTILUS_VARIANT, RegistryKey.ZOMBIE_NAUTILUS_VARIANT).craft(ZombieNautilus.Variant.class, CraftZombieNautilus.CraftVariant::new).writable(PaperZombieNautilusVariantRegistryEntry.PaperBuilder::new), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Dialog>>)Registries.DIALOG, RegistryKey.DIALOG).craft(io.papermc.paper.dialog.Dialog.class, PaperDialog::new, true).writable(PaperDialogRegistryEntry.PaperBuilder::new), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE, RegistryKey.ENTITY_TYPE).apiOnly(PaperSimpleRegistry::entityType), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.PARTICLE_TYPE, RegistryKey.PARTICLE_TYPE).apiOnly(PaperSimpleRegistry::particleType), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.POTION, RegistryKey.POTION).apiOnly(PaperSimpleRegistry::potion), RegistryEntryBuilder.start((ResourceKey<? extends Registry<Object>>)Registries.MEMORY_MODULE_TYPE, RegistryKey.MEMORY_MODULE_TYPE).apiOnly(() -> org.bukkit.Registry.MEMORY_MODULE_TYPE) });
        final Map<RegistryKey<?>, RegistryEntry<?, ?>> byRegistryKey = new IdentityHashMap<RegistryKey<?>, RegistryEntry<?, ?>>(PaperRegistries.REGISTRY_ENTRIES.size());
        final Map<ResourceKey<?>, RegistryEntry<?, ?>> byResourceKey = new IdentityHashMap<ResourceKey<?>, RegistryEntry<?, ?>>(PaperRegistries.REGISTRY_ENTRIES.size());
        for (final RegistryEntry<?, ?> entry : PaperRegistries.REGISTRY_ENTRIES) {
            Preconditions.checkState(byRegistryKey.put(entry.apiKey(), entry) == null, "Duplicate api registry key: %s", entry.apiKey());
            Preconditions.checkState(byResourceKey.put(entry.mcKey(), entry) == null, "Duplicate mc registry key: %s", entry.mcKey());
        }
        BY_REGISTRY_KEY = Collections.unmodifiableMap((Map<? extends RegistryKey<?>, ? extends RegistryEntry<?, ?>>)byRegistryKey);
        BY_RESOURCE_KEY = Collections.unmodifiableMap((Map<? extends ResourceKey<?>, ? extends RegistryEntry<?, ?>>)byResourceKey);
    }
}
