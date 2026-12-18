// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.execution;

record ChainModifiers(byte flags) {
    public static final ChainModifiers DEFAULT;
    private static final byte FLAG_FORKED = 1;
    private static final byte FLAG_IS_RETURN = 2;
    
    private ChainModifiers setFlag(final byte flag) {
        final int i = this.flags | flag;
        return (i != this.flags) ? new ChainModifiers((byte)i) : this;
    }
    
    public boolean isForked() {
        return (this.flags & 0x1) != 0x0;
    }
    
    public ChainModifiers setForked() {
        return this.setFlag((byte)1);
    }
    
    public boolean isReturn() {
        return (this.flags & 0x2) != 0x0;
    }
    
    public ChainModifiers setReturn() {
        return this.setFlag((byte)2);
    }
    
    static {
        DEFAULT = new ChainModifiers((byte)0);
    }
}
