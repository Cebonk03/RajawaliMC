// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization.brigadier;

import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.google.gson.JsonObject;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;

public class FloatArgumentInfo implements ArgumentTypeInfo<FloatArgumentType, Template>
{
    @Override
    public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
        final boolean flag = template.min != -3.4028235E38f;
        final boolean flag2 = template.max != Float.MAX_VALUE;
        buffer.writeByte(ArgumentUtils.createNumberFlags(flag, flag2));
        if (flag) {
            buffer.writeFloat(template.min);
        }
        if (flag2) {
            buffer.writeFloat(template.max);
        }
    }
    
    @Override
    public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
        final byte _byte = buffer.readByte();
        final float f = ArgumentUtils.numberHasMin(_byte) ? buffer.readFloat() : -3.4028235E38f;
        final float f2 = ArgumentUtils.numberHasMax(_byte) ? buffer.readFloat() : Float.MAX_VALUE;
        return new Template(f, f2);
    }
    
    @Override
    public void serializeToJson(final Template template, final JsonObject json) {
        if (template.min != -3.4028235E38f) {
            json.addProperty("min", template.min);
        }
        if (template.max != Float.MAX_VALUE) {
            json.addProperty("max", template.max);
        }
    }
    
    @Override
    public Template unpack(final FloatArgumentType argument) {
        return new Template(argument.getMinimum(), argument.getMaximum());
    }
    
    public final class Template implements ArgumentTypeInfo.Template<FloatArgumentType>
    {
        final float min;
        final float max;
        
        Template(final float min, final float max) {
            this.min = min;
            this.max = max;
        }
        
        @Override
        public FloatArgumentType instantiate(final CommandBuildContext context) {
            return FloatArgumentType.floatArg(this.min, this.max);
        }
        
        @Override
        public ArgumentTypeInfo<FloatArgumentType, ?> type() {
            return FloatArgumentInfo.this;
        }
    }
}
