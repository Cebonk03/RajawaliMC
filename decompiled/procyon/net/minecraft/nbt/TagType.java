// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.IOException;
import java.io.DataInput;

public interface TagType<T extends Tag>
{
    T load(final DataInput p0, final NbtAccounter p1) throws IOException;
    
    StreamTagVisitor.ValueResult parse(final DataInput p0, final StreamTagVisitor p1, final NbtAccounter p2) throws IOException;
    
    default void parseRoot(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter nbtAccounter) throws IOException {
        switch (visitor.visitRootEntry(this)) {
            case CONTINUE: {
                this.parse(input, visitor, nbtAccounter);
                break;
            }
            case BREAK: {
                this.skip(input, nbtAccounter);
                break;
            }
        }
    }
    
    void skip(final DataInput p0, final int p1, final NbtAccounter p2) throws IOException;
    
    void skip(final DataInput p0, final NbtAccounter p1) throws IOException;
    
    String getName();
    
    String getPrettyName();
    
    default TagType<EndTag> createInvalid(final int id) {
        return new TagType<EndTag>() {
            private IOException createException() {
                return new IOException("Invalid tag id: " + id);
            }
            
            @Override
            public EndTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                throw this.createException();
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                throw this.createException();
            }
            
            @Override
            public void skip(final DataInput input, final int entries, final NbtAccounter accounter) throws IOException {
                throw this.createException();
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
                throw this.createException();
            }
            
            @Override
            public String getName() {
                return "INVALID[" + id;
            }
            
            @Override
            public String getPrettyName() {
                return "UNKNOWN_" + id;
            }
        };
    }
    
    public interface StaticSize<T extends Tag> extends TagType<T>
    {
        default void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
            input.skipBytes(this.size());
        }
        
        default void skip(final DataInput input, final int entries, final NbtAccounter accounter) throws IOException {
            input.skipBytes(this.size() * entries);
        }
        
        int size();
    }
    
    public interface VariableSize<T extends Tag> extends TagType<T>
    {
        default void skip(final DataInput input, final int entries, final NbtAccounter accounter) throws IOException {
            for (int i = 0; i < entries; ++i) {
                this.skip(input, accounter);
            }
        }
    }
}
