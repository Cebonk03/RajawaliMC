package org.bukkit.craftbukkit;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.craftbukkit.util.CraftChatMessage;

public class CraftServerLinks implements org.bukkit.ServerLinks {
   private final DedicatedServer server;
   private ServerLinks serverLinks;

   public CraftServerLinks(DedicatedServer server) {
      this(server, null);
   }

   public CraftServerLinks(ServerLinks serverLinks) {
      this(null, serverLinks);
   }

   private CraftServerLinks(DedicatedServer server, ServerLinks serverLinks) {
      this.server = server;
      this.serverLinks = serverLinks;
   }

   @Override
   public org.bukkit.ServerLinks.ServerLink getLink(org.bukkit.ServerLinks.Type type) {
      Preconditions.checkArgument(type != null, "type cannot be null");
      return this.getServerLinks().findKnownType(fromBukkit(type)).map(CraftServerLinks.CraftServerLink::new).orElse(null);
   }

   @Override
   public List<org.bukkit.ServerLinks.ServerLink> getLinks() {
      return this.getServerLinks().entries().stream().map(nms -> new CraftServerLinks.CraftServerLink(nms)).toList();
   }

   @Override
   public org.bukkit.ServerLinks.ServerLink setLink(org.bukkit.ServerLinks.Type type, URI url) {
      Preconditions.checkArgument(type != null, "type cannot be null");
      Preconditions.checkArgument(url != null, "url cannot be null");
      org.bukkit.ServerLinks.ServerLink existing = this.getLink(type);
      if (existing != null) {
         this.removeLink(existing);
      }

      return this.addLink(type, url);
   }

   @Override
   public org.bukkit.ServerLinks.ServerLink addLink(org.bukkit.ServerLinks.Type type, URI url) {
      Preconditions.checkArgument(type != null, "type cannot be null");
      Preconditions.checkArgument(url != null, "url cannot be null");
      CraftServerLinks.CraftServerLink link = new CraftServerLinks.CraftServerLink(ServerLinks.Entry.knownType(fromBukkit(type), url));
      this.addLink(link);
      return link;
   }

   @Override
   public org.bukkit.ServerLinks.ServerLink addLink(Component displayName, URI url) {
      Preconditions.checkArgument(displayName != null, "displayName cannot be null");
      Preconditions.checkArgument(url != null, "url cannot be null");
      CraftServerLinks.CraftServerLink link = new CraftServerLinks.CraftServerLink(ServerLinks.Entry.custom(PaperAdventure.asVanilla(displayName), url));
      this.addLink(link);
      return link;
   }

   @Override
   public org.bukkit.ServerLinks.ServerLink addLink(String displayName, URI url) {
      Preconditions.checkArgument(displayName != null, "displayName cannot be null");
      Preconditions.checkArgument(url != null, "url cannot be null");
      CraftServerLinks.CraftServerLink link = new CraftServerLinks.CraftServerLink(
         ServerLinks.Entry.custom(CraftChatMessage.fromStringOrNull(displayName), url)
      );
      this.addLink(link);
      return link;
   }

   private void addLink(CraftServerLinks.CraftServerLink link) {
      List<ServerLinks.Entry> lst = new ArrayList<>(this.getServerLinks().entries());
      lst.add(link.handle);
      this.setLinks(new ServerLinks(lst));
   }

   @Override
   public boolean removeLink(org.bukkit.ServerLinks.ServerLink link) {
      Preconditions.checkArgument(link != null, "link cannot be null");
      List<ServerLinks.Entry> lst = new ArrayList<>(this.getServerLinks().entries());
      boolean result = lst.remove(((CraftServerLinks.CraftServerLink)link).handle);
      this.setLinks(new ServerLinks(lst));
      return result;
   }

   @Override
   public org.bukkit.ServerLinks copy() {
      return new CraftServerLinks(this.getServerLinks());
   }

   public ServerLinks getServerLinks() {
      return this.server != null ? this.server.serverLinks() : this.serverLinks;
   }

   private void setLinks(ServerLinks links) {
      if (this.server != null) {
         this.server.serverLinks = links;
      } else {
         this.serverLinks = links;
      }
   }

   private static ServerLinks.KnownLinkType fromBukkit(org.bukkit.ServerLinks.Type type) {
      return ServerLinks.KnownLinkType.values()[type.ordinal()];
   }

   private static org.bukkit.ServerLinks.Type fromNMS(ServerLinks.KnownLinkType nms) {
      return org.bukkit.ServerLinks.Type.values()[nms.ordinal()];
   }

   public static class CraftServerLink implements org.bukkit.ServerLinks.ServerLink {
      private final ServerLinks.Entry handle;

      public CraftServerLink(ServerLinks.Entry handle) {
         this.handle = handle;
      }

      @Override
      public org.bukkit.ServerLinks.Type getType() {
         return this.handle.type().left().map(CraftServerLinks::fromNMS).orElse(null);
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
