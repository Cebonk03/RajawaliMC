package io.papermc.paper.adventure;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JavaOps;
import io.netty.util.AttributeKey;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar$Color;
import net.kyori.adventure.bossbar.BossBar$Overlay;
import net.kyori.adventure.bossbar.BossBar.Flag;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.sound.Sound.Source;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgument;
import net.kyori.adventure.text.event.DataComponentValue;
import net.kyori.adventure.text.event.DataComponentValueConverterRegistry;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.kyori.adventure.text.serializer.ansi.ANSIComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.translation.GlobalTranslator;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PaperAdventure {
   private static final Pattern LOCALIZATION_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?s");
   public static final ComponentFlattener FLATTENER = ComponentFlattener.basic()
      .toBuilder()
      .complexMapper(
         TranslatableComponent.class,
         (translatable, consumer) -> {
            Language language = Language.getInstance();
            String fallback = translatable.fallback();
            if (!language.has(translatable.key())
               && (fallback == null || !language.has(fallback))
               && GlobalTranslator.translator().canTranslate(translatable.key(), Locale.US)) {
               consumer.accept(GlobalTranslator.render(translatable, Locale.US));
            } else {
               String translated = Language.getInstance().getOrDefault(translatable.key(), fallback != null ? fallback : translatable.key());
               Matcher matcher = LOCALIZATION_PATTERN.matcher(translated);
               List<TranslationArgument> args = translatable.arguments();
               int argPosition = 0;
               int lastIdx = 0;

               while (matcher.find()) {
                  if (lastIdx < matcher.start()) {
                     consumer.accept(net.kyori.adventure.text.Component.text(translated.substring(lastIdx, matcher.start())));
                  }

                  lastIdx = matcher.end();
                  String argIdx = matcher.group(1);
                  if (argIdx != null) {
                     try {
                        int idx = Integer.parseInt(argIdx) - 1;
                        if (idx < args.size()) {
                           consumer.accept(args.get(idx).asComponent());
                        }
                     } catch (NumberFormatException var11) {
                     }
                  } else {
                     int idx = argPosition++;
                     if (idx < args.size()) {
                        consumer.accept(args.get(idx).asComponent());
                     }
                  }
               }

               if (lastIdx < translated.length()) {
                  consumer.accept(net.kyori.adventure.text.Component.text(translated.substring(lastIdx)));
               }
            }
         }
      )
      .build();
   public static final AttributeKey<Locale> LOCALE_ATTRIBUTE = AttributeKey.valueOf("adventure:locale");
   @Deprecated
   public static final PlainComponentSerializer PLAIN = PlainComponentSerializer.builder().flattener(FLATTENER).build();
   public static final ANSIComponentSerializer ANSI_SERIALIZER = ANSIComponentSerializer.builder().flattener(FLATTENER).build();
   private static final TagParser<Tag> NBT_PARSER = TagParser.create(NbtOps.INSTANCE);
   public static final net.kyori.adventure.util.Codec<Tag, String, CommandSyntaxException, RuntimeException> NBT_CODEC = new net.kyori.adventure.util.Codec<Tag, String, CommandSyntaxException, RuntimeException>() {
      @NotNull
      public Tag decode(@NotNull String encoded) throws CommandSyntaxException {
         return PaperAdventure.NBT_PARSER.parseFully(encoded);
      }

      @NotNull
      public String encode(@NotNull Tag decoded) {
         return decoded.toString();
      }
   };
   public static final ComponentSerializer<net.kyori.adventure.text.Component, net.kyori.adventure.text.Component, Component> WRAPPER_AWARE_SERIALIZER = new WrapperAwareSerializer(
      () -> CraftRegistry.getMinecraftRegistry().createSerializationContext(JavaOps.INSTANCE)
   );
   private static final Map<Locale, Codec<net.kyori.adventure.text.Component>> LOCALIZED_CODECS = new ConcurrentHashMap<>();

   private PaperAdventure() {
   }

   public static Key asAdventure(Identifier key) {
      return Key.key(key.getNamespace(), key.getPath());
   }

   public static Identifier asVanilla(Key key) {
      return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
   }

   public static <T> ResourceKey<T> asVanilla(ResourceKey<? extends Registry<T>> registry, Key key) {
      return ResourceKey.create(registry, asVanilla(key));
   }

   public static Key asAdventureKey(ResourceKey<?> key) {
      return asAdventure(key.identifier());
   }

   @Nullable
   public static Identifier asVanillaNullable(Key key) {
      return key == null ? null : asVanilla(key);
   }

   public static Holder<SoundEvent> resolveSound(Key key) {
      Identifier id = asVanilla(key);
      Optional<Holder.Reference<SoundEvent>> vanilla = BuiltInRegistries.SOUND_EVENT.get(id);
      return vanilla.isPresent() ? vanilla.get() : Holder.direct(SoundEvent.createVariableRangeEvent(id));
   }

   @NotNull
   public static Component asAdventure(@Nullable Component component) {
      return component == null ? net.kyori.adventure.text.Component.empty() : WRAPPER_AWARE_SERIALIZER.deserialize(component);
   }

   public static List<net.kyori.adventure.text.Component> asAdventure(List<? extends Component> vanillas) {
      List<net.kyori.adventure.text.Component> adventures = new ArrayList<>(vanillas.size());

      for (Component vanilla : vanillas) {
         adventures.add(asAdventure(vanilla));
      }

      return adventures;
   }

   public static List<net.kyori.adventure.text.Component> asAdventure(Component[] vanillas) {
      List<net.kyori.adventure.text.Component> adventures = new ArrayList<>(vanillas.length);

      for (Component vanilla : vanillas) {
         adventures.add(asAdventure(vanilla));
      }

      return adventures;
   }

   public static @NotNull Component asVanillaNullToEmpty(@Nullable Component component) {
      return component == null ? CommonComponents.EMPTY : asVanilla(component);
   }

   @Contract("null -> null; !null -> !null")
   public static Component asVanilla(@Nullable Component component) {
      return component == null ? null : new AdventureComponent(component);
   }

   public static List<Component> asVanilla(List<? extends net.kyori.adventure.text.Component> adventures) {
      List<Component> vanillas = new ArrayList<>(adventures.size());

      for (net.kyori.adventure.text.Component adventure : adventures) {
         vanillas.add(asVanilla(adventure));
      }

      return vanillas;
   }

   public static String asJsonString(net.kyori.adventure.text.Component component, Locale locale) {
      return GsonComponentSerializer.gson().serialize(translated(component, locale));
   }

   public static boolean hasAnyTranslations() {
      return StreamSupport.stream(GlobalTranslator.translator().sources().spliterator(), false).anyMatch(t -> t.hasAnyTranslations().toBooleanOrElse(true));
   }

   public static Codec<net.kyori.adventure.text.Component> localizedCodec(@Nullable Locale l) {
      return l == null
         ? AdventureCodecs.COMPONENT_CODEC
         : LOCALIZED_CODECS.computeIfAbsent(
            l,
            locale -> AdventureCodecs.COMPONENT_CODEC
               .xmap(component -> (net.kyori.adventure.text.Component)component, component -> translated(component, locale))
         );
   }

   public static String asPlain(net.kyori.adventure.text.Component component, Locale locale) {
      return PlainTextComponentSerializer.plainText().serialize(translated(component, locale));
   }

   private static net.kyori.adventure.text.Component translated(net.kyori.adventure.text.Component component, Locale locale) {
      return GlobalTranslator.render(component, locale != null ? locale : Locale.US);
   }

   public static net.kyori.adventure.text.Component resolveWithContext(
      @NotNull Component component, @Nullable CommandSender context, @Nullable Entity scoreboardSubject, boolean bypassPermissions
   ) throws IOException {
      CommandSourceStack css = context != null ? VanillaCommandWrapper.getListener(context) : null;
      Boolean previous = null;
      if (css != null && bypassPermissions) {
         previous = css.bypassSelectorPermissions;
         css.bypassSelectorPermissions = true;
      }

      try {
         return asAdventure(
            ComponentUtils.updateForEntity(css, asVanilla(component), scoreboardSubject == null ? null : ((CraftEntity)scoreboardSubject).getHandle(), 0)
         );
      } catch (CommandSyntaxException e) {
         throw new IOException(e);
      } finally {
         if (css != null && previous != null) {
            css.bypassSelectorPermissions = previous;
         }
      }
   }

   public static BossEvent.BossBarColor asVanilla(BossBar$Color color) {
      return switch (color) {
         case PINK -> BossEvent.BossBarColor.PINK;
         case BLUE -> BossEvent.BossBarColor.BLUE;
         case RED -> BossEvent.BossBarColor.RED;
         case GREEN -> BossEvent.BossBarColor.GREEN;
         case YELLOW -> BossEvent.BossBarColor.YELLOW;
         case PURPLE -> BossEvent.BossBarColor.PURPLE;
         case WHITE -> BossEvent.BossBarColor.WHITE;
      };
   }

   public static BossBar$Color asAdventure(BossEvent.BossBarColor color) {
      return switch (color) {
         case PINK -> BossBar$Color.PINK;
         case BLUE -> BossBar$Color.BLUE;
         case RED -> BossBar$Color.RED;
         case GREEN -> BossBar$Color.GREEN;
         case YELLOW -> BossBar$Color.YELLOW;
         case PURPLE -> BossBar$Color.PURPLE;
         case WHITE -> BossBar$Color.WHITE;
      };
   }

   public static BossEvent.BossBarOverlay asVanilla(BossBar$Overlay overlay) {
      return switch (overlay) {
         case PROGRESS -> BossEvent.BossBarOverlay.PROGRESS;
         case NOTCHED_6 -> BossEvent.BossBarOverlay.NOTCHED_6;
         case NOTCHED_10 -> BossEvent.BossBarOverlay.NOTCHED_10;
         case NOTCHED_12 -> BossEvent.BossBarOverlay.NOTCHED_12;
         case NOTCHED_20 -> BossEvent.BossBarOverlay.NOTCHED_20;
      };
   }

   public static BossBar$Overlay asAdventure(BossEvent.BossBarOverlay overlay) {
      return switch (overlay) {
         case PROGRESS -> BossBar$Overlay.PROGRESS;
         case NOTCHED_6 -> BossBar$Overlay.NOTCHED_6;
         case NOTCHED_10 -> BossBar$Overlay.NOTCHED_10;
         case NOTCHED_12 -> BossBar$Overlay.NOTCHED_12;
         case NOTCHED_20 -> BossBar$Overlay.NOTCHED_20;
      };
   }

   public static void setFlag(BossBar bar, Flag flag, boolean value) {
      if (value) {
         bar.addFlag(flag);
      } else {
         bar.removeFlag(flag);
      }
   }

   public static SoundSource asVanilla(Source source) {
      return switch (source) {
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
   public static SoundSource asVanillaNullable(@Nullable Sound.Sound source) {
      return source == null ? null : asVanilla(source);
   }

   public static Packet<?> asSoundPacket(Sound sound, double x, double y, double z, long seed, @Nullable BiConsumer<Packet<?>, Float> packetConsumer) {
      Identifier name = asVanilla(sound.name());
      Optional<SoundEvent> soundEvent = BuiltInRegistries.SOUND_EVENT.getOptional(name);
      SoundSource source = asVanilla(sound.source());
      Holder<SoundEvent> soundEventHolder = soundEvent.map(BuiltInRegistries.SOUND_EVENT::wrapAsHolder)
         .orElseGet(() -> Holder.direct(SoundEvent.createVariableRangeEvent(name)));
      Packet<?> packet = new ClientboundSoundPacket(soundEventHolder, source, x, y, z, sound.volume(), sound.pitch(), seed);
      if (packetConsumer != null) {
         packetConsumer.accept(packet, soundEventHolder.value().getRange(sound.volume()));
      }

      return packet;
   }

   public static Packet<?> asSoundPacket(
      Sound sound, net.minecraft.world.entity.Entity emitter, long seed, @Nullable BiConsumer<Packet<?>, Float> packetConsumer
   ) {
      Identifier name = asVanilla(sound.name());
      Optional<SoundEvent> soundEvent = BuiltInRegistries.SOUND_EVENT.getOptional(name);
      SoundSource source = asVanilla(sound.source());
      Holder<SoundEvent> soundEventHolder = soundEvent.map(BuiltInRegistries.SOUND_EVENT::wrapAsHolder)
         .orElseGet(() -> Holder.direct(SoundEvent.createVariableRangeEvent(name)));
      Packet<?> packet = new ClientboundSoundEntityPacket(soundEventHolder, source, emitter, sound.volume(), sound.pitch(), seed);
      if (packetConsumer != null) {
         packetConsumer.accept(packet, soundEventHolder.value().getRange(sound.volume()));
      }

      return packet;
   }

   public static Map<Key, ? extends DataComponentValue> asAdventure(DataComponentPatch patch) {
      if (patch.isEmpty()) {
         return Collections.emptyMap();
      }

      Map<Key, DataComponentValue> map = new HashMap<>();

      for (Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
         if (!entry.getKey().isTransient()) {
            String typeKey = Objects.requireNonNull(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(entry.getKey())).toString();
            if (entry.getValue().isEmpty()) {
               map.put(Key.key(typeKey), DataComponentValue.removed());
            } else {
               map.put(Key.key(typeKey), new PaperAdventure.DataComponentValueImpl<>(entry.getKey().codec(), entry.getValue().get()));
            }
         }
      }

      return map;
   }

   public static DataComponentPatch asVanilla(Map<? extends Key, ? extends DataComponentValue> map) {
      if (map.isEmpty()) {
         return DataComponentPatch.EMPTY;
      }

      DataComponentPatch.Builder builder = DataComponentPatch.builder();
      map.forEach(
         (key, dataComponentValue) -> {
            DataComponentType<?> type = Objects.requireNonNull(BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(asVanilla(key)));
            if (dataComponentValue instanceof DataComponentValue.Removed) {
               builder.remove(type);
            } else {
               PaperAdventure.DataComponentValueImpl<?> converted = DataComponentValueConverterRegistry.convert(
                  PaperAdventure.DataComponentValueImpl.class, key, dataComponentValue
               );
               builder.set(type, converted.value());
            }
         }
      );
      return builder.build();
   }

   @Nullable
   public static BinaryTagHolder asBinaryTagHolder(@Nullable CompoundTag tag) {
      return tag == null ? null : BinaryTagHolder.encode(tag, NBT_CODEC);
   }

   @NotNull
   public static TextColor asAdventure(ChatFormatting formatting) {
      Integer color = formatting.getColor();
      if (color == null) {
         throw new IllegalArgumentException("Not a valid color");
      } else {
         return TextColor.color(color);
      }
   }

   @Nullable
   public static ChatFormatting asVanilla(TextColor color) {
      return ChatFormatting.getByHexValue(color.value());
   }

   public static Style asVanilla(net.kyori.adventure.text.format.Style style) {
      RegistryOps<Object> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext(JavaOps.INSTANCE);
      Object encoded = AdventureCodecs.STYLE_MAP_CODEC.codec().encodeStart(ops, style).getOrThrow(IllegalStateException::new);
      return Style.Serializer.CODEC.parse(ops, encoded).getOrThrow(IllegalStateException::new);
   }

   public static net.kyori.adventure.text.format.Style asAdventure(Style style) {
      RegistryOps<Object> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext(JavaOps.INSTANCE);
      Object encoded = Style.Serializer.CODEC.encodeStart(ops, style).getOrThrow(IllegalStateException::new);
      return AdventureCodecs.STYLE_MAP_CODEC.codec().parse(ops, encoded).getOrThrow(IllegalStateException::new);
   }

   public record DataComponentValueImpl<T>(Codec<T> codec, T value) implements DataComponentValue.TagSerializable {
      @NotNull
      @Override
      public BinaryTagHolder asBinaryTag() {
         return BinaryTagHolder.encode(
            this.codec
               .encodeStart(CraftRegistry.getMinecraftRegistry().createSerializationContext(NbtOps.INSTANCE), this.value)
               .getOrThrow(IllegalArgumentException::new),
            PaperAdventure.NBT_CODEC
         );
      }
   }
}
