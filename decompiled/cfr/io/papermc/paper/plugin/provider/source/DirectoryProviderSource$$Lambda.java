/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.source;

import io.papermc.paper.plugin.provider.source.DirectoryProviderSource;
import java.nio.file.Path;
import java.util.function.Predicate;

final class DirectoryProviderSource$$Lambda
implements Predicate {
    private final DirectoryProviderSource arg$1;
    private static transient /* synthetic */ String JSfmAkCwmb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DirectoryProviderSource$$Lambda(DirectoryProviderSource directoryProviderSource) {
        this.arg$1 = directoryProviderSource;
    }

    public boolean test(Object object) {
        return this.arg$1.isValidFile((Path)object);
    }
}

