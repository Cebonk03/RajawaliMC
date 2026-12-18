// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scoreboard;

import java.util.Iterator;
import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import net.minecraft.world.scores.Objective;
import java.util.Objects;
import org.bukkit.scoreboard.RenderType;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import java.util.Map;
import org.bukkit.scoreboard.Criteria;

public final class CraftCriteria implements Criteria
{
    private static final Map<String, CraftCriteria> DEFAULTS;
    private static final CraftCriteria DUMMY;
    final ObjectiveCriteria criteria;
    final String name;
    
    private CraftCriteria(final String name) {
        this.name = name;
        this.criteria = CraftCriteria.DUMMY.criteria;
    }
    
    private CraftCriteria(final ObjectiveCriteria criteria) {
        this.criteria = criteria;
        this.name = criteria.getName();
    }
    
    @Override
    public String getName() {
        return this.name;
    }
    
    @Override
    public boolean isReadOnly() {
        return this.criteria.isReadOnly();
    }
    
    @Override
    public RenderType getDefaultRenderType() {
        return RenderType.values()[this.criteria.getDefaultRenderType().ordinal()];
    }
    
    public static CraftCriteria getFromNMS(final ObjectiveCriteria criteria) {
        return Objects.requireNonNullElseGet(CraftCriteria.DEFAULTS.get(criteria.getName()), () -> new CraftCriteria(criteria));
    }
    
    public static CraftCriteria getFromNMS(final Objective objective) {
        return getFromNMS(objective.getCriteria());
    }
    
    public static CraftCriteria getFromBukkit(final String name) {
        final CraftCriteria criteria = CraftCriteria.DEFAULTS.get(name);
        if (criteria != null) {
            return criteria;
        }
        return ObjectiveCriteria.byName(name).map((Function<? super ObjectiveCriteria, ? extends CraftCriteria>)CraftCriteria::new).orElseGet(() -> new CraftCriteria(name));
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj instanceof final CraftCriteria craftCriteria) {
            return craftCriteria.name.equals(this.name);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.name.hashCode() ^ CraftCriteria.class.hashCode();
    }
    
    static {
        final ImmutableMap.Builder<String, CraftCriteria> defaults = ImmutableMap.builder();
        for (final Map.Entry<String, ObjectiveCriteria> entry : ObjectiveCriteria.CRITERIA_CACHE.entrySet()) {
            final String name = entry.getKey();
            final ObjectiveCriteria criteria = entry.getValue();
            defaults.put(name, new CraftCriteria(criteria));
        }
        DEFAULTS = defaults.build();
        DUMMY = CraftCriteria.DEFAULTS.get(ObjectiveCriteria.DUMMY.getName());
    }
}
