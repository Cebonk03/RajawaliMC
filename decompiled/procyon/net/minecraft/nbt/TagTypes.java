// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

public class TagTypes
{
    private static final TagType<?>[] TYPES;
    
    public static TagType<?> getType(final int id) {
        return (id >= 0 && id < TagTypes.TYPES.length) ? TagTypes.TYPES[id] : TagType.createInvalid(id);
    }
    
    static {
        TYPES = new TagType[] { EndTag.TYPE, ByteTag.TYPE, ShortTag.TYPE, IntTag.TYPE, LongTag.TYPE, FloatTag.TYPE, DoubleTag.TYPE, ByteArrayTag.TYPE, StringTag.TYPE, ListTag.TYPE, CompoundTag.TYPE, IntArrayTag.TYPE, LongArrayTag.TYPE };
    }
}
