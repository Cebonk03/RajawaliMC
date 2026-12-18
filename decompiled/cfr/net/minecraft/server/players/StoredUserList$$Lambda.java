/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import net.minecraft.server.players.StoredUserEntry;

final class StoredUserList$$Lambda
implements Consumer {
    private final StoredUserEntry arg$1;
    private static transient /* synthetic */ String NbiEwEIRst = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StoredUserList$$Lambda(StoredUserEntry storedUserEntry) {
        this.arg$1 = storedUserEntry;
    }

    public void accept(Object object) {
        this.arg$1.serialize((JsonObject)object);
    }
}

