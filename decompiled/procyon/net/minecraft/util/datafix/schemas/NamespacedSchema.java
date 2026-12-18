// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.schemas;

import com.mojang.serialization.Codec;
import com.mojang.datafixers.types.templates.Const;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.DSL;
import net.minecraft.resources.Identifier;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.datafixers.schemas.Schema;

public class NamespacedSchema extends Schema
{
    public static final PrimitiveCodec<String> NAMESPACED_STRING_CODEC;
    private static final Type<String> NAMESPACED_STRING;
    
    public NamespacedSchema(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }
    
    public static String ensureNamespaced(final String string) {
        final Identifier identifier = Identifier.tryParse(string);
        return (identifier != null) ? identifier.toString() : string;
    }
    
    public static Type<String> namespacedString() {
        return NamespacedSchema.NAMESPACED_STRING;
    }
    
    @Override
    public Type<?> getChoiceType(final DSL.TypeReference type, final String choiceName) {
        return super.getChoiceType(type, ensureNamespaced(choiceName));
    }
    
    static {
        NAMESPACED_STRING_CODEC = new PrimitiveCodec<String>() {
            @Override
            public <T> DataResult<String> read(final DynamicOps<T> ops, final T value) {
                return ops.getStringValue(value).map((Function<? super String, ? extends String>)NamespacedSchema::ensureNamespaced);
            }
            
            @Override
            public <T> T write(final DynamicOps<T> ops, final String value) {
                return ops.createString(value);
            }
            
            @Override
            public String toString() {
                return "NamespacedString";
            }
        };
        NAMESPACED_STRING = new Const.PrimitiveType<String>(NamespacedSchema.NAMESPACED_STRING_CODEC);
    }
}
