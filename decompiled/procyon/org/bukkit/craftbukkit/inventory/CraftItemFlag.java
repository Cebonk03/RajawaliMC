// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemFlag;

public class CraftItemFlag
{
    public static String bukkitToString(final ItemFlag bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return bukkit.name();
    }
    
    public static ItemFlag stringToBukkit(String string) {
        Preconditions.checkArgument(string != null);
        string = FieldRename.convertItemFlagName(ApiVersion.CURRENT, string);
        return ItemFlag.valueOf(string);
    }
}
