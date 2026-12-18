// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Iterables;
import java.util.function.Function;
import java.util.stream.StreamSupport;
import com.google.common.collect.ImmutableMap;
import java.util.function.Predicate;
import com.google.common.base.Predicates;
import java.util.Map;
import java.util.Iterator;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.Collection;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import java.util.NoSuchElementException;
import com.google.common.base.Preconditions;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import java.util.Objects;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.datacomponent.DataComponentType;
import org.bukkit.map.MapCursor;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Frog;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.entity.Villager;
import org.bukkit.damage.DamageType;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.generator.structure.StructureType;
import org.bukkit.generator.structure.Structure;
import org.bukkit.potion.PotionType;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.MenuType;
import org.bukkit.loot.LootTables;
import org.bukkit.inventory.ItemType;
import org.bukkit.entity.EntityType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Cat;
import org.bukkit.boss.KeyedBossBar;
import org.bukkit.block.BlockType;
import org.bukkit.block.Biome;
import org.bukkit.block.banner.PatternType;
import org.bukkit.attribute.Attribute;
import org.bukkit.advancement.Advancement;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Registry<T extends Keyed> extends Iterable<T>
{
    @Deprecated(since = "1.21.4", forRemoval = true)
    public static final Registry<Advancement> ADVANCEMENT = new NotARegistry<Advancement>() {
        @Override
        public Advancement get(final NamespacedKey key) {
            return Bukkit.getAdvancement(key);
        }
        
        @Override
        public Iterator<Advancement> iterator() {
            return Bukkit.advancementIterator();
        }
    };
    @Deprecated(since = "1.21.3")
    public static final Registry<Art> ART = legacyRegistryFor(Art.class);
    public static final Registry<Attribute> ATTRIBUTE = registryFor(RegistryKey.ATTRIBUTE);
    @Deprecated(since = "1.21")
    public static final Registry<PatternType> BANNER_PATTERN = legacyRegistryFor(PatternType.class);
    @Deprecated(since = "1.21.3")
    public static final Registry<Biome> BIOME = legacyRegistryFor(Biome.class);
    public static final Registry<BlockType> BLOCK = registryFor(RegistryKey.BLOCK);
    @Deprecated(since = "1.21.4", forRemoval = true)
    public static final Registry<KeyedBossBar> BOSS_BARS = new NotARegistry<KeyedBossBar>() {
        @Override
        public KeyedBossBar get(final NamespacedKey key) {
            return Bukkit.getBossBar(key);
        }
        
        @Override
        public Iterator<KeyedBossBar> iterator() {
            return Bukkit.getBossBars();
        }
    };
    @Deprecated(since = "1.21.5")
    public static final Registry<Cat.Type> CAT_VARIANT = legacyRegistryFor(Cat.Type.class);
    @Deprecated(since = "1.21")
    public static final Registry<Enchantment> ENCHANTMENT = legacyRegistryFor(Enchantment.class);
    public static final Registry<EntityType> ENTITY_TYPE = registryFor(RegistryKey.ENTITY_TYPE);
    @Deprecated(since = "1.21.2")
    public static final Registry<MusicInstrument> INSTRUMENT = legacyRegistryFor(MusicInstrument.class);
    public static final Registry<ItemType> ITEM = registryFor(RegistryKey.ITEM);
    public static final Registry<LootTables> LOOT_TABLES = new SimpleRegistry<LootTables>(LootTables.class);
    public static final Registry<Material> MATERIAL = new SimpleRegistry<Material>(Material.class, mat -> !mat.isLegacy());
    @ApiStatus.Experimental
    public static final Registry<MenuType> MENU = registryFor(RegistryKey.MENU);
    public static final Registry<PotionEffectType> MOB_EFFECT = registryFor(RegistryKey.MOB_EFFECT);
    public static final Registry<Particle> PARTICLE_TYPE = registryFor(RegistryKey.PARTICLE_TYPE);
    public static final Registry<PotionType> POTION = registryFor(RegistryKey.POTION);
    public static final Registry<Statistic> STATISTIC = new SimpleRegistry<Statistic>(Statistic.class);
    @Deprecated(since = "1.20.6")
    public static final Registry<Structure> STRUCTURE = legacyRegistryFor(Structure.class);
    public static final Registry<StructureType> STRUCTURE_TYPE = registryFor(RegistryKey.STRUCTURE_TYPE);
    public static final Registry<Sound> SOUND_EVENT = registryFor(RegistryKey.SOUND_EVENT);
    @Deprecated(since = "1.20.6")
    public static final Registry<TrimMaterial> TRIM_MATERIAL = legacyRegistryFor(TrimMaterial.class);
    @Deprecated(since = "1.20.6")
    public static final Registry<TrimPattern> TRIM_PATTERN = legacyRegistryFor(TrimPattern.class);
    @Deprecated(since = "1.20.6")
    public static final Registry<DamageType> DAMAGE_TYPE = legacyRegistryFor(DamageType.class);
    @Deprecated(since = "1.21")
    public static final Registry<JukeboxSong> JUKEBOX_SONG = legacyRegistryFor(JukeboxSong.class);
    public static final Registry<Villager.Profession> VILLAGER_PROFESSION = registryFor(RegistryKey.VILLAGER_PROFESSION);
    public static final Registry<Villager.Type> VILLAGER_TYPE = registryFor(RegistryKey.VILLAGER_TYPE);
    public static final Registry<MemoryKey<?>> MEMORY_MODULE_TYPE = new NotARegistry<MemoryKey<?>>() {
        @Override
        public Iterator<MemoryKey<?>> iterator() {
            return MemoryKey.values().iterator();
        }
        
        @Override
        public int size() {
            return MemoryKey.values().size();
        }
        
        @Override
        public MemoryKey<?> get(final NamespacedKey key) {
            return MemoryKey.getByKey(key);
        }
    };
    public static final Registry<Fluid> FLUID = registryFor(RegistryKey.FLUID);
    @Deprecated(since = "1.21.5")
    public static final Registry<Frog.Variant> FROG_VARIANT = legacyRegistryFor(Frog.Variant.class);
    @Deprecated(since = "1.20.6")
    public static final Registry<Wolf.Variant> WOLF_VARIANT = legacyRegistryFor(Wolf.Variant.class);
    public static final Registry<MapCursor.Type> MAP_DECORATION_TYPE = registryFor(RegistryKey.MAP_DECORATION_TYPE);
    public static final Registry<GameEvent> GAME_EVENT = registryFor(RegistryKey.GAME_EVENT);
    public static final Registry<DataComponentType> DATA_COMPONENT_TYPE = registryFor(RegistryKey.DATA_COMPONENT_TYPE);
    public static final Registry<GameRule<?>> GAME_RULE = registryFor(RegistryKey.GAME_RULE);
    @ApiStatus.Obsolete(since = "1.21.4")
    public static final Registry<PotionEffectType> EFFECT = Registry.MOB_EFFECT;
    @ApiStatus.Obsolete(since = "1.21.4")
    public static final Registry<PotionEffectType> POTION_EFFECT_TYPE = Registry.EFFECT;
    @ApiStatus.Obsolete(since = "1.21.4")
    public static final Registry<Sound> SOUNDS = registryFor(RegistryKey.SOUND_EVENT);
    
    default <A extends Keyed> Registry<A> registryFor(final RegistryKey<A> registryKey) {
        return RegistryAccess.registryAccess().getRegistry(registryKey);
    }
    
    @Deprecated(forRemoval = true, since = "1.21.4")
    default <A extends Keyed> Registry<A> legacyRegistryFor(final Class<A> clazz) {
        return Objects.requireNonNull(RegistryAccess.registryAccess().getRegistry(clazz), () -> "No registry present for " + clazz.getSimpleName() + ". This is a bug.");
    }
    
    T get(final NamespacedKey p0);
    
    default T get(final Key key) {
        Keyed keyed;
        if (key instanceof final NamespacedKey nsKey) {
            keyed = this.get(nsKey);
        }
        else {
            keyed = this.get(new NamespacedKey(key.namespace(), key.value()));
        }
        return (T)keyed;
    }
    
    default T get(final TypedKey<T> typedKey) {
        Preconditions.checkArgument(typedKey != null, (Object)"typedKey cannot be null");
        return this.get(typedKey.key());
    }
    
    default T getOrThrow(final Key key) {
        Preconditions.checkArgument(key != null, (Object)"key cannot be null");
        final T value = this.get(key);
        if (value == null) {
            throw new NoSuchElementException("No value for " + String.valueOf(key) + " in " + String.valueOf(this));
        }
        return value;
    }
    
    default T getOrThrow(final TypedKey<T> key) {
        final T value = this.get(key);
        if (value == null) {
            throw new NoSuchElementException("No value for " + String.valueOf(key) + " in " + String.valueOf(this));
        }
        return value;
    }
    
    default NamespacedKey getKeyOrThrow(final T value) {
        final NamespacedKey key = this.getKey(value);
        if (key == null) {
            throw new NoSuchElementException(String.valueOf(value) + " has no key in " + String.valueOf(this));
        }
        return key;
    }
    
    NamespacedKey getKey(final T p0);
    
    boolean hasTag(final TagKey<T> p0);
    
    @ApiStatus.Experimental
    Tag<T> getTag(final TagKey<T> p0);
    
    @ApiStatus.Experimental
    default Collection<T> getTagValues(final TagKey<T> key) {
        final Tag<T> tag = this.getTag(key);
        return tag.resolve(this);
    }
    
    @ApiStatus.Experimental
    Collection<Tag<T>> getTags();
    
    default T getOrThrow(final NamespacedKey key) {
        return this.getOrThrow((Key)key);
    }
    
    Stream<T> stream();
    
    Stream<NamespacedKey> keyStream();
    
    @Deprecated(forRemoval = true)
    default T match(final String input) {
        Preconditions.checkArgument(input != null, (Object)"input must not be null");
        final String filtered = input.toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");
        final NamespacedKey namespacedKey = NamespacedKey.fromString(filtered);
        return (T)((namespacedKey != null) ? this.get(namespacedKey) : null);
    }
    
    int size();
    
    @ApiStatus.Internal
    public static class SimpleRegistry<T extends Enum<T> & Keyed> extends NotARegistry<T>
    {
        private final Class<T> type;
        private final Map<NamespacedKey, T> map;
        
        protected SimpleRegistry(final Class<T> type) {
            this((Class<Object>)type, Predicates.alwaysTrue());
        }
        
        protected SimpleRegistry(final Class<T> type, final Predicate<T> predicate) {
            final ImmutableMap.Builder<NamespacedKey, T> builder = ImmutableMap.builder();
            for (final T entry : type.getEnumConstants()) {
                if (predicate.test(entry)) {
                    builder.put(entry.getKey(), entry);
                }
            }
            this.map = builder.build();
            this.type = type;
        }
        
        @Override
        public T get(final NamespacedKey key) {
            return this.map.get(key);
        }
        
        @Override
        public int size() {
            return this.map.size();
        }
        
        @Override
        public Iterator<T> iterator() {
            return this.map.values().iterator();
        }
        
        @Override
        public Stream<NamespacedKey> keyStream() {
            return this.map.keySet().stream();
        }
        
        @Deprecated(since = "1.20.6", forRemoval = true)
        @ApiStatus.Internal
        public Class<T> getType() {
            return this.type;
        }
    }
    
    @ApiStatus.Internal
    public abstract static class NotARegistry<A extends Keyed> implements Registry<A>
    {
        @Override
        public Stream<A> stream() {
            return StreamSupport.stream(this.spliterator(), false);
        }
        
        @Override
        public Stream<NamespacedKey> keyStream() {
            return this.stream().map((Function<? super A, ? extends NamespacedKey>)this::getKey);
        }
        
        @Override
        public int size() {
            return Iterables.size(this);
        }
        
        @Override
        public NamespacedKey getKey(final A value) {
            return value.getKey();
        }
        
        @Override
        public boolean hasTag(final TagKey<A> key) {
            throw new UnsupportedOperationException("This is not a real registry and therefore cannot support tags");
        }
        
        @Override
        public Tag<A> getTag(final TagKey<A> key) {
            throw new UnsupportedOperationException("This is not a real registry and therefore cannot support tags");
        }
        
        @Override
        public Collection<Tag<A>> getTags() {
            throw new UnsupportedOperationException("This is not a real registry and therefore cannot support tags");
        }
    }
}
