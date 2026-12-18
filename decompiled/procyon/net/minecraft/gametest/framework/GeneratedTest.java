// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import java.util.Map;

record GeneratedTest(Map<Identifier, TestData<ResourceKey<TestEnvironmentDefinition>>> tests, ResourceKey<Consumer<GameTestHelper>> functionKey, Consumer<GameTestHelper> function) {
    public GeneratedTest(final Map<Identifier, TestData<ResourceKey<TestEnvironmentDefinition>>> tests, final Identifier functionKey, final Consumer<GameTestHelper> function) {
        this(tests, ResourceKey.create((ResourceKey<? extends Registry<Consumer<GameTestHelper>>>)Registries.TEST_FUNCTION, functionKey), function);
    }
    
    public GeneratedTest(final Identifier functionKey, final TestData<ResourceKey<TestEnvironmentDefinition>> testData, final Consumer<GameTestHelper> function) {
        this(Map.of(functionKey, testData), functionKey, function);
    }
}
