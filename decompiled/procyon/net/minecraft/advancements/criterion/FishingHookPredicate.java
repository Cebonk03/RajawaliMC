// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.MapCodec;
import java.util.Optional;

record FishingHookPredicate(Optional<Boolean> inOpenWater) implements EntitySubPredicate {
    public static final FishingHookPredicate ANY;
    public static final MapCodec<FishingHookPredicate> CODEC;
    
    public static FishingHookPredicate inOpenWater(final boolean inOpenWater) {
        return new FishingHookPredicate(Optional.of(inOpenWater));
    }
    
    @Override
    public MapCodec<FishingHookPredicate> codec() {
        return EntitySubPredicates.FISHING_HOOK;
    }
    
    @Override
    public boolean matches(final Entity entity, final ServerLevel level, final Vec3 position) {
        if (!this.inOpenWater.isEmpty()) {
            if (entity instanceof final FishingHook fishingHook) {
                if (this.inOpenWater.get() == fishingHook.isOpenWaterFishing()) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    static {
        ANY = new FishingHookPredicate(Optional.empty());
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.optionalFieldOf("in_open_water").forGetter(FishingHookPredicate::inOpenWater)).apply(instance, FishingHookPredicate::new));
    }
}
