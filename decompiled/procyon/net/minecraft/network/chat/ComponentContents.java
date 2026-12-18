// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import com.mojang.serialization.MapCodec;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;
import java.util.Optional;

public interface ComponentContents
{
    default <T> Optional<T> visit(final FormattedText.StyledContentConsumer<T> styledContentConsumer, final Style style) {
        return Optional.empty();
    }
    
    default <T> Optional<T> visit(final FormattedText.ContentConsumer<T> contentConsumer) {
        return Optional.empty();
    }
    
    default MutableComponent resolve(final CommandSourceStack source, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        return MutableComponent.create(this);
    }
    
    MapCodec<? extends ComponentContents> codec();
}
