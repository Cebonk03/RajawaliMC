// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.function.BiConsumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;

public class BuiltinTestFunctions extends TestFunctionLoader
{
    public static final ResourceKey<Consumer<GameTestHelper>> ALWAYS_PASS;
    public static final Consumer<GameTestHelper> ALWAYS_PASS_INSTANCE;
    
    private static ResourceKey<Consumer<GameTestHelper>> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<Consumer<GameTestHelper>>>)Registries.TEST_FUNCTION, Identifier.withDefaultNamespace(name));
    }
    
    public static Consumer<GameTestHelper> bootstrap(final Registry<Consumer<GameTestHelper>> registry) {
        TestFunctionLoader.registerLoader(new BuiltinTestFunctions());
        TestFunctionLoader.runLoaders(registry);
        return BuiltinTestFunctions.ALWAYS_PASS_INSTANCE;
    }
    
    @Override
    public void load(final BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> loader) {
        loader.accept(BuiltinTestFunctions.ALWAYS_PASS, BuiltinTestFunctions.ALWAYS_PASS_INSTANCE);
    }
    
    static {
        ALWAYS_PASS = create("always_pass");
        ALWAYS_PASS_INSTANCE = GameTestHelper::succeed;
    }
}
