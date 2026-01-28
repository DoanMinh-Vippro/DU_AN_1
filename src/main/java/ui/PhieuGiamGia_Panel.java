/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import controller.PhieuGiamGiaController;
import dao.PhieuGiamGiaDao;
import entity.PhieuGiamGia;
import java.awt.event.ItemEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author nguyenmanhdung
 */
public class PhieuGiamGia_Panel extends javax.swing.JPanel {
PhieuGiamGiaController GiamGiaC;
    PhieuGiamGiaDao GGDao = new PhieuGiamGiaDao();
    DefaultTableModel defaultTableModel = new DefaultTableModel();
    List<PhieuGiamGia> list = new ArrayList<>();

    /**
     * Creates new form PhieuGiamGia
     */
    public PhieuGiamGia_Panel() {
        initComponents();

        GiamGiaC = new PhieuGiamGiaController(
            tblGiamGia,
            txtMaGG, cboLoaiGiamGia, txtNgayBD, txtNgayKT,
            txtGiaTriGiam, txtGiamToiDa, txtDieuKien,
            cboTrangThai,
            btnTimKiem, txtTimKiem
        );

        list = GGDao.getAll();
        loadData(list);
        loadComboLoaiGiamGia();
        loadComboTrangThai();
        addTableClickEvent();
    }

    public void loadData(List<PhieuGiamGia> gg, boolean useManualStatus) {
    defaultTableModel = (DefaultTableModel) tblGiamGia.getModel();
    defaultTableModel.setRowCount(0);

    LocalDate now = LocalDate.now();

    for (PhieuGiamGia p : gg) {
        String statusText;

        if (useManualStatus) {
            // Sử dụng trạng thái hiện có trong đối tượng
            boolean trangThai = p.isTrangThai();
            if (now.isBefore(p.getNgayTao())) {
                statusText = "Sắp diễn ra";
            } else if ((now.isEqual(p.getNgayTao()) || now.isAfter(p.getNgayTao()))
                    && (now.isBefore(p.getNgayHetHan()) || now.isEqual(p.getNgayHetHan()))) {
                long daysToEnd = java.time.temporal.ChronoUnit.DAYS.between(now, p.getNgayHetHan());
                statusText = (daysToEnd <= 3) ? "Sắp kết thúc" : "Đang diễn ra";
            } else {
                statusText = "Đã kết thúc";
            }

        } else {
            // Tự động tính lại theo ngày
            boolean oldStatus = p.isTrangThai();

            if (now.isBefore(p.getNgayTao())) {
                statusText = "Sắp diễn ra";
                p.setTrangThai(false);
            } else if ((now.isEqual(p.getNgayTao()) || now.isAfter(p.getNgayTao()))
                    && (now.isBefore(p.getNgayHetHan()) || now.isEqual(p.getNgayHetHan()))) {
                long daysToEnd = java.time.temporal.ChronoUnit.DAYS.between(now, p.getNgayHetHan());
                statusText = (daysToEnd <= 3) ? "Sắp kết thúc" : "Đang diễn ra";
                p.setTrangThai(true);
            } else {
                statusText = "Đã kết thúc";
                p.setTrangThai(false);
            }

            if (p.isTrangThai() != oldStatus) {
                GGDao.update(p);
            }
        }

        defaultTableModel.addRow(new Object[]{
            p.getMaPhieu(),
            p.getLoaiGiamGia(),
            p.getNgayTao(),
            p.getNgayHetHan(),
            p.getGiaTriGiam(),
            p.getMucGiamToiDa(),
            p.getDieuKien(),
            statusText
        });
    }
}
    public void loadData(List<PhieuGiamGia> gg) {
    loadData(gg, false); // giữ logic cũ
}

    private boolean validateNgayBatDauKetThuc() {
    try {
        LocalDate ngayBD = LocalDate.parse(txtNgayBD.getText().trim());
        LocalDate ngayKT = LocalDate.parse(txtNgayKT.getText().trim());

        // Cho phép bằng hoặc trước
        if (ngayBD.isAfter(ngayKT)) {
            JOptionPane.showMessageDialog(this,
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc",
                    "Lỗi nhập liệu",
                    JOptionPane.ERROR_MESSAGE);
            txtNgayBD.requestFocus();
            return false;
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Ngày không hợp lệ. Vui lòng nhập đúng định dạng yyyy-MM-dd",
                "Lỗi nhập liệu",
                JOptionPane.ERROR_MESSAGE);
        return false;
    }

    return true;
}



    public void setForm(PhieuGiamGia phieu) {
        txtMaGG.setText(String.valueOf(phieu.getMaPhieu()));
        cboLoaiGiamGia.setSelectedItem(phieu.getLoaiGiamGia().trim());
        txtNgayBD.setText(phieu.getNgayTao().toString());
        txtNgayKT.setText(phieu.getNgayHetHan().toString());
        txtGiaTriGiam.setText(String.valueOf(phieu.getGiaTriGiam()));
        txtGiamToiDa.setText(String.valueOf(phieu.getMucGiamToiDa()));
        txtDieuKien.setText(phieu.getDieuKien());

        LocalDate now = LocalDate.now();
        String statusText = "";

        if (now.isBefore(phieu.getNgayTao())) {
            statusText = "Sắp diễn ra";
        } else if ((now.isEqual(phieu.getNgayTao()) || now.isAfter(phieu.getNgayTao()))
                && (now.isBefore(phieu.getNgayHetHan()) || now.isEqual(phieu.getNgayHetHan()))) {

            long daysToEnd = java.time.temporal.ChronoUnit.DAYS.between(now, phieu.getNgayHetHan());
            if (daysToEnd <= 3) {
                statusText = "Sắp kết thúc";
            } else {
                statusText = "Đang diễn ra";
            }
        } else {
            statusText = "Đã kết thúc";
        }

        cboTrangThai.setSelectedItem(statusText);
    }

    public PhieuGiamGia getForm() {
        try {
            int maPhieu = Integer.parseInt(txtMaGG.getText().trim());
            String loai = cboLoaiGiamGia.getSelectedItem().toString();
            LocalDate ngayTao = LocalDate.parse(txtNgayBD.getText().trim());
            LocalDate ngayHetHan = LocalDate.parse(txtNgayKT.getText().trim());
            float giaTri = Float.parseFloat(txtGiaTriGiam.getText().trim());
            float giamToiDa = Float.parseFloat(txtGiamToiDa.getText().trim());
            String dieuKien = txtDieuKien.getText().trim();
            String selectedStatus = cboTrangThai.getSelectedItem().toString();

            boolean trangThai = selectedStatus.equals("Đang diễn ra") || selectedStatus.equals("Sắp kết thúc");

            return new PhieuGiamGia(maPhieu, loai, ngayTao, ngayHetHan, giaTri, giamToiDa, dieuKien, trangThai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi đọc dữ liệu từ form: " + e.getMessage());
            return null;
        }
    }
public void addTableClickEvent() {
    tblGiamGia.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            int row = tblGiamGia.getSelectedRow();
            if (row >= 0 && row < list.size()) {
                PhieuGiamGia selected = list.get(row);
                setForm(selected);

                // Kiểm tra loại giảm giá
                String loai = selected.getLoaiGiamGia().trim();
                cboLoaiGiamGia.setSelectedItem(loai);

                // Hiện hoặc ẩn cột Mức Giảm Tối Đa
                boolean isPhanTram = loai.equals("Ph?n tram");
                toggleGiamToiDaColumn(isPhanTram);

                // Nếu là Tiền mặt thì clear luôn ô nhập giảm tối đa
                txtGiamToiDa.setEnabled(isPhanTram);
                if (!isPhanTram) {
                    txtGiamToiDa.setText("");
                }
            }
        }
    });
}


private void loadComboLoaiGiamGia() {
    cboLoaiGiamGia.removeAllItems();
    cboLoaiGiamGia.addItem("Ph?n tram");
    cboLoaiGiamGia.addItem("Ti?n m?t");

    cboLoaiGiamGia.addItemListener(e -> {
        if (e.getStateChange() == ItemEvent.SELECTED) {
            String selected = e.getItem().toString();

            // Ẩn/Hiện cột Mức Giảm Tối Đa
            toggleGiamToiDaColumn(selected.equals("Ph?n tram"));

            // Enable/Disable ô nhập Mức Giảm Tối Đa
            txtGiamToiDa.setEnabled(selected.equals("Ti?n m?t"));
        }
    });
}



    private void loadComboTrangThai() {
        cboTrangThai.removeAllItems();
        cboTrangThai.addItem("Sắp diễn ra");
        cboTrangThai.addItem("Đang diễn ra");
        cboTrangThai.addItem("Sắp kết thúc");
        cboTrangThai.addItem("Đã kết thúc");
    }
private void toggleGiamToiDaColumn(boolean isVisible) {
    int columnIndex = 5; // Cột Mức Giảm Tối Đa (index từ 0)

    if (tblGiamGia.getColumnModel().getColumnCount() > columnIndex) {
        if (isVisible) {
            tblGiamGia.getColumnModel().getColumn(columnIndex).setMinWidth(100);
            tblGiamGia.getColumnModel().getColumn(columnIndex).setMaxWidth(Integer.MAX_VALUE);
            tblGiamGia.getColumnModel().getColumn(columnIndex).setPreferredWidth(150);
        } else {
            tblGiamGia.getColumnModel().getColumn(columnIndex).setMinWidth(0);
            tblGiamGia.getColumnModel().getColumn(columnIndex).setMaxWidth(0);
            tblGiamGia.getColumnModel().getColumn(columnIndex).setPreferredWidth(0);
        }
    }
}private boolean validateGiaTriGiam() {
    String input = txtGiaTriGiam.getText().trim();
    String loai = cboLoaiGiamGia.getSelectedItem().toString();

    if (loai.equals("Ph?n tram")) {
        try {
            int value = Integer.parseInt(input);
            if (value < 1 || value > 100) {
                JOptionPane.showMessageDialog(this,
                        "Giá trị giảm theo phần trăm phải nằm trong khoảng 1% - 100%",
                        "Lỗi nhập liệu",
                        JOptionPane.ERROR_MESSAGE);
                txtGiaTriGiam.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập số nguyên từ 1 - 100 cho phần trăm giảm",
                    "Lỗi nhập liệu",
                    JOptionPane.ERROR_MESSAGE);
            txtGiaTriGiam.requestFocus();
            return false;
        }
    } else if (loai.equals("Ti?n m?t")) {
        try {
            float value = Float.parseFloat(input);
            if (value <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Giá trị giảm tiền mặt phải lớn hơn 0",
                        "Lỗi nhập liệu",
                        JOptionPane.ERROR_MESSAGE);
                txtGiaTriGiam.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập số hợp lệ cho giá trị giảm tiền mặt",
                    "Lỗi nhập liệu",
                    JOptionPane.ERROR_MESSAGE);
            txtGiaTriGiam.requestFocus();
            return false;
        }
    }

    return true;
}




    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        txtMaGG = new javax.swing.JTextField();
        txtNgayBD = new javax.swing.JTextField();
        txtNgayKT = new javax.swing.JTextField();
        txtGiamToiDa = new javax.swing.JTextField();
        txtDieuKien = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        cboLoaiGiamGia = new javax.swing.JComboBox<>();
        txtGiaTriGiam = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblGiamGia = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();

        setBackground(new java.awt.Color(102, 204, 255));
        setPreferredSize(new java.awt.Dimension(1175, 930));

        jPanel3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel8.setText("MaGG");

        jLabel9.setText("NgayBD");

        jLabel10.setText("NgayKT");

        jLabel11.setText("LoaiGG");

        jLabel12.setText("TrangThai");

        jLabel13.setText("DieuKien");

        jLabel14.setText("GiamToiDa");

        btnThem.setBackground(new java.awt.Color(204, 204, 204));
        btnThem.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/plus_2623098.png"))); // NOI18N
        btnThem.setText("Them");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });

        btnSua.setBackground(new java.awt.Color(204, 204, 204));
        btnSua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/exchange_1156675 (1).png"))); // NOI18N
        btnSua.setText("Sua");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        btnXoa.setBackground(new java.awt.Color(204, 204, 204));
        btnXoa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/trash-bin_7760012.png"))); // NOI18N
        btnXoa.setText("Xoa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        btnLamMoi.setBackground(new java.awt.Color(204, 204, 204));
        btnLamMoi.setIcon(new javax.swing.ImageIcon("C:\\Users\\ADMIN\\Downloads\\DuAnFinal 2\\DuAnFinal\\1 (3)\\1\\1\\1\\1\\Du_An_1 7\\Du_An_1 7\\Du_An_1 5\\Du_An_1 3\\Du_An_1\\Du_An_1\\src\\main\\resources\\icon\\refresh_4595276.png")); // NOI18N
        btnLamMoi.setText("LamMoi");
        btnLamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiActionPerformed(evt);
            }
        });

        cboLoaiGiamGia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtGiaTriGiam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGiaTriGiamActionPerformed(evt);
            }
        });

        jLabel15.setText("GiaTriGiam");

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboTrangThai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTrangThaiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addGap(9, 9, 9)))
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtMaGG, javax.swing.GroupLayout.DEFAULT_SIZE, 124, Short.MAX_VALUE)
                            .addComponent(cboLoaiGiamGia, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(26, 26, 26)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel9)
                            .addComponent(jLabel10))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNgayKT, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNgayBD, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(33, 33, 33)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel14)
                            .addComponent(jLabel13))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(txtGiamToiDa, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 64, Short.MAX_VALUE)
                                .addComponent(jLabel12)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(txtDieuKien, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(30, 30, 30)
                                .addComponent(jLabel15)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtGiaTriGiam)))
                        .addGap(22, 22, 22))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)
                        .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35)
                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(57, 57, 57)
                        .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9)
                    .addComponent(jLabel13)
                    .addComponent(txtMaGG, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNgayBD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDieuKien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGiaTriGiam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15))
                .addGap(20, 20, 20)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabel14)
                    .addComponent(jLabel11)
                    .addComponent(txtNgayKT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGiamToiDa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(cboLoaiGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 35, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblGiamGia.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "MaGG", "LoaiGiamGia", "NgayBD", "NgayKT", "GiaTriGiam", "GiamToiDa", "DieuKien", "TrangThai"
            }
        ));
        jScrollPane2.setViewportView(tblGiamGia);

        jLabel1.setFont(new java.awt.Font("Helvetica", 0, 18)); // NOI18N
        jLabel1.setText("Danh Sach Giam Gia");

        btnTimKiem.setBackground(new java.awt.Color(204, 204, 204));
        btnTimKiem.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/search_1072154.png"))); // NOI18N
        btnTimKiem.setText("Tim Kiem");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING)))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(21, 21, 21)
                                .addComponent(btnTimKiem)
                                .addGap(32, 32, 32)
                                .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 795, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addGap(30, 30, 30)
                .addComponent(jLabel2)
                .addGap(15, 15, 15)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnTimKiem, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(94, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(73, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        if (!validateNgayBatDauKetThuc()) return;
    if (!validateGiaTriGiam()) return;

    GiamGiaC.btnThem();
    loadData(GGDao.getAll());
        // TODO add your handling code here:
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
       if (!validateNgayBatDauKetThuc()) return;
    if (!validateGiaTriGiam()) return;

    GiamGiaC.btnSua();

    // Gọi loadData với cờ true để không tính lại trạng thái
    loadData(GGDao.getAll(), true);
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        GiamGiaC.btnXoa();
        loadData(GGDao.getAll());        // TODO add your handling code here:
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed

        txtMaGG.setText("");
        cboLoaiGiamGia.setSelectedIndex(0);
        txtNgayBD.setText("");
        txtNgayKT.setText("");
        txtGiaTriGiam.setText("");
        txtGiamToiDa.setText("");
        txtDieuKien.setText("");
        cboTrangThai.setSelectedIndex(0);  // Mặc định về "Sắp diễn ra"
        txtTimKiem.setText("");
        loadData(GGDao.getAll());

        // TODO add your handling code here:
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        String keyword = txtTimKiem.getText().trim();
        if (keyword.isEmpty()) {
            loadData(GGDao.getAll());
        } else {
            List<PhieuGiamGia> result = GGDao.findByKeyword(keyword);
            loadData(result);
        }        // TODO add your handling code here:
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void txtGiaTriGiamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGiaTriGiamActionPerformed
String input = txtGiaTriGiam.getText().trim();
String loaiGiamGia = cboLoaiGiamGia.getSelectedItem().toString();

try {
    int value = Integer.parseInt(input);

    if (loaiGiamGia.equals("Ph?n tram")) {
        if (value < 1 || value > 100) {
            JOptionPane.showMessageDialog(this, 
                "Giá trị giảm theo phần trăm phải nằm trong khoảng 1% - 100%",
                "Lỗi nhập liệu", 
                JOptionPane.ERROR_MESSAGE);
            txtGiaTriGiam.setText("");
            txtGiaTriGiam.requestFocus();
        }
    }

    // Nếu là tiền mặt, bạn có thể thêm kiểm tra riêng ở đây (nếu cần)

} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(this, 
        "Vui lòng nhập số nguyên hợp lệ cho giá trị giảm",
        "Lỗi nhập liệu", 
        JOptionPane.ERROR_MESSAGE);
    txtGiaTriGiam.setText("");
    txtGiaTriGiam.requestFocus();
}
 // TODO add your handling code here:
    }//GEN-LAST:event_txtGiaTriGiamActionPerformed

    private void cboTrangThaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTrangThaiActionPerformed
cboTrangThai.addActionListener(e -> {
    Object selectedObj = cboTrangThai.getSelectedItem();
    if (selectedObj == null) return;

    String selectedStatus = selectedObj.toString();

    if (selectedStatus.equals("Tất cả")) {
        loadData(list); // Hiển thị toàn bộ danh sách
        return;
    }

    LocalDate now = LocalDate.now();
    List<PhieuGiamGia> filteredList = new ArrayList<>();

    for (PhieuGiamGia p : list) {
        String status = "";

        if (now.isBefore(p.getNgayTao())) {
            status = "Sắp diễn ra";
        } else if ((now.isEqual(p.getNgayTao()) || now.isAfter(p.getNgayTao()))
                && (now.isBefore(p.getNgayHetHan()) || now.isEqual(p.getNgayHetHan()))) {
            long daysToEnd = java.time.temporal.ChronoUnit.DAYS.between(now, p.getNgayHetHan());
            status = (daysToEnd <= 3) ? "Sắp kết thúc" : "Đang diễn ra";
        } else {
            status = "Đã kết thúc";
        }

        if (status.equals(selectedStatus)) {
            filteredList.add(p);
        }
    }

    loadData(filteredList);
});

    // TODO add your handling code here:
    }//GEN-LAST:event_cboTrangThaiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboLoaiGiamGia;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblGiamGia;
    private javax.swing.JTextField txtDieuKien;
    private javax.swing.JTextField txtGiaTriGiam;
    private javax.swing.JTextField txtGiamToiDa;
    private javax.swing.JTextField txtMaGG;
    private javax.swing.JTextField txtNgayBD;
    private javax.swing.JTextField txtNgayKT;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
