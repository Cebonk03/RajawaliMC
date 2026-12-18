// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import net.minecraft.util.context.ContextKey;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableSet;
import net.minecraft.resources.ResourceKey;
import java.util.Set;
import net.minecraft.core.HolderGetter;
import java.util.Optional;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.util.ProblemReporter;

public class ValidationContext
{
    private final ProblemReporter reporter;
    private final ContextKeySet contextKeySet;
    private final Optional<HolderGetter.Provider> resolver;
    private final Set<ResourceKey<?>> visitedElements;
    
    public ValidationContext(final ProblemReporter reporter, final ContextKeySet contextKeySet, final HolderGetter.Provider resolver) {
        this(reporter, contextKeySet, Optional.of(resolver), Set.of());
    }
    
    public ValidationContext(final ProblemReporter reporter, final ContextKeySet contextKeySet) {
        this(reporter, contextKeySet, Optional.empty(), Set.of());
    }
    
    private ValidationContext(final ProblemReporter reporter, final ContextKeySet contextKeySet, final Optional<HolderGetter.Provider> resolver, final Set<ResourceKey<?>> visitedElements) {
        this.reporter = reporter;
        this.contextKeySet = contextKeySet;
        this.resolver = resolver;
        this.visitedElements = visitedElements;
    }
    
    public ValidationContext forChild(final ProblemReporter.PathElement child) {
        return new ValidationContext(this.reporter.forChild(child), this.contextKeySet, this.resolver, this.visitedElements);
    }
    
    public ValidationContext enterElement(final ProblemReporter.PathElement element, final ResourceKey<?> key) {
        final Set<ResourceKey<?>> set = ImmutableSet.builder().addAll(this.visitedElements).add(key).build();
        return new ValidationContext(this.reporter.forChild(element), this.contextKeySet, this.resolver, set);
    }
    
    public boolean hasVisitedElement(final ResourceKey<?> key) {
        return this.visitedElements.contains(key);
    }
    
    public void reportProblem(final ProblemReporter.Problem problem) {
        this.reporter.report(problem);
    }
    
    public void validateContextUsage(final LootContextUser user) {
        final Set<ContextKey<?>> referencedContextParams = user.getReferencedContextParams();
        final Set<ContextKey<?>> set = Sets.difference(referencedContextParams, this.contextKeySet.allowed());
        if (!set.isEmpty()) {
            this.reporter.report(new ParametersNotProvidedProblem(set));
        }
    }
    
    public HolderGetter.Provider resolver() {
        return this.resolver.orElseThrow(() -> new UnsupportedOperationException("References not allowed"));
    }
    
    public boolean allowsReferences() {
        return this.resolver.isPresent();
    }
    
    public ValidationContext setContextKeySet(final ContextKeySet contextKeySet) {
        return new ValidationContext(this.reporter, contextKeySet, this.resolver, this.visitedElements);
    }
    
    public ProblemReporter reporter() {
        return this.reporter;
    }
    
    record MissingReferenceProblem(ResourceKey<?> referenced) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Missing element " + String.valueOf(this.referenced.identifier()) + " of type " + String.valueOf(this.referenced.registry());
        }
    }
    
    record ParametersNotProvidedProblem(Set<ContextKey<?>> notProvided) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Parameters " + String.valueOf(this.notProvided) + " are not provided in this context";
        }
    }
    
    record RecursiveReferenceProblem(ResourceKey<?> referenced) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return String.valueOf(this.referenced.identifier()) + " of type " + String.valueOf(this.referenced.registry()) + " is recursively called";
        }
    }
    
    record ReferenceNotAllowedProblem(ResourceKey<?> referenced) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Reference to " + String.valueOf(this.referenced.identifier()) + " of type " + String.valueOf(this.referenced.registry()) + " was used, but references are not allowed";
        }
    }
}
