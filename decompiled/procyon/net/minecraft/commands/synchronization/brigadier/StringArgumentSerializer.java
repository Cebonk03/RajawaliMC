// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization.brigadier;

import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;

public class StringArgumentSerializer implements ArgumentTypeInfo<StringArgumentType, Template>
{
    @Override
    public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
        buffer.writeEnum(template.type);
    }
    
    @Override
    public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
        final StringArgumentType.StringType stringType = buffer.readEnum(StringArgumentType.StringType.class);
        return new Template(stringType);
    }
    
    @Override
    public void serializeToJson(final Template template, final JsonObject json) {
        final String property = "type";
        json.addProperty(property, switch (template.type) {
            default -> throw new MatchException(null, null);
            case SINGLE_WORD -> "word";
            case QUOTABLE_PHRASE -> "phrase";
            case GREEDY_PHRASE -> "greedy";
        });
    }
    
    @Override
    public Template unpack(final StringArgumentType argument) {
        return new Template(argument.getType());
    }
    
    public final class Template implements ArgumentTypeInfo.Template<StringArgumentType>
    {
        final StringArgumentType.StringType type;
        
        public Template(final StringArgumentType.StringType type) {
            this.type = type;
        }
        
        @Override
        public StringArgumentType instantiate(final CommandBuildContext context) {
            return switch (this.type) {
                default -> throw new MatchException(null, null);
                case SINGLE_WORD -> StringArgumentType.word();
                case QUOTABLE_PHRASE -> StringArgumentType.string();
                case GREEDY_PHRASE -> StringArgumentType.greedyString();
            };
        }
        
        @Override
        public ArgumentTypeInfo<StringArgumentType, ?> type() {
            return StringArgumentSerializer.this;
        }
    }
}
