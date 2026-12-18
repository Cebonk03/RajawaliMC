// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;

record Message(Optional<String> literal, Optional<String> translatable, Optional<List<String>> translatableParams) {
    public static final Codec<Message> CODEC;
    
    public Optional<Component> asComponent() {
        if (!this.translatable.isPresent()) {
            return this.literal.map((Function<? super String, ? extends Component>)Component::literal);
        }
        final String string = this.translatable.get();
        if (this.translatableParams.isPresent()) {
            final List<String> list = this.translatableParams.get();
            return (Optional<Component>)Optional.of(Component.translatable(string, list.toArray()));
        }
        return (Optional<Component>)Optional.of(Component.translatable(string));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.optionalFieldOf("literal").forGetter(Message::literal), Codec.STRING.optionalFieldOf("translatable").forGetter(Message::translatable), Codec.STRING.listOf().lenientOptionalFieldOf("translatableParams").forGetter(Message::translatableParams)).apply(instance, Message::new));
    }
}
