/*
 * Decompiled with CFR 0.152.
 */
package io.netty.util.internal;

import io.netty.util.internal.PlatformDependent;
import java.nio.file.Path;
import java.security.PrivilegedAction;
import java.util.Set;

final class PlatformDependent$$Lambda
implements PrivilegedAction {
    private final Path arg$1;
    private final Set arg$2;
    private final String arg$3;
    private static transient /* synthetic */ String GHGlHDxadX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlatformDependent$$Lambda(Path path, Set set, String string) {
        this.arg$1 = path;
        this.arg$2 = set;
        this.arg$3 = string;
    }

    public Object run() {
        return PlatformDependent.lambda$processOsReleaseFile$0(this.arg$1, this.arg$2, this.arg$3);
    }
}

