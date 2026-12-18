// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record ChatType(ChatTypeDecoration chat, ChatTypeDecoration narration) {
    public static final Codec<ChatType> DIRECT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ChatType> DIRECT_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<ChatType>> STREAM_CODEC;
    public static final ChatTypeDecoration DEFAULT_CHAT_DECORATION;
    public static final ResourceKey<ChatType> CHAT;
    public static final ResourceKey<ChatType> SAY_COMMAND;
    public static final ResourceKey<ChatType> MSG_COMMAND_INCOMING;
    public static final ResourceKey<ChatType> MSG_COMMAND_OUTGOING;
    public static final ResourceKey<ChatType> TEAM_MSG_COMMAND_INCOMING;
    public static final ResourceKey<ChatType> TEAM_MSG_COMMAND_OUTGOING;
    public static final ResourceKey<ChatType> EMOTE_COMMAND;
    
    private static ResourceKey<ChatType> create(final String key) {
        return ResourceKey.create((ResourceKey<? extends Registry<ChatType>>)Registries.CHAT_TYPE, Identifier.withDefaultNamespace(key));
    }
    
    public static void bootstrap(final BootstrapContext<ChatType> context) {
        context.register(ChatType.CHAT, new ChatType(ChatType.DEFAULT_CHAT_DECORATION, ChatTypeDecoration.withSender("chat.type.text.narrate")));
        context.register(ChatType.SAY_COMMAND, new ChatType(ChatTypeDecoration.withSender("chat.type.announcement"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        context.register(ChatType.MSG_COMMAND_INCOMING, new ChatType(ChatTypeDecoration.incomingDirectMessage("commands.message.display.incoming"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        context.register(ChatType.MSG_COMMAND_OUTGOING, new ChatType(ChatTypeDecoration.outgoingDirectMessage("commands.message.display.outgoing"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        context.register(ChatType.TEAM_MSG_COMMAND_INCOMING, new ChatType(ChatTypeDecoration.teamMessage("chat.type.team.text"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        context.register(ChatType.TEAM_MSG_COMMAND_OUTGOING, new ChatType(ChatTypeDecoration.teamMessage("chat.type.team.sent"), ChatTypeDecoration.withSender("chat.type.text.narrate")));
        context.register(ChatType.EMOTE_COMMAND, new ChatType(ChatTypeDecoration.withSender("chat.type.emote"), ChatTypeDecoration.withSender("chat.type.emote")));
    }
    
    public static Bound bind(final ResourceKey<ChatType> chatTypeKey, final Entity entity) {
        return bind(chatTypeKey, entity.level().registryAccess(), entity.getDisplayName());
    }
    
    public static Bound bind(final ResourceKey<ChatType> chatTypeKey, final CommandSourceStack source) {
        return bind(chatTypeKey, source.registryAccess(), source.getDisplayName());
    }
    
    public static Bound bind(final ResourceKey<ChatType> chatTypeKey, final RegistryAccess registryAccess, final Component name) {
        final Registry<ChatType> registry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends ChatType>>)Registries.CHAT_TYPE);
        return new Bound(registry.getOrThrow(chatTypeKey), name);
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ChatTypeDecoration.CODEC.fieldOf("chat").forGetter(ChatType::chat), ChatTypeDecoration.CODEC.fieldOf("narration").forGetter(ChatType::narration)).apply(instance, ChatType::new));
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, ChatTypeDecoration>)ChatTypeDecoration.STREAM_CODEC, ChatType::chat, (StreamCodec<? super RegistryFriendlyByteBuf, ChatTypeDecoration>)ChatTypeDecoration.STREAM_CODEC, ChatType::narration, ChatType::new);
        STREAM_CODEC = ByteBufCodecs.holder(Registries.CHAT_TYPE, ChatType.DIRECT_STREAM_CODEC);
        DEFAULT_CHAT_DECORATION = ChatTypeDecoration.withSender("chat.type.text");
        CHAT = create("chat");
        SAY_COMMAND = create("say_command");
        MSG_COMMAND_INCOMING = create("msg_command_incoming");
        MSG_COMMAND_OUTGOING = create("msg_command_outgoing");
        TEAM_MSG_COMMAND_INCOMING = create("team_msg_command_incoming");
        TEAM_MSG_COMMAND_OUTGOING = create("team_msg_command_outgoing");
        EMOTE_COMMAND = create("emote_command");
    }
    
    record Bound(Holder<ChatType> chatType, Component name, Optional<Component> targetName) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Bound> STREAM_CODEC;
        
        Bound(final Holder<ChatType> chatType, final Component name) {
            this(chatType, name, Optional.empty());
        }
        
        public Component decorate(final Component content) {
            return this.chatType.value().chat().decorate(content, this);
        }
        
        public Component decorateNarration(final Component content) {
            return this.chatType.value().narration().decorate(content, this);
        }
        
        public Bound withTargetName(final Component targetName) {
            return new Bound(this.chatType, this.name, Optional.of(targetName));
        }
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<ChatType>>)ChatType.STREAM_CODEC, Bound::chatType, (StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.TRUSTED_STREAM_CODEC, Bound::name, (StreamCodec<? super RegistryFriendlyByteBuf, Optional<Component>>)ComponentSerialization.TRUSTED_OPTIONAL_STREAM_CODEC, Bound::targetName, Bound::new);
        }
    }
}
