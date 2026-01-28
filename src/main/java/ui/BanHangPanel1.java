
package ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;
import dao.Auth;
import dao.BanHangDAO;
import dao.ChatLieuDAO;
import dao.HoaDonCTDao;
import dao.HoaDonDao;
import dao.KichThuocDAO;
import dao.MauSacDAO;
import dao.SanPhamCTDAO;
import dao.SanPhamDAO;
import entity.GioHangChiTiet;
import entity.HoaDon;
import entity.KhachHang;
import entity.SanPhamCT;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import dao.KhachHangDAO;
import dao.NhanVienDao;
import dao.PhieuGiamGiaDao;
import entity.ChiTietTam;
import entity.HoaDonCT;
import entity.HoaDonTam;
import entity.NhanVien;
import entity.PhieuGiamGia;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BanHangPanel1 extends javax.swing.JPanel {
    List<HoaDon> lsHoaDon = new ArrayList<>();
    HoaDonDao hoaDonDao = new HoaDonDao();
    List<GioHangChiTiet> lstGioHang = new ArrayList<>();
    HoaDonCTDao hoaDonCTDao = new HoaDonCTDao();
    KichThuocDAO ktDAO = new KichThuocDAO();
    ChatLieuDAO clDAO = new ChatLieuDAO();
    List<SanPhamCT> lct = new ArrayList<>();
    DefaultTableModel ModelDSSP = new DefaultTableModel();
    DefaultTableModel ModeHD = new DefaultTableModel();
    DefaultTableModel ModeGH = new DefaultTableModel();
    List<SanPhamCT> listSP = new ArrayList<>();
    SanPhamCTDAO spctDAO = new SanPhamCTDAO();
    SanPhamDAO spDAO = new SanPhamDAO();
    MauSacDAO msDAO = new MauSacDAO();
    BanHangDAO bhDAO = new BanHangDAO();
    KhachHangDAO khDAO = new KhachHangDAO();
    List<KhachHang> list = new ArrayList<>();
    NhanVienDao nvDAO = new NhanVienDao();
    KhachHangJPanel khP;
    List<SanPhamCT> spct = new ArrayList<>();
    int idHoaDon = 0;
    private HoaDonTam hoaDonTam; // Entity tạm để lưu hóa đơn
    public BanHangPanel1() {
        initComponents();
        cboNV.setEnabled(false);
        khP = new KhachHangJPanel();
        listSP = spctDAO.getAll();
        list = khDAO.getAll();
        LoabTableSP(spctDAO.getAll());
        fillTableHoaDon();
        loadCboNV();
        loadComboBoxMaPhieu();
        capNhatTienTamTinh();
        
        tblGioHang.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseClicked(MouseEvent e) {
        capNhatTienTamTinh();
    }
});
       cbbPhieuGG.addItemListener(new ItemListener() {
        @Override
        public void itemStateChanged(ItemEvent e) {
            if (e.getStateChange() == ItemEvent.SELECTED && !isLoading) {
                apDungPhieuGiamGia();
            }
        }
    });

        String[] columnNames = {
     "Mã SPCT", "Tên sản phẩm", "Màu sắc", "Kích thước", "Số lượng", "Đơn giá"
};
DefaultTableModel gioHangModel = new DefaultTableModel(columnNames, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
        // Cho phép sửa số lượng nếu bạn muốn (ví dụ column 5)
        return column == 5;
    }
};
tblGioHang.setModel(gioHangModel);

    
    }
   private void loadCboNV(){
    if (cboNV == null) return; // tránh null pointer
    cboNV.removeAllItems(); 
    if (Auth.user != null) {
        cboNV.addItem(Auth.user.getTenNV());
        cboNV.setSelectedIndex(0);
        cboNV.setEnabled(false);
    }
}
    

   public void LoabTableSP(List<SanPhamCT> list){
       ModelDSSP = (DefaultTableModel) tblBanHangSP.getModel();
       ModelDSSP.setRowCount(0);
       listSP = spctDAO.getAll();
       for (SanPhamCT sp : listSP) {
           ModelDSSP.addRow(new Object[]{
                sp.getMaSPCT(),
                spDAO.findByID(sp.getMaSP()).getTenSP(),
                sp.getMaKT(),
                msDAO.findByID(sp.getMaMAUSAC()).getTenMau(),
                sp.getChieuDaiTayCam(),
                sp.getChieuDaiDayDeo(),
                sp.getTongChieuDai(),
                sp.getChatLieu(),
                sp.getTrongLuong(),
                sp.getDonGia(),
                sp.getSoLuong(),
                sp.isTrangThai()?"Còn Hàng":"Hết Hàng"
               
           });
       }
   }
   private HoaDon_Panel hoaDonPanelExternal;

public void setHoaDonPanelExternal(HoaDon_Panel panel) {
    this.hoaDonPanelExternal = panel;
}

   private void fillTableHoaDon() {
    DefaultTableModel model = (DefaultTableModel) tblHoaDon.getModel();
    model.setRowCount(0);  // Xoá dữ liệu cũ

    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    try {
        List<HoaDon> list = hoaDonDao.getAll(); // Lấy toàn bộ hóa đơn từ DB
        for (HoaDon hd : list) {
            if ("Chưa thanh toán".equalsIgnoreCase(hd.getTrangThaiHoaDon())) {
                model.addRow(new Object[]{
                    hd.getMaHD(),
                    hd.getMaKH(),
                    formatter.format(hd.getTongTienTamTinh()),
                    formatter.format(hd.getTongTien()),
                    hd.getNgayTao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    hd.getTrangThaiHoaDon()
                });
            }
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi load hóa đơn: " + e.getMessage());
        e.printStackTrace();
    }
}





    public void fillTableGioHang(int maHD) {
    ModeGH = (DefaultTableModel) tblGioHang.getModel();
    ModeGH.setRowCount(0);  // Đảm bảo rằng bạn xóa dữ liệu cũ trong bảng trước khi thêm mới
    List<GioHangChiTiet> listGioHang = hoaDonCTDao.getAllByMaHoaDon(maHD);  // Lấy chi tiết hóa đơn
    for (GioHangChiTiet ghct : listGioHang) {
        ModeGH.addRow(new Object[]{
            
            ghct.getMaSPCT(),
            ghct.getTenSanPham(),
            ghct.getMaMAUSAC(),
            ghct.getKichThuoc(),
            ghct.getSoLuong(),
            ghct.getDonGia()
        });
    }
}

   private void timKiem() {
    String keyword = txtSearch.getText().trim();
    if (keyword.isEmpty()) {
        keyword = null;
    }
    List<SanPhamCT> list = bhDAO.search(keyword);
    ModelDSSP.setRowCount(0);

    for (SanPhamCT s : list) {
        // Lấy tên từ các DAO phụ
        String tenSP = "Không xác định";
        if (s.getMaSP() != null && !s.getMaSP().trim().isEmpty()) {
            var sp = spDAO.findByID(s.getMaSP());
            if (sp != null) tenSP = sp.getTenSP();
        }

        String tenMau = "Không xác định";
        if (s.getMaMAUSAC() != 0) {
            var ms = msDAO.findByID(s.getMaMAUSAC());
            if (ms != null) tenMau = ms.getTenMau();
        }

        String tenChatLieu = "Không xác định";
        if (s.getChatLieu() != 0) {
            var cl = clDAO.findByID(s.getChatLieu());
            if (cl != null) tenChatLieu = cl.getTenChatLieu();
        }

        String maKT = s.getMaKT() != null ? s.getMaKT() : "Không xác định";

        ModelDSSP.addRow(new Object[]{
            s.getMaSPCT(),
            tenSP,
            maKT,
            tenMau,
            s.getChieuDaiTayCam(),
            s.getChieuDaiDayDeo(),
            s.getTongChieuDai(),
            tenChatLieu,
            s.getTrongLuong(),
            s.getDonGia(),
            s.getSoLuong(),
            s.isTrangThai() ? "Còn Hàng" : "Hết Hàng"
        });
    }
}
private void fillKhach(KhachHang k) {
    if (k == null) {
        JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin khách hàng!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;  // Nếu khách hàng là null, dừng hàm
    }

    // Hiển thị mã khách hàng thay vì tên
    txtMaKH.setText(String.valueOf(k.getMaKH())); // Đặt mã khách hàng vào trường txtMaKH
    txtSDT.setText(k.getSdt());  // Số điện thoại
    txtEmail.setText(k.getEmail());  // Email
    txtDiaChi.setText(k.getDiaChi());  // Địa chỉ

    // Xử lý giới tính
    if (k.isGioiTinh()) {
        rdoNam.setSelected(true);  // Nếu giới tính là nam, chọn radio button Nam
    } else {
        rdoNu.setSelected(true);  // Nếu giới tính là nữ, chọn radio button Nữ
    }
}
private boolean isLoading = false;private void loadComboBoxMaPhieu() {
    isLoading = true;

    cbbPhieuGG.removeAllItems();
    List<Integer> maPhieuList = PhieuGiamGiaDao.getAllMaPhieu();
    for (Integer m : maPhieuList) {
        cbbPhieuGG.addItem(m.toString());
    }

    isLoading = false;
}


private void taoHoaDon() {
    try {
        // 0. Kiểm tra giới hạn hóa đơn chưa thanh toán
int soLuongHDChuaTT = hoaDonDao.countHoaDonChuaThanhToan();
if (soLuongHDChuaTT >= 10) {
    JOptionPane.showMessageDialog(this,
        "Hiện tại đã có " + soLuongHDChuaTT + " hóa đơn chưa thanh toán.\n" +
        "Bạn chỉ được phép tạo tối đa 10 hóa đơn chưa thanh toán.\n" +
        "Vui lòng xử lý trước khi tạo thêm.",
        "Giới hạn hóa đơn chưa thanh toán",
        JOptionPane.WARNING_MESSAGE);
    return;
}

        // 1. Lấy mã NV từ combobox
        String tenNV = (String) cboNV.getSelectedItem();
        if (tenNV == null || tenNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên!");
            return;
        }
        var nv = bhDAO.findByTenNV(tenNV);
        if (nv == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy nhân viên!");
            return;
        }
        int maNV = nv.getMaNV();

        // 2. Lấy mã KH từ textbox
        String maKH = txtMaKH.getText().trim();
        if (maKH.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc tạo khách hàng!");
            return;
        }
        int maKHInt;
        try {
            maKHInt = Integer.parseInt(maKH);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Mã khách hàng không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. Lấy phiếu giảm giá từ combobox
        String maPhieuString = (String) cbbPhieuGG.getSelectedItem();
        if (maPhieuString == null || maPhieuString.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu giảm giá.");
            return;
        }
        int maPhieu = Integer.parseInt(maPhieuString);
        PhieuGiamGia phieuGiamGia = PhieuGiamGiaDao.findById1(maPhieu);
        if (phieuGiamGia == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu giảm giá với mã " + maPhieu);
            return;
        }

        // 4. Tính tiền tạm tính dựa trên giỏ hàng (tblGioHang)
        BigDecimal tongTienTamTinh = BigDecimal.ZERO;
        DefaultTableModel modelGioHang = (DefaultTableModel) tblGioHang.getModel();

        for (int i = 0; i < modelGioHang.getRowCount(); i++) {
            try {
                BigDecimal donGia = new BigDecimal(modelGioHang.getValueAt(i, 5).toString());
                BigDecimal soLuong = new BigDecimal(modelGioHang.getValueAt(i, 4).toString());
                tongTienTamTinh = tongTienTamTinh.add(donGia.multiply(soLuong));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi định dạng giá/số lượng tại dòng " + (i + 1));
                return;
            }
        }

        // 5. Tính tiền giảm dựa theo loại phiếu giảm giá
        BigDecimal tongTienGiam = BigDecimal.ZERO;
        if ("Phần trăm".equalsIgnoreCase(phieuGiamGia.getLoaiGiamGia())) {
            tongTienGiam = tongTienTamTinh.multiply(BigDecimal.valueOf(phieuGiamGia.getGiaTriGiam()).divide(BigDecimal.valueOf(100)));
        } else if ("Tiền mặt".equalsIgnoreCase(phieuGiamGia.getLoaiGiamGia())) {
            tongTienGiam = BigDecimal.valueOf(phieuGiamGia.getGiaTriGiam());
        }

        // 6. Tổng tiền sau giảm
        BigDecimal tongTien = tongTienTamTinh.subtract(tongTienGiam);
        if (tongTien.compareTo(BigDecimal.ZERO) < 0) tongTien = BigDecimal.ZERO;

        // 7. Hiển thị tạm tính và tổng tiền lên form (nếu cần)
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        txtTientamTinh.setText(formatter.format(tongTienTamTinh));
        txtTong.setText(formatter.format(tongTien));

        // 8. Tạo đối tượng hóa đơn và lưu vào DB
        HoaDon hoaDon = new HoaDon(0, maNV, maKHInt, maPhieu,
                LocalDate.now(), tongTienTamTinh, tongTienGiam, tongTien, "Chưa thanh toán");
        hoaDonDao.add(hoaDon);

        // 9. Lấy mã hóa đơn vừa thêm (giả sử là hàm trả về id mới nhất)
        int maHD = hoaDonDao.getLatestHoaDon();

        // 10. Lưu chi tiết hóa đơn từ giỏ hàng
        HoaDonCTDao hoaDonCTDao = new HoaDonCTDao();
        for (int i = 0; i < modelGioHang.getRowCount(); i++) {
            try {
                String maSPCT = modelGioHang.getValueAt(i, 0).toString();
                String tenSP = modelGioHang.getValueAt(i, 1).toString();
                String mauSac = modelGioHang.getValueAt(i, 2).toString();
                String kichThuoc = modelGioHang.getValueAt(i, 3).toString();
                int soLuong = Integer.parseInt(modelGioHang.getValueAt(i, 4).toString());
                BigDecimal donGia = new BigDecimal(modelGioHang.getValueAt(i, 5).toString());
                BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(soLuong));

                HoaDonCT hoaDonCT = new HoaDonCT(maHD, maSPCT, tenSP, kichThuoc, mauSac, soLuong, donGia, thanhTien);
                hoaDonCTDao.add(hoaDonCT);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi lưu chi tiết hóa đơn ở dòng " + (i + 1) + ": " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // 11. Load lại bảng hóa đơn chỉ với hóa đơn "Chưa thanh toán"
        fillTableHoaDon();

        JOptionPane.showMessageDialog(this, "Hóa đơn đã được tạo thành công!");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tạo hóa đơn: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}



private void capNhatTienTamTinh() {
    BigDecimal tongTamTinh = BigDecimal.ZERO;
    DefaultTableModel model = (DefaultTableModel) tblGioHang.getModel();

    // Kiểm tra số lượng cột
    if (model.getColumnCount() < 6) {
        JOptionPane.showMessageDialog(this, "Bảng giỏ hàng phải có ít nhất 6 cột.");
        return;
    }

    for (int i = 0; i < model.getRowCount(); i++) {
        try {
            Object soLuongObj = model.getValueAt(i, 4); // cột 4: số lượng
            Object donGiaObj = model.getValueAt(i, 5);  // cột 5: đơn giá

            if (soLuongObj == null || donGiaObj == null) continue;

            int soLuong = Integer.parseInt(soLuongObj.toString());
            BigDecimal donGia = new BigDecimal(donGiaObj.toString());

            tongTamTinh = tongTamTinh.add(donGia.multiply(BigDecimal.valueOf(soLuong)));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Lỗi định dạng số tại dòng " + (i + 1));
            return;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tại dòng " + (i + 1) + ": " + e.getMessage());
            return;
        }
    }

    // Tính giảm giá nếu có
    BigDecimal tienGiam = BigDecimal.ZERO;
    try {
        String maPhieuString = (String) cbbPhieuGG.getSelectedItem();
        if (maPhieuString != null && !maPhieuString.isEmpty()) {
            int maPhieu = Integer.parseInt(maPhieuString);
            PhieuGiamGia phieu = PhieuGiamGiaDao.findById1(maPhieu);
            if (phieu != null) {
                if ("Phần trăm".equalsIgnoreCase(phieu.getLoaiGiamGia())) {
                    tienGiam = tongTamTinh.multiply(BigDecimal.valueOf(phieu.getGiaTriGiam()).divide(BigDecimal.valueOf(100)));
                } else if ("Tiền mặt".equalsIgnoreCase(phieu.getLoaiGiamGia())) {
                    tienGiam = BigDecimal.valueOf(phieu.getGiaTriGiam());
                }
            }
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi áp dụng phiếu giảm giá: " + e.getMessage());
    }

    BigDecimal tongThanhToan = tongTamTinh.subtract(tienGiam);
    if (tongThanhToan.compareTo(BigDecimal.ZERO) < 0) {
        tongThanhToan = BigDecimal.ZERO;
    }

    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    txtTientamTinh.setText(formatter.format(tongTamTinh));
    txtTong.setText(formatter.format(tongThanhToan));
}
private void apDungPhieuGiamGia() {
    try {
        // 1) Lấy mã phiếu từ combobox (cbbPhieuGG)
        Object sel = cbbPhieuGG.getSelectedItem();
        if (sel == null || sel.toString().trim().isEmpty()) {
            return; // chưa chọn phiếu -> không làm gì
        }
        int maPhieu;
        try {
            maPhieu = Integer.parseInt(sel.toString().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Mã phiếu không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2) Lấy đối tượng phiếu giảm giá từ DB
        PhieuGiamGia phieu = PhieuGiamGiaDao.findById1(maPhieu);
        if (phieu == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu giảm giá với mã: " + maPhieu, "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3) Tính tổng tiền tạm tính từ bảng giỏ hàng (dựa trên cột Số lượng = 4, Đơn giá = 5)
        DefaultTableModel modelGH = (DefaultTableModel) tblGioHang.getModel();
        BigDecimal tongTamTinh = BigDecimal.ZERO;
        for (int i = 0; i < modelGH.getRowCount(); i++) {
            try {
                Object soLuongObj = modelGH.getValueAt(i, 4);
                Object donGiaObj = modelGH.getValueAt(i, 5);
                if (soLuongObj == null || donGiaObj == null) continue;
                BigDecimal soLuong = new BigDecimal(soLuongObj.toString());
                BigDecimal donGia = new BigDecimal(donGiaObj.toString());
                tongTamTinh = tongTamTinh.add(donGia.multiply(soLuong));
            } catch (Exception ex) {
                // nếu một dòng bị sai định dạng, bỏ qua dòng đó (vẫn tiếp tục tính các dòng khác)
                ex.printStackTrace();
            }
        }

        // 4) Tính tiền giảm theo loại phiếu (Phần trăm / Tiền mặt)
        BigDecimal tienGiam = BigDecimal.ZERO;
        String loai = phieu.getLoaiGiamGia() == null ? "" : phieu.getLoaiGiamGia().trim().toLowerCase();

        if (loai.contains("phan") || loai.contains("ph?n") || loai.contains("phần") || loai.contains("phan tram")) {
            // phần trăm
            BigDecimal percent = BigDecimal.valueOf(phieu.getGiaTriGiam()).divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
            tienGiam = tongTamTinh.multiply(percent);
            BigDecimal mucGiamToiDa = BigDecimal.valueOf(phieu.getMucGiamToiDa());
            if (tienGiam.compareTo(mucGiamToiDa) > 0) {
                tienGiam = mucGiamToiDa;
            }
        } else {
            // tiền mặt
            tienGiam = BigDecimal.valueOf(phieu.getGiaTriGiam());
        }

        // 5) Tổng sau giảm
        BigDecimal tongSauGiam = tongTamTinh.subtract(tienGiam);
        if (tongSauGiam.compareTo(BigDecimal.ZERO) < 0) tongSauGiam = BigDecimal.ZERO;

        // 6) Hiển thị lên UI (định dạng VNĐ)
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        txtTientamTinh.setText(formatter.format(tongTamTinh));
        txtGiamGia.setText(formatter.format(tienGiam));
        txtMucGiamToiDa.setText(formatter.format(BigDecimal.valueOf(phieu.getMucGiamToiDa())));
        txtTong.setText(formatter.format(tongSauGiam));

        // 7) Nếu có chọn một hóa đơn trong bảng (tblHoaDon) -> cập nhật vào DB
        int selectedRow = tblHoaDon.getSelectedRow();
        if (selectedRow >= 0) {
            DefaultTableModel modelHD = (DefaultTableModel) tblHoaDon.getModel();
            try {
                int maHD = Integer.parseInt(modelHD.getValueAt(selectedRow, 0).toString());
                HoaDon hd = hoaDonDao.findByMaHD(maHD);
                if (hd != null) {
                    hd.setMaPhieu(maPhieu);
                    hd.setTongTienTamTinh(tongTamTinh);
                    hd.setTongTienGiam(tienGiam);
                    hd.setTongTien(tongSauGiam);
                    // lưu lên DB
                    hoaDonDao.update(hd);
                    // reload bảng hóa đơn để hiển thị giá đã format
                    fillTableHoaDon();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            // Nếu không có hóa đơn đang chọn: (tuỳ cậu) có thể cập nhật hoaDonTam nếu project có entity tạm.
            // Nếu có biến hoaDonTam (tạm), cập nhật tương tự ở đây.
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi khi áp dụng phiếu giảm giá: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

private void capNhatTongTamTinh() {
    BigDecimal tong = BigDecimal.ZERO;
    DefaultTableModel model = (DefaultTableModel) tblGioHang.getModel();

    for (int i = 0; i < model.getRowCount(); i++) {
        try {
            BigDecimal donGia = new BigDecimal(model.getValueAt(i, 5).toString());
            BigDecimal soLuong = new BigDecimal(model.getValueAt(i, 4).toString());
            tong = tong.add(donGia.multiply(soLuong));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tính tổng tại dòng " + (i + 1));
            return;
        }
    }

    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    txtTientamTinh.setText(formatter.format(tong));
}



   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblHoaDon = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblGioHang = new javax.swing.JTable();
        jButton3 = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblBanHangSP = new javax.swing.JTable();
        txtSearch = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtMaKH = new javax.swing.JTextField();
        btnChonKH = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        rdoNu = new javax.swing.JRadioButton();
        rdoNam = new javax.swing.JRadioButton();
        jPanel9 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtMaHD = new javax.swing.JTextField();
        txtNgayTao = new javax.swing.JTextField();
        txtTientamTinh = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtMucGiamToiDa = new javax.swing.JTextField();
        btnTaoHoaDon = new javax.swing.JButton();
        cbbPhieuGG = new javax.swing.JComboBox<>();
        txtGiamGia = new javax.swing.JTextField();
        cboNV = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        btnhuy = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        txtTong = new javax.swing.JTextField();

        setBackground(new java.awt.Color(102, 204, 255));

        jPanel2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jPanel3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jPanel5.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblHoaDon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Mã KH", "Tiền tạm tính", "Tổng tiền", "Ngày tạo", "Trạng thái"
            }
        ));
        tblHoaDon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHoaDonMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblHoaDon);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblGioHang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID Chi tiết SP", "Ten Sp", "Mau Sac", "Kich Thuoc", "Số lượng", "Don Gia"
            }
        ));
        tblGioHang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblGioHangMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblGioHang);

        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/trash-bin_7760012.png"))); // NOI18N
        jButton3.setText("Xoá");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 781, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton3)
                .addContainerGap())
        );

        jPanel6.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblBanHangSP.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã sản phẩm", "Sản Phẩm", "Kích thước", "Màu sắc", "Chiều dài tay cầm", "Chiều dài dây đeo", "Tổng chiều dài", "Chất liệu", "Trọng lượng", "Đơn giá", "Số lượng", "Trạng thái"
            }
        ));
        tblBanHangSP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBanHangSPMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblBanHangSP);

        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchKeyReleased(evt);
            }
        });

        jLabel19.setText("Tìm Kiếm");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 764, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 403, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel19))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(63, 63, 63))
        );

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel15.setText("Hóa đơn");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel16.setText("Giỏ hàng");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel17.setText("Danh sách sản phẩm");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel17)
                    .addComponent(jLabel16)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        jPanel7.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setText("Mã Kh");

        txtMaKH.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaKHActionPerformed(evt);
            }
        });

        btnChonKH.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/mouse-pointer_18744818.png"))); // NOI18N
        btnChonKH.setText("Chọn");
        btnChonKH.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChonKHActionPerformed(evt);
            }
        });

        jLabel4.setText("SDT");

        txtSDT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSDTActionPerformed(evt);
            }
        });

        jLabel11.setText("Email");

        txtEmail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEmailActionPerformed(evt);
            }
        });

        jLabel12.setText("Địa Chỉ");

        txtDiaChi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDiaChiActionPerformed(evt);
            }
        });

        jLabel1.setText("Giới Tính");

        buttonGroup1.add(rdoNu);
        rdoNu.setText("Nữ");

        buttonGroup1.add(rdoNam);
        rdoNam.setText("Nam");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtMaKH, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtSDT, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel12))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel8Layout.createSequentialGroup()
                                        .addComponent(rdoNam)
                                        .addGap(18, 18, 18)
                                        .addComponent(rdoNu)))))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                        .addComponent(btnChonKH, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(77, 77, 77))))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtMaKH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtSDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(rdoNu)
                    .addComponent(rdoNam))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnChonKH, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(13, Short.MAX_VALUE))
        );

        jPanel9.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel3.setText("Mã hóa đơn");

        jLabel5.setText("Ngày tạo");

        jLabel6.setText("Tiền Tạm Tính");

        jLabel8.setText("Nhân viên");

        txtMaHD.setEditable(false);
        txtMaHD.setBackground(new java.awt.Color(255, 255, 255));
        txtMaHD.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        txtNgayTao.setEditable(false);
        txtNgayTao.setBackground(new java.awt.Color(255, 255, 255));
        txtNgayTao.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        txtTientamTinh.setEditable(false);
        txtTientamTinh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTientamTinhActionPerformed(evt);
            }
        });

        jPanel4.setBorder(new javax.swing.border.MatteBorder(null));

        jLabel7.setText("Phiếu Giảm Giá");

        jLabel10.setText("Giảm");

        jLabel13.setText("Giảm Tối Đa");

        txtMucGiamToiDa.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        btnTaoHoaDon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/new_4665199.png"))); // NOI18N
        btnTaoHoaDon.setText("Tạo Hóa Đơn");
        btnTaoHoaDon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaoHoaDonActionPerformed(evt);
            }
        });

        cbbPhieuGG.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbbPhieuGG.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbbPhieuGGActionPerformed(evt);
            }
        });

        txtGiamGia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGiamGiaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(jLabel10)
                    .addComponent(jLabel13))
                .addGap(21, 21, 21)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMucGiamToiDa)
                    .addComponent(cbbPhieuGG, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(txtGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(btnTaoHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cbbPhieuGG, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtMucGiamToiDa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnTaoHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        cboNV.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboNV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboNVActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel9Layout.createSequentialGroup()
                                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel5))
                                .addGap(44, 44, 44)
                                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtNgayTao)
                                    .addComponent(txtMaHD)))
                            .addGroup(jPanel9Layout.createSequentialGroup()
                                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel8)
                                    .addComponent(jLabel6))
                                .addGap(32, 32, 32)
                                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtTientamTinh)
                                    .addComponent(cboNV, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))))
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap(10, Short.MAX_VALUE)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtMaHD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNgayTao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(7, 7, 7)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(cboNV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtTientamTinh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 51, 51));
        jLabel14.setText("TỔNG:");

        btnhuy.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnhuy.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/close_11148596.png"))); // NOI18N
        btnhuy.setText("Hủy");
        btnhuy.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnhuy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhuyActionPerformed(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/money_6570218.png"))); // NOI18N
        jButton2.setText("Thanh toán");
        jButton2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel18.setText("Thông tin khách hàng");

        txtTong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTongActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel18)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnhuy, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTong, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18)
                .addGap(9, 9, 9)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTong))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnhuy, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(157, 157, 157))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 732, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(191, 191, 191))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 773, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(139, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtMaKHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaKHActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaKHActionPerformed

    private void txtTientamTinhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTientamTinhActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTientamTinhActionPerformed

    private void txtSDTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSDTActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSDTActionPerformed

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEmailActionPerformed

    private void txtDiaChiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDiaChiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDiaChiActionPerformed

    private void txtSearchKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyReleased
        timKiem();
    }//GEN-LAST:event_txtSearchKeyReleased

    private void tblGioHangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblGioHangMouseClicked
capNhatTienTamTinh();// TODO add your handling code here:
    }//GEN-LAST:event_tblGioHangMouseClicked

    private void btnTaoHoaDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaoHoaDonActionPerformed

taoHoaDon();
    }//GEN-LAST:event_btnTaoHoaDonActionPerformed

    private void tblHoaDonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHoaDonMouseClicked
int row = tblHoaDon.getSelectedRow();
if (row >= 0) {
    DefaultTableModel model = (DefaultTableModel) tblHoaDon.getModel();

    String maHD = model.getValueAt(row, 0).toString();
    String maKH = model.getValueAt(row, 1).toString();
    String tienTamTinh = model.getValueAt(row, 2).toString();
    String tongTien = model.getValueAt(row, 3).toString();
    String ngayTao = model.getValueAt(row, 4).toString();
    String trangThai = model.getValueAt(row, 5).toString();

    // Đổ dữ liệu hóa đơn lên form
    txtMaHD.setText(maHD);
    txtMaKH.setText(maKH);
    txtTientamTinh.setText(tienTamTinh);
    txtTong.setText(tongTien);
    txtNgayTao.setText(ngayTao);

    // Lấy thông tin khách hàng từ DAO
    KhachHangDAO khachHangDAO = new KhachHangDAO();
KhachHang kh = khachHangDAO.findByMaKH(Integer.parseInt(maKH));

    if (kh != null) {
        txtSDT.setText(kh.getSdt());
        txtDiaChi.setText(kh.getDiaChi());
        txtEmail.setText(kh.getEmail());

        // Đổ dữ liệu giới tính lên RadioButton
        if (kh.isGioiTinh()) {  // true là Nam
            rdoNam.setSelected(true);
        } else {
            rdoNu.setSelected(true);
        }
    } else {
        // Nếu không tìm thấy khách hàng thì xóa trắng
        txtSDT.setText("");
        txtDiaChi.setText("");
        txtEmail.setText("");
        rdoNam.setSelected(false);
        rdoNu.setSelected(false);
    }
}

    }//GEN-LAST:event_tblHoaDonMouseClicked

    private void btnChonKHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChonKHActionPerformed
                                         
// Tạo dialog chứa panel khách hàng
    JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chọn khách hàng", true);

    // Tạo panel khách hàng
    KhachHangJPanel khachHangPanel = new KhachHangJPanel();

    // Bắt sự kiện click chuột vào bảng khách hàng
    khachHangPanel.getTable().addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            int row = khachHangPanel.getTable().getSelectedRow();
            if (row != -1) {
                // Lấy đối tượng khách hàng tại dòng được chọn
                KhachHang kh = khachHangPanel.getKhachHangAt(row);

                // Đổ dữ liệu lên form bên ngoài
                txtMaKH.setText(String.valueOf(kh.getMaKH()));  // Chuyển đổi maKH sang String trước khi hiển thị

                txtSDT.setText(kh.getSdt());
                txtEmail.setText(kh.getEmail());
                txtDiaChi.setText(kh.getDiaChi());
                
                if (kh.isGioiTinh()) {
                    rdoNam.setSelected(true);
                } else {
                    rdoNu.setSelected(true);
                }

                // Đóng dialog sau khi chọn
                dialog.dispose();
            }
        }
    });

    // Thêm panel vào dialog
    dialog.getContentPane().add(khachHangPanel);
    dialog.pack();
    dialog.setLocationRelativeTo(this); // Căn giữa so với form hiện tại
    dialog.setVisible(true);



    }//GEN-LAST:event_btnChonKHActionPerformed

    private void tblBanHangSPMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblBanHangSPMouseClicked
int viewRow = tblBanHangSP.getSelectedRow();
if (viewRow < 0) return;

// Nếu JTable có sorter, convert sang model row
int modelRow = tblBanHangSP.convertRowIndexToModel(viewRow);

DefaultTableModel modelSP = (DefaultTableModel) tblBanHangSP.getModel();
DefaultTableModel modelGH = (DefaultTableModel) tblGioHang.getModel();

// Lấy giá trị an toàn (kiểm tra null)
Object maSPObj = modelSP.getValueAt(modelRow, 0);  // MaSPCT
Object tenSPObj = modelSP.getValueAt(modelRow, 1);
Object mauSacObj = modelSP.getValueAt(modelRow, 3);     // cột Màu sắc
Object kichThuocObj = modelSP.getValueAt(modelRow, 2);  // cột Kích thước
Object donGiaObj = modelSP.getValueAt(modelRow, 9);     // cột Đơn giá
Object soLuongTonObj = modelSP.getValueAt(modelRow, 10); // cột Số lượng

if (maSPObj == null || tenSPObj == null || donGiaObj == null || soLuongTonObj == null) {
    JOptionPane.showMessageDialog(this, "Dòng sản phẩm không hợp lệ hoặc thiếu dữ liệu!");
    return;
}

// Giữ maSPCT là String thay vì Integer
String maSPCT = maSPObj.toString();
String tenSP = tenSPObj.toString();
String mauSac = mauSacObj == null ? "" : mauSacObj.toString();
String kichThuoc = kichThuocObj == null ? "" : kichThuocObj.toString();
double donGia = Double.parseDouble(donGiaObj.toString());
int soLuongTon = Integer.parseInt(soLuongTonObj.toString());

// Nhập số lượng mua
String soLuongStr = JOptionPane.showInputDialog(this, "Nhập số lượng:", "1");
if (soLuongStr == null || soLuongStr.trim().isEmpty()) return;

int soLuongNhap;
try {
    soLuongNhap = Integer.parseInt(soLuongStr.trim());
    if (soLuongNhap <= 0) {
        JOptionPane.showMessageDialog(this, "Số lượng phải > 0");
        return;
    }
} catch (NumberFormatException ex) {
    JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên hợp lệ!");
    return;
}

// Kiểm tra tồn kho trước khi thêm
if (soLuongNhap > soLuongTon) {
    JOptionPane.showMessageDialog(this, "Không đủ hàng tồn kho!");
    return;
}

// Tìm xem sản phẩm đã có trong giỏ hàng chưa
boolean found = false;
for (int i = 0; i < modelGH.getRowCount(); i++) {
    Object idGHObj = modelGH.getValueAt(i, 0);
    if (idGHObj != null && idGHObj.toString().equals(maSPCT)) {
        // đã tồn tại -> cộng dồn
        int oldQty = Integer.parseInt(modelGH.getValueAt(i, 4).toString()); // giỏ hàng: cột 4 = Số lượng
        int newQty = oldQty + soLuongNhap;

        // Cập nhật số lượng trong giỏ
        modelGH.setValueAt(newQty, i, 4); 
        modelGH.setValueAt(newQty * donGia, i, 5); // thành tiền
        found = true;
        break;
    }
}

// Nếu chưa có thì thêm mới vào giỏ hàng
if (!found) {
    modelGH.addRow(new Object[]{
        maSPCT,
        tenSP,
        mauSac,
        kichThuoc,
        soLuongNhap,
        donGia * soLuongNhap
    });
}

// ==============================
// Cập nhật tồn kho trong UI
int soLuongMoi = soLuongTon - soLuongNhap;
modelSP.setValueAt(soLuongMoi, modelRow, 10);

// Cập nhật tồn kho trong DB (DAO bạn viết thêm sau)
spctDAO.updateSoLuong(maSPCT, soLuongMoi);

// Cập nhật tổng tiền giỏ hàng nếu có hàm này
// updateTongTien();

    }//GEN-LAST:event_tblBanHangSPMouseClicked

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
         int selectedRow = tblGioHang.getSelectedRow();

    if (selectedRow != -1) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa sản phẩm này khỏi giỏ hàng?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            DefaultTableModel model = (DefaultTableModel) tblGioHang.getModel();
            model.removeRow(selectedRow);

            JOptionPane.showMessageDialog(
                this,
                "Sản phẩm đã được xóa khỏi giỏ hàng.",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    } else {
        JOptionPane.showMessageDialog(
            this,
            "Vui lòng chọn sản phẩm để xóa!",
            "Thông báo",
            JOptionPane.WARNING_MESSAGE
        );
    }//        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
 int selectedRow = tblHoaDon.getSelectedRow();

if (selectedRow >= 0) {
    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Bạn có chắc chắn muốn xác nhận thanh toán cho hoá đơn này?",
        "Xác nhận thanh toán",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        // Có chọn hóa đơn => cập nhật trạng thái thành Đã thanh toán
        DefaultTableModel model = (DefaultTableModel) tblHoaDon.getModel();
        int maHD = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());

        // Gọi DAO để cập nhật trạng thái
        hoaDonDao.updateTrangThaiHoaDon(maHD, "Đã thanh toán");

        JOptionPane.showMessageDialog(this, "Thanh toán thành công!");

        fillTableHoaDon(); // Cập nhật lại bảng
    }
} 

// Nếu không chọn hóa đơn từ bảng => xử lý tạo hóa đơn mới
if (hoaDonTam == null || hoaDonTam.getChiTiet().isEmpty()) {
    JOptionPane.showMessageDialog(this, "Vui lòng tạo hóa đơn và thêm sản phẩm!");
    return;
}

// 2. Kiểm tra thông tin khách hàng
if (txtMaKH.getText().isEmpty() || txtSDT.getText().isEmpty()) {
    JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập tên và SĐT khách hàng!");
    return;
}

// 3. Lấy hoặc tạo khách hàng
KhachHang kh = bhDAO.findByTenKH(txtMaKH.getText().trim());
if (kh == null) {
    kh = new KhachHang();
    kh.setTenKH(txtMaKH.getText().trim());
    kh.setSdt(txtSDT.getText().trim());
    kh.setEmail(txtEmail.getText().trim());
    kh.setDiaChi(txtDiaChi.getText().trim());
    kh.setGioiTinh(rdoNam.isSelected());
    kh.setMaKH(bhDAO.saveKhachHang(kh));
}
hoaDonTam.setMaKH(kh.getMaKH());

// 4. Tạo và lưu hóa đơn mới
HoaDon hd = new HoaDon();
hd.setMaNV(hoaDonTam.getMaNV());
hd.setMaKH(hoaDonTam.getMaKH());
hd.setNgayTao(hoaDonTam.getNgayTao().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
hd.setTongTienTamTinh(BigDecimal.valueOf(hoaDonTam.getTienTamTinh()));
hd.setTongTien(BigDecimal.valueOf(hoaDonTam.getTienTamTinh())); // chưa áp dụng giảm giá
hd.setTrangThaiHoaDon("Đã thanh toán");

int idHoaDon = bhDAO.saveHoaDon(hd);

// 5. Lưu chi tiết hóa đơn
for (ChiTietTam ct : hoaDonTam.getChiTiet()) {
    GioHangChiTiet ghct = new GioHangChiTiet();
    ghct.setMaHD(idHoaDon);
    ghct.setMaSPCT(ct.getMaSPCT());
    ghct.setSoLuong(ct.getSoLuong());
    ghct.setDonGia(ct.getDonGia());

    SanPhamCT spct = spctDAO.findByID(ct.getMaSPCT());
    ghct.setTenSanPham(spDAO.findByID(spct.getMaSP()).getTenSP());
    ghct.setMaMAUSAC(String.valueOf(spct.getMaMAUSAC()));
    ghct.setKichThuoc(spct.getMaKT());

    bhDAO.saveHoaDonCT(ghct);
}

// 6. Cập nhật giao diện
txtTong.setText(String.format("%.2fđ", hoaDonTam.getTienTamTinh()));
txtTientamTinh.setText("0.00đ");
ModeGH.setRowCount(0); // Xóa giỏ hàng
fillTableHoaDon();     // Cập nhật bảng hóa đơn

JOptionPane.showMessageDialog(this, "Thanh toán thành công!");

// 7. Reset hóa đơn tạm
hoaDonTam = null;


    }//GEN-LAST:event_jButton2ActionPerformed

    private void cboNVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboNVActionPerformed
// Lấy tên nhân viên từ ComboBox
String tenNV = (String) cboNV.getSelectedItem();
if (tenNV == null || tenNV.isEmpty()) {
    
    return;
}

// Tìm nhân viên theo tên
NhanVien nv = nvDAO.findByTenNV(tenNV);
if (nv == null) {
    JOptionPane.showMessageDialog(this, "Không tìm thấy nhân viên!");
    return;
}

// Lấy mã nhân viên từ đối tượng NhanVien
int maNV = nv.getMaNV();

        // TODO add your handling code here:
    }//GEN-LAST:event_cboNVActionPerformed

    private void cbbPhieuGGActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbbPhieuGGActionPerformed


        if (!isLoading) { // Chỉ xử lý nếu không đang load dữ liệu
            capNhatTongTamTinh();  // Nếu cần
            apDungPhieuGiamGia();  // Đã được viết ở trên
        }
    


 
    }//GEN-LAST:event_cbbPhieuGGActionPerformed

    private void txtGiamGiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGiamGiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGiamGiaActionPerformed

    private void txtTongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTongActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTongActionPerformed

    private void btnhuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhuyActionPerformed
int confirm = JOptionPane.showConfirmDialog(this, 
        "Bạn có chắc chắn muốn huỷ hoá đơn?", 
        "Xác nhận huỷ", 
        JOptionPane.YES_NO_OPTION);

    if (confirm == JOptionPane.YES_OPTION) {
        int selectedRow = tblHoaDon.getSelectedRow();

        if (selectedRow >= 0) {
            DefaultTableModel model = (DefaultTableModel) tblHoaDon.getModel();

            // Lấy mã hoá đơn từ cột 0 (MaHD)
            int maHD = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());

            // Lấy trạng thái từ cột 5 (TrangThai)
            String trangThai = model.getValueAt(selectedRow, 5).toString();

            // Kiểm tra trạng thái
            if ("Đã hủy".equalsIgnoreCase(trangThai)) {
                JOptionPane.showMessageDialog(this, "Hóa đơn này đã bị hủy trước đó!");
                return;
            }
            if ("Đã thanh toán".equalsIgnoreCase(trangThai)) {
                JOptionPane.showMessageDialog(this, "Hóa đơn đã thanh toán, không thể hủy!");
                return;
            }

            // 1. Cập nhật trạng thái "Đã hủy" trong database
            hoaDonDao.updateTrangThaiHoaDon(maHD, "Đã hủy");

            // 2. Xóa hóa đơn đó ra khỏi bảng "bán hàng" (tblHoaDon hiện tại)
            model.removeRow(selectedRow);

            // 3. Load lại bảng "Danh Sách Hóa Đơn" để thấy hóa đơn đã hủy
            HoaDon_Panel h = new HoaDon_Panel();
            h.loadtble(lsHoaDon);

            // 4. Xóa dữ liệu trong form
            txtMaHD.setText("");
            txtMaKH.setText("");
            txtEmail.setText("");
            txtDiaChi.setText("");
            txtSDT.setText("");

            JOptionPane.showMessageDialog(this, "Đã hủy hóa đơn và lưu vào danh sách hóa đơn.");
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hoá đơn trong bảng để huỷ.");
        }
    }
    }//GEN-LAST:event_btnhuyActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChonKH;
    private javax.swing.JButton btnTaoHoaDon;
    private javax.swing.JButton btnhuy;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JComboBox<String> cbbPhieuGG;
    private javax.swing.JComboBox<String> cboNV;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JRadioButton rdoNam;
    private javax.swing.JRadioButton rdoNu;
    private javax.swing.JTable tblBanHangSP;
    private javax.swing.JTable tblGioHang;
    private javax.swing.JTable tblHoaDon;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtGiamGia;
    private javax.swing.JTextField txtMaHD;
    private javax.swing.JTextField txtMaKH;
    private javax.swing.JTextField txtMucGiamToiDa;
    private javax.swing.JTextField txtNgayTao;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtTientamTinh;
    private javax.swing.JTextField txtTong;
    // End of variables declaration//GEN-END:variables
}
