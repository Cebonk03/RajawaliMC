// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization.brigadier;

import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.google.gson.JsonObject;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;

public class IntegerArgumentInfo implements ArgumentTypeInfo<IntegerArgumentType, Template>
{
    @Override
    public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
        final boolean flag = template.min != Integer.MIN_VALUE;
        final boolean flag2 = template.max != Integer.MAX_VALUE;
        buffer.writeByte(ArgumentUtils.createNumberFlags(flag, flag2));
        if (flag) {
            buffer.writeInt(template.min);
        }
        if (flag2) {
            buffer.writeInt(template.max);
        }
    }
    
    @Override
    public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
        final byte _byte = buffer.readByte();
        final int i = ArgumentUtils.numberHasMin(_byte) ? buffer.readInt() : Integer.MIN_VALUE;
        final int i2 = ArgumentUtils.numberHasMax(_byte) ? buffer.readInt() : Integer.MAX_VALUE;
        return new Template(i, i2);
    }
    
    @Override
    public void serializeToJson(final Template template, final JsonObject json) {
        if (template.min != Integer.MIN_VALUE) {
            json.addProperty("min", template.min);
        }
        if (template.max != Integer.MAX_VALUE) {
            json.addProperty("max", template.max);
        }
    }
    
    @Override
    public Template unpack(final IntegerArgumentType argument) {
        return new Template(argument.getMinimum(), argument.getMaximum());
    }
    
    public final class Template implements ArgumentTypeInfo.Template<IntegerArgumentType>
    {
        final int min;
        final int max;
        
        Template(final int min, final int max) {
            this.min = min;
            this.max = max;
        }
        
        @Override
        public IntegerArgumentType instantiate(final CommandBuildContext context) {
            return IntegerArgumentType.integer(this.min, this.max);
        }
        
        @Override
        public ArgumentTypeInfo<IntegerArgumentType, ?> type() {
            return IntegerArgumentInfo.this;
        }
    }
}
