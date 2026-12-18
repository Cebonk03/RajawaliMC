// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.RepositorySystemSession;

public interface UpdatePolicyAnalyzer
{
    String getEffectiveUpdatePolicy(final RepositorySystemSession p0, final String p1, final String p2);
    
    boolean isUpdatedRequired(final RepositorySystemSession p0, final long p1, final String p2);
}
