/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.papermc.paper.adventure.AdventureCodecs;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.PaperDialog;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.body.ItemDialogBody;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import io.papermc.paper.registry.data.dialog.input.BooleanDialogInput;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.NumberRangeDialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.util.PaperCodecs;
import java.lang.runtime.SwitchBootstraps;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dialog.action.ParsedTemplate;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

public final class PaperDialogCodecs {
    private static final MapCodec<DialogAction.CommandTemplateAction> COMMAND_TEMPLATE_ACTION_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)Codec.STRING.fieldOf("template")).forGetter(DialogAction.CommandTemplateAction::template)).apply((Applicative<DialogAction.CommandTemplateAction, ?>)instance, DialogAction::commandTemplate));
    private static final MapCodec<DialogAction.CustomClickAction> CUSTOM_ALL_ACTION_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)AdventureCodecs.KEY_CODEC.fieldOf("id")).forGetter(DialogAction.CustomClickAction::id), AdventureCodecs.BINARY_TAG_HOLDER_COMPOUND_CODEC.optionalFieldOf("additions").forGetter(action -> Optional.ofNullable(action.additions()))).apply((Applicative<DialogAction.CustomClickAction, ?>)instance, (key, binaryTagHolder) -> DialogAction.customClick(key, binaryTagHolder.orElse(null))));
    private static final Map<AdventureCodecs.ClickEventType, MapCodec<DialogAction.StaticAction>> STATIC_ACTION_CODECS = Arrays.stream(AdventureCodecs.CLICK_EVENT_TYPES.get()).collect(Collectors.toMap(Function.identity(), type -> type.codec().xmap(DialogAction::staticAction, DialogAction.StaticAction::value)));
    private static final Registry<MapCodec<? extends DialogAction>> DIALOG_ACTION_TYPES = Util.make(() -> {
        MappedRegistry registry = new MappedRegistry(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("paper", "dialog_action_type")), Lifecycle.experimental());
        STATIC_ACTION_CODECS.forEach((clickType, actionCodec) -> Registry.register(registry, clickType.getSerializedName(), actionCodec));
        Registry.register(registry, "dynamic/run_command", COMMAND_TEMPLATE_ACTION_CODEC);
        Registry.register(registry, "dynamic/custom", CUSTOM_ALL_ACTION_CODEC);
        return registry.freeze();
    });
    private static final Function<DialogAction, MapCodec<? extends DialogAction>> GET_DIALOG_ACTION_TYPE = dialogAction -> {
        DialogAction dialogAction2 = dialogAction;
        Objects.requireNonNull(dialogAction2);
        DialogAction selector0$temp = dialogAction2;
        int index$1 = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{DialogAction.CommandTemplateAction.class, DialogAction.CustomClickAction.class, DialogAction.StaticAction.class}, (Object)selector0$temp, index$1)) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                DialogAction.CommandTemplateAction $ = (DialogAction.CommandTemplateAction)selector0$temp;
                yield COMMAND_TEMPLATE_ACTION_CODEC;
            }
            case 1 -> {
                DialogAction.CustomClickAction $ = (DialogAction.CustomClickAction)selector0$temp;
                yield CUSTOM_ALL_ACTION_CODEC;
            }
            case 2 -> {
                DialogAction.StaticAction action = (DialogAction.StaticAction)selector0$temp;
                yield STATIC_ACTION_CODECS.get(AdventureCodecs.GET_CLICK_EVENT_TYPE.apply(action.value()));
            }
        };
    };
    private static final Codec<DialogAction> DIALOG_ACTION_CODEC = DIALOG_ACTION_TYPES.byNameCodec().dispatch(GET_DIALOG_ACTION_TYPE, Function.identity());
    public static final Codec<ActionButton> ACTION_BUTTON_CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)AdventureCodecs.COMPONENT_CODEC.fieldOf("label")).forGetter(ActionButton::label), AdventureCodecs.COMPONENT_CODEC.optionalFieldOf("tooltip").forGetter(button -> Optional.ofNullable(button.tooltip())), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 150).forGetter(ActionButton::width), DIALOG_ACTION_CODEC.optionalFieldOf("action").forGetter(button -> Optional.ofNullable(button.action()))).apply((Applicative<ActionButton, ?>)instance, (label, tooltip, width, action) -> ActionButton.create(label, tooltip.orElse(null), width, action.orElse(null))));
    private static final MapCodec<PlainMessageDialogBody> PLAIN_MESSAGE_BODY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)AdventureCodecs.COMPONENT_CODEC.fieldOf("contents")).forGetter(PlainMessageDialogBody::contents), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(PlainMessageDialogBody::width)).apply((Applicative<PlainMessageDialogBody, ?>)instance, DialogBody::plainMessage));
    private static final Codec<PlainMessageDialogBody> SIMPLE_PLAIN_MESSAGE_BODY_CODEC = Codec.withAlternative(PLAIN_MESSAGE_BODY_CODEC.codec(), AdventureCodecs.COMPONENT_CODEC, component -> DialogBody.plainMessage(component, 200));
    private static final MapCodec<ItemDialogBody> ITEM_BODY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)ItemStack.STRICT_CODEC.xmap(CraftItemStack::asBukkitCopy, CraftItemStack::asNMSCopy).fieldOf("item")).forGetter(ItemDialogBody::item), SIMPLE_PLAIN_MESSAGE_BODY_CODEC.optionalFieldOf("description").forGetter(body -> Optional.ofNullable(body.description())), Codec.BOOL.optionalFieldOf("show_decorations", true).forGetter(ItemDialogBody::showDecorations), Codec.BOOL.optionalFieldOf("show_tooltip", true).forGetter(ItemDialogBody::showTooltip), ExtraCodecs.intRange(1, 256).optionalFieldOf("width", 16).forGetter(ItemDialogBody::width), ExtraCodecs.intRange(1, 256).optionalFieldOf("height", 16).forGetter(ItemDialogBody::height)).apply((Applicative<ItemDialogBody, ?>)instance, (itemStack, plainMessageBody, showDecorations, showTooltip, width, height) -> DialogBody.item(itemStack, plainMessageBody.orElse(null), showDecorations, showTooltip, width, height)));
    private static final Registry<MapCodec<? extends DialogBody>> DIALOG_BODY_TYPES = Util.make(() -> {
        MappedRegistry registry = new MappedRegistry(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("paper", "dialog_body_type")), Lifecycle.experimental());
        Registry.register(registry, "item", ITEM_BODY_CODEC);
        Registry.register(registry, "plain_message", PLAIN_MESSAGE_BODY_CODEC);
        return registry.freeze();
    });
    private static final Function<DialogBody, MapCodec<? extends DialogBody>> GET_DIALOG_BODY_TYPE = dialogAction -> {
        DialogBody dialogBody = dialogAction;
        Objects.requireNonNull(dialogBody);
        DialogBody selector0$temp = dialogBody;
        int index$1 = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{PlainMessageDialogBody.class, ItemDialogBody.class}, (Object)selector0$temp, index$1)) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                PlainMessageDialogBody $ = (PlainMessageDialogBody)selector0$temp;
                yield PLAIN_MESSAGE_BODY_CODEC;
            }
            case 1 -> {
                ItemDialogBody $ = (ItemDialogBody)selector0$temp;
                yield ITEM_BODY_CODEC;
            }
        };
    };
    private static final Codec<DialogBody> DIALOG_BODY_CODEC = DIALOG_BODY_TYPES.byNameCodec().dispatch(GET_DIALOG_BODY_TYPE, Function.identity());
    private static final Codec<List<DialogBody>> DIALOG_BODY_LIST_CODEC = ExtraCodecs.compactListCodec(DIALOG_BODY_CODEC);
    private static final MapCodec<BooleanDialogInput> BOOLEAN_DIALOG_INPUT_TYPE_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)ParsedTemplate.VARIABLE_CODEC.fieldOf("key")).forGetter(DialogInput::key), ((MapCodec)AdventureCodecs.COMPONENT_CODEC.fieldOf("label")).forGetter(BooleanDialogInput::label), Codec.BOOL.optionalFieldOf("initial", false).forGetter(BooleanDialogInput::initial), Codec.STRING.optionalFieldOf("on_true", "true").forGetter(BooleanDialogInput::onTrue), Codec.STRING.optionalFieldOf("on_false", "false").forGetter(BooleanDialogInput::onFalse)).apply((Applicative<BooleanDialogInput, ?>)instance, DialogInput::bool));
    private static final MapCodec<NumberRangeDialogInput> NUMBER_RANGE_INPUT_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)ParsedTemplate.VARIABLE_CODEC.fieldOf("key")).forGetter(DialogInput::key), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(NumberRangeDialogInput::width), ((MapCodec)AdventureCodecs.COMPONENT_CODEC.fieldOf("label")).forGetter(NumberRangeDialogInput::label), Codec.STRING.optionalFieldOf("label_format", "options.generic_value").forGetter(NumberRangeDialogInput::labelFormat), ((MapCodec)Codec.FLOAT.fieldOf("start")).forGetter(NumberRangeDialogInput::start), ((MapCodec)Codec.FLOAT.fieldOf("end")).forGetter(NumberRangeDialogInput::end), Codec.FLOAT.optionalFieldOf("initial").forGetter(type -> Optional.ofNullable(type.initial())), ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("step").forGetter(type -> Optional.ofNullable(type.step()))).apply((Applicative<NumberRangeDialogInput, ?>)instance, (key, width, label, labelFormat, start, end, initial, step) -> DialogInput.numberRange(key, width, label, labelFormat, start.floatValue(), end.floatValue(), initial.orElse(null), step.orElse(null))));
    private static final Codec<SingleOptionDialogInput.OptionEntry> SINGLE_OPTION_DIALOG_INPUT_ENTRY_FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.STRING.fieldOf("id")).forGetter(SingleOptionDialogInput.OptionEntry::id), AdventureCodecs.COMPONENT_CODEC.optionalFieldOf("display").forGetter(entry -> Optional.ofNullable(entry.display())), Codec.BOOL.optionalFieldOf("initial", false).forGetter(SingleOptionDialogInput.OptionEntry::initial)).apply((Applicative<SingleOptionDialogInput.OptionEntry, ?>)instance, (id, display, initial) -> SingleOptionDialogInput.OptionEntry.create(id, display.orElse(null), initial)));
    private static final Codec<SingleOptionDialogInput.OptionEntry> SINGLE_OPTION_DIALOG_INPUT_ENTRY_CODEC = Codec.withAlternative(SINGLE_OPTION_DIALOG_INPUT_ENTRY_FULL_CODEC, Codec.STRING, string -> SingleOptionDialogInput.OptionEntry.create(string, null, false));
    private static final MapCodec<SingleOptionDialogInput> SINGLE_OPTION_DIALOG_INPUT_TYPE_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)ParsedTemplate.VARIABLE_CODEC.fieldOf("key")).forGetter(DialogInput::key), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(SingleOptionDialogInput::width), ((MapCodec)ExtraCodecs.nonEmptyList(SINGLE_OPTION_DIALOG_INPUT_ENTRY_CODEC.listOf()).fieldOf("options")).forGetter(SingleOptionDialogInput::entries), ((MapCodec)AdventureCodecs.COMPONENT_CODEC.fieldOf("label")).forGetter(SingleOptionDialogInput::label), Codec.BOOL.optionalFieldOf("label_visible", true).forGetter(SingleOptionDialogInput::labelVisible)).apply((Applicative<SingleOptionDialogInput, ?>)instance, DialogInput::singleOption));
    private static final Codec<TextDialogInput.MultilineOptions> TEXT_DIALOG_INPUT_MULTILINE_OPTIONS_CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_lines").forGetter(options -> Optional.ofNullable(options.maxLines())), ExtraCodecs.intRange(1, 512).optionalFieldOf("height").forGetter(options -> Optional.ofNullable(options.height()))).apply((Applicative<TextDialogInput.MultilineOptions, ?>)instance, (maxLines, height) -> TextDialogInput.MultilineOptions.create(maxLines.orElse(null), height.orElse(null))));
    private static final MapCodec<TextDialogInput> TEXT_DIALOG_INPUT_TYPE_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)ParsedTemplate.VARIABLE_CODEC.fieldOf("key")).forGetter(DialogInput::key), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(TextDialogInput::width), ((MapCodec)AdventureCodecs.COMPONENT_CODEC.fieldOf("label")).forGetter(TextDialogInput::label), Codec.BOOL.optionalFieldOf("label_visible", true).forGetter(TextDialogInput::labelVisible), Codec.STRING.optionalFieldOf("initial", "").forGetter(TextDialogInput::initial), ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_length", 32).forGetter(TextDialogInput::maxLength), TEXT_DIALOG_INPUT_MULTILINE_OPTIONS_CODEC.optionalFieldOf("multiline").forGetter(inputType -> Optional.ofNullable(inputType.multiline()))).apply((Applicative<TextDialogInput, ?>)instance, (key, width, label, labelVisible, initial, maxLength, multilineOptions) -> DialogInput.text(key, width, label, labelVisible, initial, maxLength, multilineOptions.orElse(null))));
    private static final Registry<MapCodec<? extends DialogInput>> DIALOG_INPUT_TYPES = Util.make(() -> {
        MappedRegistry registry = new MappedRegistry(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("paper", "dialog_input_type")), Lifecycle.experimental());
        Registry.register(registry, "boolean", BOOLEAN_DIALOG_INPUT_TYPE_MAP_CODEC);
        Registry.register(registry, "number_range", NUMBER_RANGE_INPUT_MAP_CODEC);
        Registry.register(registry, "single_option", SINGLE_OPTION_DIALOG_INPUT_TYPE_MAP_CODEC);
        Registry.register(registry, "text", TEXT_DIALOG_INPUT_TYPE_MAP_CODEC);
        return registry.freeze();
    });
    private static final Function<DialogInput, MapCodec<? extends DialogInput>> GET_DIALOG_INPUT_TYPE_TYPE = dialogAction -> {
        DialogInput dialogInput = dialogAction;
        Objects.requireNonNull(dialogInput);
        DialogInput selector0$temp = dialogInput;
        int index$1 = 0;
        return switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{TextDialogInput.class, SingleOptionDialogInput.class, NumberRangeDialogInput.class, BooleanDialogInput.class}, (Object)selector0$temp, index$1)) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                TextDialogInput $ = (TextDialogInput)selector0$temp;
                yield TEXT_DIALOG_INPUT_TYPE_MAP_CODEC;
            }
            case 1 -> {
                SingleOptionDialogInput $ = (SingleOptionDialogInput)selector0$temp;
                yield SINGLE_OPTION_DIALOG_INPUT_TYPE_MAP_CODEC;
            }
            case 2 -> {
                NumberRangeDialogInput $ = (NumberRangeDialogInput)selector0$temp;
                yield NUMBER_RANGE_INPUT_MAP_CODEC;
            }
            case 3 -> {
                BooleanDialogInput $ = (BooleanDialogInput)selector0$temp;
                yield BOOLEAN_DIALOG_INPUT_TYPE_MAP_CODEC;
            }
        };
    };
    private static final Codec<DialogInput> DIALOG_INPUT_CODEC = DIALOG_INPUT_TYPES.byNameCodec().dispatchMap(GET_DIALOG_INPUT_TYPE_TYPE, Function.identity()).codec();
    public static final Codec<DialogBase> DIALOG_BASE_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)AdventureCodecs.COMPONENT_CODEC.fieldOf("title")).forGetter(DialogBase::title), AdventureCodecs.COMPONENT_CODEC.optionalFieldOf("external_title").forGetter(base -> Optional.ofNullable(base.externalTitle())), Codec.BOOL.optionalFieldOf("can_close_with_escape", true).forGetter(DialogBase::canCloseWithEscape), Codec.BOOL.optionalFieldOf("pause", true).forGetter(DialogBase::pause), AdventureCodecs.indexCodec(DialogBase.DialogAfterAction.NAMES).optionalFieldOf("after_action", DialogBase.DialogAfterAction.CLOSE).forGetter(DialogBase::afterAction), DIALOG_BODY_LIST_CODEC.optionalFieldOf("body", List.of()).forGetter(DialogBase::body), DIALOG_INPUT_CODEC.listOf().optionalFieldOf("inputs", List.of()).forGetter(DialogBase::inputs)).apply((Applicative<DialogBase, ?>)instance, (title, externalTitle, canCloseWithEsc, pause, afterAction, body, inputs) -> DialogBase.create(title, externalTitle.orElse(null), canCloseWithEsc, pause, afterAction, body, inputs))).codec();
    public static final Codec<Dialog> DIALOG_CODEC = Codec.of(net.minecraft.server.dialog.Dialog.CODEC.comap(PaperDialog::bukkitToMinecraftHolder), PaperCodecs.registryFileDecoderFor(net.minecraft.server.dialog.Dialog.DIRECT_CODEC, PaperDialog::minecraftHolderToBukkit, RegistryKey.DIALOG, true));
    private static transient /* synthetic */ String PHQdIwCqdA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperDialogCodecs() {
    }
}

