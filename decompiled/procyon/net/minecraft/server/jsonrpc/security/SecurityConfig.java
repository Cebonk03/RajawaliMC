// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.security;

import java.security.SecureRandom;

record SecurityConfig(String secretKey) {
    private static final String SECRET_KEY_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    
    public static boolean isValid(final String key) {
        return !key.isEmpty() && key.matches("^[a-zA-Z0-9]{40}$");
    }
    
    public static String generateSecretKey() {
        final SecureRandom secureRandom = new SecureRandom();
        final StringBuilder stringBuilder = new StringBuilder(40);
        for (int i = 0; i < 40; ++i) {
            stringBuilder.append("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".charAt(secureRandom.nextInt("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".length())));
        }
        return stringBuilder.toString();
    }
}
