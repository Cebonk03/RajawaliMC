// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import java.util.function.Function;
import net.minecraft.server.dialog.action.Action;
import java.util.Optional;
import com.mojang.serialization.MapCodec;

public interface ButtonListDialog extends Dialog
{
    MapCodec<? extends ButtonListDialog> codec();
    
    int columns();
    
    Optional<ActionButton> exitAction();
    
    default Optional<Action> onCancel() {
        return this.exitAction().flatMap((Function<? super ActionButton, ? extends Optional<? extends Action>>)ActionButton::action);
    }
}
