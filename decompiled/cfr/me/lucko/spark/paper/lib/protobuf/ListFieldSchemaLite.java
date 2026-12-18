/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import java.util.List;
import me.lucko.spark.paper.lib.protobuf.Internal;
import me.lucko.spark.paper.lib.protobuf.ListFieldSchema;
import me.lucko.spark.paper.lib.protobuf.UnsafeUtil;

final class ListFieldSchemaLite
implements ListFieldSchema {
    private static transient /* synthetic */ String DPlTkhaZDk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ListFieldSchemaLite() {
    }

    @Override
    public <L> List<L> mutableListAt(Object message, long offset) {
        Internal.ProtobufList list = ListFieldSchemaLite.getProtobufList(message, offset);
        if (!list.isModifiable()) {
            int size = list.size();
            list = list.mutableCopyWithCapacity(size == 0 ? 10 : size * 2);
            UnsafeUtil.putObject(message, offset, list);
        }
        return list;
    }

    @Override
    public void makeImmutableListAt(Object message, long offset) {
        Internal.ProtobufList list = ListFieldSchemaLite.getProtobufList(message, offset);
        list.makeImmutable();
    }

    @Override
    public <E> void mergeListsAt(Object msg, Object otherMsg, long offset) {
        Internal.ProtobufList<E> mine = ListFieldSchemaLite.getProtobufList(msg, offset);
        Internal.ProtobufList<E> other = ListFieldSchemaLite.getProtobufList(otherMsg, offset);
        int size = mine.size();
        int otherSize = other.size();
        if (size > 0 && otherSize > 0) {
            if (!mine.isModifiable()) {
                mine = mine.mutableCopyWithCapacity(size + otherSize);
            }
            mine.addAll(other);
        }
        Internal.ProtobufList<E> merged = size > 0 ? mine : other;
        UnsafeUtil.putObject(msg, offset, merged);
    }

    static <E> Internal.ProtobufList<E> getProtobufList(Object message, long offset) {
        return (Internal.ProtobufList)UnsafeUtil.getObject(message, offset);
    }
}

