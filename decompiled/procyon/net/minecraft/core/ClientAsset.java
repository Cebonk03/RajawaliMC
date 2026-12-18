// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.function.Function;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;

public interface ClientAsset
{
    Identifier id();
    
    record DownloadedTexture(Identifier texturePath, String url) implements Texture {
        @Override
        public Identifier id() {
            return this.texturePath;
        }
    }
    
    record ResourceTexture(Identifier id, Identifier texturePath) implements Texture {
        public static final Codec<ResourceTexture> CODEC;
        public static final MapCodec<ResourceTexture> DEFAULT_FIELD_CODEC;
        public static final StreamCodec<ByteBuf, ResourceTexture> STREAM_CODEC;
        
        public ResourceTexture(final Identifier id) {
            this(id, id.withPath(path -> "textures/" + path + ".png"));
        }
        
        static {
            CODEC = Identifier.CODEC.xmap((Function<? super Identifier, ? extends ResourceTexture>)ResourceTexture::new, (Function<? super ResourceTexture, ? extends Identifier>)ResourceTexture::id);
            DEFAULT_FIELD_CODEC = ResourceTexture.CODEC.fieldOf("asset_id");
            STREAM_CODEC = Identifier.STREAM_CODEC.map((Function<? super Identifier, ? extends ResourceTexture>)ResourceTexture::new, (Function<? super ResourceTexture, ? extends Identifier>)ResourceTexture::id);
        }
    }
    
    public interface Texture extends ClientAsset
    {
        Identifier texturePath();
    }
}
