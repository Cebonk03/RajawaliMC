// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

public enum DialogAction implements StringRepresentable
{
    CLOSE(0, "close"), 
    NONE(1, "none"), 
    WAIT_FOR_RESPONSE(2, "wait_for_response");
    
    public static final IntFunction<DialogAction> BY_ID;
    public static final EnumCodec<DialogAction> CODEC;
    public static final StreamCodec<ByteBuf, DialogAction> STREAM_CODEC;
    private final int id;
    private final String name;
    
    private DialogAction(final int id, final String name) {
        this.id = id;
        this.name = name;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public boolean willUnpause() {
        return this == DialogAction.CLOSE || this == DialogAction.WAIT_FOR_RESPONSE;
    }
    
    static {
        BY_ID = ByIdMap.continuous(dialogAction -> dialogAction.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        CODEC = StringRepresentable.fromEnum(DialogAction::values);
        STREAM_CODEC = ByteBufCodecs.idMapper(DialogAction.BY_ID, dialogAction -> dialogAction.id);
    }
}
