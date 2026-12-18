// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.advancement;

import java.util.Collections;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.minecraft.advancements.CriterionProgress;
import java.util.Date;
import org.bukkit.advancement.Advancement;
import net.minecraft.server.PlayerAdvancements;
import org.bukkit.advancement.AdvancementProgress;

public class CraftAdvancementProgress implements AdvancementProgress
{
    private final CraftAdvancement advancement;
    private final PlayerAdvancements playerData;
    private final net.minecraft.advancements.AdvancementProgress handle;
    
    public CraftAdvancementProgress(final CraftAdvancement advancement, final PlayerAdvancements player, final net.minecraft.advancements.AdvancementProgress handle) {
        this.advancement = advancement;
        this.playerData = player;
        this.handle = handle;
    }
    
    @Override
    public Advancement getAdvancement() {
        return this.advancement;
    }
    
    @Override
    public boolean isDone() {
        return this.handle.isDone();
    }
    
    @Override
    public boolean awardCriteria(final String criteria) {
        return this.playerData.award(this.advancement.getHandle(), criteria);
    }
    
    @Override
    public boolean revokeCriteria(final String criteria) {
        return this.playerData.revoke(this.advancement.getHandle(), criteria);
    }
    
    @Override
    public Date getDateAwarded(final String criteria) {
        final CriterionProgress criterion = this.handle.getCriterion(criteria);
        return (criterion == null) ? null : ((criterion.getObtained() == null) ? null : Date.from(criterion.getObtained()));
    }
    
    @Override
    public Collection<String> getRemainingCriteria() {
        return Collections.unmodifiableCollection((Collection<? extends String>)Lists.newArrayList((Iterable<?>)this.handle.getRemainingCriteria()));
    }
    
    @Override
    public Collection<String> getAwardedCriteria() {
        return Collections.unmodifiableCollection((Collection<? extends String>)Lists.newArrayList((Iterable<?>)this.handle.getCompletedCriteria()));
    }
}
