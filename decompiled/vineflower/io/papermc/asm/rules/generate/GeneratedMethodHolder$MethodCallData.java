package io.papermc.asm.rules.generate;

import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;

public record GeneratedMethodHolder$MethodCallData(int opcode, ClassDesc owner, String name, MethodTypeDesc descriptor, boolean isInvokeDynamic)
   implements GeneratedMethodHolder$CallData {
   public GeneratedMethodHolder$MethodCallData withNamePrefix(final String prefix) {
      return new GeneratedMethodHolder$MethodCallData(this.opcode(), this.owner(), prefix + this.name(), this.descriptor(), this.isInvokeDynamic());
   }
}
