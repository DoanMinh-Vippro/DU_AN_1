package dao;

import entity.GioHangChiTiet;
import entity.HoaDonCT;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class HoaDonCTDao {

    // --- SQL cơ sở ---
    private final String SELECT_BASE = """
        SELECT 
            hdct.MaHD,
            spct.MaSPCT,
            sp.TenSP,
            th.TenTH AS ThuongHieu,
            xx.TenXX AS XuatXu,
            kt.MaKT AS KichThuoc,
            ms.TenMau AS MauSac,
            spct.ChatLieu,
            spct.TrongLuong,
            hdct.SoLuong,
            hdct.DonGia,
            (hdct.SoLuong * hdct.DonGia) AS ThanhTien
        FROM HOADON_CT hdct
        JOIN SANPHAM_CT spct ON hdct.MaSPCT = spct.MaSPCT
        JOIN SANPHAM sp ON spct.MaSP = sp.MaSP
        JOIN THUONGHIEU th ON sp.MaTH = th.MaTH
        JOIN XUATXU xx ON sp.MaXX = xx.MaXX
        JOIN KICHTHUOC kt ON spct.MaKT = kt.MaKT
        JOIN MAUSAC ms ON spct.MaMAUSAC = ms.MaMAUSAC
    """;

    private final String SELECT_ALL = SELECT_BASE + " ORDER BY hdct.MaHD DESC";
    private final String SELECT_BY_MAHD = SELECT_BASE + " WHERE hdct.MaHD = ? ORDER BY hdct.MaHD DESC";
    private final String SEARCH_SQL = SELECT_BASE + """
        WHERE sp.TenSP LIKE ? OR th.TenTH LIKE ? OR xx.TenXX LIKE ?
        ORDER BY hdct.MaHD DESC
    """;

    // --- Lấy tất cả ---
    public List<HoaDonCT> getAll() {
        return XQuery.getBeanList(HoaDonCT.class, SELECT_ALL);
    }

    // --- Tìm kiếm ---
    public List<HoaDonCT> search(String keyword) {
        String kw = "%" + keyword + "%";
        return XQuery.getBeanList(HoaDonCT.class, SEARCH_SQL, kw, kw, kw);
    }

    // --- Lấy theo mã hóa đơn ---
    public List<HoaDonCT> selectByMaHD(int maHD) {
        return XQuery.getBeanList(HoaDonCT.class, SELECT_BY_MAHD, maHD);
    }

    // --- Lấy giỏ hàng chi tiết theo mã hóa đơn ---
    public List<GioHangChiTiet> getAllByMaHoaDon(int maHD) {
        List<GioHangChiTiet> list = new ArrayList<>();
        String sql = """
                 SELECT hdct.MaHD, spct.MaSPCT, sp.TenSP AS TenSP,
                        ms.TenMau AS MauSac, kt.MaKT AS KichThuoc,
                        hdct.Soluong, hdct.DonGia
                 FROM HOADON_CT hdct
                 JOIN SANPHAM_CT spct ON hdct.MaSPCT = spct.MaSPCT
                 JOIN SANPHAM sp ON spct.MaSP = sp.MaSP
                 JOIN MAUSAC ms ON spct.MaMAUSAC = ms.MaMAUSAC
                 JOIN KICHTHUOC kt ON spct.MaKT = kt.MaKT
                 WHERE hdct.MaHD = ?
                 """;
        try (Connection conn = XJdbc.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GioHangChiTiet ghct = new GioHangChiTiet();
                    ghct.setMaHD(rs.getInt("MaHD"));
                    ghct.setMaSPCT(rs.getString("MaSPCT")); // String
                    ghct.setTenSanPham(rs.getString("TenSP"));
                    ghct.setMaMAUSAC(rs.getString("MauSac"));
                    ghct.setKichThuoc(rs.getString("KichThuoc"));
                    ghct.setSoLuong(rs.getInt("Soluong"));
                    ghct.setDonGia(rs.getDouble("DonGia"));
                    list.add(ghct);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- Thêm chi tiết hóa đơn ---
    private final String INSERT_SQL = """
        INSERT INTO HOADON_CT (MaHD, MaSPCT, SoLuong, DonGia)
        VALUES (?, ?, ?, ?)
    """;

    public void add(HoaDonCT hoaDonCT) {
        try (Connection conn = XJdbc.openConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)) {
            stmt.setInt(1, hoaDonCT.getMaHD());
            stmt.setString(2, hoaDonCT.getMaSPCT()); // String
            stmt.setInt(3, hoaDonCT.getSoLuong());
            stmt.setBigDecimal(4, hoaDonCT.getDonGia());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi thêm chi tiết hóa đơn", e);
        }
    }
    public List<HoaDonCT> findByMaHD(int maHD) {
    List<HoaDonCT> list = new ArrayList<>();
    String sql = "SELECT * FROM HoaDonCT WHERE MaHD = ?";
    
    try (Connection conn = XJdbc.openConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setInt(1, maHD);
        ResultSet rs = ps.executeQuery();
        
        while (rs.next()) {
            HoaDonCT ct = new HoaDonCT();
            ct.setMaHD(rs.getInt("MaHD"));
            ct.setMaSPCT(rs.getString("MaSPCT"));
            ct.setTenSP(rs.getString("TenSP"));
            ct.setThuongHieu(rs.getString("ThuongHieu"));
            ct.setXuatXu(rs.getString("XuatXu"));
            ct.setKichThuoc(rs.getString("KichThuoc"));
            ct.setMauSac(rs.getString("MauSac"));
            ct.setChatLieu(rs.getString("ChatLieu"));
            ct.setTrongLuong(rs.getString("TrongLuong"));
            ct.setSoLuong(rs.getInt("SoLuong"));
            ct.setDonGia(rs.getBigDecimal("DonGia"));
            ct.setThanhTien(rs.getBigDecimal("ThanhTien"));
            
            list.add(ct);
        }
        rs.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    return list;
}

}
