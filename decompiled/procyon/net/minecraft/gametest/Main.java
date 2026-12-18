// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest;

import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.gametest.framework.GameTestMainUtil;
import net.minecraft.SharedConstants;

public class Main
{
    @DontObfuscate
    public static void main(final String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        GameTestMainUtil.runGameTestServer(args, string -> {});
    }
}
