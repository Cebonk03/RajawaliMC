// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel.unix;

public abstract class GenericUnixChannelOption<T> extends UnixChannelOption<T>
{
    private final int level;
    private final int optname;
    
    GenericUnixChannelOption(final String name, final int level, final int optname) {
        super(name);
        this.level = level;
        this.optname = optname;
    }
    
    public int level() {
        return this.level;
    }
    
    public int optname() {
        return this.optname;
    }
}
