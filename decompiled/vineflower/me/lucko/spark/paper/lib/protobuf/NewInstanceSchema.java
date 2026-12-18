package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
interface NewInstanceSchema {
   Object newInstance(Object defaultInstance);
}
