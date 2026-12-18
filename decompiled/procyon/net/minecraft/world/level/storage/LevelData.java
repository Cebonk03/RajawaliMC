// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.GlobalPos;
import java.util.Locale;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.CrashReportCategory;
import net.minecraft.world.Difficulty;

public interface LevelData
{
    RespawnData getRespawnData();
    
    long getGameTime();
    
    long getDayTime();
    
    boolean isThundering();
    
    boolean isRaining();
    
    void setRaining(final boolean p0);
    
    boolean isHardcore();
    
    Difficulty getDifficulty();
    
    boolean isDifficultyLocked();
    
    default void fillCrashReportCategory(final CrashReportCategory category, final LevelHeightAccessor level) {
        category.setDetail("Level spawn location", () -> CrashReportCategory.formatLocation(level, this.getRespawnData().pos()));
        category.setDetail("Level time", () -> String.format(Locale.ROOT, "%d game time, %d day time", this.getGameTime(), this.getDayTime()));
    }
    
    record RespawnData(GlobalPos globalPos, float yaw, float pitch) {
        public static final RespawnData DEFAULT;
        public static final MapCodec<RespawnData> MAP_CODEC;
        public static final Codec<RespawnData> CODEC;
        public static final StreamCodec<ByteBuf, RespawnData> STREAM_CODEC;
        
        public static RespawnData of(final ResourceKey<Level> dimension, final BlockPos pos, final float yaw, final float pitch) {
            return new RespawnData(GlobalPos.of(dimension, pos.immutable()), Mth.wrapDegrees(yaw), Mth.clamp(pitch, -90.0f, 90.0f));
        }
        
        public ResourceKey<Level> dimension() {
            return this.globalPos.dimension();
        }
        
        public BlockPos pos() {
            return this.globalPos.pos();
        }
        
        public RespawnData withLevel(final ResourceKey<Level> dimension) {
            return new RespawnData(GlobalPos.of(dimension, this.pos()), this.yaw, this.pitch);
        }
        
        public boolean positionEquals(final Object other) {
            if (other == this) {
                return true;
            }
            if (other instanceof final RespawnData otherRespawn) {
                return this.pos().equals(otherRespawn.pos()) && this.yaw == otherRespawn.yaw && this.pitch == otherRespawn.pitch;
            }
            return false;
        }
        
        static {
            DEFAULT = new RespawnData(GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO), 0.0f, 0.0f);
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(GlobalPos.MAP_CODEC.forGetter(RespawnData::globalPos), Codec.floatRange(-180.0f, 180.0f).fieldOf("yaw").forGetter(RespawnData::yaw), Codec.floatRange(-90.0f, 90.0f).fieldOf("pitch").forGetter(RespawnData::pitch)).apply(instance, RespawnData::new));
            CODEC = RespawnData.MAP_CODEC.codec();
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, GlobalPos>)GlobalPos.STREAM_CODEC, RespawnData::globalPos, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, RespawnData::yaw, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, RespawnData::pitch, RespawnData::new);
        }
    }
}
