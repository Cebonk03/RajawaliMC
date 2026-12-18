/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import io.papermc.paper.registry.data.dialog.body.ItemDialogBody;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import io.papermc.paper.registry.data.dialog.input.BooleanDialogInput;
import io.papermc.paper.registry.data.dialog.input.NumberRangeDialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.type.ConfirmationType;
import io.papermc.paper.registry.data.dialog.type.DialogListType;
import io.papermc.paper.registry.data.dialog.type.MultiActionType;
import io.papermc.paper.registry.data.dialog.type.NoticeType;
import io.papermc.paper.registry.data.dialog.type.ServerLinksType;
import io.papermc.paper.registry.set.RegistrySet;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.Internal
public interface DialogInstancesProvider {
    public static DialogInstancesProvider instance() {
        final class Holder {
            static final Optional<DialogInstancesProvider> INSTANCE = ServiceLoader.load(DialogInstancesProvider.class, DialogInstancesProvider.class.getClassLoader()).findFirst();
            private static transient /* synthetic */ String ohNoFHjoOa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            Holder() {
            }
        }
        return Holder.INSTANCE.orElseThrow();
    }

    public DialogBase.Builder dialogBaseBuilder(Component var1);

    public ActionButton.Builder actionButtonBuilder(Component var1);

    public DialogAction.CustomClickAction register(DialogActionCallback var1, ClickCallback.Options var2);

    public DialogAction.StaticAction staticAction(ClickEvent var1);

    public DialogAction.CommandTemplateAction commandTemplate(String var1);

    public DialogAction.CustomClickAction customClick(Key var1, @Nullable BinaryTagHolder var2);

    public ItemDialogBody.Builder itemDialogBodyBuilder(ItemStack var1);

    public PlainMessageDialogBody plainMessageDialogBody(Component var1);

    public PlainMessageDialogBody plainMessageDialogBody(Component var1, int var2);

    public BooleanDialogInput.Builder booleanBuilder(String var1, Component var2);

    public NumberRangeDialogInput.Builder numberRangeBuilder(String var1, Component var2, float var3, float var4);

    public SingleOptionDialogInput.Builder singleOptionBuilder(String var1, Component var2, List<SingleOptionDialogInput.OptionEntry> var3);

    public SingleOptionDialogInput.OptionEntry singleOptionEntry(String var1, @Nullable Component var2, boolean var3);

    public TextDialogInput.Builder textBuilder(String var1, Component var2);

    public TextDialogInput.MultilineOptions multilineOptions(@Nullable Integer var1, @Nullable Integer var2);

    public ConfirmationType confirmation(ActionButton var1, ActionButton var2);

    public DialogListType.Builder dialogList(RegistrySet<Dialog> var1);

    public MultiActionType.Builder multiAction(List<ActionButton> var1);

    public NoticeType notice();

    public NoticeType notice(ActionButton var1);

    public ServerLinksType serverLinks(@Nullable ActionButton var1, int var2, int var3);
}

