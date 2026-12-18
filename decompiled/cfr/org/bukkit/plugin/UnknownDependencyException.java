/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin;

import java.util.Collection;
import org.jetbrains.annotations.NotNull;

public class UnknownDependencyException
extends RuntimeException {
    private static final long serialVersionUID = 5721389371901775895L;
    private static transient /* synthetic */ String XtCrdoFuJC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public UnknownDependencyException(Throwable throwable) {
        super(throwable);
    }

    public UnknownDependencyException(String message) {
        super(message);
    }

    public UnknownDependencyException(Throwable throwable, String message) {
        super(message, throwable);
    }

    public UnknownDependencyException() {
    }

    public UnknownDependencyException(@NotNull Collection<String> missingDependencies, @NotNull String pluginName) {
        this("Unknown/missing dependency plugins: [" + String.join((CharSequence)", ", missingDependencies) + "]. Please download and install these plugins to run '" + pluginName + "'.");
    }
}

