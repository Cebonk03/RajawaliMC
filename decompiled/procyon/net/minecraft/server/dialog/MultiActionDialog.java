// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.List;

record MultiActionDialog(CommonDialogData common, List<ActionButton> actions, Optional<ActionButton> exitAction, int columns) implements ButtonListDialog {
    public static final MapCodec<MultiActionDialog> MAP_CODEC;
    
    @Override
    public MapCodec<MultiActionDialog> codec() {
        return MultiActionDialog.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(CommonDialogData.MAP_CODEC.forGetter(MultiActionDialog::common), ExtraCodecs.nonEmptyList(ActionButton.CODEC.listOf()).fieldOf("actions").forGetter(MultiActionDialog::actions), ActionButton.CODEC.optionalFieldOf("exit_action").forGetter(MultiActionDialog::exitAction), ExtraCodecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(MultiActionDialog::columns)).apply(instance, MultiActionDialog::new));
    }
}
