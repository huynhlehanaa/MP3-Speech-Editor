package view;

import javax.swing.table.AbstractTableModel;

import model.ExtractModel;
import model.SentenceSegment;
import model.util.TimeUtil;

/**
 * Adapter để JTable đọc danh sách câu trực tiếp từ ExtractModel (không giữ bản sao dữ liệu).
 */
public class SentenceTableModel extends AbstractTableModel {
    private static final String[] COLUMN_NAMES = {"STT", "Start", "End", "Nội dung câu"};
    private final ExtractModel model;

    public SentenceTableModel(ExtractModel model) {
        this.model = model;
    }

    @Override
    public int getRowCount() {
        return model.getSentences().size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        SentenceSegment s = model.getSentences().get(row);
        return switch (column) {
            case 0 -> s.getSTT();
            case 1 -> TimeUtil.format(s.getStartTime());
            case 2 -> TimeUtil.format(s.getEndTime());
            case 3 -> s.getText();
            default -> null;
        };
    }
}
