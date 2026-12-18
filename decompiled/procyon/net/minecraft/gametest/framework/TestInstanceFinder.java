// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.core.Holder;
import java.util.stream.Stream;

@FunctionalInterface
public interface TestInstanceFinder
{
    Stream<Holder.Reference<GameTestInstance>> findTests();
}
