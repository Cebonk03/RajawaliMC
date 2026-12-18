// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.PaperRegistryBuilderFactory;
import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.List;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryBuilder;
import org.bukkit.Keyed;

public class RegistryValueSetBuilderImpl<M, API extends Keyed, BUILDER extends RegistryBuilder<API>> implements RegistryValueSetBuilder<API, BUILDER>
{
    private final RegistryKey<API> registryKey;
    private final Conversions conversions;
    private final List<API> instances;
    
    public RegistryValueSetBuilderImpl(final RegistryKey<API> registryKey, final Conversions conversions) {
        this.instances = new ArrayList<API>();
        this.registryKey = registryKey;
        this.conversions = conversions;
    }
    
    @Override
    public RegistryValueSetBuilder<API, BUILDER> add(final Consumer<RegistryBuilderFactory<API, ? extends BUILDER>> builder) {
        this.instances.add(this.conversions.createApiInstanceFromBuilder(this.registryKey, (Consumer<? super PaperRegistryBuilderFactory<Object, API, PaperRegistryBuilder>>)builder));
        return this;
    }
    
    @Override
    public RegistryValueSet<API> build() {
        return RegistrySet.valueSet(this.registryKey, (Iterable<? extends API>)this.instances);
    }
}
