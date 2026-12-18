/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.api.entity;

import com.universeprojects.api.entity.AbstractServerEntity;

public abstract class AbstractInjectedServerEntity
extends AbstractServerEntity {
    public abstract int getPriority();

    public abstract void updateIndex(int var1);
}

