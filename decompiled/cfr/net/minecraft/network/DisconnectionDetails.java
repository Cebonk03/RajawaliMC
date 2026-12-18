/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import io.papermc.paper.connection.DisconnectionReason;
import java.net.URI;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.network.chat.Component;

public record DisconnectionDetails(Component reason, Optional<Path> report, Optional<URI> bugReportLink, Optional<Component> quitMessage, Optional<DisconnectionReason> disconnectionReason) {
    private static transient /* synthetic */ String MQTFxDuMXo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DisconnectionDetails(Component reason, Optional<Path> report, Optional<URI> bugReportLink) {
        this(reason, report, bugReportLink, Optional.empty(), Optional.empty());
    }

    public DisconnectionDetails(Component reason) {
        this(reason, Optional.empty(), Optional.empty());
    }
}

