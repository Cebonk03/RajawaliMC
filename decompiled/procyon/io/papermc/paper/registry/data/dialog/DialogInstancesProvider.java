// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import io.papermc.paper.registry.data.dialog.type.ServerLinksType;
import io.papermc.paper.registry.data.dialog.type.NoticeType;
import io.papermc.paper.registry.data.dialog.type.MultiActionType;
import io.papermc.paper.registry.data.dialog.type.DialogListType;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.data.dialog.type.ConfirmationType;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import java.util.List;
import io.papermc.paper.registry.data.dialog.input.NumberRangeDialogInput;
import io.papermc.paper.registry.data.dialog.input.BooleanDialogInput;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import io.papermc.paper.registry.data.dialog.body.ItemDialogBody;
import org.bukkit.inventory.ItemStack;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.ClickEvent;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.text.event.ClickCallback;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import net.kyori.adventure.text.Component;
import java.util.ServiceLoader;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface DialogInstancesProvider
{
    default DialogInstancesProvider instance() {
        final class Holder
        {
            static final Optional<DialogInstancesProvider> INSTANCE;
            
            static {
                INSTANCE = ServiceLoader.load(DialogInstancesProvider.class, DialogInstancesProvider.class.getClassLoader()).findFirst();
            }
        }
        
        return Holder.INSTANCE.orElseThrow();
    }
    
    DialogBase.Builder dialogBaseBuilder(final Component p0);
    
    ActionButton.Builder actionButtonBuilder(final Component p0);
    
    DialogAction.CustomClickAction register(final DialogActionCallback p0, final ClickCallback.Options p1);
    
    DialogAction.StaticAction staticAction(final ClickEvent p0);
    
    DialogAction.CommandTemplateAction commandTemplate(final String p0);
    
    DialogAction.CustomClickAction customClick(final Key p0, final BinaryTagHolder p1);
    
    ItemDialogBody.Builder itemDialogBodyBuilder(final ItemStack p0);
    
    PlainMessageDialogBody plainMessageDialogBody(final Component p0);
    
    PlainMessageDialogBody plainMessageDialogBody(final Component p0, final int p1);
    
    BooleanDialogInput.Builder booleanBuilder(final String p0, final Component p1);
    
    NumberRangeDialogInput.Builder numberRangeBuilder(final String p0, final Component p1, final float p2, final float p3);
    
    SingleOptionDialogInput.Builder singleOptionBuilder(final String p0, final Component p1, final List<SingleOptionDialogInput.OptionEntry> p2);
    
    SingleOptionDialogInput.OptionEntry singleOptionEntry(final String p0, final Component p1, final boolean p2);
    
    TextDialogInput.Builder textBuilder(final String p0, final Component p1);
    
    TextDialogInput.MultilineOptions multilineOptions(final Integer p0, final Integer p1);
    
    ConfirmationType confirmation(final ActionButton p0, final ActionButton p1);
    
    DialogListType.Builder dialogList(final RegistrySet<Dialog> p0);
    
    MultiActionType.Builder multiAction(final List<ActionButton> p0);
    
    NoticeType notice();
    
    NoticeType notice(final ActionButton p0);
    
    ServerLinksType serverLinks(final ActionButton p0, final int p1, final int p2);
}
