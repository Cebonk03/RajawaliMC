package org.apache.logging.log4j.core.util;

import java.net.InetAddress;
import java.util.function.Function;

// $VF: synthetic class
final class NetUtils$$Lambda implements Function {
   private NetUtils$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((InetAddress)var1).getHostName();
   }
}
