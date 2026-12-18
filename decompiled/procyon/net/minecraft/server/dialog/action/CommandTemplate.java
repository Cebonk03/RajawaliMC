// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.action;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.ClickEvent;
import java.util.Optional;
import java.util.Map;
import com.mojang.serialization.MapCodec;

record CommandTemplate(ParsedTemplate template) implements Action {
    public static final MapCodec<CommandTemplate> MAP_CODEC;
    
    @Override
    public MapCodec<CommandTemplate> codec() {
        return CommandTemplate.MAP_CODEC;
    }
    
    @Override
    public Optional<ClickEvent> createAction(final Map<String, ValueGetter> valueGetters) {
        final String string = this.template.instantiate(ValueGetter.getAsTemplateSubstitutions(valueGetters));
        return (Optional<ClickEvent>)Optional.of(new ClickEvent.RunCommand(string));
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ParsedTemplate.CODEC.fieldOf("template").forGetter(CommandTemplate::template)).apply(instance, CommandTemplate::new));
    }
}
