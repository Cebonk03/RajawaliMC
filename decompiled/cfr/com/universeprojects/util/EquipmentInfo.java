/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

public interface EquipmentInfo {
    public boolean shouldTickEnchantments();

    public boolean hasUnsentEquipmentChanges();

    public void onEquipmentChangesSent();
}

