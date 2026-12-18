// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import net.kyori.adventure.util.Index;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface DialogBase
{
    @Contract(value = "_, _, _, _, _, _, _ -> new", pure = true)
    default DialogBase create(final Component title, final Component externalTitle, final boolean canCloseWithEscape, final boolean pause, final DialogAfterAction afterAction, final List<? extends DialogBody> body, final List<? extends DialogInput> inputs) {
        return builder(title).externalTitle(externalTitle).canCloseWithEscape(canCloseWithEscape).pause(pause).afterAction(afterAction).body(body).inputs(inputs).build();
    }
    
    @Contract(value = "_ -> new", pure = true)
    default Builder builder(final Component title) {
        return DialogInstancesProvider.instance().dialogBaseBuilder(title);
    }
    
    @Contract(pure = true)
    Component title();
    
    @Contract(pure = true)
    Component externalTitle();
    
    @Contract(pure = true)
    boolean canCloseWithEscape();
    
    @Contract(pure = true)
    boolean pause();
    
    @Contract(pure = true)
    DialogAfterAction afterAction();
    
    @Contract(pure = true)
    List<DialogBody> body();
    
    @Contract(pure = true)
    List<DialogInput> inputs();
    
    public enum DialogAfterAction
    {
        CLOSE("close"), 
        NONE("none"), 
        WAIT_FOR_RESPONSE("wait_for_response");
        
        public static final Index<String, DialogAfterAction> NAMES;
        private final String name;
        
        private DialogAfterAction(final String name) {
            this.name = name;
        }
        
        static {
            NAMES = Index.create(DialogAfterAction.class, e -> e.name);
        }
    }
    
    @ApiStatus.NonExtendable
    public interface Builder
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder externalTitle(final Component p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder canCloseWithEscape(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder pause(final boolean p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder afterAction(final DialogAfterAction p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder body(final List<? extends DialogBody> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder inputs(final List<? extends DialogInput> p0);
        
        @Contract(pure = true, value = "-> new")
        DialogBase build();
    }
}
