// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import net.minecraft.core.ClientAsset;

record PlayerSkin(ClientAsset.Texture body, ClientAsset.Texture cape, ClientAsset.Texture elytra, PlayerModelType model, boolean secure) {
    public static PlayerSkin insecure(final ClientAsset.Texture body, final ClientAsset.Texture cape, final ClientAsset.Texture elytra, final PlayerModelType model) {
        return new PlayerSkin(body, cape, elytra, model, false);
    }
    
    public PlayerSkin with(final Patch patch) {
        return patch.equals(Patch.EMPTY) ? this : insecure(DataFixUtils.orElse(patch.body, this.body), DataFixUtils.orElse(patch.cape, this.cape), DataFixUtils.orElse(patch.elytra, this.elytra), patch.model.orElse(this.model));
    }
    
    record Patch(Optional<ClientAsset.ResourceTexture> body, Optional<ClientAsset.ResourceTexture> cape, Optional<ClientAsset.ResourceTexture> elytra, Optional<PlayerModelType> model) {
        public static final Patch EMPTY;
        public static final MapCodec<Patch> MAP_CODEC;
        public static final StreamCodec<ByteBuf, Patch> STREAM_CODEC;
        
        public static Patch create(final Optional<ClientAsset.ResourceTexture> body, final Optional<ClientAsset.ResourceTexture> cape, final Optional<ClientAsset.ResourceTexture> elytra, final Optional<PlayerModelType> model) {
            return (body.isEmpty() && cape.isEmpty() && elytra.isEmpty() && model.isEmpty()) ? Patch.EMPTY : new Patch(body, cape, elytra, model);
        }
        
        static {
            EMPTY = new Patch(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ClientAsset.ResourceTexture.CODEC.optionalFieldOf("texture").forGetter(Patch::body), ClientAsset.ResourceTexture.CODEC.optionalFieldOf("cape").forGetter(Patch::cape), ClientAsset.ResourceTexture.CODEC.optionalFieldOf("elytra").forGetter(Patch::elytra), PlayerModelType.CODEC.optionalFieldOf("model").forGetter(Patch::model)).apply(instance, Patch::create));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Optional>)ClientAsset.ResourceTexture.STREAM_CODEC.apply(ByteBufCodecs::optional), Patch::body, (StreamCodec<? super ByteBuf, Optional>)ClientAsset.ResourceTexture.STREAM_CODEC.apply(ByteBufCodecs::optional), Patch::cape, (StreamCodec<? super ByteBuf, Optional>)ClientAsset.ResourceTexture.STREAM_CODEC.apply(ByteBufCodecs::optional), Patch::elytra, (StreamCodec<? super ByteBuf, Optional>)PlayerModelType.STREAM_CODEC.apply(ByteBufCodecs::optional), Patch::model, Patch::create);
        }
    }
}
