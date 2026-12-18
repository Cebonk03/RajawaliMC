package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.util.Date;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class UserBanListEntry extends BanListEntry<NameAndId> {
   private static final Component MESSAGE_UNKNOWN_USER = Component.translatable("commands.banlist.entry.unknown");

   public UserBanListEntry(@Nullable NameAndId user) {
      this(user, null, null, null, null);
   }

   public UserBanListEntry(@Nullable NameAndId user, @Nullable Date created, @Nullable String source, @Nullable Date expires, @Nullable String reason) {
      super(user, created, source, expires, reason);
   }

   public UserBanListEntry(JsonObject entryData) {
      super(parseNameAndId(entryData), entryData);
   }

   @Override
   protected void serialize(JsonObject data) {
      if (this.getUser() != null) {
         this.getUser().appendTo(data);
         super.serialize(data);
      }
   }

   @Override
   public Component getDisplayName() {
      NameAndId nameAndId = this.getUser();
      return nameAndId != null ? Component.literal(nameAndId.name()) : MESSAGE_UNKNOWN_USER;
   }

   private static @Nullable NameAndId parseNameAndId(JsonObject json) {
      UUID uuid = null;
      String name = null;
      if (json.has("uuid")) {
         String asString = json.get("uuid").getAsString();

         try {
            uuid = UUID.fromString(asString);
         } catch (Throwable var5) {
         }
      }

      if (json.has("name")) {
         name = json.get("name").getAsString();
      }

      return uuid == null && name == null ? null : new NameAndId(uuid, name);
   }
}
