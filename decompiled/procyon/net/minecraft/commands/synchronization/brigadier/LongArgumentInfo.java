// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization.brigadier;

import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.google.gson.JsonObject;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;

public class LongArgumentInfo implements ArgumentTypeInfo<LongArgumentType, Template>
{
    @Override
    public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
        final boolean flag = template.min != Long.MIN_VALUE;
        final boolean flag2 = template.max != Long.MAX_VALUE;
        buffer.writeByte(ArgumentUtils.createNumberFlags(flag, flag2));
        if (flag) {
            buffer.writeLong(template.min);
        }
        if (flag2) {
            buffer.writeLong(template.max);
        }
    }
    
    @Override
    public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
        final byte _byte = buffer.readByte();
        final long l = ArgumentUtils.numberHasMin(_byte) ? buffer.readLong() : Long.MIN_VALUE;
        final long l2 = ArgumentUtils.numberHasMax(_byte) ? buffer.readLong() : Long.MAX_VALUE;
        return new Template(l, l2);
    }
    
    @Override
    public void serializeToJson(final Template template, final JsonObject json) {
        if (template.min != Long.MIN_VALUE) {
            json.addProperty("min", template.min);
        }
        if (template.max != Long.MAX_VALUE) {
            json.addProperty("max", template.max);
        }
    }
    
    @Override
    public Template unpack(final LongArgumentType argument) {
        return new Template(argument.getMinimum(), argument.getMaximum());
    }
    
    public final class Template implements ArgumentTypeInfo.Template<LongArgumentType>
    {
        final long min;
        final long max;
        
        Template(final long min, final long max) {
            this.min = min;
            this.max = max;
        }
        
        @Override
        public LongArgumentType instantiate(final CommandBuildContext context) {
            return LongArgumentType.longArg(this.min, this.max);
        }
        
        @Override
        public ArgumentTypeInfo<LongArgumentType, ?> type() {
            return LongArgumentInfo.this;
        }
    }
}
