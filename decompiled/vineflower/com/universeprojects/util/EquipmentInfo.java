package com.universeprojects.util;

public interface EquipmentInfo {
   boolean shouldTickEnchantments();

   boolean hasUnsentEquipmentChanges();

   void onEquipmentChangesSent();
}
