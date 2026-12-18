// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.hash;

import com.google.common.base.Preconditions;
import java.io.OutputStream;
import java.nio.charset.Charset;
import com.google.common.annotations.Beta;

@Beta
public final class Funnels
{
    private Funnels() {
    }
    
    public static Funnel<byte[]> byteArrayFunnel() {
        return (Funnel<byte[]>)Funnels.ByteArrayFunnel.INSTANCE;
    }
    
    public static Funnel<CharSequence> unencodedCharsFunnel() {
        return (Funnel<CharSequence>)Funnels.UnencodedCharsFunnel.INSTANCE;
    }
    
    public static Funnel<CharSequence> stringFunnel(final Charset charset) {
        return (Funnel<CharSequence>)new Funnels.StringCharsetFunnel(charset);
    }
    
    public static Funnel<Integer> integerFunnel() {
        return (Funnel<Integer>)Funnels.IntegerFunnel.INSTANCE;
    }
    
    public static <E> Funnel<Iterable<? extends E>> sequentialFunnel(final Funnel<E> elementFunnel) {
        return (Funnel<Iterable<? extends E>>)new Funnels.SequentialFunnel((Funnel)elementFunnel);
    }
    
    public static Funnel<Long> longFunnel() {
        return (Funnel<Long>)Funnels.LongFunnel.INSTANCE;
    }
    
    public static OutputStream asOutputStream(final PrimitiveSink sink) {
        return new SinkAsStream(sink);
    }
    
    private static final class SinkAsStream extends OutputStream
    {
        final PrimitiveSink sink;
        
        SinkAsStream(final PrimitiveSink sink) {
            this.sink = Preconditions.checkNotNull(sink);
        }
        
        @Override
        public void write(final int b) {
            this.sink.putByte((byte)b);
        }
        
        @Override
        public void write(final byte[] bytes) {
            this.sink.putBytes(bytes);
        }
        
        @Override
        public void write(final byte[] bytes, final int off, final int len) {
            this.sink.putBytes(bytes, off, len);
        }
        
        @Override
        public String toString() {
            return "Funnels.asOutputStream(" + this.sink + ")";
        }
    }
}
