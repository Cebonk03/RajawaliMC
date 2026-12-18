// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.dialog.DialogRegistryEntry;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.ZombieNautilusVariantRegistryEntry;
import org.bukkit.entity.ZombieNautilus;
import io.papermc.paper.registry.data.PigVariantRegistryEntry;
import org.bukkit.entity.Pig;
import io.papermc.paper.registry.data.CowVariantRegistryEntry;
import org.bukkit.entity.Cow;
import io.papermc.paper.registry.data.ChickenVariantRegistryEntry;
import org.bukkit.entity.Chicken;
import io.papermc.paper.registry.data.FrogVariantRegistryEntry;
import org.bukkit.entity.Frog;
import io.papermc.paper.registry.data.CatTypeRegistryEntry;
import org.bukkit.entity.Cat;
import io.papermc.paper.registry.data.InstrumentRegistryEntry;
import org.bukkit.MusicInstrument;
import io.papermc.paper.registry.data.PaintingVariantRegistryEntry;
import org.bukkit.Art;
import io.papermc.paper.registry.data.BannerPatternRegistryEntry;
import org.bukkit.block.banner.PatternType;
import io.papermc.paper.registry.data.JukeboxSongRegistryEntry;
import org.bukkit.JukeboxSong;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import org.bukkit.enchantments.Enchantment;
import io.papermc.paper.registry.data.WolfVariantRegistryEntry;
import org.bukkit.entity.Wolf;
import io.papermc.paper.registry.data.DamageTypeRegistryEntry;
import org.bukkit.damage.DamageType;
import io.papermc.paper.registry.data.GameEventRegistryEntry;
import org.bukkit.GameEvent;

public final class RegistryEvents
{
    public static final RegistryEventProvider<GameEvent, GameEventRegistryEntry.Builder> GAME_EVENT;
    public static final RegistryEventProvider<DamageType, DamageTypeRegistryEntry.Builder> DAMAGE_TYPE;
    public static final RegistryEventProvider<Wolf.Variant, WolfVariantRegistryEntry.Builder> WOLF_VARIANT;
    public static final RegistryEventProvider<Enchantment, EnchantmentRegistryEntry.Builder> ENCHANTMENT;
    public static final RegistryEventProvider<JukeboxSong, JukeboxSongRegistryEntry.Builder> JUKEBOX_SONG;
    public static final RegistryEventProvider<PatternType, BannerPatternRegistryEntry.Builder> BANNER_PATTERN;
    public static final RegistryEventProvider<Art, PaintingVariantRegistryEntry.Builder> PAINTING_VARIANT;
    public static final RegistryEventProvider<MusicInstrument, InstrumentRegistryEntry.Builder> INSTRUMENT;
    public static final RegistryEventProvider<Cat.Type, CatTypeRegistryEntry.Builder> CAT_VARIANT;
    public static final RegistryEventProvider<Frog.Variant, FrogVariantRegistryEntry.Builder> FROG_VARIANT;
    public static final RegistryEventProvider<Chicken.Variant, ChickenVariantRegistryEntry.Builder> CHICKEN_VARIANT;
    public static final RegistryEventProvider<Cow.Variant, CowVariantRegistryEntry.Builder> COW_VARIANT;
    public static final RegistryEventProvider<Pig.Variant, PigVariantRegistryEntry.Builder> PIG_VARIANT;
    public static final RegistryEventProvider<ZombieNautilus.Variant, ZombieNautilusVariantRegistryEntry.Builder> ZOMBIE_NAUTILUS_VARIANT;
    public static final RegistryEventProvider<Dialog, DialogRegistryEntry.Builder> DIALOG;
    
    private RegistryEvents() {
    }
    
    static {
        GAME_EVENT = RegistryEventProviderImpl.create(RegistryKey.GAME_EVENT);
        DAMAGE_TYPE = RegistryEventProviderImpl.create(RegistryKey.DAMAGE_TYPE);
        WOLF_VARIANT = RegistryEventProviderImpl.create(RegistryKey.WOLF_VARIANT);
        ENCHANTMENT = RegistryEventProviderImpl.create(RegistryKey.ENCHANTMENT);
        JUKEBOX_SONG = RegistryEventProviderImpl.create(RegistryKey.JUKEBOX_SONG);
        BANNER_PATTERN = RegistryEventProviderImpl.create(RegistryKey.BANNER_PATTERN);
        PAINTING_VARIANT = RegistryEventProviderImpl.create(RegistryKey.PAINTING_VARIANT);
        INSTRUMENT = RegistryEventProviderImpl.create(RegistryKey.INSTRUMENT);
        CAT_VARIANT = RegistryEventProviderImpl.create(RegistryKey.CAT_VARIANT);
        FROG_VARIANT = RegistryEventProviderImpl.create(RegistryKey.FROG_VARIANT);
        CHICKEN_VARIANT = RegistryEventProviderImpl.create(RegistryKey.CHICKEN_VARIANT);
        COW_VARIANT = RegistryEventProviderImpl.create(RegistryKey.COW_VARIANT);
        PIG_VARIANT = RegistryEventProviderImpl.create(RegistryKey.PIG_VARIANT);
        ZOMBIE_NAUTILUS_VARIANT = RegistryEventProviderImpl.create(RegistryKey.ZOMBIE_NAUTILUS_VARIANT);
        DIALOG = RegistryEventProviderImpl.create(RegistryKey.DIALOG);
    }
}
