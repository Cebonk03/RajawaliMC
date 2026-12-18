// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.util.Mth;
import javax.annotation.concurrent.Immutable;

@Immutable
public class DifficultyInstance
{
    private static final float DIFFICULTY_TIME_GLOBAL_OFFSET = -72000.0f;
    private static final float MAX_DIFFICULTY_TIME_GLOBAL = 1440000.0f;
    private static final float MAX_DIFFICULTY_TIME_LOCAL = 3600000.0f;
    private final Difficulty base;
    private final float effectiveDifficulty;
    
    public DifficultyInstance(final Difficulty base, final long levelTime, final long chunkInhabitedTime, final float moonPhaseFactor) {
        this.base = base;
        this.effectiveDifficulty = this.calculateDifficulty(base, levelTime, chunkInhabitedTime, moonPhaseFactor);
    }
    
    public Difficulty getDifficulty() {
        return this.base;
    }
    
    public float getEffectiveDifficulty() {
        return this.effectiveDifficulty;
    }
    
    public boolean isHard() {
        return this.effectiveDifficulty >= Difficulty.HARD.ordinal();
    }
    
    public boolean isHarderThan(final float difficulty) {
        return this.effectiveDifficulty > difficulty;
    }
    
    public float getSpecialMultiplier() {
        if (this.effectiveDifficulty < 2.0f) {
            return 0.0f;
        }
        return (this.effectiveDifficulty > 4.0f) ? 1.0f : ((this.effectiveDifficulty - 2.0f) / 2.0f);
    }
    
    private float calculateDifficulty(final Difficulty difficulty, final long levelTime, final long chunkInhabitedTime, final float moonPhaseFactor) {
        if (difficulty == Difficulty.PEACEFUL) {
            return 0.0f;
        }
        final boolean flag = difficulty == Difficulty.HARD;
        float f = 0.75f;
        final float f2 = Mth.clamp((levelTime - 72000.0f) / 1440000.0f, 0.0f, 1.0f) * 0.25f;
        f += f2;
        float f3 = 0.0f;
        f3 += Mth.clamp(chunkInhabitedTime / 3600000.0f, 0.0f, 1.0f) * (flag ? 1.0f : 0.75f);
        f3 += Mth.clamp(moonPhaseFactor * 0.25f, 0.0f, f2);
        if (difficulty == Difficulty.EASY) {
            f3 *= 0.5f;
        }
        f += f3;
        return difficulty.getId() * f;
    }
}
