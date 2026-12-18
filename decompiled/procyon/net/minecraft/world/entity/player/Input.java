// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

record Input(boolean forward, boolean backward, boolean left, boolean right, boolean jump, boolean shift, boolean sprint) {
    private static final byte FLAG_FORWARD = 1;
    private static final byte FLAG_BACKWARD = 2;
    private static final byte FLAG_LEFT = 4;
    private static final byte FLAG_RIGHT = 8;
    private static final byte FLAG_JUMP = 16;
    private static final byte FLAG_SHIFT = 32;
    private static final byte FLAG_SPRINT = 64;
    public static final StreamCodec<FriendlyByteBuf, Input> STREAM_CODEC;
    public static Input EMPTY;
    
    static {
        STREAM_CODEC = new StreamCodec<FriendlyByteBuf, Input>() {
            @Override
            public void encode(final FriendlyByteBuf buffer, final Input value) {
                byte b = 0;
                b |= (byte)(value.forward() ? 1 : 0);
                b |= (byte)(value.backward() ? 2 : 0);
                b |= (byte)(value.left() ? 4 : 0);
                b |= (byte)(value.right() ? 8 : 0);
                b |= (byte)(value.jump() ? 16 : 0);
                b |= (byte)(value.shift() ? 32 : 0);
                b |= (byte)(value.sprint() ? 64 : 0);
                buffer.writeByte(b);
            }
            
            @Override
            public Input decode(final FriendlyByteBuf buffer) {
                final byte _byte = buffer.readByte();
                final boolean flag = (_byte & 0x1) != 0x0;
                final boolean flag2 = (_byte & 0x2) != 0x0;
                final boolean flag3 = (_byte & 0x4) != 0x0;
                final boolean flag4 = (_byte & 0x8) != 0x0;
                final boolean flag5 = (_byte & 0x10) != 0x0;
                final boolean flag6 = (_byte & 0x20) != 0x0;
                final boolean flag7 = (_byte & 0x40) != 0x0;
                return new Input(flag, flag2, flag3, flag4, flag5, flag6, flag7);
            }
        };
        Input.EMPTY = new Input(false, false, false, false, false, false, false);
    }
}
