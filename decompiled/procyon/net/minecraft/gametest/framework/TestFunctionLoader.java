// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.Iterator;
import net.minecraft.resources.ResourceKey;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import java.util.List;

public abstract class TestFunctionLoader
{
    private static final List<TestFunctionLoader> loaders;
    
    public static void registerLoader(final TestFunctionLoader loader) {
        TestFunctionLoader.loaders.add(loader);
    }
    
    public static void runLoaders(final Registry<Consumer<GameTestHelper>> registry) {
        for (final TestFunctionLoader testFunctionLoader : TestFunctionLoader.loaders) {
            testFunctionLoader.load((key, function) -> Registry.register(registry, (ResourceKey<Object>)key, function));
        }
    }
    
    public abstract void load(final BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> p0);
    
    static {
        loaders = new ArrayList<TestFunctionLoader>();
    }
}
