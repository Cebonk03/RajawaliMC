// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

record Atom<T>(String name) {
    @Override
    public String toString() {
        return "<" + this.name;
    }
    
    public static <T> Atom<T> of(final String name) {
        return new Atom<T>(name);
    }
}
