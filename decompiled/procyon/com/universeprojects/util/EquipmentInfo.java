// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

public interface EquipmentInfo
{
    boolean shouldTickEnchantments();
    
    boolean hasUnsentEquipmentChanges();
    
    void onEquipmentChangesSent();
}
