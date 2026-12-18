package com.mojang.datafixers.functions;

import java.util.Optional;

// $VF: synthetic class
final class PointFreeRule$CompRewrite$$Lambda implements PointFreeRule.CompRewrite {
   private final PointFreeRule.CompRewrite[] arg$1;

   private PointFreeRule$CompRewrite$$Lambda(PointFreeRule.CompRewrite[] var1) {
      this.arg$1 = var1;
   }

   @Override
   public Optional doRewrite(PointFree var1, PointFree var2) {
      return PointFreeRule.CompRewrite.lambda$together$0(this.arg$1, var1, var2);
   }
}
