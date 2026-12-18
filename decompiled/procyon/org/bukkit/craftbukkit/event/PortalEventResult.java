// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.event;

import org.bukkit.Location;

record PortalEventResult(Location to, int searchRadius, int createRadius, boolean canCreatePortal) {}
