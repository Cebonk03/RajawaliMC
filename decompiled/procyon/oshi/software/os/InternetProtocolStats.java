// 
// Decompiled by Procyon v0.6.0
// 

package oshi.software.os;

import java.util.List;
import oshi.annotation.concurrent.ThreadSafe;

@ThreadSafe
public interface InternetProtocolStats
{
    InternetProtocolStats.TcpStats getTCPv4Stats();
    
    InternetProtocolStats.TcpStats getTCPv6Stats();
    
    InternetProtocolStats.UdpStats getUDPv4Stats();
    
    InternetProtocolStats.UdpStats getUDPv6Stats();
    
    List<InternetProtocolStats.IPConnection> getConnections();
}
