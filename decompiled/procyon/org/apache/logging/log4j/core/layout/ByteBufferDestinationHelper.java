// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.layout;

import java.nio.ByteBuffer;

public final class ByteBufferDestinationHelper
{
    private ByteBufferDestinationHelper() {
    }
    
    public static void writeToUnsynchronized(final ByteBuffer source, final ByteBufferDestination destination) {
        ByteBuffer destBuff;
        for (destBuff = destination.getByteBuffer(); source.remaining() > destBuff.remaining(); destBuff = destination.drain(destBuff)) {
            final int originalLimit = source.limit();
            source.limit();
            destBuff.put(source);
            source.limit();
        }
        destBuff.put(source);
    }
    
    public static void writeToUnsynchronized(final byte[] data, final int offset, final int length, final ByteBufferDestination destination) {
        ByteBuffer buffer = destination.getByteBuffer();
        int currentOffset = offset;
        int currentLength;
        int chunk;
        for (currentLength = length; currentLength > buffer.remaining(); currentLength -= chunk, buffer = destination.drain(buffer)) {
            chunk = buffer.remaining();
            buffer.put(data, currentOffset, chunk);
            currentOffset += chunk;
        }
        buffer.put(data, currentOffset, currentLength);
    }
}
