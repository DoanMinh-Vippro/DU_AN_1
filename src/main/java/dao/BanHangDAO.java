package dao;

import entity.NhanVien;
import entity.SanPhamCT;
import entity.KhachHang;
import entity.HoaDon;
import entity.GioHangChiTiet;
import util.XQuery;
import util.XJdbc;
import java.util.List;

public class BanHangDAO {

    // ===== SQL =====
    String searchSQL = """
        SELECT MaSPCT, MaSP, MaKT, MaMAUSAC, ChieuDaiTayCam, ChieuDaiDayDeo,
               TongChieuDai, ChatLieu, TrongLuong, DonGia, SoLuong, TrangThai
        FROM SANPHAM_CT
        WHERE (? IS NULL OR MaSP IN (
            SELECT MaSP FROM SANPHAM WHERE TenSP LIKE '%' + ? + '%'
        ) OR MaMAUSAC IN (
            SELECT MaMAUSAC FROM MAUSAC WHERE TenMau LIKE '%' + ? + '%'
        ) OR MaKT LIKE '%' + ? + '%')
    """;

    private final String findByTenNV = """
        SELECT MaNV, TenNV, ChucVu, Sdt, Email, GioiTinh, TrangThai
        FROM NHANVIEN
        WHERE TenNV = ?
    """;

    String findByTenKH = """
        SELECT MaKH, TenKH, Sdt, Email, DiaChi, GioiTinh
        FROM KHACHHANG
        WHERE TenKH = ?
    """;

    String insertKhachHang = """
        INSERT INTO KHACHHANG (TenKH, Sdt, Email, DiaChi, GioiTinh)
        VALUES (?, ?, ?, ?, ?)
    """;

    String getLastKhachHang = """
        SELECT TOP 1 MaKH
        FROM KHACHHANG
        ORDER BY MaKH DESC
    """;

    String insertHoaDon = """
        INSERT INTO HOADON (MaNV, MaKH, NgayTao, TongTienTamTinh, TongTien, TrangThaiHoaDon)
        VALUES (?, ?, ?, ?, ?, ?)
    """;

    String getLastHoaDon = """
        SELECT TOP 1 MaHD
        FROM HOADON
        ORDER BY MaHD DESC
    """;

    String insertHoaDonCT = """
        INSERT INTO HOADON_CT (MaHD, MaSPCT, SoLuong, DonGia, TenSanPham, MaMAUSAC, KichThuoc)
        VALUES (?, ?, ?, ?, ?, ?, ?)
    """;

    // ===== Nhân viên =====
    public NhanVien findByTenNV(String tenNV) {
        return XQuery.getSingleBean(NhanVien.class, findByTenNV, tenNV);
    }

    // ===== Search sản phẩm =====
    public List<SanPhamCT> search(String keyword) {
        return XQuery.getBeanList(SanPhamCT.class, searchSQL,
                keyword, keyword, keyword, keyword);
    }

    // ===== Khách hàng =====
    public KhachHang findByTenKH(String tenKH) {
        return XQuery.getSingleBean(KhachHang.class, findByTenKH, tenKH);
    }

    public int saveKhachHang(KhachHang kh) {
        XJdbc.executeUpdate(insertKhachHang,
                kh.getTenKH(), kh.getSdt(), kh.getEmail(), kh.getDiaChi(), kh.isGioiTinh());
        return XQuery.getSingleBean(KhachHang.class, getLastKhachHang).getMaKH();
    }

    // ===== Hóa đơn =====
    public int saveHoaDon(HoaDon hd) {
        XJdbc.executeUpdate(insertHoaDon,
                hd.getMaNV(), hd.getMaKH(), hd.getNgayTao(),
                hd.getTongTienTamTinh(), hd.getTongTien(), hd.getTrangThaiHoaDon());
        return XQuery.getSingleBean(HoaDon.class, getLastHoaDon).getMaHD();
    }

    // ===== Hóa đơn chi tiết =====
    public void saveHoaDonCT(GioHangChiTiet ghct) {
        XJdbc.executeUpdate(insertHoaDonCT,
                ghct.getMaHD(),
                ghct.getMaSPCT(),
                ghct.getSoLuong(),
                ghct.getDonGia(),
                ghct.getTenSanPham(),
                ghct.getMaMAUSAC(),
                ghct.getKichThuoc());
    }
}
