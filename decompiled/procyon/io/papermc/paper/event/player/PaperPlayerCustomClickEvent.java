// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import io.papermc.paper.dialog.PaperDialogResponseView;
import net.minecraft.nbt.CompoundTag;
import net.kyori.adventure.util.Codec;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.connection.PlayerCommonConnection;
import net.kyori.adventure.key.Key;
import io.papermc.paper.dialog.DialogResponseView;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.minecraft.nbt.Tag;

public class PaperPlayerCustomClickEvent extends PlayerCustomClickEvent
{
    private final Tag payload;
    private BinaryTagHolder apiPayload;
    private DialogResponseView rawResponse;
    
    public PaperPlayerCustomClickEvent(final Key key, final PlayerCommonConnection commonConnection, final Tag payload) {
        super(key, commonConnection);
        this.payload = payload;
    }
    
    @Override
    public BinaryTagHolder getTag() {
        if (this.apiPayload == null && this.payload != null) {
            this.apiPayload = BinaryTagHolder.encode(this.payload, PaperAdventure.NBT_CODEC);
        }
        return this.apiPayload;
    }
    
    @Override
    public DialogResponseView getDialogResponseView() {
        if (this.payload != null) {
            final Tag payload = this.payload;
            if (payload instanceof final CompoundTag compoundPayload) {
                if (this.rawResponse == null) {
                    this.rawResponse = PaperDialogResponseView.createUnvalidatedResponse(compoundPayload);
                }
                return this.rawResponse;
            }
        }
        return null;
    }
}
