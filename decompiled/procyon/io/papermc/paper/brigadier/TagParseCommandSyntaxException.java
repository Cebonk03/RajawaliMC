// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.brigadier;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public final class TagParseCommandSyntaxException extends CommandSyntaxException
{
    private static final SimpleCommandExceptionType EXCEPTION_TYPE;
    
    public TagParseCommandSyntaxException(final String message) {
        super(TagParseCommandSyntaxException.EXCEPTION_TYPE, Component.literal(message));
    }
    
    static {
        EXCEPTION_TYPE = new SimpleCommandExceptionType(new LiteralMessage("Error parsing NBT"));
    }
}
