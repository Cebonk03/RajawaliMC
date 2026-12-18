/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.blockstate_propertyaccess;

public interface PropertyAccess<T> {
    public int moonrise$getId();

    public int moonrise$getIdFor(T var1);

    public T moonrise$getById(int var1);

    public void moonrise$setById(T[] var1);
}

