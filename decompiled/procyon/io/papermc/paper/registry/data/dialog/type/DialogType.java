// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import java.util.List;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.set.RegistrySet;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.data.dialog.DialogInstancesProvider;
import io.papermc.paper.registry.data.dialog.ActionButton;

public sealed interface DialogType permits ConfirmationType, DialogListType, MultiActionType, NoticeType, ServerLinksType
{
    @Contract(value = "_, _ -> new", pure = true)
    default ConfirmationType confirmation(final ActionButton yesButton, final ActionButton noButton) {
        return DialogInstancesProvider.instance().confirmation(yesButton, noButton);
    }
    
    @Contract(value = "_, _, _, _ -> new", pure = true)
    default DialogListType dialogList(final RegistrySet<Dialog> dialogs, final ActionButton exitAction, final int columns, final int buttonWidth) {
        return dialogList(dialogs).exitAction(exitAction).columns(columns).buttonWidth(buttonWidth).build();
    }
    
    @Contract(value = "_ -> new", pure = true)
    default DialogListType.Builder dialogList(final RegistrySet<Dialog> dialogs) {
        return DialogInstancesProvider.instance().dialogList(dialogs);
    }
    
    @Contract(value = "_, _, _ -> new", pure = true)
    default MultiActionType multiAction(final List<ActionButton> actions, final ActionButton exitAction, final int columns) {
        return multiAction(actions).exitAction(exitAction).columns(columns).build();
    }
    
    @Contract(value = "_ -> new", pure = true)
    default MultiActionType.Builder multiAction(final List<ActionButton> actions) {
        return DialogInstancesProvider.instance().multiAction(actions);
    }
    
    @Contract(value = "-> new", pure = true)
    default NoticeType notice() {
        return DialogInstancesProvider.instance().notice();
    }
    
    @Contract(value = "_ -> new", pure = true)
    default NoticeType notice(final ActionButton action) {
        return DialogInstancesProvider.instance().notice(action);
    }
    
    @Contract(value = "_, _, _ -> new", pure = true)
    default ServerLinksType serverLinks(final ActionButton exitAction, final int columns, final int buttonWidth) {
        return DialogInstancesProvider.instance().serverLinks(exitAction, columns, buttonWidth);
    }
}
