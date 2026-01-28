package controller;

import dao.ThongKeDAO;
import entity.ThongKeDoanhThu;
import entity.ThongKeSanPhamBanChay;
import entity.ThongKeTheoNhanVien;
import entity.ThongKeDoanhThuNam;
import java.sql.Date;
import java.util.List;

public class ThongKeController {
    private final ThongKeDAO dao = new ThongKeDAO();

    public List<ThongKeDoanhThu> getDoanhThuTheoNgay(Date tuNgay, Date denNgay) {
    return dao.getDoanhThuTheoNgay(tuNgay, denNgay);
}

    public List<ThongKeSanPhamBanChay> getTop10SanPhamBanChay() {
        return dao.getTop10SanPhamBanChay();
    }

    public List<ThongKeTheoNhanVien> getThongKeNhanVien() {
        return dao.getThongKeNhanVien();
    }

    public ThongKeDoanhThuNam getTongDoanhThuTheoNam(int nam) {
        return dao.getTongDoanhThuTheoNam(nam);
    }
}

