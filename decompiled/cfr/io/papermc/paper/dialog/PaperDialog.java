/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.HolderableBase;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.CraftRegistry;

public final class PaperDialog
extends HolderableBase<net.minecraft.server.dialog.Dialog>
implements Dialog {
    private static transient /* synthetic */ String PXoYjmrZld = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Holder<net.minecraft.server.dialog.Dialog> bukkitToMinecraftHolder(Dialog bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public static Dialog minecraftHolderToBukkit(Holder<net.minecraft.server.dialog.Dialog> minecraft) {
        return (Dialog)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.DIALOG);
    }

    public PaperDialog(Holder<net.minecraft.server.dialog.Dialog> holder) {
        super(holder);
    }
}

