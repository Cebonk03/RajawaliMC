// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import java.util.function.Function;
import net.minecraft.network.ProtocolInfo;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketListener;

public interface UnboundProtocol<T extends PacketListener, B extends ByteBuf, C> extends ProtocolInfo.DetailsProvider
{
    ProtocolInfo<T> bind(final Function<ByteBuf, B> p0, final C p1);
}
