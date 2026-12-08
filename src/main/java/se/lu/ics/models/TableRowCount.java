package se.lu.ics.models;

/**
 * The name of a database table and how many rows it has. Used by the metadata questions.
 */
public class TableRowCount {
    private String tableName;
    private int rowCount;

    public TableRowCount(String tableName, int rowCount) {
        this.tableName = tableName;
        this.rowCount = rowCount;
    }

    public String getTableName() {
        return tableName;
    }

    public int getRowCount() {
        return rowCount;
    }

    @Override
    public String toString() {
        return tableName + " (" + rowCount + " rows)";
    }
}
