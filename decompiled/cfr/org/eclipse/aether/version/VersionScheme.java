/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.version;

import org.eclipse.aether.version.InvalidVersionSpecificationException;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.version.VersionConstraint;
import org.eclipse.aether.version.VersionRange;

public interface VersionScheme {
    public Version parseVersion(String var1) throws InvalidVersionSpecificationException;

    public VersionRange parseVersionRange(String var1) throws InvalidVersionSpecificationException;

    public VersionConstraint parseVersionConstraint(String var1) throws InvalidVersionSpecificationException;
}

