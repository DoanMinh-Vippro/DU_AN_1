/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.PhieuGiamGiaDao;
import entity.PhieuGiamGia;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public class PhieuGiamGiaController {

    private JTable tblGiamGia;
    private JTextField txtMaGG, txtNgayBD, txtNgayKT, txtGiaTriGiam, txtGiamToiDa, txtDieuKien, txtTimKiem;
    private JComboBox<String> cboLoaiGiamGia, cboTrangThai;
    private JButton btnTimKiem;

    private DefaultTableModel model;
    private PhieuGiamGiaDao dao = new PhieuGiamGiaDao();

    public PhieuGiamGiaController(
            JTable tblGiamGia, JTextField txtMaGG, JComboBox<String> cboLoaiGiamGia, JTextField txtNgayBD, JTextField txtNgayKT, JTextField txtGiaTriGiam, JTextField txtGiamToiDa, JTextField txtDieuKien, JComboBox<String> cboTrangThai, JButton btnTimKiem, JTextField txtTimKiem) {
        this.tblGiamGia = tblGiamGia;
        this.txtMaGG = txtMaGG;
        this.cboLoaiGiamGia = cboLoaiGiamGia;
        this.txtNgayBD = txtNgayBD;
        this.txtNgayKT = txtNgayKT;
        this.txtGiaTriGiam = txtGiaTriGiam;
        this.txtGiamToiDa = txtGiamToiDa;
        this.txtDieuKien = txtDieuKien;
        this.cboTrangThai = cboTrangThai;
        this.btnTimKiem = btnTimKiem;
        this.txtTimKiem = txtTimKiem;

        model = (DefaultTableModel) tblGiamGia.getModel();
        loadData(dao.getAll());
        addTableClickEvent();
        addTimKiemEvent();
    }

    public void loadData(List<PhieuGiamGia> list) {
        model.setRowCount(0);
        for (PhieuGiamGia p : list) {
            String statusText = getStatusText(p);
            model.addRow(new Object[]{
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

    private String getStatusText(PhieuGiamGia p) {
        LocalDate now = LocalDate.now();
        if (now.isBefore(p.getNgayTao())) {
            return "Sắp diễn ra";
        } else if ((now.isEqual(p.getNgayTao()) || now.isAfter(p.getNgayTao()))
                && (now.isBefore(p.getNgayHetHan()) || now.isEqual(p.getNgayHetHan()))) {
            long daysToEnd = java.time.temporal.ChronoUnit.DAYS.between(now, p.getNgayHetHan());
            if (daysToEnd <= 3) {
                return "Sắp kết thúc";
            } else {
                return "Đang diễn ra";
            }
        } else {
            return "Đã kết thúc";
        }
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
            JOptionPane.showMessageDialog(null, "Lỗi đọc dữ liệu từ form: " + e.getMessage());
            return null;
        }
    }

    public void setForm(PhieuGiamGia phieu) {
        txtMaGG.setText(String.valueOf(phieu.getMaPhieu()));
        cboLoaiGiamGia.setSelectedItem(phieu.getLoaiGiamGia());
        txtNgayBD.setText(phieu.getNgayTao().toString());
        txtNgayKT.setText(phieu.getNgayHetHan().toString());
        txtGiaTriGiam.setText(String.valueOf(phieu.getGiaTriGiam()));
        txtGiamToiDa.setText(String.valueOf(phieu.getMucGiamToiDa()));
        txtDieuKien.setText(phieu.getDieuKien());
        cboTrangThai.setSelectedItem(getStatusText(phieu));
    }

    private void addTableClickEvent() {
        tblGiamGia.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                int row = tblGiamGia.getSelectedRow();
                if (row >= 0) {
                    PhieuGiamGia p = dao.findById((int) tblGiamGia.getValueAt(row, 0));
                    if (p != null) {
                        setForm(p);
                    }
                }
            }
        });
    }

    public void btnThem() {
        try {
            PhieuGiamGia p = getForm();
            if (p == null) return;

            PhieuGiamGia existing = dao.findById(p.getMaPhieu());
            if (existing != null) {
                JOptionPane.showMessageDialog(null, "Mã Phiếu Giảm Giá đã tồn tại!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn thêm Phiếu Giảm Giá này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            dao.insert(p);
            loadData(dao.getAll());
            JOptionPane.showMessageDialog(null, "Thêm thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi thêm: " + e.getMessage());
        }
    }

    public void btnSua() {
        try {
            PhieuGiamGia p = getForm();
            if (p == null) return;

            PhieuGiamGia existing = dao.findById(p.getMaPhieu());
            if (existing == null) {
                JOptionPane.showMessageDialog(null, "Mã Phiếu Giảm Giá không tồn tại!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn cập nhật Phiếu Giảm Giá này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            dao.update(p);
            loadData(dao.getAll());
            JOptionPane.showMessageDialog(null, "Cập nhật thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi cập nhật: " + e.getMessage());
        }
    }

    public void btnXoa() {
        try {
            int maPhieu = Integer.parseInt(txtMaGG.getText().trim());

            PhieuGiamGia existing = dao.findById(maPhieu);
            if (existing == null) {
                JOptionPane.showMessageDialog(null, "Mã Phiếu Giảm Giá không tồn tại!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn xóa Phiếu Giảm Giá này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            dao.delete(maPhieu);
            loadData(dao.getAll());
            JOptionPane.showMessageDialog(null, "Xóa thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi xóa: " + e.getMessage());
        }
    }

    private void addTimKiemEvent() {
        btnTimKiem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = txtTimKiem.getText();
                List<PhieuGiamGia> list = dao.findByKeyword(keyword);
                loadData(list);
            }
        });
    }
}