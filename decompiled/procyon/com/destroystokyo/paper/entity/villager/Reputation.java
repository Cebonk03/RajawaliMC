// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity.villager;

import com.google.common.base.Preconditions;
import java.util.EnumMap;
import java.util.Map;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class Reputation
{
    private final Map<ReputationType, Integer> reputation;
    
    public Reputation() {
        this(new EnumMap<ReputationType, Integer>(ReputationType.class));
    }
    
    public Reputation(final Map<ReputationType, Integer> reputation) {
        Preconditions.checkNotNull(reputation, (Object)"reputation cannot be null");
        this.reputation = reputation;
    }
    
    public int getReputation(final ReputationType type) {
        Preconditions.checkNotNull(type, (Object)"the reputation type cannot be null");
        return this.reputation.getOrDefault(type, 0);
    }
    
    public void setReputation(final ReputationType type, final int value) {
        Preconditions.checkNotNull(type, (Object)"the reputation type cannot be null");
        this.reputation.put(type, value);
    }
    
    public boolean hasReputationSet(final ReputationType type) {
        return this.reputation.containsKey(type);
    }
}
