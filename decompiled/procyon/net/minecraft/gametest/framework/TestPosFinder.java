// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.core.BlockPos;
import java.util.stream.Stream;

@FunctionalInterface
public interface TestPosFinder
{
    Stream<BlockPos> findTestPos();
}
