// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization.brigadier;

import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.google.gson.JsonObject;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;

public class DoubleArgumentInfo implements ArgumentTypeInfo<DoubleArgumentType, Template>
{
    @Override
    public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
        final boolean flag = template.min != -1.7976931348623157E308;
        final boolean flag2 = template.max != Double.MAX_VALUE;
        buffer.writeByte(ArgumentUtils.createNumberFlags(flag, flag2));
        if (flag) {
            buffer.writeDouble(template.min);
        }
        if (flag2) {
            buffer.writeDouble(template.max);
        }
    }
    
    @Override
    public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
        final byte _byte = buffer.readByte();
        final double d = ArgumentUtils.numberHasMin(_byte) ? buffer.readDouble() : -1.7976931348623157E308;
        final double d2 = ArgumentUtils.numberHasMax(_byte) ? buffer.readDouble() : Double.MAX_VALUE;
        return new Template(d, d2);
    }
    
    @Override
    public void serializeToJson(final Template template, final JsonObject json) {
        if (template.min != -1.7976931348623157E308) {
            json.addProperty("min", template.min);
        }
        if (template.max != Double.MAX_VALUE) {
            json.addProperty("max", template.max);
        }
    }
    
    @Override
    public Template unpack(final DoubleArgumentType argument) {
        return new Template(argument.getMinimum(), argument.getMaximum());
    }
    
    public final class Template implements ArgumentTypeInfo.Template<DoubleArgumentType>
    {
        final double min;
        final double max;
        
        Template(final double min, final double max) {
            this.min = min;
            this.max = max;
        }
        
        @Override
        public DoubleArgumentType instantiate(final CommandBuildContext context) {
            return DoubleArgumentType.doubleArg(this.min, this.max);
        }
        
        @Override
        public ArgumentTypeInfo<DoubleArgumentType, ?> type() {
            return DoubleArgumentInfo.this;
        }
    }
}
