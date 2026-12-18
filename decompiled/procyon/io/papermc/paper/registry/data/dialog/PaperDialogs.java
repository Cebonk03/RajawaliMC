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
import io.papermc.paper.registry.data.dialog.type.ServerLinksType;
import io.papermc.paper.registry.data.dialog.type.NoticeType;
import io.papermc.paper.registry.data.dialog.type.MultiActionType;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import io.papermc.paper.registry.data.dialog.type.DialogListType;
import io.papermc.paper.registry.data.dialog.type.ConfirmationType;
import net.minecraft.server.dialog.CommonDialogData;
import io.papermc.paper.registry.set.RegistrySet;
import net.minecraft.server.dialog.ServerLinksDialog;
import net.minecraft.server.dialog.NoticeDialog;
import net.minecraft.server.dialog.MultiActionDialog;
import java.util.function.Function;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import net.minecraft.server.dialog.DialogListDialog;
import net.minecraft.server.dialog.ConfirmationDialog;
import java.util.Objects;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.server.dialog.Dialog;

public final class PaperDialogs
{
    private PaperDialogs() {
    }
    
    public static DialogType extractType(final Dialog nmsDialog, final Conversions conversions) {
        final Function<net.minecraft.server.dialog.ActionButton, ActionButton> convertButton = (Function<net.minecraft.server.dialog.ActionButton, ActionButton>)(button -> conversions.convert(button, PaperDialogCodecs.ACTION_BUTTON_CODEC, net.minecraft.server.dialog.ActionButton.CODEC));
        Objects.requireNonNull(nmsDialog);
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_45.invoke(nmsDialog, false)) {
            case 0 -> {
                final ConfirmationDialog conf = (ConfirmationDialog)nmsDialog;
                yield DialogType.confirmation(convertButton.apply(conf.yesButton()), convertButton.apply(conf.noButton()));
            }
            case 1 -> {
                final DialogListDialog list = (DialogListDialog)nmsDialog;
                final RegistrySet<io.papermc.paper.dialog.Dialog> apiSet = PaperRegistrySets.convertToApiWithDirects(RegistryKey.DIALOG, list.dialogs());
                yield DialogType.dialogList(apiSet, list.exitAction().map((Function<? super net.minecraft.server.dialog.ActionButton, ? extends ActionButton>)convertButton).orElse(null), list.columns(), list.buttonWidth());
            }
            case 2 -> {
                final MultiActionDialog multi = (MultiActionDialog)nmsDialog;
                yield DialogType.multiAction(multi.actions().stream().map((Function<? super Object, ? extends ActionButton>)convertButton).toList(), multi.exitAction().map((Function<? super net.minecraft.server.dialog.ActionButton, ? extends ActionButton>)convertButton).orElse(null), multi.columns());
            }
            case 3 -> {
                final NoticeDialog notice = (NoticeDialog)nmsDialog;
                yield DialogType.notice(convertButton.apply(notice.action()));
            }
            case 4 -> {
                final ServerLinksDialog links = (ServerLinksDialog)nmsDialog;
                yield DialogType.serverLinks(links.exitAction().map((Function<? super net.minecraft.server.dialog.ActionButton, ? extends ActionButton>)convertButton).orElse(null), links.columns(), links.buttonWidth());
            }
            default -> throw new IllegalArgumentException("Unsupported dialog type: " + nmsDialog.getClass().getName());
        };
    }
    
    public static Dialog constructDialog(final DialogBase dialogBase, final DialogType dialogType, final Conversions conversions) {
        final Function<ActionButton, net.minecraft.server.dialog.ActionButton> convertButton = (Function<ActionButton, net.minecraft.server.dialog.ActionButton>)(button -> conversions.convert(button, net.minecraft.server.dialog.ActionButton.CODEC, PaperDialogCodecs.ACTION_BUTTON_CODEC));
        final CommonDialogData common = conversions.convert(dialogBase, CommonDialogData.MAP_CODEC.codec(), PaperDialogCodecs.DIALOG_BASE_CODEC);
        Objects.requireNonNull(dialogType);
        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_46.invoke(dialogType, false)) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                final ConfirmationType conf = (ConfirmationType)dialogType;
                return new ConfirmationDialog(common, convertButton.apply(conf.yesButton()), convertButton.apply(conf.noButton()));
            }
            case 1: {
                final DialogListType list = (DialogListType)dialogType;
                return new DialogListDialog(common, PaperRegistrySets.convertToNmsWithDirects((ResourceKey<? extends Registry<Dialog>>)Registries.DIALOG, conversions.lookup(), list.dialogs()), Optional.ofNullable(list.exitAction()).map((Function<? super ActionButton, ? extends net.minecraft.server.dialog.ActionButton>)convertButton), list.columns(), list.buttonWidth());
            }
            case 2: {
                final MultiActionType multi = (MultiActionType)dialogType;
                return new MultiActionDialog(common, multi.actions().stream().map((Function<? super Object, ? extends net.minecraft.server.dialog.ActionButton>)convertButton).toList(), Optional.ofNullable(multi.exitAction()).map((Function<? super ActionButton, ? extends net.minecraft.server.dialog.ActionButton>)convertButton), multi.columns());
            }
            case 3: {
                final NoticeType notice = (NoticeType)dialogType;
                return new NoticeDialog(common, convertButton.apply(notice.action()));
            }
            case 4: {
                final ServerLinksType links = (ServerLinksType)dialogType;
                return new ServerLinksDialog(common, Optional.ofNullable(links.exitAction()).map((Function<? super ActionButton, ? extends net.minecraft.server.dialog.ActionButton>)convertButton), links.columns(), links.buttonWidth());
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_45
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_45.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_45.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_45.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_45.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_45.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ConfirmationDialog.class, DialogListDialog.class, MultiActionDialog.class, NoticeDialog.class, ServerLinksDialog.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_45.fence = 1;
                ProcyonInvokeDynamicHelper_45.handle = handle;
                ProcyonInvokeDynamicHelper_45.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_45.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_46
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_46.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_46.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_46.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_46.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_46.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ConfirmationType.class, DialogListType.class, MultiActionType.class, NoticeType.class, ServerLinksType.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_46.fence = 1;
                ProcyonInvokeDynamicHelper_46.handle = handle;
                ProcyonInvokeDynamicHelper_46.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_46.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
