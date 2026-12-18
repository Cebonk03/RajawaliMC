// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.network.chat.Component;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum HumanoidArm implements StringRepresentable
{
    LEFT(0, "left", "options.mainHand.left"), 
    RIGHT(1, "right", "options.mainHand.right");
    
    public static final Codec<HumanoidArm> CODEC;
    private static final IntFunction<HumanoidArm> BY_ID;
    public static final StreamCodec<ByteBuf, HumanoidArm> STREAM_CODEC;
    private final int id;
    private final String name;
    private final Component caption;
    
    private HumanoidArm(final int id, final String name, final String translationKey) {
        this.id = id;
        this.name = name;
        this.caption = Component.translatable(translationKey);
    }
    
    public HumanoidArm getOpposite() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> HumanoidArm.RIGHT;
            case 1 -> HumanoidArm.LEFT;
        };
    }
    
    public Component caption() {
        return this.caption;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(HumanoidArm::values);
        BY_ID = ByIdMap.continuous(humanoidArm -> humanoidArm.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = ByteBufCodecs.idMapper(HumanoidArm.BY_ID, humanoidArm -> humanoidArm.id);
    }
}
