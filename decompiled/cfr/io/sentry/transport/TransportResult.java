/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import org.jetbrains.annotations.NotNull;

public abstract class TransportResult {
    @NotNull
    public static TransportResult success() {
        return SuccessTransportResult.INSTANCE;
    }

    @NotNull
    public static TransportResult error(int responseCode) {
        return new ErrorTransportResult(responseCode);
    }

    @NotNull
    public static TransportResult error() {
        return TransportResult.error(-1);
    }

    private TransportResult() {
    }

    public abstract boolean isSuccess();

    public abstract int getResponseCode();

    private static final class ErrorTransportResult
    extends TransportResult {
        private final int responseCode;
        private static transient /* synthetic */ String aOmPNUVafB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        ErrorTransportResult(int responseCode) {
            this.responseCode = responseCode;
        }

        @Override
        public boolean isSuccess() {
            return false;
        }

        @Override
        public int getResponseCode() {
            return this.responseCode;
        }
    }

    private static final class SuccessTransportResult
    extends TransportResult {
        static final SuccessTransportResult INSTANCE = new SuccessTransportResult();
        private static transient /* synthetic */ String BeyMauxaQK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private SuccessTransportResult() {
        }

        @Override
        public boolean isSuccess() {
            return true;
        }

        @Override
        public int getResponseCode() {
            return -1;
        }
    }
}

