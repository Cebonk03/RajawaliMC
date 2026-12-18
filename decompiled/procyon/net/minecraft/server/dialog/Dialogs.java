// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.DialogTags;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class Dialogs
{
    public static final ResourceKey<Dialog> SERVER_LINKS;
    public static final ResourceKey<Dialog> CUSTOM_OPTIONS;
    public static final ResourceKey<Dialog> QUICK_ACTIONS;
    public static final int BIG_BUTTON_WIDTH = 310;
    private static final ActionButton DEFAULT_BACK_BUTTON;
    
    private static ResourceKey<Dialog> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<Dialog>>)Registries.DIALOG, Identifier.withDefaultNamespace(name));
    }
    
    public static void bootstrap(final BootstrapContext<Dialog> context) {
        final HolderGetter<Dialog> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends Dialog>>)Registries.DIALOG);
        context.register(Dialogs.SERVER_LINKS, new ServerLinksDialog(new CommonDialogData(Component.translatable("menu.server_links.title"), (Optional<Component>)Optional.of(Component.translatable("menu.server_links")), true, true, DialogAction.CLOSE, List.of(), List.of()), Optional.of(Dialogs.DEFAULT_BACK_BUTTON), 1, 310));
        context.register(Dialogs.CUSTOM_OPTIONS, new DialogListDialog(new CommonDialogData(Component.translatable("menu.custom_options.title"), (Optional<Component>)Optional.of(Component.translatable("menu.custom_options")), true, true, DialogAction.CLOSE, List.of(), List.of()), holderGetter.getOrThrow(DialogTags.PAUSE_SCREEN_ADDITIONS), Optional.of(Dialogs.DEFAULT_BACK_BUTTON), 1, 310));
        context.register(Dialogs.QUICK_ACTIONS, new DialogListDialog(new CommonDialogData(Component.translatable("menu.quick_actions.title"), (Optional<Component>)Optional.of(Component.translatable("menu.quick_actions")), true, true, DialogAction.CLOSE, List.of(), List.of()), holderGetter.getOrThrow(DialogTags.QUICK_ACTIONS), Optional.of(Dialogs.DEFAULT_BACK_BUTTON), 1, 310));
    }
    
    static {
        SERVER_LINKS = create("server_links");
        CUSTOM_OPTIONS = create("custom_options");
        QUICK_ACTIONS = create("quick_actions");
        DEFAULT_BACK_BUTTON = new ActionButton(new CommonButtonData(CommonComponents.GUI_BACK, 200), Optional.empty());
    }
}
