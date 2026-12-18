// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil.response;

import com.google.gson.JsonParseException;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonDeserializer;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

record ProfileSearchResultsResponse(List<NameAndId> profiles) {
    public static final Type LIST_TYPE;
    
    static {
        LIST_TYPE = TypeToken.getParameterized(List.class, NameAndId.class).getType();
    }
    
    public static class Serializer implements JsonDeserializer<ProfileSearchResultsResponse>
    {
        @Override
        public ProfileSearchResultsResponse deserialize(final JsonElement json, final Type typeOfT, final JsonDeserializationContext context) throws JsonParseException {
            return new ProfileSearchResultsResponse(context.deserialize(json, ProfileSearchResultsResponse.LIST_TYPE));
        }
    }
}
