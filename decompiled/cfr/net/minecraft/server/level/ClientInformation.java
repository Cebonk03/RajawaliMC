/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

public record ClientInformation(String language, int viewDistance, ChatVisiblity chatVisibility, boolean chatColors, int modelCustomisation, HumanoidArm mainHand, boolean textFilteringEnabled, boolean allowsListing, ParticleStatus particleStatus) {
    public static final int MAX_LANGUAGE_LENGTH = 16;
    private static transient /* synthetic */ String bwoWwFxtug = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ClientInformation(FriendlyByteBuf buffer) {
        this(buffer.readUtf(16), buffer.readByte(), buffer.readEnum(ChatVisiblity.class), buffer.readBoolean(), buffer.readUnsignedByte(), buffer.readEnum(HumanoidArm.class), buffer.readBoolean(), buffer.readBoolean(), buffer.readEnum(ParticleStatus.class));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.language);
        buffer.writeByte(this.viewDistance);
        buffer.writeEnum(this.chatVisibility);
        buffer.writeBoolean(this.chatColors);
        buffer.writeByte(this.modelCustomisation);
        buffer.writeEnum(this.mainHand);
        buffer.writeBoolean(this.textFilteringEnabled);
        buffer.writeBoolean(this.allowsListing);
        buffer.writeEnum(this.particleStatus);
    }

    public static ClientInformation createDefault() {
        return new ClientInformation("en_us", 2, ChatVisiblity.FULL, true, 0, Avatar.DEFAULT_MAIN_HAND, false, false, ParticleStatus.ALL);
    }
}

