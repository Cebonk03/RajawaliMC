package com.universeprojects.ticklimiter.profiles;

import com.universeprojects.ticklimiter.AbstractTLEngine;

public final class DisabledTLEngine extends AbstractTLEngine {
   public DisabledTLEngine() {
      super(19.1);
   }

   @Override
   public boolean doTick(int tickCount, int ticksToSkip) {
      return true;
   }
}
