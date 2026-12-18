// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.MapCodec;

record RaiderPredicate(boolean hasRaid, boolean isCaptain) implements EntitySubPredicate {
    public static final MapCodec<RaiderPredicate> CODEC;
    public static final RaiderPredicate CAPTAIN_WITHOUT_RAID;
    
    @Override
    public MapCodec<RaiderPredicate> codec() {
        return EntitySubPredicates.RAIDER;
    }
    
    @Override
    public boolean matches(final Entity entity, final ServerLevel level, final Vec3 position) {
        if (entity instanceof final Raider raider) {
            if (raider.hasRaid() == this.hasRaid && raider.isCaptain() == this.isCaptain) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.optionalFieldOf("has_raid", false).forGetter(RaiderPredicate::hasRaid), Codec.BOOL.optionalFieldOf("is_captain", false).forGetter(RaiderPredicate::isCaptain)).apply(instance, RaiderPredicate::new));
        CAPTAIN_WITHOUT_RAID = new RaiderPredicate(false, true);
    }
}
