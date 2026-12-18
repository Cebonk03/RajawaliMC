// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.transformer;

import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;
import org.eclipse.aether.RepositoryException;
import java.util.Collection;

public final class JavaScopeSelector extends ConflictResolver.ScopeSelector
{
    @Override
    public void selectScope(final ConflictResolver.ConflictContext context) throws RepositoryException {
        String scope = context.getWinner().getDependency().getScope();
        if (!"system".equals(scope)) {
            scope = this.chooseEffectiveScope(context.getItems());
        }
        context.setScope(scope);
    }
    
    private String chooseEffectiveScope(final Collection<ConflictResolver.ConflictItem> items) {
        final Set<String> scopes = new HashSet<String>();
        for (final ConflictResolver.ConflictItem item : items) {
            if (item.getDepth() <= 1) {
                return item.getDependency().getScope();
            }
            scopes.addAll(item.getScopes());
        }
        return this.chooseEffectiveScope(scopes);
    }
    
    private String chooseEffectiveScope(final Set<String> scopes) {
        if (scopes.size() > 1) {
            scopes.remove("system");
        }
        String effectiveScope = "";
        if (scopes.size() == 1) {
            effectiveScope = scopes.iterator().next();
        }
        else if (scopes.contains("compile")) {
            effectiveScope = "compile";
        }
        else if (scopes.contains("runtime")) {
            effectiveScope = "runtime";
        }
        else if (scopes.contains("provided")) {
            effectiveScope = "provided";
        }
        else if (scopes.contains("test")) {
            effectiveScope = "test";
        }
        return effectiveScope;
    }
}
