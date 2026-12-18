// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import java.util.UUID;

record NameAndId(UUID id, String name) {
    public static final Codec<NameAndId> CODEC;
    
    public NameAndId(final GameProfile profile) {
        this(profile.id(), profile.name());
    }
    
    public NameAndId(final com.mojang.authlib.yggdrasil.response.NameAndId nameAndId) {
        this(nameAndId.id(), nameAndId.name());
    }
    
    public static NameAndId fromJson(final JsonObject json) {
        if (json.has("uuid") && json.has("name")) {
            final String asString = json.get("uuid").getAsString();
            UUID uuid;
            try {
                uuid = UUID.fromString(asString);
            }
            catch (final Throwable var4) {
                return null;
            }
            return new NameAndId(uuid, json.get("name").getAsString());
        }
        return null;
    }
    
    public void appendTo(final JsonObject json) {
        json.addProperty("uuid", this.id().toString());
        json.addProperty("name", this.name());
    }
    
    public static NameAndId createOffline(final String name) {
        final UUID uuid = UUIDUtil.createOfflinePlayerUUID(name);
        return new NameAndId(uuid, name);
    }
    
    public GameProfile toUncompletedGameProfile() {
        return new GameProfile(this.id, this.name);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(NameAndId::id), Codec.STRING.fieldOf("name").forGetter(NameAndId::name)).apply(instance, NameAndId::new));
    }
}
