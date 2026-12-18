// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import java.io.IOException;
import java.io.InputStream;
import net.minecraft.nbt.NbtAccounter;
import java.io.FilterInputStream;

public class LimitStream extends FilterInputStream
{
    private final NbtAccounter limit;
    
    public LimitStream(final InputStream is, final NbtAccounter limit) {
        super(is);
        this.limit = limit;
    }
    
    @Override
    public int read() throws IOException {
        this.limit.accountBytes(1L);
        return super.read();
    }
    
    @Override
    public int read(final byte[] b) throws IOException {
        this.limit.accountBytes(b.length);
        return super.read(b);
    }
    
    @Override
    public int read(final byte[] b, final int off, final int len) throws IOException {
        this.limit.accountBytes(len);
        return super.read(b, off, len);
    }
}
