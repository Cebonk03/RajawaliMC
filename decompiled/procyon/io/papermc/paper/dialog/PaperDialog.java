// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.dialog;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.Holder;
import net.minecraft.server.dialog.Dialog;
import io.papermc.paper.registry.HolderableBase;

public final class PaperDialog extends HolderableBase<net.minecraft.server.dialog.Dialog> implements Dialog
{
    public static Holder<net.minecraft.server.dialog.Dialog> bukkitToMinecraftHolder(final Dialog bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public static Dialog minecraftHolderToBukkit(final Holder<net.minecraft.server.dialog.Dialog> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.DIALOG);
    }
    
    public PaperDialog(final Holder<net.minecraft.server.dialog.Dialog> holder) {
        super(holder);
    }
}
