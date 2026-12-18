// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.world.item.component.ResolvableProfile;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;

public interface FontDescription
{
    public static final Codec<FontDescription> CODEC = Identifier.CODEC.flatComapMap((Function<? super Identifier, ? extends FontDescription>)Resource::new, fontDescription -> {
        Object o;
        if (fontDescription instanceof final Resource resource) {
            o = DataResult.success(resource.id());
        }
        else {
            o = DataResult.error(() -> "Unsupported font description type: " + String.valueOf(fontDescription));
        }
        return o;
    });
    public static final Resource DEFAULT = new Resource(Identifier.withDefaultNamespace("default"));
    
    record AtlasSprite(Identifier atlasId, Identifier spriteId) implements FontDescription {}
    
    record PlayerSprite(ResolvableProfile profile, boolean hat) implements FontDescription {}
    
    record Resource(Identifier id) implements FontDescription {}
}
