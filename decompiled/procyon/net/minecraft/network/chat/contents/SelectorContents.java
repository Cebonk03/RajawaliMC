// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.network.chat.ComponentContents;

record SelectorContents(SelectorPattern selector, Optional<Component> separator) implements ComponentContents {
    public static final MapCodec<SelectorContents> MAP_CODEC;
    
    @Override
    public MapCodec<SelectorContents> codec() {
        return SelectorContents.MAP_CODEC;
    }
    
    @Override
    public MutableComponent resolve(final CommandSourceStack source, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        if (source == null) {
            return Component.empty();
        }
        final Optional<? extends Component> optional = ComponentUtils.updateSeparatorForEntity(source, this.separator, entity, recursionDepth);
        return ComponentUtils.formatList(this.selector.resolved().findEntities(source), optional, Entity::getDisplayName);
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.StyledContentConsumer<T> styledContentConsumer, final Style style) {
        return styledContentConsumer.accept(style, this.selector.pattern());
    }
    
    @Override
    public <T> Optional<T> visit(final FormattedText.ContentConsumer<T> contentConsumer) {
        return contentConsumer.accept(this.selector.pattern());
    }
    
    @Override
    public String toString() {
        return "pattern{" + String.valueOf(this.selector);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SelectorPattern.CODEC.fieldOf("selector").forGetter(SelectorContents::selector), ComponentSerialization.CODEC.optionalFieldOf("separator").forGetter(SelectorContents::separator)).apply(instance, SelectorContents::new));
    }
}
