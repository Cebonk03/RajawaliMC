/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.ILogger;
import io.sentry.ISentryClient;
import io.sentry.Scope;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.util.Objects;
import java.util.Deque;
import java.util.Iterator;
import java.util.concurrent.LinkedBlockingDeque;
import org.jetbrains.annotations.NotNull;

final class Stack {
    @NotNull
    private final Deque<StackItem> items = new LinkedBlockingDeque<StackItem>();
    @NotNull
    private final ILogger logger;
    private static transient /* synthetic */ String uKIxPiFLVh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Stack(@NotNull ILogger logger, @NotNull StackItem rootStackItem) {
        this.logger = Objects.requireNonNull(logger, "logger is required");
        this.items.push(Objects.requireNonNull(rootStackItem, "rootStackItem is required"));
    }

    public Stack(@NotNull Stack stack) {
        this(stack.logger, new StackItem(stack.items.getLast()));
        Iterator<StackItem> iterator = stack.items.descendingIterator();
        if (iterator.hasNext()) {
            iterator.next();
        }
        while (iterator.hasNext()) {
            this.push(new StackItem(iterator.next()));
        }
    }

    @NotNull
    StackItem peek() {
        return this.items.peek();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void pop() {
        Deque<StackItem> deque = this.items;
        synchronized (deque) {
            if (this.items.size() != 1) {
                this.items.pop();
            } else {
                this.logger.log(SentryLevel.WARNING, "Attempt to pop the root scope.", new Object[0]);
            }
        }
    }

    void push(@NotNull StackItem stackItem) {
        this.items.push(stackItem);
    }

    int size() {
        return this.items.size();
    }

    static final class StackItem {
        private final SentryOptions options;
        @NotNull
        private volatile ISentryClient client;
        @NotNull
        private volatile Scope scope;
        private static transient /* synthetic */ String OZjiwOSWih = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        StackItem(@NotNull SentryOptions options, @NotNull ISentryClient client, @NotNull Scope scope) {
            this.client = Objects.requireNonNull(client, "ISentryClient is required.");
            this.scope = Objects.requireNonNull(scope, "Scope is required.");
            this.options = Objects.requireNonNull(options, "Options is required");
        }

        StackItem(@NotNull StackItem item) {
            this.options = item.options;
            this.client = item.client;
            this.scope = new Scope(item.scope);
        }

        @NotNull
        public ISentryClient getClient() {
            return this.client;
        }

        public void setClient(@NotNull ISentryClient client) {
            this.client = client;
        }

        @NotNull
        public Scope getScope() {
            return this.scope;
        }

        @NotNull
        public SentryOptions getOptions() {
            return this.options;
        }
    }
}

