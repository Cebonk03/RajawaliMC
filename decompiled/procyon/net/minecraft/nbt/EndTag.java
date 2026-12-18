// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;
import java.io.DataOutput;

public final class EndTag implements Tag
{
    private static final int SELF_SIZE_IN_BYTES = 8;
    public static final TagType<EndTag> TYPE;
    public static final EndTag INSTANCE;
    
    private EndTag() {
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
    }
    
    @Override
    public int sizeInBytes() {
        return 8;
    }
    
    @Override
    public byte getId() {
        return 0;
    }
    
    @Override
    public TagType<EndTag> getType() {
        return EndTag.TYPE;
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitEnd(this);
        return stringTagVisitor.build();
    }
    
    @Override
    public EndTag copy() {
        return this;
    }
    
    @Override
    public void accept(final TagVisitor visitor) {
        visitor.visitEnd(this);
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visitEnd();
    }
    
    static {
        TYPE = new TagType<EndTag>() {
            @Override
            public EndTag load(final DataInput input, final NbtAccounter accounter) {
                accounter.accountBytes(8L);
                return EndTag.INSTANCE;
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) {
                accounter.accountBytes(8L);
                return visitor.visitEnd();
            }
            
            @Override
            public void skip(final DataInput input, final int entries, final NbtAccounter accounter) {
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) {
            }
            
            @Override
            public String getName() {
                return "END";
            }
            
            @Override
            public String getPrettyName() {
                return "TAG_End";
            }
        };
        INSTANCE = new EndTag();
    }
}
