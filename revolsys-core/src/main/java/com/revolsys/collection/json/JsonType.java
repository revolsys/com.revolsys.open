package com.revolsys.collection.json;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import com.revolsys.collection.list.Lists;
import com.revolsys.collection.map.MapEx;
import com.revolsys.data.type.DataTypedValue;
import com.revolsys.exception.Exceptions;
import com.revolsys.util.BaseCloneable;

public interface JsonType extends DataTypedValue, Jsonable, BaseCloneable {

  @SuppressWarnings("unchecked")
  static <V> V toJsonClone(final V value) {
    if (value == null) {
      return null;
    } else if (value instanceof MapEx) {
      final MapEx map = (MapEx)value;
      return (V)JsonObject.hash()
        .addValuesClone(map);
    } else if (value instanceof Map) {
      final Map<String, Object> map = (Map)value;
      return (V)map;
    } else if (value instanceof List) {
      final List<?> list = (List<?>)value;
      return (V)Lists.newArray()
        .addValuesClone(list);
    } else if (value instanceof BaseCloneable) {
      return (V)((BaseCloneable)value).clone();
    } else if (value instanceof Cloneable) {
      try {
        final Class<? extends Object> valueClass = value.getClass();
        if (!valueClass.isArray()) {
          final Method method = valueClass.getMethod("clone", BaseCloneable.ARRAY_CLASS_0);
          if (method != null) {
            return (V)method.invoke(value, BaseCloneable.ARRAY_OBJECT_0);
          }
        }
      } catch (final Throwable e) {
        return Exceptions.throwUncheckedException(e);
      }
    }
    return value;
  }

  @Override
  Appendable appendJson(Appendable appendable);

  @Override
  default Appendable appendJsonFormatted(final Appendable appendable) {
    try (
      JsonWriter jsonWriter = new JsonWriter(appendable, true)) {
      jsonWriter.value(this);
    }
    return appendable;
  }

  @Override
  default JsonType asJson() {
    return this;
  }

  @Override
  JsonType clone();

  boolean isEmpty();

  boolean isPureJson();

  boolean removeEmptyProperties();

  @Override
  default JsonType toJson() {
    return clone();
  }

  /**
   * Convert the value so that it only contains instances of JsonType
   *
   * @return
   */
  JsonType toPureJson();

  @Override
  default String toJsonString() {
    return Json.toString(this);
  }

  @Override
  default String toJsonString(final boolean indent) {
    return Json.toString(this, indent);
  }

}
