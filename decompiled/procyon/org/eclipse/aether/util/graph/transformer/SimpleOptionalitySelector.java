// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.transformer;

import java.util.Iterator;
import org.eclipse.aether.RepositoryException;
import java.util.Collection;

public final class SimpleOptionalitySelector extends ConflictResolver.OptionalitySelector
{
    @Override
    public void selectOptionality(final ConflictResolver.ConflictContext context) throws RepositoryException {
        final boolean optional = this.chooseEffectiveOptionality(context.getItems());
        context.setOptional(Boolean.valueOf(optional));
    }
    
    private boolean chooseEffectiveOptionality(final Collection<ConflictResolver.ConflictItem> items) {
        boolean optional = true;
        for (final ConflictResolver.ConflictItem item : items) {
            if (item.getDepth() <= 1) {
                return item.getDependency().isOptional();
            }
            if ((item.getOptionalities() & 0x1) == 0x0) {
                continue;
            }
            optional = false;
        }
        return optional;
    }
}
