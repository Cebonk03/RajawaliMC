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

record ServerLinksDialog(CommonDialogData common, Optional<ActionButton> exitAction, int columns, int buttonWidth) implements ButtonListDialog {
    public static final MapCodec<ServerLinksDialog> MAP_CODEC;
    
    @Override
    public MapCodec<ServerLinksDialog> codec() {
        return ServerLinksDialog.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(CommonDialogData.MAP_CODEC.forGetter(ServerLinksDialog::common), ActionButton.CODEC.optionalFieldOf("exit_action").forGetter(ServerLinksDialog::exitAction), ExtraCodecs.POSITIVE_INT.optionalFieldOf("columns", 2).forGetter(ServerLinksDialog::columns), ServerLinksDialog.WIDTH_CODEC.optionalFieldOf("button_width", 150).forGetter(ServerLinksDialog::buttonWidth)).apply(instance, ServerLinksDialog::new));
    }
}
