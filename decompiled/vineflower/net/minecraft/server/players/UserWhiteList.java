package net.minecraft.server.players;

import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.google.gson.JsonObject;
import io.papermc.paper.event.server.WhitelistStateUpdateEvent;
import java.io.File;
import java.util.Objects;
import net.minecraft.server.notifications.NotificationService;

public class UserWhiteList extends StoredUserList<NameAndId, UserWhiteListEntry> {
   public UserWhiteList(File file, NotificationService notificationService) {
      super(file, notificationService);
   }

   @Override
   protected StoredUserEntry<NameAndId> createEntry(JsonObject entryData) {
      return new UserWhiteListEntry(entryData);
   }

   public boolean isWhiteListed(NameAndId nameAndId) {
      return this.contains(nameAndId);
   }

   public boolean add(UserWhiteListEntry entry) {
      if (!new WhitelistStateUpdateEvent(
            CraftPlayerProfile.asBukkitCopy(entry.getUser().toUncompletedGameProfile()), WhitelistStateUpdateEvent.WhitelistStatus.ADDED
         )
         .callEvent()) {
         return false;
      }

      if (super.add(entry)) {
         if (entry.getUser() != null) {
            super.notificationService.playerAddedToAllowlist(entry.getUser());
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean remove(NameAndId user) {
      if (!new WhitelistStateUpdateEvent(CraftPlayerProfile.asBukkitCopy(user.toUncompletedGameProfile()), WhitelistStateUpdateEvent.WhitelistStatus.REMOVED)
         .callEvent()) {
         return false;
      } else if (super.remove(user)) {
         super.notificationService.playerRemovedFromAllowlist(user);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void clear() {
      for (UserWhiteListEntry userWhiteListEntry : this.getEntries()) {
         if (userWhiteListEntry.getUser() != null) {
            super.notificationService.playerRemovedFromAllowlist(userWhiteListEntry.getUser());
         }
      }

      super.clear();
   }

   @Override
   public String[] getUserList() {
      return this.getEntries().stream().map(StoredUserEntry::getUser).filter(Objects::nonNull).map(NameAndId::name).toArray(String[]::new);
   }

   protected String getKeyForUser(NameAndId user) {
      return user.id().toString();
   }
}
