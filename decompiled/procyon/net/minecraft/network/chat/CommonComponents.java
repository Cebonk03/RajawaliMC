// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.Collection;
import java.util.Arrays;

public class CommonComponents
{
    public static final Component EMPTY;
    public static final Component OPTION_ON;
    public static final Component OPTION_OFF;
    public static final Component GUI_DONE;
    public static final Component GUI_CANCEL;
    public static final Component GUI_YES;
    public static final Component GUI_NO;
    public static final Component GUI_OK;
    public static final Component GUI_PROCEED;
    public static final Component GUI_CONTINUE;
    public static final Component GUI_BACK;
    public static final Component GUI_TO_TITLE;
    public static final Component GUI_ACKNOWLEDGE;
    public static final Component GUI_OPEN_IN_BROWSER;
    public static final Component GUI_COPY_TO_CLIPBOARD;
    public static final Component GUI_COPY_LINK_TO_CLIPBOARD;
    public static final Component GUI_DISCONNECT;
    public static final Component GUI_RETURN_TO_MENU;
    public static final Component TRANSFER_CONNECT_FAILED;
    public static final Component CONNECT_FAILED;
    public static final Component NEW_LINE;
    public static final Component NARRATION_SEPARATOR;
    public static final Component ELLIPSIS;
    public static final Component SPACE;
    
    public static MutableComponent space() {
        return Component.literal(" ");
    }
    
    public static MutableComponent days(final long days) {
        return Component.translatable("gui.days", days);
    }
    
    public static MutableComponent hours(final long hours) {
        return Component.translatable("gui.hours", hours);
    }
    
    public static MutableComponent minutes(final long minutes) {
        return Component.translatable("gui.minutes", minutes);
    }
    
    public static Component optionStatus(final boolean isEnabled) {
        return isEnabled ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
    }
    
    public static Component disconnectButtonLabel(final boolean isSinglePlayer) {
        return isSinglePlayer ? CommonComponents.GUI_RETURN_TO_MENU : CommonComponents.GUI_DISCONNECT;
    }
    
    public static MutableComponent optionStatus(final Component message, final boolean composed) {
        return Component.translatable(composed ? "options.on.composed" : "options.off.composed", message);
    }
    
    public static MutableComponent optionNameValue(final Component caption, final Component valueMessage) {
        return Component.translatable("options.generic_value", caption, valueMessage);
    }
    
    public static MutableComponent joinForNarration(final Component... components) {
        final MutableComponent mutableComponent = Component.empty();
        for (int i = 0; i < components.length; ++i) {
            mutableComponent.append(components[i]);
            if (i != components.length - 1) {
                mutableComponent.append(CommonComponents.NARRATION_SEPARATOR);
            }
        }
        return mutableComponent;
    }
    
    public static Component joinLines(final Component... lines) {
        return joinLines(Arrays.asList(lines));
    }
    
    public static Component joinLines(final Collection<? extends Component> lines) {
        return ComponentUtils.formatList(lines, CommonComponents.NEW_LINE);
    }
    
    static {
        EMPTY = Component.empty();
        OPTION_ON = Component.translatable("options.on");
        OPTION_OFF = Component.translatable("options.off");
        GUI_DONE = Component.translatable("gui.done");
        GUI_CANCEL = Component.translatable("gui.cancel");
        GUI_YES = Component.translatable("gui.yes");
        GUI_NO = Component.translatable("gui.no");
        GUI_OK = Component.translatable("gui.ok");
        GUI_PROCEED = Component.translatable("gui.proceed");
        GUI_CONTINUE = Component.translatable("gui.continue");
        GUI_BACK = Component.translatable("gui.back");
        GUI_TO_TITLE = Component.translatable("gui.toTitle");
        GUI_ACKNOWLEDGE = Component.translatable("gui.acknowledge");
        GUI_OPEN_IN_BROWSER = Component.translatable("chat.link.open");
        GUI_COPY_TO_CLIPBOARD = Component.translatable("chat.copy");
        GUI_COPY_LINK_TO_CLIPBOARD = Component.translatable("gui.copy_link_to_clipboard");
        GUI_DISCONNECT = Component.translatable("menu.disconnect");
        GUI_RETURN_TO_MENU = Component.translatable("menu.returnToMenu");
        TRANSFER_CONNECT_FAILED = Component.translatable("connect.failed.transfer");
        CONNECT_FAILED = Component.translatable("connect.failed");
        NEW_LINE = Component.literal("\n");
        NARRATION_SEPARATOR = Component.literal(". ");
        ELLIPSIS = Component.literal("...");
        SPACE = space();
    }
}
