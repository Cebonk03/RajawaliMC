// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.world.level.block.Mirror;

public class TemplateMirrorArgument extends StringRepresentableArgument<Mirror>
{
    private TemplateMirrorArgument() {
        super(Mirror.CODEC, Mirror::values);
    }
    
    public static StringRepresentableArgument<Mirror> templateMirror() {
        return new TemplateMirrorArgument();
    }
    
    public static Mirror getMirror(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Mirror.class);
    }
}
