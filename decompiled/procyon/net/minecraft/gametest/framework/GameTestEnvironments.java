// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.List;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public interface GameTestEnvironments
{
    public static final String DEFAULT = "default";
    public static final ResourceKey<TestEnvironmentDefinition> DEFAULT_KEY = create("default");
    
    default ResourceKey<TestEnvironmentDefinition> create(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<TestEnvironmentDefinition>>)Registries.TEST_ENVIRONMENT, Identifier.withDefaultNamespace(name));
    }
    
    default void bootstrap(final BootstrapContext<TestEnvironmentDefinition> context) {
        context.register(GameTestEnvironments.DEFAULT_KEY, new TestEnvironmentDefinition.AllOf(List.of()));
    }
}
