/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag;

import net.kyori.adventure.text.minimessage.tag.Tag;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ParserDirective
extends Tag {
    public static final Tag RESET = new ParserDirective(){
        private static transient /* synthetic */ String ZwDxlgSByQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public String toString() {
            return "ParserDirective.RESET";
        }
    };
}

