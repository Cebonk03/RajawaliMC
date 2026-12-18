// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.ProblemReporter;

public class CriterionValidator
{
    private final ProblemReporter reporter;
    private final HolderGetter.Provider lootData;
    
    public CriterionValidator(final ProblemReporter reporter, final HolderGetter.Provider lootData) {
        this.reporter = reporter;
        this.lootData = lootData;
    }
    
    public void validateEntity(final Optional<ContextAwarePredicate> entity, final String name) {
        entity.ifPresent(predicate -> this.validateEntity(predicate, name));
    }
    
    public void validateEntities(final List<ContextAwarePredicate> entities, final String name) {
        this.validate(entities, LootContextParamSets.ADVANCEMENT_ENTITY, name);
    }
    
    public void validateEntity(final ContextAwarePredicate entity, final String name) {
        this.validate(entity, LootContextParamSets.ADVANCEMENT_ENTITY, name);
    }
    
    public void validate(final ContextAwarePredicate entity, final ContextKeySet contextKeySet, final String name) {
        entity.validate(new ValidationContext(this.reporter.forChild(new ProblemReporter.FieldPathElement(name)), contextKeySet, this.lootData));
    }
    
    public void validate(final List<ContextAwarePredicate> entities, final ContextKeySet contextKeySet, final String name) {
        for (int i = 0; i < entities.size(); ++i) {
            final ContextAwarePredicate contextAwarePredicate = entities.get(i);
            contextAwarePredicate.validate(new ValidationContext(this.reporter.forChild(new ProblemReporter.IndexedFieldPathElement(name, i)), contextKeySet, this.lootData));
        }
    }
}
