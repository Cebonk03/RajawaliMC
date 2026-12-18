// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import java.util.Collections;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

class PlayerScores
{
    private final Reference2ObjectOpenHashMap<Objective, Score> scores;
    
    PlayerScores() {
        this.scores = new Reference2ObjectOpenHashMap<Objective, Score>(16, 0.5f);
    }
    
    public Score get(final Objective objective) {
        return this.scores.get(objective);
    }
    
    public Score getOrCreate(final Objective objective, final Consumer<Score> creator) {
        return this.scores.computeIfAbsent(objective, object -> {
            final Score score = new Score();
            creator.accept(score);
            return score;
        });
    }
    
    public boolean remove(final Objective objective) {
        return this.scores.remove(objective) != null;
    }
    
    public boolean hasScores() {
        return !this.scores.isEmpty();
    }
    
    public Object2IntMap<Objective> listScores() {
        final Object2IntMap<Objective> map = new Object2IntOpenHashMap<Objective>();
        this.scores.forEach((objective, score) -> map.put(objective, score.value()));
        return map;
    }
    
    void setScore(final Objective objective, final Score score) {
        this.scores.put(objective, score);
    }
    
    Map<Objective, Score> listRawScores() {
        return Collections.unmodifiableMap((Map<? extends Objective, ? extends Score>)this.scores);
    }
}
