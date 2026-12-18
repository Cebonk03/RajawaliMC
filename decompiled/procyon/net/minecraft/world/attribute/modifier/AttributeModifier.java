// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute.modifier;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.attribute.LerpFunction;
import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;
import java.util.Map;

public interface AttributeModifier<Subject, Argument>
{
    public static final Map<OperationId, AttributeModifier<Boolean, ?>> BOOLEAN_LIBRARY = Map.of(OperationId.AND, BooleanModifier.AND, OperationId.NAND, BooleanModifier.NAND, OperationId.OR, BooleanModifier.OR, OperationId.NOR, BooleanModifier.NOR, OperationId.XOR, BooleanModifier.XOR, OperationId.XNOR, BooleanModifier.XNOR);
    public static final Map<OperationId, AttributeModifier<Float, ?>> FLOAT_LIBRARY = Map.of(OperationId.ALPHA_BLEND, FloatModifier.ALPHA_BLEND, OperationId.ADD, (FloatModifier<FloatWithAlpha>)FloatModifier.ADD, OperationId.SUBTRACT, (FloatModifier<FloatWithAlpha>)FloatModifier.SUBTRACT, OperationId.MULTIPLY, (FloatModifier<FloatWithAlpha>)FloatModifier.MULTIPLY, OperationId.MINIMUM, (FloatModifier<FloatWithAlpha>)FloatModifier.MINIMUM, OperationId.MAXIMUM, (FloatModifier<FloatWithAlpha>)FloatModifier.MAXIMUM);
    public static final Map<OperationId, AttributeModifier<Integer, ?>> RGB_COLOR_LIBRARY = Map.of(OperationId.ALPHA_BLEND, ColorModifier.ALPHA_BLEND, OperationId.ADD, ColorModifier.ADD, OperationId.SUBTRACT, ColorModifier.SUBTRACT, OperationId.MULTIPLY, ColorModifier.MULTIPLY_RGB, OperationId.BLEND_TO_GRAY, (ColorModifier<Integer>)ColorModifier.BLEND_TO_GRAY);
    public static final Map<OperationId, AttributeModifier<Integer, ?>> ARGB_COLOR_LIBRARY = Map.of(OperationId.ALPHA_BLEND, ColorModifier.ALPHA_BLEND, OperationId.ADD, ColorModifier.ADD, OperationId.SUBTRACT, ColorModifier.SUBTRACT, OperationId.MULTIPLY, ColorModifier.MULTIPLY_ARGB, OperationId.BLEND_TO_GRAY, (ColorModifier<Integer>)ColorModifier.BLEND_TO_GRAY);
    
    default <Value> AttributeModifier<Value, Value> override() {
        return (AttributeModifier<Value, Value>)OverrideModifier.INSTANCE;
    }
    
    Subject apply(final Subject p0, final Argument p1);
    
    Codec<Argument> argumentCodec(final EnvironmentAttribute<Subject> p0);
    
    LerpFunction<Argument> argumentKeyframeLerp(final EnvironmentAttribute<Subject> p0);
    
    public enum OperationId implements StringRepresentable
    {
        OVERRIDE("override"), 
        ALPHA_BLEND("alpha_blend"), 
        ADD("add"), 
        SUBTRACT("subtract"), 
        MULTIPLY("multiply"), 
        BLEND_TO_GRAY("blend_to_gray"), 
        MINIMUM("minimum"), 
        MAXIMUM("maximum"), 
        AND("and"), 
        NAND("nand"), 
        OR("or"), 
        NOR("nor"), 
        XOR("xor"), 
        XNOR("xnor");
        
        public static final Codec<OperationId> CODEC;
        private final String name;
        
        private OperationId(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(OperationId::values);
        }
    }
    
    record OverrideModifier<Value>() implements AttributeModifier<Value, Value> {
        static final OverrideModifier<?> INSTANCE;
        
        @Override
        public Value apply(final Value subject, final Value argument) {
            return argument;
        }
        
        @Override
        public Codec<Value> argumentCodec(final EnvironmentAttribute<Value> attribute) {
            return attribute.valueCodec();
        }
        
        @Override
        public LerpFunction<Value> argumentKeyframeLerp(final EnvironmentAttribute<Value> attribute) {
            return attribute.type().keyframeLerp();
        }
        
        static {
            INSTANCE = new OverrideModifier<Object>();
        }
    }
}
