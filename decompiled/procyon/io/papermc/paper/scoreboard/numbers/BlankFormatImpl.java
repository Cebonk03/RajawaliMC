// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.scoreboard.numbers;

record BlankFormatImpl() implements NumberFormat {
    public static final BlankFormatImpl INSTANCE;
    
    static {
        INSTANCE = new BlankFormatImpl();
    }
}
