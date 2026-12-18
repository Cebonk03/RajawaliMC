// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.util.InclusiveRange;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public enum PackCompatibility
{
    TOO_OLD("old"), 
    TOO_NEW("new"), 
    UNKNOWN("unknown"), 
    COMPATIBLE("compatible");
    
    public static final int UNKNOWN_VERSION = Integer.MAX_VALUE;
    private final Component description;
    private final Component confirmation;
    
    private PackCompatibility(final String type) {
        this.description = Component.translatable("pack.incompatible." + type).withStyle(ChatFormatting.GRAY);
        this.confirmation = Component.translatable("pack.incompatible.confirm." + type);
    }
    
    public boolean isCompatible() {
        return this == PackCompatibility.COMPATIBLE;
    }
    
    public static PackCompatibility forVersion(final InclusiveRange<PackFormat> supportedVersions, final PackFormat currentVersion) {
        if (supportedVersions.minInclusive().major() == Integer.MAX_VALUE) {
            return PackCompatibility.UNKNOWN;
        }
        if (supportedVersions.maxInclusive().compareTo(currentVersion) < 0) {
            return PackCompatibility.TOO_OLD;
        }
        return (currentVersion.compareTo(supportedVersions.minInclusive()) < 0) ? PackCompatibility.TOO_NEW : PackCompatibility.COMPATIBLE;
    }
    
    public Component getDescription() {
        return this.description;
    }
    
    public Component getConfirmation() {
        return this.confirmation;
    }
}
