// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import java.util.List;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public class GroupSlotSource extends CompositeSlotSource
{
    public static final MapCodec<GroupSlotSource> MAP_CODEC;
    public static final Codec<GroupSlotSource> INLINE_CODEC;
    
    private GroupSlotSource(final List<SlotSource> terms) {
        super(terms);
    }
    
    @Override
    public MapCodec<GroupSlotSource> codec() {
        return GroupSlotSource.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = CompositeSlotSource.createCodec(GroupSlotSource::new);
        INLINE_CODEC = CompositeSlotSource.createInlineCodec(GroupSlotSource::new);
    }
}
