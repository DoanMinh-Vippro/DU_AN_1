package dao;

import entity.KhachHang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class KhachHangDAO {

    private static final String GET_ALL = """
        SELECT MaKH, TenKH, Sdt, Email, DiaChi, GioiTinh
        FROM KHACHHANG
    """;

    private static final String FIND_BY_ID = """
        SELECT MaKH, TenKH, Sdt, Email, DiaChi, GioiTinh
        FROM KHACHHANG WHERE MaKH = ?
    """;

    private static final String INSERT_SQL = """
        INSERT INTO KHACHHANG (TenKH, Sdt, Email, DiaChi, GioiTinh)
        VALUES (?, ?, ?, ?, ?)
    """;

    private static final String UPDATE_SQL = """
        UPDATE KHACHHANG
        SET TenKH = ?, Sdt = ?, Email = ?, DiaChi = ?, GioiTinh = ?
        WHERE MaKH = ?
    """;

    private static final String DELETE_SQL = "DELETE FROM KHACHHANG WHERE MaKH = ?";

    private static final String SEARCH_SQL = """
        SELECT MaKH, TenKH, Sdt, Email, DiaChi, GioiTinh
        FROM KHACHHANG 
        WHERE TenKH LIKE ? OR Sdt LIKE ? OR Email LIKE ?
    """;

    // Kiểm tra tồn tại theo số điện thoại hoặc email
    public boolean existsByPhoneOrEmail(String sdt, String email) {
        String sql = "SELECT COUNT(*) FROM KHACHHANG WHERE Sdt = ? OR Email = ?";
        Number count = (Number) XQuery.getSingleValue(sql, sdt, email);
        return count != null && count.intValue() > 0;
    }

    public List<KhachHang> getAll() {
        return XQuery.getBeanList(KhachHang.class, GET_ALL);
    }

    public KhachHang findById(int id) {
        return XQuery.getSingleBean(KhachHang.class, FIND_BY_ID, id);
    }

    public void insert(KhachHang kh) {
        XJdbc.executeUpdate(INSERT_SQL,
                kh.getTenKH(), kh.getSdt(), kh.getEmail(),
                kh.getDiaChi(), kh.isGioiTinh());
    }

    public void update(KhachHang kh) {
        XJdbc.executeUpdate(UPDATE_SQL,
                kh.getTenKH(), kh.getSdt(), kh.getEmail(),
                kh.getDiaChi(), kh.isGioiTinh(),
                kh.getMaKH());
    }

    public void delete(int id) {
        XJdbc.executeUpdate(DELETE_SQL, id);
    }

    public List<KhachHang> search(String key) {
        String likeKey = "%" + key + "%";
        return XQuery.getBeanList(KhachHang.class, SEARCH_SQL, likeKey, likeKey, likeKey);
    }

    public KhachHang findByMaKH(int maKH) {
        KhachHang kh = null;
        String sql = "SELECT MaKH, TenKH, Sdt, Email, DiaChi, GioiTinh FROM KHACHHANG WHERE MaKH = ?";
        try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                kh = new KhachHang();
                kh.setMaKH(rs.getInt("MaKH"));
                kh.setTenKH(rs.getString("TenKH"));
                kh.setSdt(rs.getString("Sdt"));
                kh.setEmail(rs.getString("Email"));
                kh.setDiaChi(rs.getString("DiaChi"));
                kh.setGioiTinh(rs.getBoolean("GioiTinh"));
                // Lấy giới tính đúng cách
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return kh;
    }

    public boolean hasHoaDon(int maKH) {
    String sql = "SELECT COUNT(*) FROM HOADON WHERE MaKH = ?";
    try (ResultSet rs = XJdbc.query(sql, maKH)) {
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}
     public KhachHang findByIdKhachHang(int maKH) {
    String sql = "SELECT MaKH, TenKH, Sdt, Email, GioiTinh, DiaChi "
               + "FROM KHACHHANG WHERE MaKH = ?";
    List<KhachHang> list = XQuery.getBeanList(KhachHang.class, sql, maKH);
    return list.isEmpty() ? null : list.get(0);
}

}
