// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.objects;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.FontDescription;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.component.ResolvableProfile;

record PlayerSprite(ResolvableProfile player, boolean hat) implements ObjectInfo {
    public static final MapCodec<PlayerSprite> MAP_CODEC;
    
    @Override
    public FontDescription fontDescription() {
        return new FontDescription.PlayerSprite(this.player, this.hat);
    }
    
    @Override
    public String description() {
        return this.player.name().map(string -> "[" + string + " head]").orElse("[unknown player head]");
    }
    
    @Override
    public MapCodec<PlayerSprite> codec() {
        return PlayerSprite.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResolvableProfile.CODEC.fieldOf("player").forGetter(PlayerSprite::player), Codec.BOOL.optionalFieldOf("hat", true).forGetter(PlayerSprite::hat)).apply(instance, PlayerSprite::new));
    }
}
