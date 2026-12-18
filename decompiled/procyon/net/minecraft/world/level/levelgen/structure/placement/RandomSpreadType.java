// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.placement;

import net.minecraft.util.RandomSource;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum RandomSpreadType implements StringRepresentable
{
    LINEAR("linear"), 
    TRIANGULAR("triangular");
    
    public static final Codec<RandomSpreadType> CODEC;
    private final String id;
    
    private RandomSpreadType(final String id) {
        this.id = id;
    }
    
    @Override
    public String getSerializedName() {
        return this.id;
    }
    
    public int evaluate(final RandomSource random, final int bound) {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> random.nextInt(bound);
            case 1 -> (random.nextInt(bound) + random.nextInt(bound)) / 2;
        };
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(RandomSpreadType::values);
    }
}
