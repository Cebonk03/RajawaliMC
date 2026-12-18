/*
 * Decompiled with CFR 0.152.
 */
package alternate.current.wire;

import alternate.current.wire.WireNode;

public class WireConnection {
    final WireNode wire;
    final int iDir;
    final boolean offer;
    final boolean accept;
    WireConnection next;
    private static transient /* synthetic */ String swJLJhrMUe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    WireConnection(WireNode wire, int iDir, boolean offer, boolean accept) {
        this.wire = wire;
        this.iDir = iDir;
        this.offer = offer;
        this.accept = accept;
    }
}

