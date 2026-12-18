/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.authlib.yggdrasil.response;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.mojang.authlib.yggdrasil.response.NameAndId;
import java.lang.reflect.Type;
import java.util.List;

public record ProfileSearchResultsResponse(List<NameAndId> profiles) {
    public static final Type LIST_TYPE = TypeToken.getParameterized(List.class, new Type[]{NameAndId.class}).getType();
    private static transient /* synthetic */ String ondjHDMuwr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static class Serializer
    implements JsonDeserializer<ProfileSearchResultsResponse> {
        private static transient /* synthetic */ String tEoaCiBMIw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public ProfileSearchResultsResponse deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return new ProfileSearchResultsResponse((List)context.deserialize(json, LIST_TYPE));
        }
    }
}

