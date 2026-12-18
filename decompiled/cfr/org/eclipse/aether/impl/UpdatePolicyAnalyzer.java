/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

import org.eclipse.aether.RepositorySystemSession;

public interface UpdatePolicyAnalyzer {
    public String getEffectiveUpdatePolicy(RepositorySystemSession var1, String var2, String var3);

    public boolean isUpdatedRequired(RepositorySystemSession var1, long var2, String var4);
}

