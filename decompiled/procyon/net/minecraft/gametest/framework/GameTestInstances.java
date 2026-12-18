// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public interface GameTestInstances
{
    public static final ResourceKey<GameTestInstance> ALWAYS_PASS = create("always_pass");
    
    default void bootstrap(final BootstrapContext<GameTestInstance> context) {
        final HolderGetter<Consumer<GameTestHelper>> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends Consumer<GameTestHelper>>>)Registries.TEST_FUNCTION);
        final HolderGetter<TestEnvironmentDefinition> holderGetter2 = context.lookup((ResourceKey<? extends Registry<? extends TestEnvironmentDefinition>>)Registries.TEST_ENVIRONMENT);
        context.register(GameTestInstances.ALWAYS_PASS, new FunctionGameTestInstance(BuiltinTestFunctions.ALWAYS_PASS, new TestData<Holder<TestEnvironmentDefinition>>(holderGetter2.getOrThrow(GameTestEnvironments.DEFAULT_KEY), Identifier.withDefaultNamespace("empty"), 1, 1, false)));
    }
    
    default ResourceKey<GameTestInstance> create(final String key) {
        return ResourceKey.create((ResourceKey<? extends Registry<GameTestInstance>>)Registries.TEST_INSTANCE, Identifier.withDefaultNamespace(key));
    }
}
