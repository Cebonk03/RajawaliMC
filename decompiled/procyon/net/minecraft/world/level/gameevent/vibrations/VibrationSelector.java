// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent.vibrations;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import java.util.function.Function;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.apache.commons.lang3.tuple.Pair;
import java.util.Optional;
import com.mojang.serialization.Codec;

public class VibrationSelector
{
    public static final Codec<VibrationSelector> CODEC;
    private Optional<Pair<VibrationInfo, Long>> currentVibrationData;
    
    public VibrationSelector(final Optional<VibrationInfo> event, final long tick) {
        this.currentVibrationData = event.map(inf -> Pair.of(inf, tick));
    }
    
    public VibrationSelector() {
        this.currentVibrationData = Optional.empty();
    }
    
    public void addCandidate(final VibrationInfo vibrationInfo, final long tick) {
        if (this.shouldReplaceVibration(vibrationInfo, tick)) {
            this.currentVibrationData = Optional.of(Pair.of(vibrationInfo, tick));
        }
    }
    
    private boolean shouldReplaceVibration(final VibrationInfo vibrationInfo, final long tick) {
        if (this.currentVibrationData.isEmpty()) {
            return true;
        }
        final Pair<VibrationInfo, Long> pair = this.currentVibrationData.get();
        final long right = pair.getRight();
        if (tick != right) {
            return false;
        }
        final VibrationInfo vibrationInfo2 = pair.getLeft();
        return vibrationInfo.distance() < vibrationInfo2.distance() || (vibrationInfo.distance() <= vibrationInfo2.distance() && VibrationSystem.getGameEventFrequency(vibrationInfo.gameEvent()) > VibrationSystem.getGameEventFrequency(vibrationInfo2.gameEvent()));
    }
    
    public Optional<VibrationInfo> chosenCandidate(final long tick) {
        if (this.currentVibrationData.isEmpty()) {
            return Optional.empty();
        }
        return ((long)this.currentVibrationData.get().getRight() < tick) ? Optional.of(this.currentVibrationData.get().getLeft()) : Optional.empty();
    }
    
    public void startOver() {
        this.currentVibrationData = Optional.empty();
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(VibrationInfo.CODEC.lenientOptionalFieldOf("event").forGetter(selector -> selector.currentVibrationData.map((Function<? super Pair<VibrationInfo, Long>, ?>)Pair::getLeft)), Codec.LONG.fieldOf("tick").forGetter(selector -> selector.currentVibrationData.map((Function<? super Pair<VibrationInfo, Long>, ? extends Long>)Pair::getRight).orElse(-1L))).apply(instance, VibrationSelector::new));
    }
}
