// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.server.level.ServerLevel;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import java.util.Optional;

record LodestoneTracker(Optional<GlobalPos> target, boolean tracked) {
    public static final Codec<LodestoneTracker> CODEC;
    public static final StreamCodec<ByteBuf, LodestoneTracker> STREAM_CODEC;
    
    public LodestoneTracker tick(final ServerLevel level) {
        if (!this.tracked || this.target.isEmpty()) {
            return this;
        }
        if (this.target.get().dimension() != level.dimension()) {
            return this;
        }
        final BlockPos blockPos = this.target.get().pos();
        return (level.isInWorldBounds(blockPos) && (!level.hasChunkAt(blockPos) || level.getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos))) ? this : new LodestoneTracker(Optional.empty(), true);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(GlobalPos.CODEC.optionalFieldOf("target").forGetter(LodestoneTracker::target), Codec.BOOL.optionalFieldOf("tracked", true).forGetter(LodestoneTracker::tracked)).apply(instance, LodestoneTracker::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Optional>)GlobalPos.STREAM_CODEC.apply(ByteBufCodecs::optional), LodestoneTracker::target, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, LodestoneTracker::tracked, LodestoneTracker::new);
    }
}
