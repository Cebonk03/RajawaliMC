// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.HolderSet;

record DialogListDialog(CommonDialogData common, HolderSet<Dialog> dialogs, Optional<ActionButton> exitAction, int columns, int buttonWidth) implements ButtonListDialog {
    public static final MapCodec<DialogListDialog> MAP_CODEC;
    
    @Override
    public MapCodec<DialogListDialog> codec() {
        return DialogListDialog.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(CommonDialogData.MAP_CODEC.forGetter(DialogListDialog::common), Dialog.LIST_CODEC.fieldOf("dialogs").forGetter(DialogListDialog::dialogs), ActionButton.CODEC.optionalFieldOf("exit_action").forGetter(DialogListDialog::exitAction), ExtraCodecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(DialogListDialog::columns), DialogListDialog.WIDTH_CODEC.optionalFieldOf("button_width", 150).forGetter(DialogListDialog::buttonWidth)).apply(instance, DialogListDialog::new));
    }
}
