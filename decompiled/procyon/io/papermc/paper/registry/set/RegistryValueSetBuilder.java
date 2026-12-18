// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.registry.RegistryBuilder;

@ApiStatus.NonExtendable
public interface RegistryValueSetBuilder<API, ENTRY_BUILDER extends RegistryBuilder<API>>
{
    RegistryValueSetBuilder<API, ENTRY_BUILDER> add(final Consumer<RegistryBuilderFactory<API, ? extends ENTRY_BUILDER>> p0);
    
    RegistryValueSet<API> build();
}
