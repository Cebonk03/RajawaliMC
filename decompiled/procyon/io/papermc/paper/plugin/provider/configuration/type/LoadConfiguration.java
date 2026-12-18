// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration.type;

import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
record LoadConfiguration(@Required String name, boolean bootstrap) {}
