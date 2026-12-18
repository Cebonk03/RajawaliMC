// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.action;

import com.google.common.base.Preconditions;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.util.Codec;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.nbt.Tag;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.key.Key;

record CustomClickActionImpl(Key id, BinaryTagHolder additions) implements DialogAction.CustomClickAction {
    public CustomClickActionImpl {
        if (additions != null) {
            try {
                final Tag tag = additions.get(PaperAdventure.NBT_CODEC);
                Preconditions.checkArgument(tag instanceof CompoundTag, (Object)"Additions must be a compound tag");
            }
            catch (final CommandSyntaxException ex) {
                throw new RuntimeException(ex);
            }
        }
    }
}
