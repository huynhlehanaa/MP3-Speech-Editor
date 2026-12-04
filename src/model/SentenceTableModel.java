package model;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SentenceTableModel extends AbstractTableModel {
    private List<SentenceSegment> sentences = new ArrayList<>();
    private final String[] columnNames = {"STT", "Start", "End", "Nội dung câu"};

    public void setSentences(List<SentenceSegment> sentences) {
        this.sentences = sentences;
        fireTableDataChanged();
    }

    public void updateSentence(int rowIndex, String newText) {
        sentences.get(rowIndex).setText(newText);
        fireTableRowsUpdated(rowIndex, rowIndex);
    }

    public void removeSentence(int rowIndex) {
        sentences.remove(rowIndex);
        fireTableDataChanged();
    }

    public List<SentenceSegment> getSentences() {
        return sentences;
    }

    public void clearData() {
        sentences.clear();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return sentences.size();
    }

    @Override
    public int getColumnCount() {
        return 4;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        SentenceSegment s = sentences.get(row);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        return switch (column) {
            case 0 -> s.getSTT();
            case 1 -> s.getStartTime().format(fmt);
            case 2 -> s.getEndTime().format(fmt);
            case 3 -> s.getText();
            default -> null;
        };
    }
}