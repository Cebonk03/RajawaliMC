// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.attributes;

import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;

record AttributeModifier(Identifier id, double amount, Operation operation) {
    public static final MapCodec<AttributeModifier> MAP_CODEC;
    public static final Codec<AttributeModifier> CODEC;
    public static final StreamCodec<ByteBuf, AttributeModifier> STREAM_CODEC;
    
    public boolean is(final Identifier id) {
        return id.equals(this.id);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("id").forGetter(AttributeModifier::id), Codec.DOUBLE.fieldOf("amount").forGetter(AttributeModifier::amount), Operation.CODEC.fieldOf("operation").forGetter(AttributeModifier::operation)).apply(instance, AttributeModifier::new));
        CODEC = AttributeModifier.MAP_CODEC.codec();
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Identifier>)Identifier.STREAM_CODEC, AttributeModifier::id, (StreamCodec<? super ByteBuf, Double>)ByteBufCodecs.DOUBLE, AttributeModifier::amount, (StreamCodec<? super ByteBuf, Operation>)Operation.STREAM_CODEC, AttributeModifier::operation, AttributeModifier::new);
    }
    
    public enum Operation implements StringRepresentable
    {
        ADD_VALUE("add_value", 0), 
        ADD_MULTIPLIED_BASE("add_multiplied_base", 1), 
        ADD_MULTIPLIED_TOTAL("add_multiplied_total", 2);
        
        public static final IntFunction<Operation> BY_ID;
        public static final StreamCodec<ByteBuf, Operation> STREAM_CODEC;
        public static final Codec<Operation> CODEC;
        private final String name;
        private final int id;
        
        private Operation(final String name, final int id) {
            this.name = name;
            this.id = id;
        }
        
        public int id() {
            return this.id;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            BY_ID = ByIdMap.continuous(Operation::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(Operation.BY_ID, Operation::id);
            CODEC = StringRepresentable.fromEnum(Operation::values);
        }
    }
}
