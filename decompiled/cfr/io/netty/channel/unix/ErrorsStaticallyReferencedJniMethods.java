/*
 * Decompiled with CFR 0.152.
 */
package io.netty.channel.unix;

final class ErrorsStaticallyReferencedJniMethods {
    private static transient /* synthetic */ String FeBmaMZXMH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ErrorsStaticallyReferencedJniMethods() {
    }

    static native int errnoENOENT();

    static native int errnoEBADF();

    static native int errnoEPIPE();

    static native int errnoECONNRESET();

    static native int errnoENOTCONN();

    static native int errnoEAGAIN();

    static native int errnoEWOULDBLOCK();

    static native int errnoEINPROGRESS();

    static native int errorECONNREFUSED();

    static native int errorEISCONN();

    static native int errorEALREADY();

    static native int errorENETUNREACH();

    static native int errorEHOSTUNREACH();

    static native String strError(int var0);
}

