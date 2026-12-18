// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.village.poi;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.Objects;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;

public class PoiRecord
{
    private final BlockPos pos;
    private final Holder<PoiType> poiType;
    private int freeTickets;
    private final Runnable setDirty;
    
    PoiRecord(final BlockPos pos, final Holder<PoiType> poiType, final int freeTickets, final Runnable setDirty) {
        this.pos = pos.immutable();
        this.poiType = poiType;
        this.freeTickets = freeTickets;
        this.setDirty = setDirty;
    }
    
    public PoiRecord(final BlockPos pod, final Holder<PoiType> poiType, final Runnable setDirty) {
        this(pod, poiType, poiType.value().maxTickets(), setDirty);
    }
    
    public Packed pack() {
        return new Packed(this.pos, this.poiType, this.freeTickets);
    }
    
    @Deprecated
    @VisibleForDebug
    public int getFreeTickets() {
        return this.freeTickets;
    }
    
    protected boolean acquireTicket() {
        if (this.freeTickets <= 0) {
            return false;
        }
        --this.freeTickets;
        this.setDirty.run();
        return true;
    }
    
    protected boolean releaseTicket() {
        if (this.freeTickets >= this.poiType.value().maxTickets()) {
            return false;
        }
        ++this.freeTickets;
        this.setDirty.run();
        return true;
    }
    
    public boolean hasSpace() {
        return this.freeTickets > 0;
    }
    
    public boolean isOccupied() {
        return this.freeTickets != this.poiType.value().maxTickets();
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public Holder<PoiType> getPoiType() {
        return this.poiType;
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other != null && this.getClass() == other.getClass() && Objects.equals(this.pos, ((PoiRecord)other).pos));
    }
    
    @Override
    public int hashCode() {
        return this.pos.hashCode();
    }
    
    record Packed(BlockPos pos, Holder<PoiType> poiType, int freeTickets) {
        public static final Codec<Packed> CODEC;
        
        public PoiRecord unpack(final Runnable setDirty) {
            return new PoiRecord(this.pos, this.poiType, this.freeTickets, setDirty);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockPos.CODEC.fieldOf("pos").forGetter(Packed::pos), RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.POINT_OF_INTEREST_TYPE).fieldOf("type").forGetter(Packed::poiType), Codec.INT.fieldOf("free_tickets").orElse(0).forGetter(Packed::freeTickets)).apply(instance, Packed::new));
        }
    }
}
