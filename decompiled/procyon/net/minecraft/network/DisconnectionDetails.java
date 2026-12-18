// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.papermc.paper.connection.DisconnectionReason;
import java.net.URI;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.network.chat.Component;

record DisconnectionDetails(Component reason, Optional<Path> report, Optional<URI> bugReportLink, Optional<Component> quitMessage, Optional<DisconnectionReason> disconnectionReason) {
    public DisconnectionDetails(final Component reason, final Optional<Path> report, final Optional<URI> bugReportLink) {
        this(reason, report, bugReportLink, Optional.empty(), Optional.empty());
    }
    
    public DisconnectionDetails(final Component reason) {
        this(reason, Optional.empty(), Optional.empty());
    }
}
