package com.revolsys.swing.undo;

import java.util.HashMap;
import java.util.Map;

import com.revolsys.swing.map.layer.record.AbstractRecordLayer;
import com.revolsys.swing.map.layer.record.LayerRecord;

/**
 * Deletes a record if it has not already been deleted. For the undo the original values are saved
 * and a new record created with those original values, rather than restoring the deleted record.
 * The last deleted record is kept and passed to
 * {@link AbstractRecordLayer#newUndoDeleteRecord(com.revolsys.record.Record, Map)} so a layer can
 * copy anything that is not a field value (e.g. record history) onto the new record.
 */
public class DeleteLayerRecordUndo extends AbstractUndoableEdit {
  private static final long serialVersionUID = 1L;

  /** The live record to delete on redo; null while it is deleted. */
  private LayerRecord record;

  /** The record the next undo copies from; set to the record each time redo deletes it. */
  private LayerRecord deletedRecord;

  private Map<String, Object> originalValues;

  private AbstractRecordLayer layer;

  public DeleteLayerRecordUndo(final LayerRecord record) {
    if (record != null) {
      this.layer = record.getLayer();
      this.record = record;
      this.deletedRecord = record;
      this.originalValues = new HashMap<>(record);
    }
  }

  /**
   * Delete the record and remember it as the deleted record for the next undo.
   */
  @Override
  protected void redoDo() {
    if (this.record != null && !this.layer.isDeleted(this.record)) {
      this.layer.deleteRecordAndSaveChanges(this.record);
      this.deletedRecord = this.record;
      this.record = null;
    }
  }

  /**
   * Create a new record from the original values via the layer's
   * {@link AbstractRecordLayer#newUndoDeleteRecord(com.revolsys.record.Record, Map)} and make it
   * the record a later redo will delete.
   */
  @Override
  protected void undoDo() {
    if (this.record == null && this.layer != null) {
      final LayerRecord newRecord = this.layer.newUndoDeleteRecord(this.deletedRecord,
        this.originalValues);
      newRecord.saveChanges();
      this.record = newRecord;
      this.deletedRecord = this.record;
    }
  }
}
