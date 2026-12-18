/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import java.util.function.BiConsumer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.util.ProblemReporter;

final class ReloadableServerRegistries$$Lambda
implements BiConsumer {
    private static transient /* synthetic */ String iMrloopJAu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReloadableServerRegistries$$Lambda() {
    }

    public void accept(Object object, Object object2) {
        ReloadableServerRegistries.lambda$validateLootRegistries$5((String)object, (ProblemReporter.Problem)object2);
    }
}

