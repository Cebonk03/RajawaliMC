/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag;

import net.kyori.adventure.internal.Internals;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.examination.Examinable;

abstract class AbstractTag
implements Tag,
Examinable {
    AbstractTag() {
    }

    public final String toString() {
        return Internals.toString(this);
    }
}

