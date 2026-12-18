// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

public enum CookingBookCategory implements StringRepresentable
{
    FOOD(0, "food"), 
    BLOCKS(1, "blocks"), 
    MISC(2, "misc");
    
    private static final IntFunction<CookingBookCategory> BY_ID;
    public static final Codec<CookingBookCategory> CODEC;
    public static final StreamCodec<ByteBuf, CookingBookCategory> STREAM_CODEC;
    private final int id;
    private final String name;
    
    private CookingBookCategory(final int id, final String name) {
        this.id = id;
        this.name = name;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    static {
        BY_ID = ByIdMap.continuous(category -> category.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        CODEC = StringRepresentable.fromEnum(CookingBookCategory::values);
        STREAM_CODEC = ByteBufCodecs.idMapper(CookingBookCategory.BY_ID, category -> category.id);
    }
}
