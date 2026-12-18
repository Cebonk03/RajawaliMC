/*
 * Decompiled with CFR 0.152.
 */
package org.jline.reader.impl.history;

import java.nio.file.Path;
import java.util.function.Consumer;
import org.jline.reader.impl.history.DefaultHistory;

final class DefaultHistory$$Lambda
implements Consumer {
    private final DefaultHistory arg$1;
    private final Path arg$2;
    private static transient /* synthetic */ String mCmGodVfvd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DefaultHistory$$Lambda(DefaultHistory defaultHistory, Path path) {
        this.arg$1 = defaultHistory;
        this.arg$2 = path;
    }

    public void accept(Object object) {
        this.arg$1.lambda$load$0(this.arg$2, (String)object);
    }
}

