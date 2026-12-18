// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import java.net.URI;
import java.util.List;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.ServerLinks;

public class CraftServerLinks implements ServerLinks
{
    private final DedicatedServer server;
    private net.minecraft.server.ServerLinks serverLinks;
    
    public CraftServerLinks(final DedicatedServer server) {
        this(server, null);
    }
    
    public CraftServerLinks(final net.minecraft.server.ServerLinks serverLinks) {
        this(null, serverLinks);
    }
    
    private CraftServerLinks(final DedicatedServer server, final net.minecraft.server.ServerLinks serverLinks) {
        this.server = server;
        this.serverLinks = serverLinks;
    }
    
    @Override
    public ServerLink getLink(final Type type) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null");
        return this.getServerLinks().findKnownType(fromBukkit(type)).map((Function<? super net.minecraft.server.ServerLinks.Entry, ? extends ServerLink>)CraftServerLink::new).orElse(null);
    }
    
    @Override
    public List<ServerLink> getLinks() {
        return this.getServerLinks().entries().stream().map(nms -> new CraftServerLink(nms)).toList();
    }
    
    @Override
    public ServerLink setLink(final Type type, final URI url) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null");
        Preconditions.checkArgument(url != null, (Object)"url cannot be null");
        final ServerLink existing = this.getLink(type);
        if (existing != null) {
            this.removeLink(existing);
        }
        return this.addLink(type, url);
    }
    
    @Override
    public ServerLink addLink(final Type type, final URI url) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null");
        Preconditions.checkArgument(url != null, (Object)"url cannot be null");
        final CraftServerLink link = new CraftServerLink(net.minecraft.server.ServerLinks.Entry.knownType(fromBukkit(type), url));
        this.addLink(link);
        return link;
    }
    
    @Override
    public ServerLink addLink(final Component displayName, final URI url) {
        Preconditions.checkArgument(displayName != null, (Object)"displayName cannot be null");
        Preconditions.checkArgument(url != null, (Object)"url cannot be null");
        final CraftServerLink link = new CraftServerLink(net.minecraft.server.ServerLinks.Entry.custom(PaperAdventure.asVanilla(displayName), url));
        this.addLink(link);
        return link;
    }
    
    @Override
    public ServerLink addLink(final String displayName, final URI url) {
        Preconditions.checkArgument(displayName != null, (Object)"displayName cannot be null");
        Preconditions.checkArgument(url != null, (Object)"url cannot be null");
        final CraftServerLink link = new CraftServerLink(net.minecraft.server.ServerLinks.Entry.custom(CraftChatMessage.fromStringOrNull(displayName), url));
        this.addLink(link);
        return link;
    }
    
    private void addLink(final CraftServerLink link) {
        final List<net.minecraft.server.ServerLinks.Entry> lst = new ArrayList<net.minecraft.server.ServerLinks.Entry>(this.getServerLinks().entries());
        lst.add(link.handle);
        this.setLinks(new net.minecraft.server.ServerLinks(lst));
    }
    
    @Override
    public boolean removeLink(final ServerLink link) {
        Preconditions.checkArgument(link != null, (Object)"link cannot be null");
        final List<net.minecraft.server.ServerLinks.Entry> lst = new ArrayList<net.minecraft.server.ServerLinks.Entry>(this.getServerLinks().entries());
        final boolean result = lst.remove(((CraftServerLink)link).handle);
        this.setLinks(new net.minecraft.server.ServerLinks(lst));
        return result;
    }
    
    @Override
    public ServerLinks copy() {
        return new CraftServerLinks(this.getServerLinks());
    }
    
    public net.minecraft.server.ServerLinks getServerLinks() {
        return (this.server != null) ? this.server.serverLinks() : this.serverLinks;
    }
    
    private void setLinks(final net.minecraft.server.ServerLinks links) {
        if (this.server != null) {
            this.server.serverLinks = links;
        }
        else {
            this.serverLinks = links;
        }
    }
    
    private static net.minecraft.server.ServerLinks.KnownLinkType fromBukkit(final Type type) {
        return net.minecraft.server.ServerLinks.KnownLinkType.values()[type.ordinal()];
    }
    
    private static Type fromNMS(final net.minecraft.server.ServerLinks.KnownLinkType nms) {
        return Type.values()[nms.ordinal()];
    }
    
    public static class CraftServerLink implements ServerLink
    {
        private final net.minecraft.server.ServerLinks.Entry handle;
        
        public CraftServerLink(final net.minecraft.server.ServerLinks.Entry handle) {
            this.handle = handle;
        }
        
        @Override
        public Type getType() {
            return this.handle.type().left().map((Function<? super net.minecraft.server.ServerLinks.KnownLinkType, ? extends Type>)CraftServerLinks::fromNMS).orElse(null);
        }
        
        @Override
        public String getDisplayName() {
            return CraftChatMessage.fromComponent(this.handle.displayName());
        }
        
        @Override
        public Component displayName() {
            return PaperAdventure.asAdventure(this.handle.displayName());
        }
        
        @Override
        public URI getUrl() {
            return this.handle.link();
        }
    }
}
