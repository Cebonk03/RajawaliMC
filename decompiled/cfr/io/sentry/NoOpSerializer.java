/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.ISerializer;
import io.sentry.SentryEnvelope;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class NoOpSerializer
implements ISerializer {
    private static final NoOpSerializer instance = new NoOpSerializer();
    private static transient /* synthetic */ String GPyUwIhxBj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static NoOpSerializer getInstance() {
        return instance;
    }

    private NoOpSerializer() {
    }

    @Override
    @Nullable
    public <T> T deserialize(@NotNull Reader reader, @NotNull Class<T> clazz) {
        return null;
    }

    @Override
    @Nullable
    public SentryEnvelope deserializeEnvelope(@NotNull InputStream inputStream) {
        return null;
    }

    @Override
    public <T> void serialize(@NotNull T entity, @NotNull Writer writer) throws IOException {
    }

    @Override
    public void serialize(@NotNull SentryEnvelope envelope, @NotNull OutputStream outputStream) throws Exception {
    }

    @Override
    @NotNull
    public String serialize(@NotNull Map<String, Object> data) throws Exception {
        return "";
    }
}

