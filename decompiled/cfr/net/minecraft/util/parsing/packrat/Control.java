/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.parsing.packrat;

public interface Control {
    public static final Control UNBOUND = new Control(){
        private static transient /* synthetic */ String YbqdxgMjhk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public void cut() {
        }

        @Override
        public boolean hasCut() {
            return false;
        }
    };

    public void cut();

    public boolean hasCut();
}

