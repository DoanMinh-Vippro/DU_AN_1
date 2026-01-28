package controller;

import dao.HoaDonCTDao;
import dao.HoaDonDao;
import entity.HoaDon;
import entity.HoaDonCT;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class HoaDonController {

    private JTable tblHoaDon, tblHoaDonCT;
    private JTextField txtTimKiem;
    private JButton btnTimKiem;

    private HoaDonDao hoaDonDao = new HoaDonDao();
    private HoaDonCTDao hoaDonCTDao = new HoaDonCTDao();

    public HoaDonController(JTable tblHoaDon, JTable tblHoaDonCT, JButton btnTimKiem, JTextField txtTimKiem) {
        this.tblHoaDon = tblHoaDon;
        this.tblHoaDonCT = tblHoaDonCT;
        this.btnTimKiem = btnTimKiem;
        this.txtTimKiem = txtTimKiem;

        initEvent();
        initData(); // Load dữ liệu hóa đơn và chi tiết đầu tiên khi mở
    }

    private void initEvent() {
        btnTimKiem.addActionListener(e -> timKiemTheoMaHD());

        tblHoaDon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tblHoaDon.getSelectedRow();
                    if (row != -1) {
                        int maHD = Integer.parseInt(tblHoaDon.getValueAt(row, 0).toString());
                        loadTableCT(maHD);
                    }
                }
            }
        });
    }

    private void initData() {
        List<HoaDon> list = hoaDonDao.getAll();
        loadTableHD(list);

        // Nếu có ít nhất 1 hóa đơn, load luôn chi tiết
        if (!list.isEmpty()) {
            int firstMaHD = list.get(0).getMaHD();
            loadTableCT(firstMaHD);
        }
    }

    private void timKiemTheoMaHD() {
    try {
        int maHD = Integer.parseInt(txtTimKiem.getText().trim());
        HoaDon hd = hoaDonDao.findByMaHD(maHD);

        if (hd != null) {
            List<HoaDon> list = new ArrayList<>();
            list.add(hd);
            loadTableHD(list);
            loadTableCT(hd.getMaHD()); // nếu muốn load chi tiết
        } else {
            JOptionPane.showMessageDialog(null, "Không tìm thấy hóa đơn!");
            ((DefaultTableModel) tblHoaDon.getModel()).setRowCount(0);
            ((DefaultTableModel) tblHoaDonCT.getModel()).setRowCount(0);
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Vui lòng nhập mã hóa đơn hợp lệ (số nguyên)");
    }
}


    private void loadTableHD(List<HoaDon> list) {
        DefaultTableModel model = (DefaultTableModel) tblHoaDon.getModel();
        model.setRowCount(0);
        for (HoaDon h : list) {
            model.addRow(new Object[]{
                h.getMaHD(),
                h.getMaNV(),
                h.getMaKH(),
                h.getMaPhieu(),
                h.getNgayTao(),
                h.getTongTienTamTinh(),
                h.getTongTienGiam(),
                h.getTongTien(),
                h.getTrangThaiHoaDon()
            });
        }
    }

    public void loadTableCT(int maHD) {
        List<HoaDonCT> listCT = hoaDonCTDao.selectByMaHD(maHD);
        DefaultTableModel modelCT = (DefaultTableModel) tblHoaDonCT.getModel();
        modelCT.setRowCount(0);
        for (HoaDonCT ct : listCT) {
            modelCT.addRow(new Object[]{
                ct.getMaHD(),
                ct.getMaSPCT(),
                ct.getTenSP(),
                ct.getThuongHieu(),
                ct.getXuatXu(),
                ct.getKichThuoc(),
                ct.getMauSac(),
                ct.getChatLieu(),
                ct.getTrongLuong(),
                ct.getSoLuong(),
                ct.getDonGia(),
                ct.getThanhTien()
            });
        }
    }
}
