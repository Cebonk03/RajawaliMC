// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.dialog;

import net.kyori.adventure.util.Codec;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.minecraft.nbt.CompoundTag;

public class PaperDialogResponseView implements DialogResponseView
{
    private final CompoundTag payload;
    
    private PaperDialogResponseView(final CompoundTag payload) {
        this.payload = payload;
    }
    
    public static DialogResponseView createUnvalidatedResponse(final CompoundTag tag) {
        return new PaperDialogResponseView(tag);
    }
    
    @Override
    public BinaryTagHolder payload() {
        return BinaryTagHolder.encode(this.payload, PaperAdventure.NBT_CODEC);
    }
    
    @Override
    public String getText(final String key) {
        if (!this.payload.contains(key)) {
            return null;
        }
        return this.payload.getString(key).orElse(null);
    }
    
    @Override
    public Boolean getBoolean(final String key) {
        if (!this.payload.contains(key)) {
            return null;
        }
        return this.payload.getBoolean(key).orElse(null);
    }
    
    @Override
    public Float getFloat(final String key) {
        if (!this.payload.contains(key)) {
            return null;
        }
        return this.payload.getFloat(key).orElse(null);
    }
}
