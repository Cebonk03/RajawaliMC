// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import java.util.function.Function;
import java.net.URI;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.ComponentSerialization;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;

record ServerLinks(List<Entry> entries) {
    public static final ServerLinks EMPTY;
    public static final StreamCodec<ByteBuf, Either<KnownLinkType, Component>> TYPE_STREAM_CODEC;
    public static final StreamCodec<ByteBuf, List<UntrustedEntry>> UNTRUSTED_LINKS_STREAM_CODEC;
    
    public boolean isEmpty() {
        return this.entries.isEmpty();
    }
    
    public Optional<Entry> findKnownType(final KnownLinkType type) {
        return this.entries.stream().filter(entry -> entry.type.map(knownLinkType -> knownLinkType == type, component -> false)).findFirst();
    }
    
    public List<UntrustedEntry> untrust() {
        return this.entries.stream().map(entry -> new UntrustedEntry(entry.type, entry.link.toString())).toList();
    }
    
    static {
        EMPTY = new ServerLinks(List.of());
        TYPE_STREAM_CODEC = ByteBufCodecs.either(KnownLinkType.STREAM_CODEC, ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC);
        UNTRUSTED_LINKS_STREAM_CODEC = UntrustedEntry.STREAM_CODEC.apply(ByteBufCodecs.list());
    }
    
    record Entry(Either<KnownLinkType, Component> type, URI link) {
        public static Entry knownType(final KnownLinkType type, final URI link) {
            return new Entry(Either.left(type), link);
        }
        
        public static Entry custom(final Component type, final URI link) {
            return new Entry(Either.right(type), link);
        }
        
        public Component displayName() {
            return this.type.map((Function<? super KnownLinkType, ? extends Component>)KnownLinkType::displayName, component -> component);
        }
    }
    
    public enum KnownLinkType
    {
        BUG_REPORT(0, "report_bug"), 
        COMMUNITY_GUIDELINES(1, "community_guidelines"), 
        SUPPORT(2, "support"), 
        STATUS(3, "status"), 
        FEEDBACK(4, "feedback"), 
        COMMUNITY(5, "community"), 
        WEBSITE(6, "website"), 
        FORUMS(7, "forums"), 
        NEWS(8, "news"), 
        ANNOUNCEMENTS(9, "announcements");
        
        private static final IntFunction<KnownLinkType> BY_ID;
        public static final StreamCodec<ByteBuf, KnownLinkType> STREAM_CODEC;
        private final int id;
        private final String name;
        
        private KnownLinkType(final int id, final String name) {
            this.id = id;
            this.name = name;
        }
        
        private Component displayName() {
            return Component.translatable("known_server_link." + this.name);
        }
        
        public Entry create(final URI uri) {
            return Entry.knownType(this, uri);
        }
        
        static {
            BY_ID = ByIdMap.continuous(knownLinkType -> knownLinkType.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(KnownLinkType.BY_ID, knownLinkType -> knownLinkType.id);
        }
    }
    
    record UntrustedEntry(Either<KnownLinkType, Component> type, String link) {
        public static final StreamCodec<ByteBuf, UntrustedEntry> STREAM_CODEC;
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Either<KnownLinkType, Component>>)ServerLinks.TYPE_STREAM_CODEC, UntrustedEntry::type, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, UntrustedEntry::link, UntrustedEntry::new);
        }
    }
}
