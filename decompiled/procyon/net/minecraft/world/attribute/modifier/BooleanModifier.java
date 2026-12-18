// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute.modifier;

import net.minecraft.world.attribute.LerpFunction;
import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;

public enum BooleanModifier implements AttributeModifier<Boolean, Boolean>
{
    AND, 
    NAND, 
    OR, 
    NOR, 
    XOR, 
    XNOR;
    
    @Override
    public Boolean apply(final Boolean subject, final Boolean argument) {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> argument && subject;
            case 1 -> !argument || !subject;
            case 2 -> argument || subject;
            case 3 -> !argument && !subject;
            case 4 -> argument ^ subject;
            case 5 -> argument == subject;
        };
    }
    
    @Override
    public Codec<Boolean> argumentCodec(final EnvironmentAttribute<Boolean> attribute) {
        return Codec.BOOL;
    }
    
    @Override
    public LerpFunction<Boolean> argumentKeyframeLerp(final EnvironmentAttribute<Boolean> attribute) {
        return LerpFunction.ofConstant();
    }
}
