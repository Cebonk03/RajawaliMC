// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record ChatTypeDecoration(String translationKey, List<Parameter> parameters, Style style) {
    public static final Codec<ChatTypeDecoration> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ChatTypeDecoration> STREAM_CODEC;
    
    public static ChatTypeDecoration withSender(final String translationKey) {
        return new ChatTypeDecoration(translationKey, List.of(Parameter.SENDER, Parameter.CONTENT), Style.EMPTY);
    }
    
    public static ChatTypeDecoration incomingDirectMessage(final String translationKey) {
        final Style style = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true);
        return new ChatTypeDecoration(translationKey, List.of(Parameter.SENDER, Parameter.CONTENT), style);
    }
    
    public static ChatTypeDecoration outgoingDirectMessage(final String translationKey) {
        final Style style = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true);
        return new ChatTypeDecoration(translationKey, List.of(Parameter.TARGET, Parameter.CONTENT), style);
    }
    
    public static ChatTypeDecoration teamMessage(final String translationKey) {
        return new ChatTypeDecoration(translationKey, List.of(Parameter.TARGET, Parameter.SENDER, Parameter.CONTENT), Style.EMPTY);
    }
    
    public Component decorate(final Component content, final ChatType.Bound boundChatType) {
        final Object[] objects = this.resolveParameters(content, boundChatType);
        return Component.translatable(this.translationKey, objects).withStyle(this.style);
    }
    
    private Component[] resolveParameters(final Component content, final ChatType.Bound boundChatType) {
        final Component[] components = new Component[this.parameters.size()];
        for (int i = 0; i < components.length; ++i) {
            final Parameter parameter = this.parameters.get(i);
            components[i] = parameter.select(content, boundChatType);
        }
        return components;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("translation_key").forGetter(ChatTypeDecoration::translationKey), Parameter.CODEC.listOf().fieldOf("parameters").forGetter(ChatTypeDecoration::parameters), Style.Serializer.CODEC.optionalFieldOf("style", Style.EMPTY).forGetter(ChatTypeDecoration::style)).apply(instance, ChatTypeDecoration::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, String>)ByteBufCodecs.STRING_UTF8, ChatTypeDecoration::translationKey, (StreamCodec<? super RegistryFriendlyByteBuf, List>)Parameter.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, Parameter, T2>)ByteBufCodecs.list()), ChatTypeDecoration::parameters, (StreamCodec<? super RegistryFriendlyByteBuf, Style>)Style.Serializer.TRUSTED_STREAM_CODEC, ChatTypeDecoration::style, ChatTypeDecoration::new);
    }
    
    public enum Parameter implements StringRepresentable
    {
        SENDER(0, "sender", (content, boundChatType) -> boundChatType.name()), 
        TARGET(1, "target", (content, boundChatType) -> boundChatType.targetName().orElse(CommonComponents.EMPTY)), 
        CONTENT(2, "content", (content, boundChatType) -> content);
        
        private static final IntFunction<Parameter> BY_ID;
        public static final Codec<Parameter> CODEC;
        public static final StreamCodec<ByteBuf, Parameter> STREAM_CODEC;
        private final int id;
        private final String name;
        private final Selector selector;
        
        private Parameter(final int id, final String name, final Selector selector) {
            this.id = id;
            this.name = name;
            this.selector = selector;
        }
        
        public Component select(final Component content, final ChatType.Bound boundChatType) {
            return this.selector.select(content, boundChatType);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            BY_ID = ByIdMap.continuous(parameter -> parameter.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            CODEC = StringRepresentable.fromEnum(Parameter::values);
            STREAM_CODEC = ByteBufCodecs.idMapper(Parameter.BY_ID, parameter -> parameter.id);
        }
        
        public interface Selector
        {
            Component select(final Component p0, final ChatType.Bound p1);
        }
    }
}
