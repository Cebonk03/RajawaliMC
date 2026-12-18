// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.status;

import java.util.function.BiFunction;
import net.minecraft.WorldVersion;
import net.minecraft.SharedConstants;
import com.mojang.datafixers.util.Function3;
import net.minecraft.server.players.NameAndId;
import java.util.List;
import com.mojang.serialization.DataResult;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.network.chat.Component;

record ServerStatus(Component description, Optional<Players> players, Optional<Version> version, Optional<Favicon> favicon, boolean enforcesSecureChat) {
    public static final Codec<ServerStatus> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ComponentSerialization.CODEC.lenientOptionalFieldOf("description", CommonComponents.EMPTY).forGetter(ServerStatus::description), Players.CODEC.lenientOptionalFieldOf("players").forGetter(ServerStatus::players), Version.CODEC.lenientOptionalFieldOf("version").forGetter(ServerStatus::version), Favicon.CODEC.lenientOptionalFieldOf("favicon").forGetter(ServerStatus::favicon), Codec.BOOL.lenientOptionalFieldOf("enforcesSecureChat", false).forGetter(ServerStatus::enforcesSecureChat)).apply(instance, ServerStatus::new));
    }
    
    record Favicon(byte[] iconBytes) {
        private static final String PREFIX = "data:image/png;base64,";
        public static final Codec<Favicon> CODEC;
        
        static {
            CODEC = Codec.STRING.comapFlatMap(string -> {
                if (!string.startsWith("data:image/png;base64,")) {
                    return DataResult.error(() -> "Unknown format");
                }
                else {
                    try {
                        final String string2 = string.substring("data:image/png;base64,".length()).replaceAll("\n", "");
                        final byte[] bytes = Base64.getDecoder().decode(string2.getBytes(StandardCharsets.UTF_8));
                        return (DataResult<Object>)DataResult.success(new Favicon(bytes));
                    }
                    catch (final IllegalArgumentException var3) {
                        return DataResult.error(() -> "Malformed base64 server icon");
                    }
                }
            }, favicon -> "data:image/png;base64," + new String(Base64.getEncoder().encode(favicon.iconBytes), StandardCharsets.UTF_8));
        }
    }
    
    record Players(int max, int online, List<NameAndId> sample) {
        public static final Codec<Players> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("max").forGetter(Players::max), Codec.INT.fieldOf("online").forGetter(Players::online), NameAndId.CODEC.listOf().lenientOptionalFieldOf("sample", List.of()).forGetter(Players::sample)).apply(instance, Players::new));
        }
    }
    
    record Version(String name, int protocol) {
        public static final Codec<Version> CODEC;
        
        public static Version current() {
            final WorldVersion currentVersion = SharedConstants.getCurrentVersion();
            return new Version(currentVersion.name(), currentVersion.protocolVersion());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("name").forGetter(Version::name), Codec.INT.fieldOf("protocol").forGetter(Version::protocol)).apply(instance, Version::new));
        }
    }
}
