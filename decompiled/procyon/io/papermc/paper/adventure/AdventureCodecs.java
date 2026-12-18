// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.NBTComponentBuilder;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.codec.ByteBufCodecs;
import net.kyori.adventure.text.format.NamedTextColor;
import java.net.URI;
import io.papermc.paper.dialog.Dialog;
import net.kyori.adventure.dialog.DialogLike;
import io.papermc.paper.registry.data.dialog.PaperDialogCodecs;
import java.util.function.BiFunction;
import net.minecraft.core.UUIDUtil;
import net.kyori.adventure.key.Keyed;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.kyori.adventure.text.event.DataComponentValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.kyori.adventure.text.format.StyleGetter;
import java.util.Collections;
import net.minecraft.network.chat.contents.KeybindContents;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import com.mojang.authlib.properties.PropertyMap;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import java.util.Collection;
import com.mojang.authlib.properties.Property;
import net.minecraft.world.item.component.ResolvableProfile;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import net.kyori.adventure.text.object.SpriteObjectContents;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.network.chat.contents.ScoreContents;
import net.kyori.adventure.text.StorageNBTComponent;
import net.kyori.adventure.text.BlockNBTComponent;
import net.kyori.adventure.text.EntityNBTComponent;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import java.util.Objects;
import net.kyori.adventure.util.Index;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.kyori.adventure.text.ComponentLike;
import com.mojang.datafixers.kinds.App;
import java.util.List;
import net.minecraft.network.chat.ComponentSerialization;
import java.util.Optional;
import java.util.function.Consumer;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.NBTComponent;
import net.kyori.adventure.text.SelectorComponent;
import net.kyori.adventure.text.ScoreComponent;
import net.kyori.adventure.text.ObjectComponent;
import net.minecraft.util.ExtraCodecs;
import net.kyori.adventure.text.KeybindComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgument;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.event.HoverEvent;
import java.util.function.Supplier;
import com.mojang.serialization.MapCodec;
import net.kyori.adventure.text.event.ClickEvent;
import java.util.function.Function;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import com.mojang.serialization.Codec;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class AdventureCodecs
{
    public static final Codec<BinaryTagHolder> BINARY_TAG_HOLDER_CODEC;
    public static final Codec<Component> COMPONENT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Component> STREAM_COMPONENT_CODEC;
    static final Codec<ShadowColor> SHADOW_COLOR_CODEC;
    static final Codec<TextColor> TEXT_COLOR_CODEC;
    public static final Codec<Key> KEY_CODEC;
    static final Function<ClickEvent, String> TEXT_PAYLOAD_EXTRACTOR;
    static final MapCodec<ClickEvent> OPEN_URL_CODEC;
    static final MapCodec<ClickEvent> OPEN_FILE_CODEC;
    static final MapCodec<ClickEvent> RUN_COMMAND_CODEC;
    static final MapCodec<ClickEvent> SUGGEST_COMMAND_CODEC;
    static final MapCodec<ClickEvent> CHANGE_PAGE_CODEC;
    static final MapCodec<ClickEvent> COPY_TO_CLIPBOARD_CODEC;
    static final MapCodec<ClickEvent> SHOW_DIALOG_CODEC;
    static final MapCodec<ClickEvent> CUSTOM_CODEC;
    static final ClickEventType OPEN_URL_CLICK_EVENT_TYPE;
    static final ClickEventType OPEN_FILE_CLICK_EVENT_TYPE;
    static final ClickEventType RUN_COMMAND_CLICK_EVENT_TYPE;
    static final ClickEventType SUGGEST_COMMAND_CLICK_EVENT_TYPE;
    static final ClickEventType CHANGE_PAGE_CLICK_EVENT_TYPE;
    static final ClickEventType COPY_TO_CLIPBOARD_CLICK_EVENT_TYPE;
    static final ClickEventType SHOW_DIALOG_CLICK_EVENT_TYPE;
    static final ClickEventType CUSTOM_CLICK_EVENT_TYPE;
    public static final Supplier<ClickEventType[]> CLICK_EVENT_TYPES;
    static final Codec<ClickEventType> CLICK_EVENT_TYPE_CODEC;
    public static final Function<ClickEvent, ClickEventType> GET_CLICK_EVENT_TYPE;
    static final Codec<ClickEvent> CLICK_EVENT_CODEC;
    static final MapCodec<HoverEvent<Component>> SHOW_TEXT_CODEC;
    static final MapCodec<HoverEvent<HoverEvent.ShowEntity>> SHOW_ENTITY_CODEC;
    public static final MapCodec<HoverEvent<HoverEvent.ShowItem>> SHOW_ITEM_CODEC;
    static final HoverEventType<HoverEvent.ShowEntity> SHOW_ENTITY_HOVER_EVENT_TYPE;
    static final HoverEventType<HoverEvent.ShowItem> SHOW_ITEM_HOVER_EVENT_TYPE;
    static final HoverEventType<Component> SHOW_TEXT_HOVER_EVENT_TYPE;
    static final Codec<HoverEventType<?>> HOVER_EVENT_TYPE_CODEC;
    private static final Function<HoverEvent<?>, HoverEventType<?>> GET_HOVER_EVENT_TYPE;
    static final Codec<HoverEvent<?>> HOVER_EVENT_CODEC;
    public static final MapCodec<Style> STYLE_MAP_CODEC;
    static final MapCodec<TextComponent> TEXT_COMPONENT_MAP_CODEC;
    static final Codec<Object> PRIMITIVE_ARG_CODEC;
    static final Codec<TranslationArgument> ARG_CODEC;
    static final MapCodec<TranslatableComponent> TRANSLATABLE_COMPONENT_MAP_CODEC;
    static final MapCodec<KeybindComponent> KEYBIND_COMPONENT_MAP_CODEC;
    static final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ObjectComponent>> OBJECT_CONTENTS_MAPPER;
    static final MapCodec<ObjectComponent> SPRITE_OBJECT_CODEC;
    static final Codec<ObjectComponent> PLAYER_OBJECT_PLAYER_CODEC;
    static final MapCodec<ObjectComponent> PLAYER_OBJECT_CODEC;
    static final MapCodec<ObjectComponent> OBJECT_COMPONENT_MAP_CODEC;
    static final MapCodec<ScoreComponent> SCORE_COMPONENT_INNER_MAP_CODEC;
    static final MapCodec<ScoreComponent> SCORE_COMPONENT_MAP_CODEC;
    static final MapCodec<SelectorComponent> SELECTOR_COMPONENT_MAP_CODEC;
    static final DataSourceType<StorageDataSource> STORAGE_DATA_SOURCE_TYPE;
    static final DataSourceType<BlockDataSource> BLOCK_DATA_SOURCE_TYPE;
    static final DataSourceType<EntityDataSource> ENTITY_DATA_SOURCE_TYPE;
    private static final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends NbtComponentDataSource>> NBT_COMPONENT_DATA_SOURCE_MAPPER;
    static final MapCodec<NbtComponentDataSource> NBT_COMPONENT_DATA_SOURCE_CODEC;
    static final MapCodec<NBTComponent<?, ?>> NBT_COMPONENT_MAP_CODEC;
    static final ComponentType<TextComponent> PLAIN;
    static final ComponentType<TranslatableComponent> TRANSLATABLE;
    static final ComponentType<KeybindComponent> KEYBIND;
    static final ComponentType<ObjectComponent> OBJECT;
    static final ComponentType<ScoreComponent> SCORE;
    static final ComponentType<SelectorComponent> SELECTOR;
    static final ComponentType<NBTComponent<?, ?>> NBT;
    public static final Codec<BinaryTagHolder> BINARY_TAG_HOLDER_COMPOUND_CODEC;
    
    static Consumer<Boolean> styleBooleanConsumer(final Style.Builder builder, final TextDecoration decoration) {
        return b -> builder.decoration(decoration, (boolean)b);
    }
    
    static Function<Style, Optional<Boolean>> decorationGetter(final TextDecoration decoration) {
        return (Function<Style, Optional<Boolean>>)(style -> {
            Boolean value;
            if (style.decoration(decoration) == TextDecoration.State.NOT_SET) {
                value = null;
            }
            else {
                value = (style.decoration(decoration) == TextDecoration.State.TRUE);
            }
            return Optional.ofNullable(value);
        });
    }
    
    static <R, T> Function<R, Optional<T>> nullableGetter(final Function<R, T> getter) {
        return (Function<R, Optional<T>>)(style -> Optional.ofNullable(getter.apply(style)));
    }
    
    static Codec<Component> createCodec(final Codec<Component> selfCodec) {
        final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends Component>> lateBoundIdMapper = new ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends Component>>();
        final ComponentType[] array;
        final ComponentType<?>[] types = array = new ComponentType[] { AdventureCodecs.PLAIN, AdventureCodecs.TRANSLATABLE, AdventureCodecs.KEYBIND, AdventureCodecs.OBJECT, AdventureCodecs.SCORE, AdventureCodecs.SELECTOR, AdventureCodecs.NBT };
        for (final ComponentType<?> type : array) {
            lateBoundIdMapper.put(type.id(), (MapCodec<? extends Component>)type.codec());
        }
        final MapCodec<Component> legacyCodec = ComponentSerialization.createLegacyComponentMatcher(lateBoundIdMapper, component -> {
            final int length2 = types.length;
            int j = 0;
            while (j < length2) {
                final ComponentType<?> type2 = types[j];
                if (type2.test().test(component)) {
                    return type2.codec();
                }
                else {
                    ++j;
                }
            }
            throw new IllegalStateException("Unexpected component type " + String.valueOf(component));
        }, "type");
        final Codec<Component> directCodec = RecordCodecBuilder.create(instance -> instance.group(legacyCodec.forGetter(Function.identity()), ExtraCodecs.nonEmptyList(selfCodec.listOf()).optionalFieldOf("extra", List.of()).forGetter(Component::children), AdventureCodecs.STYLE_MAP_CODEC.forGetter(Component::style)).apply(instance, (component, children, style) -> component.style(style).children(children)));
        return Codec.either(Codec.either(Codec.STRING, ExtraCodecs.nonEmptyList(selfCodec.listOf())), directCodec).xmap(stringOrListOrComponent -> stringOrListOrComponent.map(stringOrList -> stringOrList.map(Component::text, AdventureCodecs::createFromList), Function.identity()), text -> {
            final String string = tryCollapseToString(text);
            return (string != null) ? Either.left(Either.left(string)) : Either.right(text);
        });
    }
    
    public static String tryCollapseToString(final Component component) {
        if (component instanceof final TextComponent textComponent) {
            if (component.children().isEmpty() && component.style().isEmpty()) {
                return textComponent.content();
            }
        }
        return null;
    }
    
    static Component createFromList(final List<? extends Component> components) {
        Component component = (Component)components.get(0);
        for (int i = 1; i < components.size(); ++i) {
            component = component.append((Component)components.get(i));
        }
        return component;
    }
    
    public static <T> Codec<T> indexCodec(final Index<String, T> index) {
        final PrimitiveCodec<String> string = Codec.STRING;
        Objects.requireNonNull(index);
        final Encoder<Object> comap = (Encoder<Object>)string.comap((Function<? super A, ?>)index::keyOrThrow);
        final PrimitiveCodec<String> string2 = Codec.STRING;
        Objects.requireNonNull(index);
        return Codec.of((Encoder<T>)comap, (Decoder<T>)string2.map((Function<? super Object, ?>)index::valueOrThrow));
    }
    
    private AdventureCodecs() {
    }
    
    static {
        BINARY_TAG_HOLDER_CODEC = ExtraCodecs.NBT.flatComapMap(tag -> BinaryTagHolder.encode(tag, PaperAdventure.NBT_CODEC), api -> {
            try {
                final Tag tag2 = api.get(PaperAdventure.NBT_CODEC);
                return DataResult.success(tag2);
            }
            catch (final CommandSyntaxException e) {
                final CommandSyntaxException obj8;
                Objects.requireNonNull(obj8);
                return DataResult.error(obj8::getMessage);
            }
        });
        COMPONENT_CODEC = Codec.recursive("adventure Component", AdventureCodecs::createCodec);
        STREAM_COMPONENT_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(AdventureCodecs.COMPONENT_CODEC);
        SHADOW_COLOR_CODEC = ExtraCodecs.ARGB_COLOR_CODEC.xmap((Function<? super Integer, ? extends ShadowColor>)ShadowColor::shadowColor, (Function<? super ShadowColor, ? extends Integer>)ShadowColor::value);
        TEXT_COLOR_CODEC = Codec.STRING.comapFlatMap(s -> {
            if (s.startsWith("#")) {
                final TextColor value = TextColor.fromHexString(s);
                return (value != null) ? DataResult.success(value) : DataResult.error(() -> "Cannot convert " + s + " to adventure TextColor");
            }
            else {
                final NamedTextColor value2 = NamedTextColor.NAMES.value(s);
                return (DataResult<TextColor>)((value2 != null) ? DataResult.success(value2) : DataResult.error(() -> "Cannot convert " + s + " to adventure NamedTextColor"));
            }
        }, textColor -> {
            if (textColor instanceof final NamedTextColor named) {
                return (String)NamedTextColor.NAMES.keyOrThrow(named);
            }
            else {
                return textColor.asHexString();
            }
        });
        KEY_CODEC = Codec.STRING.comapFlatMap(s -> Key.parseable(s) ? DataResult.success(Key.key(s)) : DataResult.error(() -> "Cannot convert " + s + " to adventure Key"), (Function<? super Key, ?>)Key::asString);
        TEXT_PAYLOAD_EXTRACTOR = (a -> ((ClickEvent.Payload.Text)a.payload()).value());
        OPEN_URL_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.UNTRUSTED_URI.fieldOf("url").forGetter(a -> {
            final String url = ((ClickEvent.Payload.Text)a.payload()).value();
            return URI.create(url.contains("://") ? url : ("https://" + url));
        })).apply(instance, url -> ClickEvent.openUrl(url.toString())));
        OPEN_FILE_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("path").forGetter(AdventureCodecs.TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::openFile));
        RUN_COMMAND_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.CHAT_STRING.fieldOf("command").forGetter(AdventureCodecs.TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::runCommand));
        SUGGEST_COMMAND_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.CHAT_STRING.fieldOf("command").forGetter(AdventureCodecs.TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::suggestCommand));
        CHANGE_PAGE_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.POSITIVE_INT.fieldOf("page").forGetter(a -> ((ClickEvent.Payload.Int)a.payload()).integer())).apply(instance, ClickEvent::changePage));
        COPY_TO_CLIPBOARD_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("value").forGetter(AdventureCodecs.TEXT_PAYLOAD_EXTRACTOR)).apply(instance, ClickEvent::copyToClipboard));
        SHOW_DIALOG_CODEC = MapCodec.recursive("show_dialog", ignored -> RecordCodecBuilder.mapCodec(instance -> instance.group(PaperDialogCodecs.DIALOG_CODEC.fieldOf("dialog").forGetter(a -> ((ClickEvent.Payload.Dialog)a.payload()).dialog())).apply(instance, ClickEvent::showDialog)));
        CUSTOM_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.KEY_CODEC.fieldOf("id").forGetter(a -> ((ClickEvent.Payload.Custom)a.payload()).key()), AdventureCodecs.BINARY_TAG_HOLDER_CODEC.fieldOf("payload").forGetter(a -> ((ClickEvent.Payload.Custom)a.payload()).nbt())).apply(instance, ClickEvent::custom));
        OPEN_URL_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.OPEN_URL_CODEC, "open_url");
        OPEN_FILE_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.OPEN_FILE_CODEC, "open_file");
        RUN_COMMAND_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.RUN_COMMAND_CODEC, "run_command");
        SUGGEST_COMMAND_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.SUGGEST_COMMAND_CODEC, "suggest_command");
        CHANGE_PAGE_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.CHANGE_PAGE_CODEC, "change_page");
        COPY_TO_CLIPBOARD_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.COPY_TO_CLIPBOARD_CODEC, "copy_to_clipboard");
        SHOW_DIALOG_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.SHOW_DIALOG_CODEC, "show_dialog");
        CUSTOM_CLICK_EVENT_TYPE = new ClickEventType(AdventureCodecs.CUSTOM_CODEC, "custom");
        CLICK_EVENT_TYPES = (() -> new ClickEventType[] { AdventureCodecs.OPEN_URL_CLICK_EVENT_TYPE, AdventureCodecs.OPEN_FILE_CLICK_EVENT_TYPE, AdventureCodecs.RUN_COMMAND_CLICK_EVENT_TYPE, AdventureCodecs.SUGGEST_COMMAND_CLICK_EVENT_TYPE, AdventureCodecs.CHANGE_PAGE_CLICK_EVENT_TYPE, AdventureCodecs.COPY_TO_CLIPBOARD_CLICK_EVENT_TYPE, AdventureCodecs.SHOW_DIALOG_CLICK_EVENT_TYPE, AdventureCodecs.CUSTOM_CLICK_EVENT_TYPE });
        CLICK_EVENT_TYPE_CODEC = StringRepresentable.fromValues(AdventureCodecs.CLICK_EVENT_TYPES);
        GET_CLICK_EVENT_TYPE = (he -> {
            return switch (he.action()) {
                default -> throw new MatchException(null, null);
                case OPEN_URL -> AdventureCodecs.OPEN_URL_CLICK_EVENT_TYPE;
                case OPEN_FILE -> AdventureCodecs.OPEN_FILE_CLICK_EVENT_TYPE;
                case RUN_COMMAND -> AdventureCodecs.RUN_COMMAND_CLICK_EVENT_TYPE;
                case SUGGEST_COMMAND -> AdventureCodecs.SUGGEST_COMMAND_CLICK_EVENT_TYPE;
                case CHANGE_PAGE -> AdventureCodecs.CHANGE_PAGE_CLICK_EVENT_TYPE;
                case COPY_TO_CLIPBOARD -> AdventureCodecs.COPY_TO_CLIPBOARD_CLICK_EVENT_TYPE;
                case SHOW_DIALOG -> AdventureCodecs.SHOW_DIALOG_CLICK_EVENT_TYPE;
                case CUSTOM -> AdventureCodecs.CUSTOM_CLICK_EVENT_TYPE;
            };
        });
        CLICK_EVENT_CODEC = AdventureCodecs.CLICK_EVENT_TYPE_CODEC.dispatch("action", (Function<? super ClickEvent, ? extends ClickEventType>)AdventureCodecs.GET_CLICK_EVENT_TYPE, (Function<? super ClickEventType, ? extends MapCodec<? extends ClickEvent>>)ClickEventType::codec);
        SHOW_TEXT_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.COMPONENT_CODEC.fieldOf("value").forGetter(HoverEvent::value)).apply(instance, HoverEvent::showText));
        SHOW_ENTITY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.KEY_CODEC.fieldOf("id").forGetter(a -> a.value().type()), UUIDUtil.LENIENT_CODEC.fieldOf("uuid").forGetter(a -> a.value().id()), AdventureCodecs.COMPONENT_CODEC.lenientOptionalFieldOf("name").forGetter(a -> Optional.ofNullable(a.value().name()))).apply(instance, (key, uuid, component) -> HoverEvent.showEntity(key, uuid, component.orElse(null))));
        SHOW_ITEM_CODEC = net.minecraft.network.chat.HoverEvent.ShowItem.CODEC.xmap(internal -> {
            final String typeKey = internal.item().getItemHolder().unwrapKey().orElseThrow().identifier().toString();
            return HoverEvent.showItem(Key.key(typeKey), internal.item().getCount(), PaperAdventure.asAdventure(internal.item().getComponentsPatch()));
        }, adventure -> {
            final Item itemType = BuiltInRegistries.ITEM.getValue(PaperAdventure.asVanilla(adventure.value().item()));
            final Map<Key, DataComponentValue> dataComponentsMap = adventure.value().dataComponents();
            final ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.wrapAsHolder(itemType), adventure.value().count(), PaperAdventure.asVanilla(dataComponentsMap));
            return new net.minecraft.network.chat.HoverEvent.ShowItem(stack);
        });
        SHOW_ENTITY_HOVER_EVENT_TYPE = new HoverEventType<HoverEvent.ShowEntity>(AdventureCodecs.SHOW_ENTITY_CODEC, "show_entity");
        SHOW_ITEM_HOVER_EVENT_TYPE = new HoverEventType<HoverEvent.ShowItem>(AdventureCodecs.SHOW_ITEM_CODEC, "show_item");
        SHOW_TEXT_HOVER_EVENT_TYPE = new HoverEventType<Component>(AdventureCodecs.SHOW_TEXT_CODEC, "show_text");
        HOVER_EVENT_TYPE_CODEC = StringRepresentable.fromValues(() -> new HoverEventType[] { AdventureCodecs.SHOW_ENTITY_HOVER_EVENT_TYPE, AdventureCodecs.SHOW_ITEM_HOVER_EVENT_TYPE, AdventureCodecs.SHOW_TEXT_HOVER_EVENT_TYPE });
        GET_HOVER_EVENT_TYPE = (he -> {
            if (he.action() == HoverEvent.Action.SHOW_ENTITY) {
                return AdventureCodecs.SHOW_ENTITY_HOVER_EVENT_TYPE;
            }
            else if (he.action() == HoverEvent.Action.SHOW_ITEM) {
                return (HoverEventType<HoverEvent.ShowEntity>)AdventureCodecs.SHOW_ITEM_HOVER_EVENT_TYPE;
            }
            else if (he.action() == HoverEvent.Action.SHOW_TEXT) {
                return (HoverEventType<HoverEvent.ShowEntity>)AdventureCodecs.SHOW_TEXT_HOVER_EVENT_TYPE;
            }
            else {
                throw new IllegalStateException();
            }
        });
        HOVER_EVENT_CODEC = AdventureCodecs.HOVER_EVENT_TYPE_CODEC.dispatch("action", (Function<? super HoverEvent<?>, ? extends HoverEventType<?>>)AdventureCodecs.GET_HOVER_EVENT_TYPE, (Function<? super HoverEventType<?>, ? extends MapCodec<? extends HoverEvent<?>>>)HoverEventType::codec);
        STYLE_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.TEXT_COLOR_CODEC.optionalFieldOf("color").forGetter((Function<Object, Optional<TextColor>>)nullableGetter(Style::color)), AdventureCodecs.SHADOW_COLOR_CODEC.optionalFieldOf("shadow_color").forGetter((Function<Object, Optional<ShadowColor>>)nullableGetter(StyleGetter::shadowColor)), Codec.BOOL.optionalFieldOf("bold").forGetter((Function<Style, Optional<Object>>)decorationGetter(TextDecoration.BOLD)), Codec.BOOL.optionalFieldOf("italic").forGetter((Function<Style, Optional<Object>>)decorationGetter(TextDecoration.ITALIC)), Codec.BOOL.optionalFieldOf("underlined").forGetter((Function<Style, Optional<Object>>)decorationGetter(TextDecoration.UNDERLINED)), Codec.BOOL.optionalFieldOf("strikethrough").forGetter((Function<Style, Optional<Object>>)decorationGetter(TextDecoration.STRIKETHROUGH)), Codec.BOOL.optionalFieldOf("obfuscated").forGetter((Function<Style, Optional<Object>>)decorationGetter(TextDecoration.OBFUSCATED)), AdventureCodecs.CLICK_EVENT_CODEC.optionalFieldOf("click_event").forGetter((Function<Object, Optional<ClickEvent>>)nullableGetter(Style::clickEvent)), AdventureCodecs.HOVER_EVENT_CODEC.optionalFieldOf("hover_event").forGetter((Function<Object, Optional<HoverEvent<?>>>)nullableGetter(Style::hoverEvent)), Codec.STRING.optionalFieldOf("insertion").forGetter((Function<Object, Optional<Object>>)nullableGetter(Style::insertion)), AdventureCodecs.KEY_CODEC.optionalFieldOf("font").forGetter((Function<Object, Optional<Key>>)nullableGetter(Style::font))).apply(instance, (textColor, shadowColor, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font) -> Style.style(builder -> {
            Objects.requireNonNull(builder);
            textColor.ifPresent(builder::color);
            Objects.requireNonNull(builder);
            shadowColor.ifPresent(builder::shadowColor);
            bold.ifPresent(styleBooleanConsumer(builder, TextDecoration.BOLD));
            italic.ifPresent(styleBooleanConsumer(builder, TextDecoration.ITALIC));
            underlined.ifPresent(styleBooleanConsumer(builder, TextDecoration.UNDERLINED));
            strikethrough.ifPresent(styleBooleanConsumer(builder, TextDecoration.STRIKETHROUGH));
            obfuscated.ifPresent(styleBooleanConsumer(builder, TextDecoration.OBFUSCATED));
            Objects.requireNonNull(builder);
            clickEvent.ifPresent(builder::clickEvent);
            Objects.requireNonNull(builder);
            hoverEvent.ifPresent(builder::hoverEvent);
            Objects.requireNonNull(builder);
            insertion.ifPresent(builder::insertion);
            Objects.requireNonNull(builder);
            font.ifPresent(builder::font);
            return;
        })));
        TEXT_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("text").forGetter(TextComponent::content)).apply(instance, Component::text));
        PRIMITIVE_ARG_CODEC = ExtraCodecs.JAVA.validate(TranslatableContents::filterAllowedArguments);
        ARG_CODEC = Codec.either(AdventureCodecs.PRIMITIVE_ARG_CODEC, AdventureCodecs.COMPONENT_CODEC).flatXmap(primitiveOrComponent -> primitiveOrComponent.map(o -> {
            TranslationArgument arg;
            if (o instanceof final String s2) {
                arg = TranslationArgument.component(Component.text(s2));
            }
            else if (o instanceof final Boolean bool) {
                arg = TranslationArgument.bool(bool);
            }
            else if (o instanceof final Number num) {
                arg = TranslationArgument.numeric(num);
            }
            else {
                return DataResult.error(() -> String.valueOf(o) + " is not a valid translation argument primitive");
            }
            return (DataResult<Object>)DataResult.success(arg);
        }, component -> DataResult.success(TranslationArgument.component(component))), translationArgument -> {
            if (translationArgument.value() instanceof Number || translationArgument.value() instanceof Boolean) {
                return DataResult.success(Either.left(translationArgument.value()));
            }
            else {
                final Component component2 = translationArgument.asComponent();
                final String collapsed = tryCollapseToString(component2);
                if (collapsed != null) {
                    return (DataResult<Either<Object, Object>>)DataResult.success(Either.left(collapsed));
                }
                else {
                    return (DataResult<Either<Object, Object>>)DataResult.success(Either.right(component2));
                }
            }
        });
        TRANSLATABLE_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("translate").forGetter(TranslatableComponent::key), Codec.STRING.lenientOptionalFieldOf("fallback").forGetter((Function<Object, Optional<Object>>)nullableGetter(TranslatableComponent::fallback)), AdventureCodecs.ARG_CODEC.listOf().optionalFieldOf("with").forGetter(c -> c.arguments().isEmpty() ? Optional.empty() : Optional.of(c.arguments()))).apply(instance, (key, fallback, components) -> Component.translatable(key, (List<? extends ComponentLike>)components.orElse(Collections.emptyList())).fallback(fallback.orElse(null))));
        KEYBIND_COMPONENT_MAP_CODEC = KeybindContents.MAP_CODEC.xmap(k -> Component.keybind(k.getName()), k -> new KeybindContents(k.keybind()));
        OBJECT_CONTENTS_MAPPER = new ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ObjectComponent>>();
        final Class<TextComponent> obj;
        SPRITE_OBJECT_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.KEY_CODEC.optionalFieldOf("atlas", SpriteObjectContents.DEFAULT_ATLAS).forGetter(obj -> ((SpriteObjectContents)obj.contents()).atlas()), AdventureCodecs.KEY_CODEC.fieldOf("sprite").forGetter(obj -> ((SpriteObjectContents)obj.contents()).sprite())).apply(instance, (atlas, sprite) -> Component.object(ObjectContents.sprite(atlas, sprite))));
        PLAYER_OBJECT_PLAYER_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.mapEither(ExtraCodecs.STORED_GAME_PROFILE, ResolvableProfile.Partial.MAP_CODEC).xmap(either -> either.map(gameProfile -> Component.object(ObjectContents.playerHead().name(gameProfile.name()).id(gameProfile.id()).profileProperties((Collection<PlayerHeadObjectContents.ProfileProperty>)gameProfile.properties().entries().stream().map(entry -> PlayerHeadObjectContents.property(entry.getValue().name(), entry.getValue().value(), entry.getValue().signature())).toList()).build()), partial -> Component.object(ObjectContents.playerHead().name(partial.name().orElse(null)).id(partial.id().orElse(null)).profileProperties((Collection<PlayerHeadObjectContents.ProfileProperty>)partial.properties().entries().stream().map(entry -> PlayerHeadObjectContents.property(entry.getValue().name(), entry.getValue().value(), entry.getValue().signature())).toList()).build())), objectComponent -> {
            final PlayerHeadObjectContents contents = (PlayerHeadObjectContents)objectComponent.contents();
            new ResolvableProfile.Partial(Optional.ofNullable(contents.name()), Optional.ofNullable(contents.id()), new PropertyMap((Multimap<String, Property>)contents.profileProperties().stream().map(prop -> new Property(prop.name(), prop.value(), prop.signature())).collect(ImmutableListMultimap.toImmutableListMultimap((Function<? super Object, ?>)Property::name, (Function<? super Object, ?>)Function.identity()))));
            final ResolvableProfile.Partial value3;
            return Either.right(value3);
        }).forGetter(obj -> obj), AdventureCodecs.KEY_CODEC.optionalFieldOf("texture").forGetter(obj -> Optional.ofNullable(((PlayerHeadObjectContents)obj.contents()).texture()))).apply(instance, (player, texture) -> player.contents(((PlayerHeadObjectContents)player.contents()).toBuilder().texture(texture.orElse(null)).build())));
        PLAYER_OBJECT_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.PLAYER_OBJECT_PLAYER_CODEC.fieldOf("player").forGetter(obj -> obj), Codec.BOOL.optionalFieldOf("hat", true).forGetter(obj -> ((PlayerHeadObjectContents)obj.contents()).hat())).apply(instance, (player, hat) -> player.contents(((PlayerHeadObjectContents)player.contents()).toBuilder().hat(hat).build())));
        AdventureCodecs.OBJECT_CONTENTS_MAPPER.put("atlas", AdventureCodecs.SPRITE_OBJECT_CODEC);
        AdventureCodecs.OBJECT_CONTENTS_MAPPER.put("player", AdventureCodecs.PLAYER_OBJECT_CODEC);
        OBJECT_COMPONENT_MAP_CODEC = ComponentSerialization.createLegacyComponentMatcher(AdventureCodecs.OBJECT_CONTENTS_MAPPER, objectComponent -> {
            if (objectComponent.contents() instanceof SpriteObjectContents) {
                return AdventureCodecs.SPRITE_OBJECT_CODEC;
            }
            else if (objectComponent.contents() instanceof PlayerHeadObjectContents) {
                return AdventureCodecs.PLAYER_OBJECT_CODEC;
            }
            else {
                throw new IllegalArgumentException("Unknown ObjectContents type " + String.valueOf(objectComponent.contents().getClass()));
            }
        }, "object");
        SCORE_COMPONENT_INNER_MAP_CODEC = ScoreContents.INNER_CODEC.xmap(s -> Component.score(s.name().map((Function<? super SelectorPattern, ? extends String>)SelectorPattern::pattern, (Function<? super String, ? extends String>)Function.identity()), s.objective()), s -> new ScoreContents((Either<SelectorPattern, String>)SelectorPattern.parse(s.name()).map((Function<? super SelectorPattern, ? extends Either<Object, String>>)Either::left).result().orElse(Either.right(s.name())), s.objective()));
        SCORE_COMPONENT_MAP_CODEC = AdventureCodecs.SCORE_COMPONENT_INNER_MAP_CODEC.fieldOf("score");
        SELECTOR_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("selector").forGetter(SelectorComponent::pattern), AdventureCodecs.COMPONENT_CODEC.optionalFieldOf("separator").forGetter((Function<Object, Optional<Component>>)nullableGetter(SelectorComponent::separator))).apply(instance, (selector, component) -> Component.selector(selector, component.orElse(null))));
        STORAGE_DATA_SOURCE_TYPE = new DataSourceType<StorageDataSource>(RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.KEY_CODEC.fieldOf("storage").forGetter(StorageDataSource::storage)).apply(instance, StorageDataSource::new)), "storage");
        BLOCK_DATA_SOURCE_TYPE = new DataSourceType<BlockDataSource>(RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("block").forGetter(BlockDataSource::posPattern)).apply(instance, BlockDataSource::new)), "block");
        ENTITY_DATA_SOURCE_TYPE = new DataSourceType<EntityDataSource>(RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("entity").forGetter(EntityDataSource::selectorPattern)).apply(instance, EntityDataSource::new)), "entity");
        NBT_COMPONENT_DATA_SOURCE_MAPPER = new ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends NbtComponentDataSource>>();
        for (final DataSourceType<?> type : List.of(AdventureCodecs.ENTITY_DATA_SOURCE_TYPE, (DataSourceType<EntityDataSource>)AdventureCodecs.BLOCK_DATA_SOURCE_TYPE, (DataSourceType<EntityDataSource>)AdventureCodecs.STORAGE_DATA_SOURCE_TYPE)) {
            AdventureCodecs.NBT_COMPONENT_DATA_SOURCE_MAPPER.put(type.id(), (MapCodec<? extends NbtComponentDataSource>)type.codec());
        }
        NBT_COMPONENT_DATA_SOURCE_CODEC = ComponentSerialization.createLegacyComponentMatcher(AdventureCodecs.NBT_COMPONENT_DATA_SOURCE_MAPPER, source -> source.type().codec(), "source");
        NBT_COMPONENT_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("nbt").forGetter(NBTComponent::nbtPath), Codec.BOOL.lenientOptionalFieldOf("interpret", false).forGetter(NBTComponent::interpret), AdventureCodecs.COMPONENT_CODEC.lenientOptionalFieldOf("separator").forGetter((Function<Object, Optional<Component>>)nullableGetter(NBTComponent::separator)), AdventureCodecs.NBT_COMPONENT_DATA_SOURCE_CODEC.forGetter(nbtComponent -> {
            if (nbtComponent instanceof final EntityNBTComponent entityNBTComponent) {
                return (StorageDataSource)new EntityDataSource(entityNBTComponent.selector());
            }
            else if (nbtComponent instanceof final BlockNBTComponent blockNBTComponent) {
                return (StorageDataSource)new BlockDataSource(blockNBTComponent.pos().asString());
            }
            else if (nbtComponent instanceof final StorageNBTComponent storageNBTComponent) {
                return new StorageDataSource(storageNBTComponent.storage());
            }
            else {
                throw new IllegalArgumentException(String.valueOf(nbtComponent) + " isn't a valid nbt component");
            }
        })).apply(instance, (nbtPath, interpret, separator, dataSource) -> ((NBTComponentBuilder<C, NBTComponentBuilder<NBTComponent, ComponentBuilder<NBTComponent, B>>>)dataSource.builder().nbtPath(nbtPath)).interpret(interpret).separator(separator.orElse(null)).build()));
        final MapCodec<TextComponent> text_COMPONENT_MAP_CODEC = AdventureCodecs.TEXT_COMPONENT_MAP_CODEC;
        obj = TextComponent.class;
        Objects.requireNonNull(obj);
        PLAIN = new ComponentType<TextComponent>((MapCodec<Component>)text_COMPONENT_MAP_CODEC, (Predicate<Component>)obj::isInstance, "text");
        final MapCodec<TranslatableComponent> translatable_COMPONENT_MAP_CODEC = AdventureCodecs.TRANSLATABLE_COMPONENT_MAP_CODEC;
        final Class<TranslatableComponent> obj2 = TranslatableComponent.class;
        Objects.requireNonNull(obj2);
        TRANSLATABLE = new ComponentType<TranslatableComponent>((MapCodec<Component>)translatable_COMPONENT_MAP_CODEC, (Predicate<Component>)obj2::isInstance, "translatable");
        final MapCodec<KeybindComponent> keybind_COMPONENT_MAP_CODEC = AdventureCodecs.KEYBIND_COMPONENT_MAP_CODEC;
        final Class<KeybindComponent> obj3 = KeybindComponent.class;
        Objects.requireNonNull(obj3);
        KEYBIND = new ComponentType<KeybindComponent>((MapCodec<Component>)keybind_COMPONENT_MAP_CODEC, (Predicate<Component>)obj3::isInstance, "keybind");
        final MapCodec<ObjectComponent> object_COMPONENT_MAP_CODEC = AdventureCodecs.OBJECT_COMPONENT_MAP_CODEC;
        final Class<ObjectComponent> obj4 = ObjectComponent.class;
        Objects.requireNonNull(obj4);
        OBJECT = new ComponentType<ObjectComponent>((MapCodec<Component>)object_COMPONENT_MAP_CODEC, (Predicate<Component>)obj4::isInstance, "object");
        final MapCodec<ScoreComponent> score_COMPONENT_MAP_CODEC = AdventureCodecs.SCORE_COMPONENT_MAP_CODEC;
        final Class<ScoreComponent> obj5 = ScoreComponent.class;
        Objects.requireNonNull(obj5);
        SCORE = new ComponentType<ScoreComponent>((MapCodec<Component>)score_COMPONENT_MAP_CODEC, (Predicate<Component>)obj5::isInstance, "score");
        final MapCodec<SelectorComponent> selector_COMPONENT_MAP_CODEC = AdventureCodecs.SELECTOR_COMPONENT_MAP_CODEC;
        final Class<SelectorComponent> obj6 = SelectorComponent.class;
        Objects.requireNonNull(obj6);
        SELECTOR = new ComponentType<SelectorComponent>((MapCodec<Component>)selector_COMPONENT_MAP_CODEC, (Predicate<Component>)obj6::isInstance, "selector");
        final MapCodec<NBTComponent<?, ?>> nbt_COMPONENT_MAP_CODEC = AdventureCodecs.NBT_COMPONENT_MAP_CODEC;
        final Class<NBTComponent> obj7 = NBTComponent.class;
        Objects.requireNonNull(obj7);
        NBT = new ComponentType<NBTComponent<?, ?>>((MapCodec<Component>)nbt_COMPONENT_MAP_CODEC, (Predicate<Component>)obj7::isInstance, "nbt");
        BINARY_TAG_HOLDER_COMPOUND_CODEC = CompoundTag.CODEC.flatComapMap((Function<? super CompoundTag, ? extends BinaryTagHolder>)PaperAdventure::asBinaryTagHolder, api -> {
            try {
                final Tag tag3 = api.get(PaperAdventure.NBT_CODEC);
                if (tag3 instanceof final CompoundTag compoundTag) {
                    return DataResult.success(compoundTag);
                }
                else {
                    return DataResult.error(() -> "Expected a CompoundTag, but got " + tag.getClass().getSimpleName());
                }
            }
            catch (final CommandSyntaxException e2) {
                final CommandSyntaxException obj9;
                Objects.requireNonNull(obj9);
                return DataResult.error(obj9::getMessage);
            }
        });
    }
    
    record ClickEventType(MapCodec<ClickEvent> codec, String id) implements StringRepresentable {
        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
    
    record HoverEventType<V>(MapCodec<HoverEvent<V>> codec, String id) implements StringRepresentable {
        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
    
    record StorageDataSource(Key storage) implements NbtComponentDataSource {
        @Override
        public NBTComponentBuilder<?, ?> builder() {
            return Component.storageNBT().storage(this.storage());
        }
        
        @Override
        public DataSourceType<?> type() {
            return AdventureCodecs.STORAGE_DATA_SOURCE_TYPE;
        }
    }
    
    record BlockDataSource(String posPattern) implements NbtComponentDataSource {
        @Override
        public NBTComponentBuilder<?, ?> builder() {
            return Component.blockNBT().pos(BlockNBTComponent.Pos.fromString(this.posPattern));
        }
        
        @Override
        public DataSourceType<?> type() {
            return AdventureCodecs.BLOCK_DATA_SOURCE_TYPE;
        }
    }
    
    record EntityDataSource(String selectorPattern) implements NbtComponentDataSource {
        @Override
        public NBTComponentBuilder<?, ?> builder() {
            return Component.entityNBT().selector(this.selectorPattern());
        }
        
        @Override
        public DataSourceType<?> type() {
            return AdventureCodecs.ENTITY_DATA_SOURCE_TYPE;
        }
    }
    
    record DataSourceType<D extends NbtComponentDataSource>(MapCodec<D> codec, String id) implements StringRepresentable {
        @Override
        public String getSerializedName() {
            return this.id();
        }
    }
    
    record ComponentType<C extends Component>(MapCodec<C> codec, Predicate<Component> test, String id) implements StringRepresentable {
        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
    
    interface NbtComponentDataSource
    {
        NBTComponentBuilder<?, ?> builder();
        
        DataSourceType<?> type();
    }
}
