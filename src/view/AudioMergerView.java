package view;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;

import model.AudioFile;
import model.MergeItem;
import model.MergeModel;
import model.StatusMessage;
import model.util.TimeUtil;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * View màn hình ghép. Quan sát MergeModel và tự cập nhật khi model thay đổi;
 * thao tác của người dùng được chuyển cho AudioMergerController qua các listener.
 * Bảng không lưu dữ liệu riêng: mọi ô đều đọc trực tiếp từ model.
 */
public class AudioMergerView extends JFrame implements PropertyChangeListener {

    /** Người dùng sửa ô Bắt đầu/Kết thúc của một đoạn ghép. */
    public interface SegmentTimeEditListener {
        void onEdit(int row, boolean isStart, String value);
    }

    private static final int COL_START = 2;
    private static final int COL_END = 3;

    private final MergeModel model;
    private final List<SegmentTimeEditListener> timeEditListeners = new ArrayList<>();

    private final JTable availableTable;
    private final JTable mergeTable;
    private final AvailableFilesTableModel availableTableModel = new AvailableFilesTableModel();
    private final MergeItemsTableModel mergeTableModel = new MergeItemsTableModel();
    private final JLabel totalTimeLabel;
    private final JLabel lblBusy;
    private final JButton mergeButton, exportButton, btnBack;

    public AudioMergerView(MergeModel model) {
        this.model = model;

        setTitle("Ghép File MP3 🎶");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        availableTable = new JTable(availableTableModel);
        mergeTable = new JTable(mergeTableModel);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1));

        JPanel availableFilesPanel = new JPanel(new BorderLayout());
        availableFilesPanel.setBorder(BorderFactory.createTitledBorder("📦 Danh sách file MP3 hiện có:"));
        availableFilesPanel.add(new JScrollPane(availableTable), BorderLayout.CENTER);

        JPanel mergeFilesPanel = new JPanel(new BorderLayout());
        mergeFilesPanel.setBorder(BorderFactory.createTitledBorder("📦 Danh sách file MP3 cần ghép:"));
        mergeFilesPanel.add(new JScrollPane(mergeTable), BorderLayout.CENTER);

        centerPanel.add(availableFilesPanel);
        centerPanel.add(mergeFilesPanel);
        add(centerPanel, BorderLayout.CENTER);

        totalTimeLabel = new JLabel();
        totalTimeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        mergeButton = new JButton("📼 Ghép thành file mới");
        exportButton = new JButton("💾 Xuất file");
        btnBack = new JButton("🔙 Quay lại");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(mergeButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(btnBack);
        lblBusy = new JLabel("⏳ Đang xử lý...");
        buttonPanel.add(lblBusy);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(totalTimeLabel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Đồng bộ trạng thái ban đầu rồi đăng ký quan sát model
        renderTotalTime();
        renderBusy();
        model.addPropertyChangeListener(this);
    }

    // ====== Observer: model thay đổi → vẽ lại phần tương ứng ======
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        switch (evt.getPropertyName()) {
            case MergeModel.PROP_AVAILABLE_FILES -> availableTableModel.fireTableDataChanged();
            case MergeModel.PROP_ITEMS -> {
                mergeTableModel.fireTableDataChanged();
                renderTotalTime();
            }
            case MergeModel.PROP_BUSY -> renderBusy();
            case MergeModel.PROP_STATUS -> StatusDialog.show(this, (StatusMessage) evt.getNewValue());
        }
    }

    /** Khi model đang chạy tác vụ nặng: khoá các nút thao tác, hiện chữ "Đang xử lý" và con trỏ chờ. */
    private void renderBusy() {
        boolean busy = model.isBusy();
        if (busy && mergeTable.isEditing()) {
            mergeTable.getCellEditor().cancelCellEditing();
        }
        availableTable.setEnabled(!busy);
        mergeTable.setEnabled(!busy);
        mergeButton.setEnabled(!busy);
        exportButton.setEnabled(!busy);
        lblBusy.setVisible(busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }


    private void renderTotalTime() {
        totalTimeLabel.setText("👉 Tổng thời gian sau ghép: " + TimeUtil.formatSecondsToTime(model.getTotalSeconds()));
    }

    @Override
    public void dispose() {
        model.removePropertyChangeListener(this);
        super.dispose();
    }

    /** Kết thúc ô đang sửa dở để giá trị được gửi tới controller. */
    public void commitPendingEdits() {
        if (mergeTable.isEditing()) {
            mergeTable.getCellEditor().stopCellEditing();
        }
    }


    // ====== Đăng ký sự kiện (Controller gắn vào) ======
    /** Gọi listener với chỉ số dòng khi người dùng click vào một file trong bảng file hiện có. */
    public void addAvailableFileClickListener(IntConsumer listener) {
        availableTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = availableTable.getSelectedRow();
                if (row >= 0 && availableTable.isEnabled()) listener.accept(row);
            }
        });
    }

    public void addSegmentTimeEditListener(SegmentTimeEditListener l) { timeEditListeners.add(l); }
    public void addMergeListener(ActionListener l)  { mergeButton.addActionListener(l); }
    public void addExportListener(ActionListener l) { exportButton.addActionListener(l); }
    public void addBackListener(ActionListener l)   { btnBack.addActionListener(l); }

    // ====== Adapter đọc dữ liệu từ model cho JTable ======
    private class AvailableFilesTableModel extends AbstractTableModel {
        private final String[] columns = {"Tên File", "Tổng Thời Gian"};

        @Override public int getRowCount()               { return model.getAvailableFiles().size(); }
        @Override public int getColumnCount()            { return columns.length; }
        @Override public String getColumnName(int col)   { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            AudioFile af = model.getAvailableFiles().get(row);
            return col == 0 ? af.getFileName() : TimeUtil.format(af.getDuration());
        }
    }

    private class MergeItemsTableModel extends AbstractTableModel {
        private final String[] columns = {"Tên File", "Tổng Thời Gian", "Bắt đầu", "Kết thúc"};

        @Override public int getRowCount()               { return model.getItems().size(); }
        @Override public int getColumnCount()            { return columns.length; }
        @Override public String getColumnName(int col)   { return columns[col]; }
        @Override public boolean isCellEditable(int row, int col) { return !model.isBusy() && (col == COL_START || col == COL_END); }

        @Override
        public Object getValueAt(int row, int col) {
            MergeItem item = model.getItems().get(row);
            return switch (col) {
                case 0 -> item.getAudioFile().getFileName();
                case 1 -> TimeUtil.format(item.getAudioFile().getDuration());
                case COL_START -> TimeUtil.format(item.getStart());
                case COL_END -> TimeUtil.format(item.getEnd());
                default -> null;
            };
        }

        /** Không tự ghi dữ liệu: chỉ báo cho controller, controller cập nhật model, model báo lại view. */
        @Override
        public void setValueAt(Object value, int row, int col) {
            String text = value != null ? value.toString() : "";
            for (SegmentTimeEditListener l : timeEditListeners) {
                l.onEdit(row, col == COL_START, text);
            }
        }
    }
}
