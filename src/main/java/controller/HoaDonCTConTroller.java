package controller;

import dao.HoaDonCTDao;
import entity.HoaDonCT;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class HoaDonCTConTroller {

    private JTable tblHoaDonCT;
    private HoaDonCTDao dao = new HoaDonCTDao();

    public HoaDonCTConTroller(JTable tblHoaDonCT) {
        this.tblHoaDonCT = tblHoaDonCT;
    }

    // Dùng chung để load dữ liệu vào bảng
    private void loadToTable(List<HoaDonCT> list) {
        DefaultTableModel model = (DefaultTableModel) tblHoaDonCT.getModel();
        model.setRowCount(0);
        for (HoaDonCT ct : list) {
            model.addRow(new Object[]{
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

    // Load tất cả chi tiết hóa đơn
    public void loadTableAll() {
        loadToTable(dao.getAll());
    }

    // Load theo mã hóa đơn
    public void loadTableByMaHD(int maHD) {
    List<HoaDonCT> list = dao.selectByMaHD(maHD); // lọc theo mã hóa đơn
    DefaultTableModel model = (DefaultTableModel) tblHoaDonCT.getModel();
    model.setRowCount(0);
    for (HoaDonCT ct : list) {
        model.addRow(new Object[]{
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


    // Load theo từ khóa tìm kiếm (nếu bạn cần)
    public void loadTableByKeyword(String keyword) {
        loadToTable(dao.search(keyword));
    }
public void loadTableByList(List<HoaDonCT> lsCT) {
    DefaultTableModel modelCT = (DefaultTableModel) tblHoaDonCT.getModel(); // ✅ sửa từ 'table' -> 'tblHoaDonCT'
    modelCT.setRowCount(0);
    
    for (HoaDonCT ct : lsCT) {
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
