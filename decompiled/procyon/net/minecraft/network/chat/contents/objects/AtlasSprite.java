// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.objects;

import net.minecraft.data.AtlasIds;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.FontDescription;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;

record AtlasSprite(Identifier atlas, Identifier sprite) implements ObjectInfo {
    public static final Identifier DEFAULT_ATLAS;
    public static final MapCodec<AtlasSprite> MAP_CODEC;
    
    @Override
    public MapCodec<AtlasSprite> codec() {
        return AtlasSprite.MAP_CODEC;
    }
    
    @Override
    public FontDescription fontDescription() {
        return new FontDescription.AtlasSprite(this.atlas, this.sprite);
    }
    
    private static String toShortName(final Identifier id) {
        return id.getNamespace().equals("minecraft") ? id.getPath() : id.toString();
    }
    
    @Override
    public String description() {
        final String string = toShortName(this.sprite);
        return this.atlas.equals(AtlasSprite.DEFAULT_ATLAS) ? ("[" + string) : ("[" + string + "@" + toShortName(this.atlas));
    }
    
    static {
        DEFAULT_ATLAS = AtlasIds.BLOCKS;
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.optionalFieldOf("atlas", AtlasSprite.DEFAULT_ATLAS).forGetter(AtlasSprite::atlas), Identifier.CODEC.fieldOf("sprite").forGetter(AtlasSprite::sprite)).apply(instance, AtlasSprite::new));
    }
}
