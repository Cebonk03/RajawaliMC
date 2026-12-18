// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.core.Holder;
import java.util.Collection;

record GameTestBatch(int index, Collection<GameTestInfo> gameTestInfos, Holder<TestEnvironmentDefinition> environment) {
    public GameTestBatch {
        if (gameTestInfos.isEmpty()) {
            throw new IllegalArgumentException("A GameTestBatch must include at least one GameTestInfo!");
        }
    }
}
