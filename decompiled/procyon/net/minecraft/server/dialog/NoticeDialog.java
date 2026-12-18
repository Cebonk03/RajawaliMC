// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import net.minecraft.network.chat.CommonComponents;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.server.dialog.action.Action;
import java.util.Optional;
import com.mojang.serialization.MapCodec;

record NoticeDialog(CommonDialogData common, ActionButton action) implements SimpleDialog {
    public static final ActionButton DEFAULT_ACTION;
    public static final MapCodec<NoticeDialog> MAP_CODEC;
    
    @Override
    public MapCodec<NoticeDialog> codec() {
        return NoticeDialog.MAP_CODEC;
    }
    
    @Override
    public Optional<Action> onCancel() {
        return this.action.action();
    }
    
    @Override
    public List<ActionButton> mainActions() {
        return List.of(this.action);
    }
    
    static {
        DEFAULT_ACTION = new ActionButton(new CommonButtonData(CommonComponents.GUI_OK, 150), Optional.empty());
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(CommonDialogData.MAP_CODEC.forGetter(NoticeDialog::common), ActionButton.CODEC.optionalFieldOf("action", NoticeDialog.DEFAULT_ACTION).forGetter(NoticeDialog::action)).apply(instance, NoticeDialog::new));
    }
}
