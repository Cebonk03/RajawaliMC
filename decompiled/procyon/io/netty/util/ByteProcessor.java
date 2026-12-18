// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util;

public interface ByteProcessor
{
    public static final ByteProcessor FIND_NUL = new ByteProcessor.IndexOfProcessor((byte)0);
    public static final ByteProcessor FIND_NON_NUL = new ByteProcessor.IndexNotOfProcessor((byte)0);
    public static final ByteProcessor FIND_CR = new ByteProcessor.IndexOfProcessor((byte)13);
    public static final ByteProcessor FIND_NON_CR = new ByteProcessor.IndexNotOfProcessor((byte)13);
    public static final ByteProcessor FIND_LF = new ByteProcessor.IndexOfProcessor((byte)10);
    public static final ByteProcessor FIND_NON_LF = new ByteProcessor.IndexNotOfProcessor((byte)10);
    public static final ByteProcessor FIND_SEMI_COLON = new ByteProcessor.IndexOfProcessor((byte)59);
    public static final ByteProcessor FIND_COMMA = new ByteProcessor.IndexOfProcessor((byte)44);
    public static final ByteProcessor FIND_ASCII_SPACE = new ByteProcessor.IndexOfProcessor((byte)32);
    public static final ByteProcessor FIND_CRLF = new ByteProcessor.ByteProcessor$1();
    public static final ByteProcessor FIND_NON_CRLF = new ByteProcessor.ByteProcessor$2();
    public static final ByteProcessor FIND_LINEAR_WHITESPACE = new ByteProcessor.ByteProcessor$3();
    public static final ByteProcessor FIND_NON_LINEAR_WHITESPACE = new ByteProcessor.ByteProcessor$4();
    
    boolean process(final byte p0) throws Exception;
}
