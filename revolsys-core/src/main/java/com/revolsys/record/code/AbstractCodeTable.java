package com.revolsys.record.code;

<<<<<<< HEAD
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
=======
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
>>>>>>> origin/main

import javax.swing.JComponent;

import com.revolsys.data.identifier.Identifier;
import com.revolsys.data.type.DataTypes;
import com.revolsys.number.Numbers;
import com.revolsys.properties.BaseObjectWithPropertiesAndChange;
import com.revolsys.record.schema.FieldDefinition;
import com.revolsys.util.BaseCloseable;

public class AbstractCodeTable extends BaseObjectWithPropertiesAndChange
  implements BaseCloseable, CodeTable, Cloneable {

<<<<<<< HEAD
  protected CodeTableData data = newData();

  private String name;

  protected final ReentrantLock lock = new ReentrantLock();
=======
  protected boolean capitalizeWords = false;

  protected boolean caseSensitive = false;

  private Map<Identifier, Identifier> idIdCache = new LinkedHashMap<>();

  private long maxId;

  private String name;

  protected Map<String, Identifier> stringIdMap = new HashMap<>();

  protected int valueFieldLength = -1;
>>>>>>> origin/main

  private JComponent swingEditor;

  private FieldDefinition valueFieldDefinition = new FieldDefinition("value", DataTypes.STRING,
    true);

  public AbstractCodeTable() {
  }

  protected void addIdentifier(final Identifier id) {
    this.idIdCache.put(id, id);
    String lowerId = id.toString();
    this.stringIdMap.put(lowerId, id);
    if (!this.caseSensitive) {
      lowerId = lowerId.toLowerCase();
    }
    this.stringIdMap.put(lowerId, id);
  }

  protected abstract int calculateValueFieldLength();

  @Override
  public AbstractCodeTable clone() {
    final AbstractCodeTable clone = (AbstractCodeTable)super.clone();
<<<<<<< HEAD
    clone.data = this.data.clone();
=======
    clone.idIdCache = new LinkedHashMap<>(this.idIdCache);
    clone.stringIdMap = new LinkedHashMap<>(this.stringIdMap);
>>>>>>> origin/main
    return clone;
  }

  @Override
  public void close() {
    this.idIdCache.clear();
    this.stringIdMap.clear();
    this.swingEditor = null;
  }

<<<<<<< HEAD
  protected CodeTableData getData() {
    return this.data;
  }

  @Override
  public CodeTableEntry getEntry(final Object idOrValue) {
    return getData().getEntry(idOrValue);
  }

  public Identifier getIdentifier(final int index) {
    return getData().getIdentifier(index);
  }

  @Override
  public Identifier getIdentifierByIndex(final int index) {
    return getData().getIdentifier(index);
  }

  @Override
  public List<Identifier> getIdentifiers() {
    return getData().getIdentifiers();
  }

  @Override
  public String getIdFieldName() {
    return getName();
=======
  protected Identifier getIdentifierInternal(final Object id) {
    if (id != null) {
      final Identifier cachedId = this.idIdCache.get(id);
      if (cachedId != null) {
        return cachedId;
      } else {
        String lowerId = id.toString();
        if (this.stringIdMap.containsKey(lowerId)) {
          return this.stringIdMap.get(lowerId);
        } else {
          if (!this.caseSensitive) {
            lowerId = lowerId.toLowerCase();
          }
          if (this.stringIdMap.containsKey(lowerId)) {
            return this.stringIdMap.get(lowerId);
          }
        }
      }
    }
    return null;
>>>>>>> origin/main
  }

  @Override
  public String getName() {
    return this.name;
  }

  protected synchronized long getNextId() {
    return ++this.maxId;
  }

  protected Object getNormalizedValue(final Object value) {
    if (value == null) {
      return null;
    } else if (value instanceof Number) {
      final Number number = (Number)value;
      return Numbers.toString(number);
    } else if (this.caseSensitive) {
      return value;
    } else {
      return value.toString().toLowerCase();
    }
  }

  @Override
  public JComponent getSwingEditor() {
    return this.swingEditor;
  }

  @Override
<<<<<<< HEAD
  public <V> V getValue(final Identifier id) {
    return getEntry(id).getValue();
  }

  @Override
=======
>>>>>>> origin/main
  public FieldDefinition getValueFieldDefinition() {
    return this.valueFieldDefinition;
  }

  @Override
  public int getValueFieldLength() {
    if (this.valueFieldLength == -1) {
      final int length = calculateValueFieldLength();
      this.valueFieldLength = length;
    }
    return this.valueFieldLength;
  }

<<<<<<< HEAD
  @Override
  public List<Object> getValues(final Identifier id) {
    return getEntry(id).getValues();
  }

  public boolean hasIdentifier(final Identifier id) {
    return getData().hasIdentifier(id);
  }

  @Override
  public boolean hasValue(final Object value) {
    return !getEntry(value).isEmpty();
=======
  public boolean isCapitalizeWords() {
    return this.capitalizeWords;
>>>>>>> origin/main
  }

  public boolean isCaseSensitive() {
    return this.caseSensitive;
  }

  @Override
  public boolean isEmpty() {
    return this.idIdCache.isEmpty();
  }

<<<<<<< HEAD
  protected boolean isFindByValue(final Identifier identifier) {
    return true;
=======
  @Override
  public synchronized void refresh() {
    this.idIdCache.clear();
    this.stringIdMap.clear();
  }

  public void setCapitalizeWords(final boolean capitalizedWords) {
    this.capitalizeWords = capitalizedWords;
>>>>>>> origin/main
  }

  protected CodeTableData newData() {
    return new CodeTableData(this);
  }

  public void setCaseSensitive(final boolean caseSensitive) {
    this.caseSensitive = caseSensitive;
  }

<<<<<<< HEAD
  protected void setData(final CodeTableData data) {
    this.data = data;
  }

=======
>>>>>>> origin/main
  public void setName(final String name) {
    this.name = name;
  }

  public void setSwingEditor(final JComponent swingEditor) {
    this.swingEditor = swingEditor;
  }

<<<<<<< HEAD
  public AbstractCodeTable setValueFieldDefinitions(
    final List<FieldDefinition> valueFieldDefinitions) {
    this.valueFieldDefinitions = valueFieldDefinitions;
    return this;
=======
  public void setValueFieldDefinition(final FieldDefinition valueFieldDefinition) {
    this.valueFieldDefinition = valueFieldDefinition;
>>>>>>> origin/main
  }

  @Override
  public String toString() {
    return this.name;
  }

<<<<<<< HEAD
  @Override
  public void withEntry(final Consumer<CodeTableEntry> callback, final Object idOrValue) {
    final CodeTableEntry entry = getEntry(idOrValue);
    if (entry.isLoaded()) {
      callback.accept(entry);
    } else {
      entry.addCallback(callback);
=======
  protected void updateMaxId(final Number id) {
    final long longValue = id.longValue();
    if (longValue > this.maxId) {
      this.maxId = longValue;
>>>>>>> origin/main
    }
  }

}
