package io.papermc.paper.adventure;

import com.google.common.collect.ImmutableListMultimap;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.PaperDialogCodecs;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.BlockNBTComponent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.EntityNBTComponent;
import net.kyori.adventure.text.KeybindComponent;
import net.kyori.adventure.text.NBTComponent;
import net.kyori.adventure.text.NBTComponentBuilder;
import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.ScoreComponent;
import net.kyori.adventure.text.SelectorComponent;
import net.kyori.adventure.text.StorageNBTComponent;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgument;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.DataComponentValue;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.StyleGetter;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import net.kyori.adventure.text.object.SpriteObjectContents;
import net.kyori.adventure.util.Index;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class AdventureCodecs {
   public static final Codec<BinaryTagHolder> BINARY_TAG_HOLDER_CODEC = ExtraCodecs.NBT
      .flatComapMap(tag -> BinaryTagHolder.encode(tag, PaperAdventure.NBT_CODEC), api -> {
         try {
            Tag tag = api.get(PaperAdventure.NBT_CODEC);
            return DataResult.success(tag);
         } catch (CommandSyntaxException e) {
            return DataResult.error(e::getMessage);
         }
      });
   public static final Codec<Component> COMPONENT_CODEC = Codec.recursive("adventure Component", AdventureCodecs::createCodec);
   public static final StreamCodec<RegistryFriendlyByteBuf, Component> STREAM_COMPONENT_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(COMPONENT_CODEC);
   static final Codec<ShadowColor> SHADOW_COLOR_CODEC = ExtraCodecs.ARGB_COLOR_CODEC.xmap(ShadowColor::shadowColor, ShadowColor::value);
   static final Codec<TextColor> TEXT_COLOR_CODEC = Codec.STRING.comapFlatMap(s -> {
      if (s.startsWith("#")) {
         TextColor value = TextColor.fromHexString(s);
         return value != null ? DataResult.success(value) : DataResult.error(() -> "Cannot convert " + s + " to adventure TextColor");
      } else {
         NamedTextColor value = NamedTextColor.NAMES.value(s);
         return value != null ? DataResult.success(value) : DataResult.error(() -> "Cannot convert " + s + " to adventure NamedTextColor");
      }
   }, textColor -> textColor instanceof NamedTextColor named ? NamedTextColor.NAMES.keyOrThrow(named) : textColor.asHexString());
   public static final Codec<Key> KEY_CODEC = Codec.STRING
      .comapFlatMap(s -> Key.parseable(s) ? DataResult.success(Key.key(s)) : DataResult.error(() -> "Cannot convert " + s + " to adventure Key"), Key::asString);
   static final Function<ClickEvent, String> TEXT_PAYLOAD_EXTRACTOR = a -> ((ClickEvent.Payload.Text)a.payload()).value();
   static final MapCodec<ClickEvent> OPEN_URL_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ExtraCodecs.UNTRUSTED_URI.fieldOf("url").forGetter(a -> {
         String url = ((ClickEvent.Payload.Text)a.payload()).value();
         return URI.create(!url.contains("://") ? "https://" + url : url);
      })).apply(instance, url -> ClickEvent.openUrl(url.toString()))
   );
   static final MapCodec<ClickEvent> OPEN_FILE_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.STRING.fieldOf("path").forGetter(TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::openFile)
   );
   static final MapCodec<ClickEvent> RUN_COMMAND_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ExtraCodecs.CHAT_STRING.fieldOf("command").forGetter(TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::runCommand)
   );
   static final MapCodec<ClickEvent> SUGGEST_COMMAND_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ExtraCodecs.CHAT_STRING.fieldOf("command").forGetter(TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::suggestCommand)
   );
   static final MapCodec<ClickEvent> CHANGE_PAGE_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ExtraCodecs.POSITIVE_INT.fieldOf("page").forGetter(a -> ((ClickEvent.Payload.Int)a.payload()).integer()))
         .apply(instance, ClickEvent::changePage)
   );
   static final MapCodec<ClickEvent> COPY_TO_CLIPBOARD_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.STRING.fieldOf("value").forGetter(TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::copyToClipboard)
   );
   static final MapCodec<ClickEvent> SHOW_DIALOG_CODEC = MapCodec.recursive(
      "show_dialog",
      ignored -> RecordCodecBuilder.mapCodec(
         instance -> instance.group(PaperDialogCodecs.DIALOG_CODEC.fieldOf("dialog").forGetter(a -> (Dialog)((ClickEvent.Payload.Dialog)a.payload()).dialog()))
            .apply(instance, ClickEvent::showDialog)
      )
   );
   static final MapCodec<ClickEvent> CUSTOM_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            KEY_CODEC.fieldOf("id").forGetter(a -> ((ClickEvent.Payload.Custom)a.payload()).key()),
            BINARY_TAG_HOLDER_CODEC.fieldOf("payload").forGetter(a -> ((ClickEvent.Payload.Custom)a.payload()).nbt())
         )
         .apply(instance, ClickEvent::custom)
   );
   static final AdventureCodecs.ClickEventType OPEN_URL_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(OPEN_URL_CODEC, "open_url");
   static final AdventureCodecs.ClickEventType OPEN_FILE_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(OPEN_FILE_CODEC, "open_file");
   static final AdventureCodecs.ClickEventType RUN_COMMAND_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(RUN_COMMAND_CODEC, "run_command");
   static final AdventureCodecs.ClickEventType SUGGEST_COMMAND_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(SUGGEST_COMMAND_CODEC, "suggest_command");
   static final AdventureCodecs.ClickEventType CHANGE_PAGE_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(CHANGE_PAGE_CODEC, "change_page");
   static final AdventureCodecs.ClickEventType COPY_TO_CLIPBOARD_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(
      COPY_TO_CLIPBOARD_CODEC, "copy_to_clipboard"
   );
   static final AdventureCodecs.ClickEventType SHOW_DIALOG_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(SHOW_DIALOG_CODEC, "show_dialog");
   static final AdventureCodecs.ClickEventType CUSTOM_CLICK_EVENT_TYPE = new AdventureCodecs.ClickEventType(CUSTOM_CODEC, "custom");
   public static final Supplier<AdventureCodecs.ClickEventType[]> CLICK_EVENT_TYPES = () -> new AdventureCodecs.ClickEventType[]{
      OPEN_URL_CLICK_EVENT_TYPE,
      OPEN_FILE_CLICK_EVENT_TYPE,
      RUN_COMMAND_CLICK_EVENT_TYPE,
      SUGGEST_COMMAND_CLICK_EVENT_TYPE,
      CHANGE_PAGE_CLICK_EVENT_TYPE,
      COPY_TO_CLIPBOARD_CLICK_EVENT_TYPE,
      SHOW_DIALOG_CLICK_EVENT_TYPE,
      CUSTOM_CLICK_EVENT_TYPE
   };
   static final Codec<AdventureCodecs.ClickEventType> CLICK_EVENT_TYPE_CODEC = StringRepresentable.fromValues(CLICK_EVENT_TYPES);
   public static final Function<ClickEvent, AdventureCodecs.ClickEventType> GET_CLICK_EVENT_TYPE = he -> {
      return switch (he.action()) {
         case OPEN_URL -> OPEN_URL_CLICK_EVENT_TYPE;
         case OPEN_FILE -> OPEN_FILE_CLICK_EVENT_TYPE;
         case RUN_COMMAND -> RUN_COMMAND_CLICK_EVENT_TYPE;
         case SUGGEST_COMMAND -> SUGGEST_COMMAND_CLICK_EVENT_TYPE;
         case CHANGE_PAGE -> CHANGE_PAGE_CLICK_EVENT_TYPE;
         case COPY_TO_CLIPBOARD -> COPY_TO_CLIPBOARD_CLICK_EVENT_TYPE;
         case SHOW_DIALOG -> SHOW_DIALOG_CLICK_EVENT_TYPE;
         case CUSTOM -> CUSTOM_CLICK_EVENT_TYPE;
      };
   };
   static final Codec<ClickEvent> CLICK_EVENT_CODEC = CLICK_EVENT_TYPE_CODEC.dispatch("action", GET_CLICK_EVENT_TYPE, AdventureCodecs.ClickEventType::codec);
   static final MapCodec<HoverEvent<Component>> SHOW_TEXT_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(COMPONENT_CODEC.fieldOf("value").forGetter(HoverEvent::value)).apply(instance, HoverEvent::showText)
   );
   static final MapCodec<HoverEvent<HoverEvent.ShowEntity>> SHOW_ENTITY_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            KEY_CODEC.fieldOf("id").forGetter(a -> a.value().type()),
            UUIDUtil.LENIENT_CODEC.fieldOf("uuid").forGetter(a -> a.value().id()),
            COMPONENT_CODEC.lenientOptionalFieldOf("name").forGetter(a -> Optional.ofNullable(a.value().name()))
         )
         .apply(instance, (key, uuid, component) -> HoverEvent.showEntity(key, uuid, component.orElse(null)))
   );
   public static final MapCodec<HoverEvent<HoverEvent.ShowItem>> SHOW_ITEM_CODEC = net.minecraft.network.chat.HoverEvent.ShowItem.CODEC.xmap(internal -> {
      String typeKey = internal.item().getItemHolder().unwrapKey().orElseThrow().identifier().toString();
      return HoverEvent.showItem(Key.key(typeKey), internal.item().getCount(), PaperAdventure.asAdventure(internal.item().getComponentsPatch()));
   }, adventure -> {
      Item itemType = BuiltInRegistries.ITEM.getValue(PaperAdventure.asVanilla(adventure.value().item()));
      Map<Key, DataComponentValue> dataComponentsMap = adventure.value().dataComponents();
      ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.wrapAsHolder(itemType), adventure.value().count(), PaperAdventure.asVanilla(dataComponentsMap));
      return new net.minecraft.network.chat.HoverEvent.ShowItem(stack);
   });
   static final AdventureCodecs.HoverEventType<HoverEvent.ShowEntity> SHOW_ENTITY_HOVER_EVENT_TYPE = new AdventureCodecs.HoverEventType<>(
      SHOW_ENTITY_CODEC, "show_entity"
   );
   static final AdventureCodecs.HoverEventType<HoverEvent.ShowItem> SHOW_ITEM_HOVER_EVENT_TYPE = new AdventureCodecs.HoverEventType<>(
      SHOW_ITEM_CODEC, "show_item"
   );
   static final AdventureCodecs.HoverEventType<Component> SHOW_TEXT_HOVER_EVENT_TYPE = new AdventureCodecs.HoverEventType<>(SHOW_TEXT_CODEC, "show_text");
   static final Codec<AdventureCodecs.HoverEventType<?>> HOVER_EVENT_TYPE_CODEC = StringRepresentable.fromValues(
      () -> new AdventureCodecs.HoverEventType[]{SHOW_ENTITY_HOVER_EVENT_TYPE, SHOW_ITEM_HOVER_EVENT_TYPE, SHOW_TEXT_HOVER_EVENT_TYPE}
   );
   private static final Function<HoverEvent<?>, AdventureCodecs.HoverEventType<?>> GET_HOVER_EVENT_TYPE = he -> {
      if (he.action() == HoverEvent.Action.SHOW_ENTITY) {
         return SHOW_ENTITY_HOVER_EVENT_TYPE;
      } else if (he.action() == HoverEvent.Action.SHOW_ITEM) {
         return SHOW_ITEM_HOVER_EVENT_TYPE;
      } else if (he.action() == HoverEvent.Action.SHOW_TEXT) {
         return SHOW_TEXT_HOVER_EVENT_TYPE;
      } else {
         throw new IllegalStateException();
      }
   };
   static final Codec<HoverEvent<?>> HOVER_EVENT_CODEC = HOVER_EVENT_TYPE_CODEC.dispatch("action", GET_HOVER_EVENT_TYPE, AdventureCodecs.HoverEventType::codec);
   public static final MapCodec<Style> STYLE_MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            TEXT_COLOR_CODEC.optionalFieldOf("color").forGetter(nullableGetter(Style::color)),
            SHADOW_COLOR_CODEC.optionalFieldOf("shadow_color").forGetter(nullableGetter(StyleGetter::shadowColor)),
            Codec.BOOL.optionalFieldOf("bold").forGetter(decorationGetter(TextDecoration.BOLD)),
            Codec.BOOL.optionalFieldOf("italic").forGetter(decorationGetter(TextDecoration.ITALIC)),
            Codec.BOOL.optionalFieldOf("underlined").forGetter(decorationGetter(TextDecoration.UNDERLINED)),
            Codec.BOOL.optionalFieldOf("strikethrough").forGetter(decorationGetter(TextDecoration.STRIKETHROUGH)),
            Codec.BOOL.optionalFieldOf("obfuscated").forGetter(decorationGetter(TextDecoration.OBFUSCATED)),
            CLICK_EVENT_CODEC.optionalFieldOf("click_event").forGetter(nullableGetter(Style::clickEvent)),
            HOVER_EVENT_CODEC.optionalFieldOf("hover_event").forGetter(nullableGetter(Style::hoverEvent)),
            Codec.STRING.optionalFieldOf("insertion").forGetter(nullableGetter(Style::insertion)),
            KEY_CODEC.optionalFieldOf("font").forGetter(nullableGetter(Style::font))
         )
         .apply(
            instance,
            (textColor, shadowColor, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font) -> Style.style(builder -> {
               textColor.ifPresent(builder::color);
               shadowColor.ifPresent(builder::shadowColor);
               bold.ifPresent(styleBooleanConsumer(builder, TextDecoration.BOLD));
               italic.ifPresent(styleBooleanConsumer(builder, TextDecoration.ITALIC));
               underlined.ifPresent(styleBooleanConsumer(builder, TextDecoration.UNDERLINED));
               strikethrough.ifPresent(styleBooleanConsumer(builder, TextDecoration.STRIKETHROUGH));
               obfuscated.ifPresent(styleBooleanConsumer(builder, TextDecoration.OBFUSCATED));
               clickEvent.ifPresent(builder::clickEvent);
               hoverEvent.ifPresent(builder::hoverEvent);
               insertion.ifPresent(builder::insertion);
               font.ifPresent(builder::font);
            })
         )
   );
   static final MapCodec<TextComponent> TEXT_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.STRING.fieldOf("text").forGetter(TextComponent::content)).apply(instance, Component::text)
   );
   static final Codec<Object> PRIMITIVE_ARG_CODEC = ExtraCodecs.JAVA.validate(TranslatableContents::filterAllowedArguments);
   static final Codec<TranslationArgument> ARG_CODEC = Codec.either(PRIMITIVE_ARG_CODEC, COMPONENT_CODEC)
      .flatXmap(primitiveOrComponent -> primitiveOrComponent.map(o -> {
         TranslationArgument arg;
         if (o instanceof String s) {
            arg = TranslationArgument.component(Component.text(s));
         } else if (o instanceof Boolean bool) {
            arg = TranslationArgument.bool(bool);
         } else {
            if (!(o instanceof Number num)) {
               return DataResult.error(() -> o + " is not a valid translation argument primitive");
            }

            arg = TranslationArgument.numeric(num);
         }

         return DataResult.success(arg);
      }, component -> DataResult.success(TranslationArgument.component(component))), translationArgument -> {
         if (!(translationArgument.value() instanceof Number) && !(translationArgument.value() instanceof Boolean)) {
            Component component = translationArgument.asComponent();
            String collapsed = tryCollapseToString(component);
            return collapsed != null ? DataResult.success(Either.left(collapsed)) : DataResult.success(Either.right(component));
         } else {
            return DataResult.success(Either.left(translationArgument.value()));
         }
      });
   static final MapCodec<TranslatableComponent> TRANSLATABLE_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.fieldOf("translate").forGetter(TranslatableComponent::key),
            Codec.STRING.lenientOptionalFieldOf("fallback").forGetter(nullableGetter(TranslatableComponent::fallback)),
            ARG_CODEC.listOf().optionalFieldOf("with").forGetter(c -> c.arguments().isEmpty() ? Optional.empty() : Optional.of(c.arguments()))
         )
         .apply(
            instance, (key, fallback, components) -> Component.translatable(key, components.orElse(Collections.emptyList())).fallback(fallback.orElse(null))
         )
   );
   static final MapCodec<KeybindComponent> KEYBIND_COMPONENT_MAP_CODEC = KeybindContents.MAP_CODEC
      .xmap(k -> Component.keybind(k.getName()), k -> new KeybindContents(k.keybind()));
   static final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ObjectComponent>> OBJECT_CONTENTS_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
   static final MapCodec<ObjectComponent> SPRITE_OBJECT_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            KEY_CODEC.optionalFieldOf("atlas", SpriteObjectContents.DEFAULT_ATLAS).forGetter(obj -> ((SpriteObjectContents)obj.contents()).atlas()),
            KEY_CODEC.fieldOf("sprite").forGetter(obj -> ((SpriteObjectContents)obj.contents()).sprite())
         )
         .apply(instance, (atlas, sprite) -> Component.object(ObjectContents.sprite(atlas, sprite)))
   );
   static final Codec<ObjectComponent> PLAYER_OBJECT_PLAYER_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.mapEither(ExtraCodecs.STORED_GAME_PROFILE, ResolvableProfile.Partial.MAP_CODEC)
               .xmap(
                  either -> either.map(
                     gameProfile -> Component.object(
                        ObjectContents.playerHead()
                           .name(gameProfile.name())
                           .id(gameProfile.id())
                           .profileProperties(
                              gameProfile.properties()
                                 .entries()
                                 .stream()
                                 .map(
                                    entry -> PlayerHeadObjectContents.property(entry.getValue().name(), entry.getValue().value(), entry.getValue().signature())
                                 )
                                 .toList()
                           )
                           .build()
                     ),
                     partial -> Component.object(
                        ObjectContents.playerHead()
                           .name(partial.name().orElse(null))
                           .id(partial.id().orElse(null))
                           .profileProperties(
                              partial.properties()
                                 .entries()
                                 .stream()
                                 .map(
                                    entry -> PlayerHeadObjectContents.property(entry.getValue().name(), entry.getValue().value(), entry.getValue().signature())
                                 )
                                 .toList()
                           )
                           .build()
                     )
                  ),
                  objectComponent -> {
                     PlayerHeadObjectContents contents = (PlayerHeadObjectContents)objectComponent.contents();
                     return Either.right(
                        new ResolvableProfile.Partial(
                           Optional.ofNullable(contents.name()),
                           Optional.ofNullable(contents.id()),
                           new PropertyMap(
                              contents.profileProperties()
                                 .stream()
                                 .map(prop -> new Property(prop.name(), prop.value(), prop.signature()))
                                 .collect(ImmutableListMultimap.toImmutableListMultimap(Property::name, Function.identity()))
                           )
                        )
                     );
                  }
               )
               .forGetter(obj -> obj),
            KEY_CODEC.optionalFieldOf("texture").forGetter(obj -> Optional.ofNullable(((PlayerHeadObjectContents)obj.contents()).texture()))
         )
         .apply(instance, (player, texture) -> player.contents(((PlayerHeadObjectContents)player.contents()).toBuilder().texture(texture.orElse(null)).build()))
   );
   static final MapCodec<ObjectComponent> PLAYER_OBJECT_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            PLAYER_OBJECT_PLAYER_CODEC.fieldOf("player").forGetter(obj -> obj),
            Codec.BOOL.optionalFieldOf("hat", true).forGetter(obj -> ((PlayerHeadObjectContents)obj.contents()).hat())
         )
         .apply(instance, (player, hat) -> player.contents(((PlayerHeadObjectContents)player.contents()).toBuilder().hat(hat).build()))
   );
   static final MapCodec<ObjectComponent> OBJECT_COMPONENT_MAP_CODEC = ComponentSerialization.createLegacyComponentMatcher(
      OBJECT_CONTENTS_MAPPER, objectComponent -> {
         if (objectComponent.contents() instanceof SpriteObjectContents) {
            return SPRITE_OBJECT_CODEC;
         } else if (objectComponent.contents() instanceof PlayerHeadObjectContents) {
            return PLAYER_OBJECT_CODEC;
         } else {
            throw new IllegalArgumentException("Unknown ObjectContents type " + objectComponent.contents().getClass());
         }
      }, "object"
   );
   static final MapCodec<ScoreComponent> SCORE_COMPONENT_INNER_MAP_CODEC = ScoreContents.INNER_CODEC
      .xmap(
         s -> Component.score(s.name().map(SelectorPattern::pattern, Function.identity()), s.objective()),
         s -> new ScoreContents(SelectorPattern.parse(s.name()).map(Either::left).result().orElse(Either.right(s.name())), s.objective())
      );
   static final MapCodec<ScoreComponent> SCORE_COMPONENT_MAP_CODEC = SCORE_COMPONENT_INNER_MAP_CODEC.fieldOf("score");
   static final MapCodec<SelectorComponent> SELECTOR_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.fieldOf("selector").forGetter(SelectorComponent::pattern),
            COMPONENT_CODEC.optionalFieldOf("separator").forGetter(nullableGetter(SelectorComponent::separator))
         )
         .apply(instance, (selector, component) -> Component.selector(selector, component.orElse(null)))
   );
   static final AdventureCodecs.DataSourceType<AdventureCodecs.StorageDataSource> STORAGE_DATA_SOURCE_TYPE = new AdventureCodecs.DataSourceType<>(
      RecordCodecBuilder.mapCodec(
         instance -> instance.group(KEY_CODEC.fieldOf("storage").forGetter(AdventureCodecs.StorageDataSource::storage))
            .apply(instance, AdventureCodecs.StorageDataSource::new)
      ),
      "storage"
   );
   static final AdventureCodecs.DataSourceType<AdventureCodecs.BlockDataSource> BLOCK_DATA_SOURCE_TYPE = new AdventureCodecs.DataSourceType<>(
      RecordCodecBuilder.mapCodec(
         instance -> instance.group(Codec.STRING.fieldOf("block").forGetter(AdventureCodecs.BlockDataSource::posPattern))
            .apply(instance, AdventureCodecs.BlockDataSource::new)
      ),
      "block"
   );
   static final AdventureCodecs.DataSourceType<AdventureCodecs.EntityDataSource> ENTITY_DATA_SOURCE_TYPE = new AdventureCodecs.DataSourceType<>(
      RecordCodecBuilder.mapCodec(
         instance -> instance.group(Codec.STRING.fieldOf("entity").forGetter(AdventureCodecs.EntityDataSource::selectorPattern))
            .apply(instance, AdventureCodecs.EntityDataSource::new)
      ),
      "entity"
   );
   private static final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends AdventureCodecs.NbtComponentDataSource>> NBT_COMPONENT_DATA_SOURCE_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
   static final MapCodec<AdventureCodecs.NbtComponentDataSource> NBT_COMPONENT_DATA_SOURCE_CODEC;
   static final MapCodec<NBTComponent<?, ?>> NBT_COMPONENT_MAP_CODEC;
   static final AdventureCodecs.ComponentType<TextComponent> PLAIN;
   static final AdventureCodecs.ComponentType<TranslatableComponent> TRANSLATABLE;
   static final AdventureCodecs.ComponentType<KeybindComponent> KEYBIND;
   static final AdventureCodecs.ComponentType<ObjectComponent> OBJECT;
   static final AdventureCodecs.ComponentType<ScoreComponent> SCORE;
   static final AdventureCodecs.ComponentType<SelectorComponent> SELECTOR;
   static final AdventureCodecs.ComponentType<NBTComponent<?, ?>> NBT;
   public static final Codec<BinaryTagHolder> BINARY_TAG_HOLDER_COMPOUND_CODEC;

   static Consumer<Boolean> styleBooleanConsumer(Style.Builder builder, TextDecoration decoration) {
      return b -> builder.decoration(decoration, b);
   }

   static Function<Style, Optional<Boolean>> decorationGetter(TextDecoration decoration) {
      return style -> Optional.ofNullable(
         style.decoration(decoration) == TextDecoration.State.NOT_SET ? null : style.decoration(decoration) == TextDecoration.State.TRUE
      );
   }

   static <R, T> Function<R, Optional<T>> nullableGetter(Function<R, @Nullable T> getter) {
      return style -> Optional.ofNullable(getter.apply(style));
   }

   static Codec<Component> createCodec(Codec<Component> selfCodec) {
      ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends Component>> lateBoundIdMapper = new ExtraCodecs.LateBoundIdMapper<>();
      AdventureCodecs.ComponentType<?>[] types = new AdventureCodecs.ComponentType[]{PLAIN, TRANSLATABLE, KEYBIND, OBJECT, SCORE, SELECTOR, NBT};

      for (AdventureCodecs.ComponentType<?> type : types) {
         lateBoundIdMapper.put(type.id(), (MapCodec<? extends Component>)type.codec());
      }

      MapCodec<Component> legacyCodec = ComponentSerialization.createLegacyComponentMatcher(lateBoundIdMapper, component -> {
         for (AdventureCodecs.ComponentType<?> typex : types) {
            if (typex.test().test(component)) {
               return (MapCodec<? extends Component>)typex.codec();
            }
         }

         throw new IllegalStateException("Unexpected component type " + component);
      }, "type");
      Codec<Component> directCodec = RecordCodecBuilder.create(
         instance -> instance.group(
               legacyCodec.forGetter(Function.identity()),
               ExtraCodecs.nonEmptyList(selfCodec.listOf()).optionalFieldOf("extra", List.of()).forGetter(Component::children),
               STYLE_MAP_CODEC.forGetter(Component::style)
            )
            .apply(instance, (component, children, style) -> component.style(style).children(children))
      );
      return Codec.either(Codec.either(Codec.STRING, ExtraCodecs.nonEmptyList(selfCodec.listOf())), directCodec)
         .xmap(
            stringOrListOrComponent -> stringOrListOrComponent.map(
               stringOrList -> stringOrList.map(Component::text, AdventureCodecs::createFromList), Function.identity()
            ),
            text -> {
               String string = tryCollapseToString(text);
               return string != null ? Either.left(Either.left(string)) : Either.right(text);
            }
         );
   }

   public static @Nullable String tryCollapseToString(Component component) {
      return component instanceof TextComponent textComponent && component.children().isEmpty() && component.style().isEmpty() ? textComponent.content() : null;
   }

   static Component createFromList(List<? extends Component> components) {
      Component component = components.get(0);

      for (int i = 1; i < components.size(); i++) {
         component = component.append(components.get(i));
      }

      return component;
   }

   public static <T> Codec<T> indexCodec(Index<String, T> index) {
      return Codec.of(Codec.STRING.comap(index::keyOrThrow), Codec.STRING.map(index::valueOrThrow));
   }

   private AdventureCodecs() {
   }

   static {
      OBJECT_CONTENTS_MAPPER.put("atlas", SPRITE_OBJECT_CODEC);
      OBJECT_CONTENTS_MAPPER.put("player", PLAYER_OBJECT_CODEC);

      for (AdventureCodecs.DataSourceType<?> type : List.of(ENTITY_DATA_SOURCE_TYPE, BLOCK_DATA_SOURCE_TYPE, STORAGE_DATA_SOURCE_TYPE)) {
         NBT_COMPONENT_DATA_SOURCE_MAPPER.put(type.id(), (MapCodec<? extends AdventureCodecs.NbtComponentDataSource>)type.codec());
      }

      NBT_COMPONENT_DATA_SOURCE_CODEC = ComponentSerialization.createLegacyComponentMatcher(
         NBT_COMPONENT_DATA_SOURCE_MAPPER, source -> (MapCodec<? extends AdventureCodecs.NbtComponentDataSource>)source.type().codec(), "source"
      );
      NBT_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               Codec.STRING.fieldOf("nbt").forGetter(NBTComponent::nbtPath),
               Codec.BOOL.lenientOptionalFieldOf("interpret", false).forGetter(NBTComponent::interpret),
               COMPONENT_CODEC.lenientOptionalFieldOf("separator").forGetter(nullableGetter(NBTComponent::separator)),
               NBT_COMPONENT_DATA_SOURCE_CODEC.forGetter(nbtComponent -> {
                  if (nbtComponent instanceof EntityNBTComponent entityNBTComponent) {
                     return new AdventureCodecs.EntityDataSource(entityNBTComponent.selector());
                  } else if (nbtComponent instanceof BlockNBTComponent blockNBTComponent) {
                     return new AdventureCodecs.BlockDataSource(blockNBTComponent.pos().asString());
                  } else if (nbtComponent instanceof StorageNBTComponent storageNBTComponent) {
                     return new AdventureCodecs.StorageDataSource(storageNBTComponent.storage());
                  } else {
                     throw new IllegalArgumentException(nbtComponent + " isn't a valid nbt component");
                  }
               })
            )
            .apply(
               instance,
               (nbtPath, interpret, separator, dataSource) -> dataSource.builder()
                  .nbtPath(nbtPath)
                  .interpret(interpret)
                  .separator(separator.orElse(null))
                  .build()
            )
      );
      PLAIN = new AdventureCodecs.ComponentType<>(TEXT_COMPONENT_MAP_CODEC, TextComponent.class::isInstance, "text");
      TRANSLATABLE = new AdventureCodecs.ComponentType<>(TRANSLATABLE_COMPONENT_MAP_CODEC, TranslatableComponent.class::isInstance, "translatable");
      KEYBIND = new AdventureCodecs.ComponentType<>(KEYBIND_COMPONENT_MAP_CODEC, KeybindComponent.class::isInstance, "keybind");
      OBJECT = new AdventureCodecs.ComponentType<>(OBJECT_COMPONENT_MAP_CODEC, ObjectComponent.class::isInstance, "object");
      SCORE = new AdventureCodecs.ComponentType<>(SCORE_COMPONENT_MAP_CODEC, ScoreComponent.class::isInstance, "score");
      SELECTOR = new AdventureCodecs.ComponentType<>(SELECTOR_COMPONENT_MAP_CODEC, SelectorComponent.class::isInstance, "selector");
      NBT = new AdventureCodecs.ComponentType<>(NBT_COMPONENT_MAP_CODEC, NBTComponent.class::isInstance, "nbt");
      BINARY_TAG_HOLDER_COMPOUND_CODEC = CompoundTag.CODEC
         .flatComapMap(
            PaperAdventure::asBinaryTagHolder,
            api -> {
               try {
                  Tag tag = api.get(PaperAdventure.NBT_CODEC);
                  return tag instanceof CompoundTag compoundTag
                     ? DataResult.success(compoundTag)
                     : DataResult.error(() -> "Expected a CompoundTag, but got " + tag.getClass().getSimpleName());
               } catch (CommandSyntaxException e) {
                  return DataResult.error(e::getMessage);
               }
            }
         );
   }

   record BlockDataSource(String posPattern) implements AdventureCodecs.NbtComponentDataSource {
      @Override
      public NBTComponentBuilder<?, ?> builder() {
         return Component.blockNBT().pos(BlockNBTComponent.Pos.fromString(this.posPattern));
      }

      @Override
      public AdventureCodecs.DataSourceType<?> type() {
         return AdventureCodecs.BLOCK_DATA_SOURCE_TYPE;
      }
   }

   public record ClickEventType(MapCodec<ClickEvent> codec, String id) implements StringRepresentable {
      @Override
      public String getSerializedName() {
         return this.id;
      }
   }

   record ComponentType<C extends Component>(MapCodec<C> codec, Predicate<Component> test, String id) implements StringRepresentable {
      @Override
      public String getSerializedName() {
         return this.id;
      }
   }

   record DataSourceType<D extends AdventureCodecs.NbtComponentDataSource>(MapCodec<D> codec, String id) implements StringRepresentable {
      @Override
      public String getSerializedName() {
         return this.id();
      }
   }

   record EntityDataSource(String selectorPattern) implements AdventureCodecs.NbtComponentDataSource {
      @Override
      public NBTComponentBuilder<?, ?> builder() {
         return Component.entityNBT().selector(this.selectorPattern());
      }

      @Override
      public AdventureCodecs.DataSourceType<?> type() {
         return AdventureCodecs.ENTITY_DATA_SOURCE_TYPE;
      }
   }

   record HoverEventType<V>(MapCodec<HoverEvent<V>> codec, String id) implements StringRepresentable {
      @Override
      public String getSerializedName() {
         return this.id;
      }
   }

   interface NbtComponentDataSource {
      NBTComponentBuilder<?, ?> builder();

      AdventureCodecs.DataSourceType<?> type();
   }

   record StorageDataSource(Key storage) implements AdventureCodecs.NbtComponentDataSource {
      @Override
      public NBTComponentBuilder<?, ?> builder() {
         return Component.storageNBT().storage(this.storage());
      }

      @Override
      public AdventureCodecs.DataSourceType<?> type() {
         return AdventureCodecs.STORAGE_DATA_SOURCE_TYPE;
      }
   }
}
