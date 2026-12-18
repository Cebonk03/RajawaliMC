// 
// Decompiled by Procyon v0.6.0
// 

package alternate.current.wire;

public class WireConnection
{
    final WireNode wire;
    final int iDir;
    final boolean offer;
    final boolean accept;
    WireConnection next;
    
    WireConnection(final WireNode wire, final int iDir, final boolean offer, final boolean accept) {
        this.wire = wire;
        this.iDir = iDir;
        this.offer = offer;
        this.accept = accept;
    }
}
