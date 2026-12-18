/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.material.MaterialData;

@Deprecated(since="1.13", forRemoval=true)
public class Tripwire
extends MaterialData {
    private static transient /* synthetic */ String WKEHHfFKQl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Tripwire() {
        super(Material.LEGACY_TRIPWIRE);
    }

    @Deprecated(since="1.6.2")
    public Tripwire(Material type, byte data) {
        super(type, data);
    }

    public boolean isActivated() {
        return (this.getData() & 4) != 0;
    }

    public void setActivated(boolean act) {
        int dat = this.getData() & 0xB;
        if (act) {
            dat |= 4;
        }
        this.setData((byte)dat);
    }

    public boolean isObjectTriggering() {
        return (this.getData() & 1) != 0;
    }

    public void setObjectTriggering(boolean trig) {
        int dat = this.getData() & 0xE;
        if (trig) {
            dat |= 1;
        }
        this.setData((byte)dat);
    }

    @Override
    public Tripwire clone() {
        return (Tripwire)super.clone();
    }

    @Override
    public String toString() {
        return super.toString() + (this.isActivated() ? " Activated" : "") + (this.isObjectTriggering() ? " Triggered" : "");
    }
}

