package oshi.jna;

import com.sun.jna.platform.linux.LibC.Sysinfo;
import oshi.util.Util;

public class Struct$CloseableSysinfo extends Sysinfo implements AutoCloseable {
   @Override
   public void close() {
      Util.freeMemory(this.getPointer());
   }
}
