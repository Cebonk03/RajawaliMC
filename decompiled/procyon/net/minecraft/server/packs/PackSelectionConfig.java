// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import net.minecraft.server.packs.repository.Pack;

record PackSelectionConfig(boolean required, Pack.Position defaultPosition, boolean fixedPosition) {}
