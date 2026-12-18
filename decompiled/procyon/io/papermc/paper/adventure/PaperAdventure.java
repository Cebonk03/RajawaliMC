// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import net.kyori.adventure.util.Buildable;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.NbtOps;
import java.util.regex.Matcher;
import net.kyori.adventure.text.TranslationArgument;
import net.minecraft.locale.Language;
import java.util.function.Consumer;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.translation.Translator;
import net.minecraft.resources.RegistryOps;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import org.bukkit.craftbukkit.CraftRegistry;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.ChatFormatting;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.minecraft.nbt.CompoundTag;
import net.kyori.adventure.text.event.DataComponentValueConverterRegistry;
import net.minecraft.core.component.DataComponentType;
import java.util.HashMap;
import java.util.Collections;
import net.kyori.adventure.text.event.DataComponentValue;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.network.protocol.Packet;
import java.util.function.BiConsumer;
import net.minecraft.sounds.SoundSource;
import net.kyori.adventure.sound.Sound;
import net.minecraft.world.BossEvent;
import net.kyori.adventure.bossbar.BossBar;
import net.minecraft.commands.CommandSourceStack;
import java.io.IOException;
import net.minecraft.network.chat.ComponentUtils;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.entity.Entity;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import java.util.stream.StreamSupport;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.jetbrains.annotations.Contract;
import net.minecraft.network.chat.CommonComponents;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.kyori.adventure.key.Key;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.util.Codec;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.kyori.adventure.text.serializer.ansi.ANSIComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import java.util.Locale;
import io.netty.util.AttributeKey;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import java.util.regex.Pattern;

public final class PaperAdventure
{
    private static final Pattern LOCALIZATION_PATTERN;
    public static final ComponentFlattener FLATTENER;
    public static final AttributeKey<Locale> LOCALE_ATTRIBUTE;
    @Deprecated
    public static final PlainComponentSerializer PLAIN;
    public static final ANSIComponentSerializer ANSI_SERIALIZER;
    private static final TagParser<Tag> NBT_PARSER;
    public static final Codec<Tag, String, CommandSyntaxException, RuntimeException> NBT_CODEC;
    public static final ComponentSerializer<Component, Component, net.minecraft.network.chat.Component> WRAPPER_AWARE_SERIALIZER;
    private static final Map<Locale, com.mojang.serialization.Codec<Component>> LOCALIZED_CODECS;
    
    private PaperAdventure() {
    }
    
    public static Key asAdventure(final Identifier key) {
        return Key.key(key.getNamespace(), key.getPath());
    }
    
    public static Identifier asVanilla(final Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }
    
    public static <T> ResourceKey<T> asVanilla(final ResourceKey<? extends Registry<T>> registry, final Key key) {
        return ResourceKey.create(registry, asVanilla(key));
    }
    
    public static Key asAdventureKey(final ResourceKey<?> key) {
        return asAdventure(key.identifier());
    }
    
    @Nullable
    public static Identifier asVanillaNullable(final Key key) {
        if (key == null) {
            return null;
        }
        return asVanilla(key);
    }
    
    public static Holder<SoundEvent> resolveSound(final Key key) {
        final Identifier id = asVanilla(key);
        final Optional<Holder.Reference<SoundEvent>> vanilla = BuiltInRegistries.SOUND_EVENT.get(id);
        if (vanilla.isPresent()) {
            return vanilla.get();
        }
        return Holder.direct(SoundEvent.createVariableRangeEvent(id));
    }
    
    @NotNull
    public static Component asAdventure(final net.minecraft.network.chat.Component component) {
        return (component == null) ? Component.empty() : PaperAdventure.WRAPPER_AWARE_SERIALIZER.deserialize(component);
    }
    
    public static List<Component> asAdventure(final List<? extends net.minecraft.network.chat.Component> vanillas) {
        final List<Component> adventures = new ArrayList<Component>(vanillas.size());
        for (final net.minecraft.network.chat.Component vanilla : vanillas) {
            adventures.add(asAdventure(vanilla));
        }
        return adventures;
    }
    
    public static List<Component> asAdventure(final net.minecraft.network.chat.Component[] vanillas) {
        final List<Component> adventures = new ArrayList<Component>(vanillas.length);
        for (final net.minecraft.network.chat.Component vanilla : vanillas) {
            adventures.add(asAdventure(vanilla));
        }
        return adventures;
    }
    
    public static net.minecraft.network.chat.Component asVanillaNullToEmpty(@Nullable final Component component) {
        if (component == null) {
            return CommonComponents.EMPTY;
        }
        return asVanilla(component);
    }
    
    @Contract("null -> null; !null -> !null")
    public static net.minecraft.network.chat.Component asVanilla(@Nullable final Component component) {
        if (component == null) {
            return null;
        }
        return new AdventureComponent(component);
    }
    
    public static List<net.minecraft.network.chat.Component> asVanilla(final List<? extends Component> adventures) {
        final List<net.minecraft.network.chat.Component> vanillas = new ArrayList<net.minecraft.network.chat.Component>(adventures.size());
        for (final Component adventure : adventures) {
            vanillas.add(asVanilla(adventure));
        }
        return vanillas;
    }
    
    public static String asJsonString(final Component component, final Locale locale) {
        return (String)GsonComponentSerializer.gson().serialize(translated(component, locale));
    }
    
    public static boolean hasAnyTranslations() {
        return StreamSupport.stream(GlobalTranslator.translator().sources().spliterator(), false).anyMatch(t -> t.hasAnyTranslations().toBooleanOrElse(true));
    }
    
    public static com.mojang.serialization.Codec<Component> localizedCodec(@Nullable final Locale l) {
        if (l == null) {
            return AdventureCodecs.COMPONENT_CODEC;
        }
        return PaperAdventure.LOCALIZED_CODECS.computeIfAbsent(l, locale -> AdventureCodecs.COMPONENT_CODEC.xmap(component -> component, component -> translated(component, locale)));
    }
    
    public static String asPlain(final Component component, final Locale locale) {
        return PlainTextComponentSerializer.plainText().serialize(translated(component, locale));
    }
    
    private static Component translated(final Component component, final Locale locale) {
        return GlobalTranslator.render(component, (locale != null) ? locale : Locale.US);
    }
    
    public static Component resolveWithContext(@NotNull final Component component, @Nullable final CommandSender context, final Entity scoreboardSubject, final boolean bypassPermissions) throws IOException {
        final CommandSourceStack css = (context != null) ? VanillaCommandWrapper.getListener(context) : null;
        Boolean previous = null;
        if (css != null && bypassPermissions) {
            previous = css.bypassSelectorPermissions;
            css.bypassSelectorPermissions = true;
        }
        try {
            return asAdventure(ComponentUtils.updateForEntity(css, asVanilla(component), (scoreboardSubject == null) ? null : ((CraftEntity)scoreboardSubject).getHandle(), 0));
        }
        catch (final CommandSyntaxException e) {
            throw new IOException(e);
        }
        finally {
            if (css != null && previous != null) {
                css.bypassSelectorPermissions = previous;
            }
        }
    }
    
    public static BossEvent.BossBarColor asVanilla(final BossBar.Color color) {
        return switch (color) {
            default -> throw new MatchException(null, null);
            case PINK -> BossEvent.BossBarColor.PINK;
            case BLUE -> BossEvent.BossBarColor.BLUE;
            case RED -> BossEvent.BossBarColor.RED;
            case GREEN -> BossEvent.BossBarColor.GREEN;
            case YELLOW -> BossEvent.BossBarColor.YELLOW;
            case PURPLE -> BossEvent.BossBarColor.PURPLE;
            case WHITE -> BossEvent.BossBarColor.WHITE;
        };
    }
    
    public static BossBar.Color asAdventure(final BossEvent.BossBarColor color) {
        return switch (color) {
            default -> throw new MatchException(null, null);
            case PINK -> BossBar.Color.PINK;
            case BLUE -> BossBar.Color.BLUE;
            case RED -> BossBar.Color.RED;
            case GREEN -> BossBar.Color.GREEN;
            case YELLOW -> BossBar.Color.YELLOW;
            case PURPLE -> BossBar.Color.PURPLE;
            case WHITE -> BossBar.Color.WHITE;
        };
    }
    
    public static BossEvent.BossBarOverlay asVanilla(final BossBar.Overlay overlay) {
        return switch (overlay) {
            default -> throw new MatchException(null, null);
            case PROGRESS -> BossEvent.BossBarOverlay.PROGRESS;
            case NOTCHED_6 -> BossEvent.BossBarOverlay.NOTCHED_6;
            case NOTCHED_10 -> BossEvent.BossBarOverlay.NOTCHED_10;
            case NOTCHED_12 -> BossEvent.BossBarOverlay.NOTCHED_12;
            case NOTCHED_20 -> BossEvent.BossBarOverlay.NOTCHED_20;
        };
    }
    
    public static BossBar.Overlay asAdventure(final BossEvent.BossBarOverlay overlay) {
        return switch (overlay) {
            default -> throw new MatchException(null, null);
            case PROGRESS -> BossBar.Overlay.PROGRESS;
            case NOTCHED_6 -> BossBar.Overlay.NOTCHED_6;
            case NOTCHED_10 -> BossBar.Overlay.NOTCHED_10;
            case NOTCHED_12 -> BossBar.Overlay.NOTCHED_12;
            case NOTCHED_20 -> BossBar.Overlay.NOTCHED_20;
        };
    }
    
    public static void setFlag(final BossBar bar, final BossBar.Flag flag, final boolean value) {
        if (value) {
            bar.addFlag(flag);
        }
        else {
            bar.removeFlag(flag);
        }
    }
    
    public static SoundSource asVanilla(final Sound.Source source) {
        return switch (source) {
            default -> throw new MatchException(null, null);
            case MASTER -> SoundSource.MASTER;
            case MUSIC -> SoundSource.MUSIC;
            case RECORD -> SoundSource.RECORDS;
            case WEATHER -> SoundSource.WEATHER;
            case BLOCK -> SoundSource.BLOCKS;
            case HOSTILE -> SoundSource.HOSTILE;
            case NEUTRAL -> SoundSource.NEUTRAL;
            case PLAYER -> SoundSource.PLAYERS;
            case AMBIENT -> SoundSource.AMBIENT;
            case VOICE -> SoundSource.VOICE;
            case UI -> SoundSource.UI;
        };
    }
    
    @Nullable
    public static SoundSource asVanillaNullable(final Sound.Source source) {
        if (source == null) {
            return null;
        }
        return asVanilla(source);
    }
    
    public static Packet<?> asSoundPacket(final Sound sound, final double x, final double y, final double z, final long seed, @Nullable final BiConsumer<Packet<?>, Float> packetConsumer) {
        final Identifier name = asVanilla(sound.name());
        final Optional<SoundEvent> soundEvent = BuiltInRegistries.SOUND_EVENT.getOptional(name);
        final SoundSource source = asVanilla(sound.source());
        final Optional<SoundEvent> optional = soundEvent;
        final Registry<SoundEvent> sound_EVENT = BuiltInRegistries.SOUND_EVENT;
        Objects.requireNonNull(sound_EVENT);
        final Holder<SoundEvent> soundEventHolder = optional.map((Function<? super SoundEvent, ?>)sound_EVENT::wrapAsHolder).orElseGet(() -> Holder.direct(SoundEvent.createVariableRangeEvent(name)));
        final Packet<?> packet = new ClientboundSoundPacket(soundEventHolder, source, x, y, z, sound.volume(), sound.pitch(), seed);
        if (packetConsumer != null) {
            packetConsumer.accept(packet, soundEventHolder.value().getRange(sound.volume()));
        }
        return packet;
    }
    
    public static Packet<?> asSoundPacket(final Sound sound, final net.minecraft.world.entity.Entity emitter, final long seed, @Nullable final BiConsumer<Packet<?>, Float> packetConsumer) {
        final Identifier name = asVanilla(sound.name());
        final Optional<SoundEvent> soundEvent = BuiltInRegistries.SOUND_EVENT.getOptional(name);
        final SoundSource source = asVanilla(sound.source());
        final Optional<SoundEvent> optional = soundEvent;
        final Registry<SoundEvent> sound_EVENT = BuiltInRegistries.SOUND_EVENT;
        Objects.requireNonNull(sound_EVENT);
        final Holder<SoundEvent> soundEventHolder = optional.map((Function<? super SoundEvent, ?>)sound_EVENT::wrapAsHolder).orElseGet(() -> Holder.direct(SoundEvent.createVariableRangeEvent(name)));
        final Packet<?> packet = new ClientboundSoundEntityPacket(soundEventHolder, source, emitter, sound.volume(), sound.pitch(), seed);
        if (packetConsumer != null) {
            packetConsumer.accept(packet, soundEventHolder.value().getRange(sound.volume()));
        }
        return packet;
    }
    
    public static Map<Key, ? extends DataComponentValue> asAdventure(final DataComponentPatch patch) {
        if (patch.isEmpty()) {
            return Collections.emptyMap();
        }
        final Map<Key, DataComponentValue> map = new HashMap<Key, DataComponentValue>();
        for (final Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
            if (entry.getKey().isTransient()) {
                continue;
            }
            final String typeKey = Objects.requireNonNull(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(entry.getKey())).toString();
            if (entry.getValue().isEmpty()) {
                map.put(Key.key(typeKey), (DataComponentValue)DataComponentValue.removed());
            }
            else {
                map.put(Key.key(typeKey), new DataComponentValueImpl<Object>(entry.getKey().codec(), entry.getValue().get()));
            }
        }
        return map;
    }
    
    public static DataComponentPatch asVanilla(final Map<? extends Key, ? extends DataComponentValue> map) {
        if (map.isEmpty()) {
            return DataComponentPatch.EMPTY;
        }
        final DataComponentPatch.Builder builder = DataComponentPatch.builder();
        map.forEach((key, dataComponentValue) -> {
            final DataComponentType<?> type = Objects.requireNonNull(BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(asVanilla(key)));
            if (dataComponentValue instanceof DataComponentValue.Removed) {
                builder.remove(type);
                return;
            }
            else {
                final DataComponentValueImpl<?> converted = (DataComponentValueImpl<?>)DataComponentValueConverterRegistry.convert((Class)DataComponentValueImpl.class, key, dataComponentValue);
                builder.set(type, converted.value());
                return;
            }
        });
        return builder.build();
    }
    
    @Nullable
    public static BinaryTagHolder asBinaryTagHolder(@Nullable final CompoundTag tag) {
        if (tag == null) {
            return null;
        }
        return BinaryTagHolder.encode(tag, PaperAdventure.NBT_CODEC);
    }
    
    @NotNull
    public static TextColor asAdventure(final ChatFormatting formatting) {
        final Integer color = formatting.getColor();
        if (color == null) {
            throw new IllegalArgumentException("Not a valid color");
        }
        return TextColor.color(color);
    }
    
    @Nullable
    public static ChatFormatting asVanilla(final TextColor color) {
        return ChatFormatting.getByHexValue(color.value());
    }
    
    public static net.minecraft.network.chat.Style asVanilla(final Style style) {
        final RegistryOps<Object> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE);
        final Object encoded = AdventureCodecs.STYLE_MAP_CODEC.codec().encodeStart(ops, style).getOrThrow(IllegalStateException::new);
        return net.minecraft.network.chat.Style.Serializer.CODEC.parse(ops, encoded).getOrThrow(IllegalStateException::new);
    }
    
    public static Style asAdventure(final net.minecraft.network.chat.Style style) {
        final RegistryOps<Object> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE);
        final Object encoded = net.minecraft.network.chat.Style.Serializer.CODEC.encodeStart(ops, style).getOrThrow(IllegalStateException::new);
        return AdventureCodecs.STYLE_MAP_CODEC.codec().parse(ops, encoded).getOrThrow(IllegalStateException::new);
    }
    
    static {
        LOCALIZATION_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?s");
        FLATTENER = ((Buildable<R, ComponentFlattener.Builder>)ComponentFlattener.basic()).toBuilder().complexMapper(TranslatableComponent.class, (translatable, consumer) -> {
            final Language language = Language.getInstance();
            final String fallback = translatable.fallback();
            if (!language.has(translatable.key()) && (fallback == null || !language.has(fallback)) && GlobalTranslator.translator().canTranslate(translatable.key(), Locale.US)) {
                consumer.accept(GlobalTranslator.render(translatable, Locale.US));
                return;
            }
            else {
                final String translated = Language.getInstance().getOrDefault(translatable.key(), (fallback != null) ? fallback : translatable.key());
                final Matcher matcher = PaperAdventure.LOCALIZATION_PATTERN.matcher(translated);
                final List<TranslationArgument> args = translatable.arguments();
                int argPosition = 0;
                int lastIdx = 0;
                while (matcher.find()) {
                    if (lastIdx < matcher.start()) {
                        consumer.accept(Component.text(translated.substring(lastIdx, matcher.start())));
                    }
                    lastIdx = matcher.end();
                    final String argIdx = matcher.group(1);
                    if (argIdx != null) {
                        try {
                            final int idx = Integer.parseInt(argIdx) - 1;
                            if (idx < args.size()) {
                                consumer.accept(((TranslationArgument)args.get(idx)).asComponent());
                            }
                            else {
                                continue;
                            }
                        }
                        catch (final NumberFormatException ex) {}
                    }
                    else {
                        final int idx2 = argPosition++;
                        if (idx2 < args.size()) {
                            consumer.accept(((TranslationArgument)args.get(idx2)).asComponent());
                        }
                        else {
                            continue;
                        }
                    }
                }
                if (lastIdx < translated.length()) {
                    consumer.accept(Component.text(translated.substring(lastIdx)));
                }
                return;
            }
        }).build();
        LOCALE_ATTRIBUTE = AttributeKey.valueOf("adventure:locale");
        PLAIN = PlainComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).build();
        ANSI_SERIALIZER = ANSIComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).build();
        NBT_PARSER = TagParser.create((DynamicOps<Tag>)NbtOps.INSTANCE);
        NBT_CODEC = new Codec<Tag, String, CommandSyntaxException, RuntimeException>() {
            @NotNull
            @Override
            public Tag decode(@NotNull final String encoded) throws CommandSyntaxException {
                return PaperAdventure.NBT_PARSER.parseFully(encoded);
            }
            
            @NotNull
            @Override
            public String encode(@NotNull final Tag decoded) {
                return decoded.toString();
            }
        };
        WRAPPER_AWARE_SERIALIZER = new WrapperAwareSerializer(() -> CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE));
        LOCALIZED_CODECS = new ConcurrentHashMap<Locale, com.mojang.serialization.Codec<Component>>();
    }
    
    record DataComponentValueImpl<T>(com.mojang.serialization.Codec<T> codec, T value) implements DataComponentValue.TagSerializable {
        @NotNull
        @Override
        public BinaryTagHolder asBinaryTag() {
            return BinaryTagHolder.encode((Object)this.codec.encodeStart((DynamicOps<T>)CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), this.value).getOrThrow(IllegalArgumentException::new), (Codec<? super Object, String, ?, RuntimeException>)PaperAdventure.NBT_CODEC);
        }
    }
}
