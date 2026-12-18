package io.papermc.paper.plugin.provider.configuration.type;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record LoadConfiguration(String name, boolean bootstrap) {
}
