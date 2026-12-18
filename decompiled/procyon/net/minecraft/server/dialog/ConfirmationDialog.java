// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.server.dialog.action.Action;
import java.util.Optional;
import com.mojang.serialization.MapCodec;

record ConfirmationDialog(CommonDialogData common, ActionButton yesButton, ActionButton noButton) implements SimpleDialog {
    public static final MapCodec<ConfirmationDialog> MAP_CODEC;
    
    @Override
    public MapCodec<ConfirmationDialog> codec() {
        return ConfirmationDialog.MAP_CODEC;
    }
    
    @Override
    public Optional<Action> onCancel() {
        return this.noButton.action();
    }
    
    @Override
    public List<ActionButton> mainActions() {
        return List.of(this.yesButton, this.noButton);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(CommonDialogData.MAP_CODEC.forGetter(ConfirmationDialog::common), ActionButton.CODEC.fieldOf("yes").forGetter(ConfirmationDialog::yesButton), ActionButton.CODEC.fieldOf("no").forGetter(ConfirmationDialog::noButton)).apply(instance, ConfirmationDialog::new));
    }
}
