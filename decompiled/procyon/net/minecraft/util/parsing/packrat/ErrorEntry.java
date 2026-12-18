// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

record ErrorEntry<S>(int cursor, SuggestionSupplier<S> suggestions, Object reason) {}
