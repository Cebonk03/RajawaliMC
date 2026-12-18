// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.ChatFormatting;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum Rarity implements StringRepresentable
{
    COMMON(0, "common", ChatFormatting.WHITE), 
    UNCOMMON(1, "uncommon", ChatFormatting.YELLOW), 
    RARE(2, "rare", ChatFormatting.AQUA), 
    EPIC(3, "epic", ChatFormatting.LIGHT_PURPLE);
    
    public static final Codec<Rarity> CODEC;
    public static final IntFunction<Rarity> BY_ID;
    public static final StreamCodec<ByteBuf, Rarity> STREAM_CODEC;
    private final int id;
    private final String name;
    private final ChatFormatting color;
    
    private Rarity(final int id, final String name, final ChatFormatting color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }
    
    public ChatFormatting color() {
        return this.color;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    static {
        CODEC = StringRepresentable.fromValues(Rarity::values);
        BY_ID = ByIdMap.continuous(rarity -> rarity.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = ByteBufCodecs.idMapper(Rarity.BY_ID, rarity -> rarity.id);
    }
}
