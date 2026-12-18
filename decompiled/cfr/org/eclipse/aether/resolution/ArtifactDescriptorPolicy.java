/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.resolution;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.resolution.ArtifactDescriptorPolicyRequest;

public interface ArtifactDescriptorPolicy {
    public static final int STRICT = 0;
    public static final int IGNORE_MISSING = 1;
    public static final int IGNORE_INVALID = 2;
    public static final int IGNORE_ERRORS = 3;

    public int getPolicy(RepositorySystemSession var1, ArtifactDescriptorPolicyRequest var2);
}

