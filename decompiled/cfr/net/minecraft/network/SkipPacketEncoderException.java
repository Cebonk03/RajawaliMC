/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import io.netty.handler.codec.EncoderException;
import net.minecraft.network.SkipPacketException;
import net.minecraft.network.codec.IdDispatchCodec;

public class SkipPacketEncoderException
extends EncoderException
implements IdDispatchCodec.DontDecorateException,
SkipPacketException {
    private static transient /* synthetic */ String fsRZvlnMaV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SkipPacketEncoderException(String message) {
        super(message);
    }

    public SkipPacketEncoderException(Throwable cause) {
        super(cause);
    }
}

