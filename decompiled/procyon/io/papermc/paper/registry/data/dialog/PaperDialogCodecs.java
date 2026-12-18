// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.core.Holder;
import com.mojang.serialization.Decoder;
import io.papermc.paper.util.PaperCodecs;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.dialog.PaperDialog;
import net.minecraft.util.Util;
import java.util.stream.Collectors;
import java.util.Arrays;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.event.ClickEvent;
import java.util.function.BiFunction;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.MapDecoder;
import com.mojang.datafixers.util.Function5;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.server.dialog.action.ParsedTemplate;
import net.minecraft.core.MappedRegistry;
import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import java.util.Objects;
import com.mojang.datafixers.kinds.Applicative;
import net.kyori.adventure.text.Component;
import java.util.Optional;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.NumberRangeDialogInput;
import io.papermc.paper.registry.data.dialog.input.BooleanDialogInput;
import java.util.List;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.body.ItemDialogBody;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.Registry;
import io.papermc.paper.adventure.AdventureCodecs;
import java.util.Map;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import com.mojang.serialization.MapCodec;

public final class PaperDialogCodecs
{
    private static final MapCodec<DialogAction.CommandTemplateAction> COMMAND_TEMPLATE_ACTION_CODEC;
    private static final MapCodec<DialogAction.CustomClickAction> CUSTOM_ALL_ACTION_CODEC;
    private static final Map<AdventureCodecs.ClickEventType, MapCodec<DialogAction.StaticAction>> STATIC_ACTION_CODECS;
    private static final Registry<MapCodec<? extends DialogAction>> DIALOG_ACTION_TYPES;
    private static final Function<DialogAction, MapCodec<? extends DialogAction>> GET_DIALOG_ACTION_TYPE;
    private static final Codec<DialogAction> DIALOG_ACTION_CODEC;
    public static final Codec<ActionButton> ACTION_BUTTON_CODEC;
    private static final MapCodec<PlainMessageDialogBody> PLAIN_MESSAGE_BODY_CODEC;
    private static final Codec<PlainMessageDialogBody> SIMPLE_PLAIN_MESSAGE_BODY_CODEC;
    private static final MapCodec<ItemDialogBody> ITEM_BODY_CODEC;
    private static final Registry<MapCodec<? extends DialogBody>> DIALOG_BODY_TYPES;
    private static final Function<DialogBody, MapCodec<? extends DialogBody>> GET_DIALOG_BODY_TYPE;
    private static final Codec<DialogBody> DIALOG_BODY_CODEC;
    private static final Codec<List<DialogBody>> DIALOG_BODY_LIST_CODEC;
    private static final MapCodec<BooleanDialogInput> BOOLEAN_DIALOG_INPUT_TYPE_MAP_CODEC;
    private static final MapCodec<NumberRangeDialogInput> NUMBER_RANGE_INPUT_MAP_CODEC;
    private static final Codec<SingleOptionDialogInput.OptionEntry> SINGLE_OPTION_DIALOG_INPUT_ENTRY_FULL_CODEC;
    private static final Codec<SingleOptionDialogInput.OptionEntry> SINGLE_OPTION_DIALOG_INPUT_ENTRY_CODEC;
    private static final MapCodec<SingleOptionDialogInput> SINGLE_OPTION_DIALOG_INPUT_TYPE_MAP_CODEC;
    private static final Codec<TextDialogInput.MultilineOptions> TEXT_DIALOG_INPUT_MULTILINE_OPTIONS_CODEC;
    private static final MapCodec<TextDialogInput> TEXT_DIALOG_INPUT_TYPE_MAP_CODEC;
    private static final Registry<MapCodec<? extends DialogInput>> DIALOG_INPUT_TYPES;
    private static final Function<DialogInput, MapCodec<? extends DialogInput>> GET_DIALOG_INPUT_TYPE_TYPE;
    private static final Codec<DialogInput> DIALOG_INPUT_CODEC;
    public static final Codec<DialogBase> DIALOG_BASE_CODEC;
    public static final Codec<Dialog> DIALOG_CODEC;
    
    private PaperDialogCodecs() {
    }
    
    static {
        COMMAND_TEMPLATE_ACTION_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("template").forGetter(DialogAction.CommandTemplateAction::template)).apply(instance, DialogAction::commandTemplate));
        CUSTOM_ALL_ACTION_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.KEY_CODEC.fieldOf("id").forGetter(DialogAction.CustomClickAction::id), AdventureCodecs.BINARY_TAG_HOLDER_COMPOUND_CODEC.optionalFieldOf("additions").forGetter(action -> Optional.ofNullable(action.additions()))).apply(instance, (key, binaryTagHolder) -> DialogAction.customClick(key, binaryTagHolder.orElse(null))));
        STATIC_ACTION_CODECS = Arrays.stream(AdventureCodecs.CLICK_EVENT_TYPES.get()).collect(Collectors.toMap((Function<? super AdventureCodecs.ClickEventType, ? extends AdventureCodecs.ClickEventType>)Function.identity(), type -> type.codec().xmap((Function<? super ClickEvent, ?>)DialogAction::staticAction, (Function<? super Object, ? extends ClickEvent>)DialogAction.StaticAction::value)));
        DIALOG_ACTION_TYPES = Util.make(() -> {
            final MappedRegistry<Object> registry = new MappedRegistry<Object>(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("paper", "dialog_action_type")), Lifecycle.experimental());
            PaperDialogCodecs.STATIC_ACTION_CODECS.forEach((clickType, actionCodec) -> Registry.register(registry, clickType.getSerializedName(), actionCodec));
            Registry.register(registry, "dynamic/run_command", PaperDialogCodecs.COMMAND_TEMPLATE_ACTION_CODEC);
            Registry.register(registry, "dynamic/custom", PaperDialogCodecs.CUSTOM_ALL_ACTION_CODEC);
            return registry.freeze();
        });
        GET_DIALOG_ACTION_TYPE = (dialogAction -> {
            Objects.requireNonNull(dialogAction);
            final DialogAction selector0$temp = dialogAction;
            final boolean index$1 = false;
            return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_52.invoke(selector0$temp, index$1)) {
                default -> throw new MatchException(null, null);
                case 0 -> {
                    final DialogAction.CommandTemplateAction $ = (DialogAction.CommandTemplateAction)selector0$temp;
                    yield PaperDialogCodecs.COMMAND_TEMPLATE_ACTION_CODEC;
                }
                case 1 -> {
                    final DialogAction.CustomClickAction $2 = (DialogAction.CustomClickAction)selector0$temp;
                    yield PaperDialogCodecs.CUSTOM_ALL_ACTION_CODEC;
                }
                case 2 -> {
                    final DialogAction.StaticAction action2 = (DialogAction.StaticAction)selector0$temp;
                    yield PaperDialogCodecs.STATIC_ACTION_CODECS.get(AdventureCodecs.GET_CLICK_EVENT_TYPE.apply(action2.value()));
                }
            };
        });
        DIALOG_ACTION_CODEC = PaperDialogCodecs.DIALOG_ACTION_TYPES.byNameCodec().dispatch((Function<? super DialogAction, ? extends MapCodec<? extends DialogAction>>)PaperDialogCodecs.GET_DIALOG_ACTION_TYPE, (Function<? super MapCodec<? extends DialogAction>, ? extends MapCodec<? extends DialogAction>>)Function.identity());
        ACTION_BUTTON_CODEC = RecordCodecBuilder.create(instance -> instance.group(AdventureCodecs.COMPONENT_CODEC.fieldOf("label").forGetter(ActionButton::label), AdventureCodecs.COMPONENT_CODEC.optionalFieldOf("tooltip").forGetter(button -> Optional.ofNullable(button.tooltip())), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 150).forGetter(ActionButton::width), PaperDialogCodecs.DIALOG_ACTION_CODEC.optionalFieldOf("action").forGetter(button -> Optional.ofNullable(button.action()))).apply(instance, (label, tooltip, width, action) -> ActionButton.create(label, tooltip.orElse(null), width, action.orElse(null))));
        PLAIN_MESSAGE_BODY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.COMPONENT_CODEC.fieldOf("contents").forGetter(PlainMessageDialogBody::contents), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(PlainMessageDialogBody::width)).apply(instance, DialogBody::plainMessage));
        SIMPLE_PLAIN_MESSAGE_BODY_CODEC = Codec.withAlternative(PaperDialogCodecs.PLAIN_MESSAGE_BODY_CODEC.codec(), AdventureCodecs.COMPONENT_CODEC, component -> DialogBody.plainMessage(component, 200));
        ITEM_BODY_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ItemStack.STRICT_CODEC.xmap((Function<? super ItemStack, ? extends org.bukkit.inventory.ItemStack>)CraftItemStack::asBukkitCopy, (Function<? super org.bukkit.inventory.ItemStack, ? extends ItemStack>)CraftItemStack::asNMSCopy).fieldOf("item").forGetter(ItemDialogBody::item), PaperDialogCodecs.SIMPLE_PLAIN_MESSAGE_BODY_CODEC.optionalFieldOf("description").forGetter(body -> Optional.ofNullable(body.description())), Codec.BOOL.optionalFieldOf("show_decorations", true).forGetter(ItemDialogBody::showDecorations), Codec.BOOL.optionalFieldOf("show_tooltip", true).forGetter(ItemDialogBody::showTooltip), ExtraCodecs.intRange(1, 256).optionalFieldOf("width", 16).forGetter(ItemDialogBody::width), ExtraCodecs.intRange(1, 256).optionalFieldOf("height", 16).forGetter(ItemDialogBody::height)).apply(instance, (itemStack, plainMessageBody, showDecorations, showTooltip, width, height) -> DialogBody.item(itemStack, plainMessageBody.orElse(null), showDecorations, showTooltip, width, height)));
        DIALOG_BODY_TYPES = Util.make(() -> {
            final MappedRegistry<Object> registry2 = new MappedRegistry<Object>(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("paper", "dialog_body_type")), Lifecycle.experimental());
            Registry.register(registry2, "item", PaperDialogCodecs.ITEM_BODY_CODEC);
            Registry.register(registry2, "plain_message", PaperDialogCodecs.PLAIN_MESSAGE_BODY_CODEC);
            return registry2.freeze();
        });
        GET_DIALOG_BODY_TYPE = (dialogAction -> {
            Objects.requireNonNull(dialogAction);
            final DialogBody selector0$temp2 = dialogAction;
            final boolean index$2 = false;
            return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_53.invoke(selector0$temp2, index$2)) {
                default -> throw new MatchException(null, null);
                case 0 -> {
                    final PlainMessageDialogBody $3 = (PlainMessageDialogBody)selector0$temp2;
                    yield PaperDialogCodecs.PLAIN_MESSAGE_BODY_CODEC;
                }
                case 1 -> {
                    final ItemDialogBody $4 = (ItemDialogBody)selector0$temp2;
                    yield PaperDialogCodecs.ITEM_BODY_CODEC;
                }
            };
        });
        DIALOG_BODY_CODEC = PaperDialogCodecs.DIALOG_BODY_TYPES.byNameCodec().dispatch((Function<? super DialogBody, ? extends MapCodec<? extends DialogBody>>)PaperDialogCodecs.GET_DIALOG_BODY_TYPE, (Function<? super MapCodec<? extends DialogBody>, ? extends MapCodec<? extends DialogBody>>)Function.identity());
        DIALOG_BODY_LIST_CODEC = ExtraCodecs.compactListCodec(PaperDialogCodecs.DIALOG_BODY_CODEC);
        BOOLEAN_DIALOG_INPUT_TYPE_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ParsedTemplate.VARIABLE_CODEC.fieldOf("key").forGetter(DialogInput::key), AdventureCodecs.COMPONENT_CODEC.fieldOf("label").forGetter(BooleanDialogInput::label), Codec.BOOL.optionalFieldOf("initial", false).forGetter(BooleanDialogInput::initial), Codec.STRING.optionalFieldOf("on_true", "true").forGetter(BooleanDialogInput::onTrue), Codec.STRING.optionalFieldOf("on_false", "false").forGetter(BooleanDialogInput::onFalse)).apply(instance, DialogInput::bool));
        NUMBER_RANGE_INPUT_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ParsedTemplate.VARIABLE_CODEC.fieldOf("key").forGetter(DialogInput::key), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(NumberRangeDialogInput::width), AdventureCodecs.COMPONENT_CODEC.fieldOf("label").forGetter(NumberRangeDialogInput::label), Codec.STRING.optionalFieldOf("label_format", "options.generic_value").forGetter(NumberRangeDialogInput::labelFormat), Codec.FLOAT.fieldOf("start").forGetter(NumberRangeDialogInput::start), Codec.FLOAT.fieldOf("end").forGetter(NumberRangeDialogInput::end), Codec.FLOAT.optionalFieldOf("initial").forGetter(type -> Optional.ofNullable(type.initial())), ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("step").forGetter(type -> Optional.ofNullable(type.step()))).apply(instance, (key, width, label, labelFormat, start, end, initial, step) -> DialogInput.numberRange(key, width, label, labelFormat, start, end, initial.orElse(null), step.orElse(null))));
        SINGLE_OPTION_DIALOG_INPUT_ENTRY_FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("id").forGetter(SingleOptionDialogInput.OptionEntry::id), AdventureCodecs.COMPONENT_CODEC.optionalFieldOf("display").forGetter(entry -> Optional.ofNullable(entry.display())), Codec.BOOL.optionalFieldOf("initial", false).forGetter(SingleOptionDialogInput.OptionEntry::initial)).apply(instance, (id, display, initial) -> SingleOptionDialogInput.OptionEntry.create(id, display.orElse(null), initial)));
        SINGLE_OPTION_DIALOG_INPUT_ENTRY_CODEC = Codec.withAlternative(PaperDialogCodecs.SINGLE_OPTION_DIALOG_INPUT_ENTRY_FULL_CODEC, (Codec<String>)Codec.STRING, string -> SingleOptionDialogInput.OptionEntry.create(string, null, false));
        SINGLE_OPTION_DIALOG_INPUT_TYPE_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ParsedTemplate.VARIABLE_CODEC.fieldOf("key").forGetter(DialogInput::key), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(SingleOptionDialogInput::width), ExtraCodecs.nonEmptyList(PaperDialogCodecs.SINGLE_OPTION_DIALOG_INPUT_ENTRY_CODEC.listOf()).fieldOf("options").forGetter(SingleOptionDialogInput::entries), AdventureCodecs.COMPONENT_CODEC.fieldOf("label").forGetter(SingleOptionDialogInput::label), Codec.BOOL.optionalFieldOf("label_visible", true).forGetter(SingleOptionDialogInput::labelVisible)).apply(instance, DialogInput::singleOption));
        TEXT_DIALOG_INPUT_MULTILINE_OPTIONS_CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_lines").forGetter(options -> Optional.ofNullable(options.maxLines())), ExtraCodecs.intRange(1, 512).optionalFieldOf("height").forGetter(options -> Optional.ofNullable(options.height()))).apply(instance, (maxLines, height) -> TextDialogInput.MultilineOptions.create(maxLines.orElse(null), height.orElse(null))));
        TEXT_DIALOG_INPUT_TYPE_MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ParsedTemplate.VARIABLE_CODEC.fieldOf("key").forGetter(DialogInput::key), net.minecraft.server.dialog.Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(TextDialogInput::width), AdventureCodecs.COMPONENT_CODEC.fieldOf("label").forGetter(TextDialogInput::label), Codec.BOOL.optionalFieldOf("label_visible", true).forGetter(TextDialogInput::labelVisible), Codec.STRING.optionalFieldOf("initial", "").forGetter(TextDialogInput::initial), ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_length", 32).forGetter(TextDialogInput::maxLength), PaperDialogCodecs.TEXT_DIALOG_INPUT_MULTILINE_OPTIONS_CODEC.optionalFieldOf("multiline").forGetter(inputType -> Optional.ofNullable(inputType.multiline()))).apply(instance, (key, width, label, labelVisible, initial, maxLength, multilineOptions) -> DialogInput.text(key, width, label, labelVisible, initial, maxLength, multilineOptions.orElse(null))));
        DIALOG_INPUT_TYPES = Util.make(() -> {
            final MappedRegistry<Object> registry3 = new MappedRegistry<Object>(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("paper", "dialog_input_type")), Lifecycle.experimental());
            Registry.register(registry3, "boolean", PaperDialogCodecs.BOOLEAN_DIALOG_INPUT_TYPE_MAP_CODEC);
            Registry.register(registry3, "number_range", PaperDialogCodecs.NUMBER_RANGE_INPUT_MAP_CODEC);
            Registry.register(registry3, "single_option", PaperDialogCodecs.SINGLE_OPTION_DIALOG_INPUT_TYPE_MAP_CODEC);
            Registry.register(registry3, "text", PaperDialogCodecs.TEXT_DIALOG_INPUT_TYPE_MAP_CODEC);
            return registry3.freeze();
        });
        GET_DIALOG_INPUT_TYPE_TYPE = (dialogAction -> {
            Objects.requireNonNull(dialogAction);
            final DialogInput selector0$temp3 = dialogAction;
            final boolean index$3 = false;
            return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_54.invoke(selector0$temp3, index$3)) {
                default -> throw new MatchException(null, null);
                case 0 -> {
                    final TextDialogInput $5 = (TextDialogInput)selector0$temp3;
                    yield PaperDialogCodecs.TEXT_DIALOG_INPUT_TYPE_MAP_CODEC;
                }
                case 1 -> {
                    final SingleOptionDialogInput $6 = (SingleOptionDialogInput)selector0$temp3;
                    yield PaperDialogCodecs.SINGLE_OPTION_DIALOG_INPUT_TYPE_MAP_CODEC;
                }
                case 2 -> {
                    final NumberRangeDialogInput $7 = (NumberRangeDialogInput)selector0$temp3;
                    yield PaperDialogCodecs.NUMBER_RANGE_INPUT_MAP_CODEC;
                }
                case 3 -> {
                    final BooleanDialogInput $8 = (BooleanDialogInput)selector0$temp3;
                    yield PaperDialogCodecs.BOOLEAN_DIALOG_INPUT_TYPE_MAP_CODEC;
                }
            };
        });
        DIALOG_INPUT_CODEC = PaperDialogCodecs.DIALOG_INPUT_TYPES.byNameCodec().dispatchMap((Function<? super DialogInput, ? extends MapCodec<? extends DialogInput>>)PaperDialogCodecs.GET_DIALOG_INPUT_TYPE_TYPE, (Function<? super MapCodec<? extends DialogInput>, ? extends MapCodec<? extends DialogInput>>)Function.identity()).codec();
        DIALOG_BASE_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AdventureCodecs.COMPONENT_CODEC.fieldOf("title").forGetter(DialogBase::title), AdventureCodecs.COMPONENT_CODEC.optionalFieldOf("external_title").forGetter(base -> Optional.ofNullable(base.externalTitle())), Codec.BOOL.optionalFieldOf("can_close_with_escape", true).forGetter(DialogBase::canCloseWithEscape), Codec.BOOL.optionalFieldOf("pause", true).forGetter(DialogBase::pause), AdventureCodecs.indexCodec(DialogBase.DialogAfterAction.NAMES).optionalFieldOf("after_action", DialogBase.DialogAfterAction.CLOSE).forGetter(DialogBase::afterAction), PaperDialogCodecs.DIALOG_BODY_LIST_CODEC.optionalFieldOf("body", List.of()).forGetter(DialogBase::body), PaperDialogCodecs.DIALOG_INPUT_CODEC.listOf().optionalFieldOf("inputs", List.of()).forGetter(DialogBase::inputs)).apply(instance, (title, externalTitle, canCloseWithEsc, pause, afterAction, body, inputs) -> DialogBase.create(title, externalTitle.orElse(null), canCloseWithEsc, pause, afterAction, body, inputs))).codec();
        DIALOG_CODEC = Codec.of(net.minecraft.server.dialog.Dialog.CODEC.comap((Function<? super Dialog, ?>)PaperDialog::bukkitToMinecraftHolder), (Decoder<Dialog>)PaperCodecs.registryFileDecoderFor((Decoder<?>)net.minecraft.server.dialog.Dialog.DIRECT_CODEC, (Function<? super Holder<Object>, A>)PaperDialog::minecraftHolderToBukkit, (RegistryKey<A>)RegistryKey.DIALOG, true));
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_49
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_49.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_49.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_49.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_49.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_49.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), TextDialogInput.class, SingleOptionDialogInput.class, NumberRangeDialogInput.class, BooleanDialogInput.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_49.fence = 1;
                ProcyonInvokeDynamicHelper_49.handle = handle;
                ProcyonInvokeDynamicHelper_49.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_49.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_50
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_50.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_50.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_50.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_50.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_50.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), PlainMessageDialogBody.class, ItemDialogBody.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_50.fence = 1;
                ProcyonInvokeDynamicHelper_50.handle = handle;
                ProcyonInvokeDynamicHelper_50.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_50.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_51
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_51.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_51.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_51.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_51.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_51.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DialogAction.CommandTemplateAction.class, DialogAction.CustomClickAction.class, DialogAction.StaticAction.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_51.fence = 1;
                ProcyonInvokeDynamicHelper_51.handle = handle;
                ProcyonInvokeDynamicHelper_51.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_51.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_52
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_52.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_52.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_52.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_52.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_52.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), DialogAction.CommandTemplateAction.class, DialogAction.CustomClickAction.class, DialogAction.StaticAction.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_52.fence = 1;
                ProcyonInvokeDynamicHelper_52.handle = handle;
                ProcyonInvokeDynamicHelper_52.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_52.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_53
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_53.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_53.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_53.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_53.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_53.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), PlainMessageDialogBody.class, ItemDialogBody.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_53.fence = 1;
                ProcyonInvokeDynamicHelper_53.handle = handle;
                ProcyonInvokeDynamicHelper_53.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_53.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_54
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_54.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_54.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_54.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_54.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_54.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), TextDialogInput.class, SingleOptionDialogInput.class, NumberRangeDialogInput.class, BooleanDialogInput.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_54.fence = 1;
                ProcyonInvokeDynamicHelper_54.handle = handle;
                ProcyonInvokeDynamicHelper_54.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_54.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
