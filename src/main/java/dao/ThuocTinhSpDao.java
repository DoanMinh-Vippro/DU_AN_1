package dao;

import entity.ThuocTinhSanPham;
import util.XJdbc;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ThuocTinhSpDao {

    private final String SELECT_ALL_SQL = "SELECT spct.MaSPCT, spct.MaSP, spct.MaKT, spct.MaMAUSAC, spct.ChatLieu, " +
            "spct.ChieuDaiTayCam, spct.ChieuDaiDayDeo, spct.TongChieuDai, spct.TrongLuong, " +
            "ms.TenMau, kt.MaKT AS TenKichThuoc " +
            "FROM SANPHAM_CT spct " +
            "LEFT JOIN MAUSAC ms ON spct.MaMAUSAC = ms.MaMAUSAC " +
            "LEFT JOIN KICHTHUOC kt ON spct.MaKT = kt.MaKT";

    private final String SELECT_BY_ID_SQL = SELECT_ALL_SQL + " WHERE spct.MaSPCT = ?";

    private final String INSERT_SQL = "INSERT INTO SANPHAM_CT (MaSP, MaKT, MaMAUSAC, ChieuDaiTayCam, ChieuDaiDayDeo, TongChieuDai, ChatLieu, TrongLuong, DonGia, SoLuong, TrangThai) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 1)";  // DonGia=0, SoLuong=0, TrangThai=1 mặc định

    private final String UPDATE_SQL = "UPDATE SANPHAM_CT SET MaSP=?, MaKT=?, MaMAUSAC=?, ChieuDaiTayCam=?, ChieuDaiDayDeo=?, TongChieuDai=?, ChatLieu=?, TrongLuong=? WHERE MaSPCT=?";

    private final String DELETE_SQL = "DELETE FROM SANPHAM_CT WHERE MaSPCT=?";

    // Lấy toàn bộ danh sách
    public List<ThuocTinhSanPham> getAll() {
        List<ThuocTinhSanPham> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.executeQuery(SELECT_ALL_SQL);
            while (rs.next()) {
                list.add(readFromResultSet(rs));
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy danh sách ThuocTinhSanPham: " + e.getMessage(), e);
        }
    }

    // Tìm theo ID (MaSPCT)
    public ThuocTinhSanPham findById(int maSPCT) {
        try {
            ResultSet rs = XJdbc.executeQuery(SELECT_BY_ID_SQL, maSPCT);
            if (rs.next()) {
                ThuocTinhSanPham tt = readFromResultSet(rs);
                rs.getStatement().getConnection().close();
                return tt;
            }
            rs.getStatement().getConnection().close();
            return null;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi tìm ThuocTinhSanPham theo ID: " + e.getMessage(), e);
        }
    }

    // Thêm mới, trả về true nếu thành công
    public boolean insert(ThuocTinhSanPham tt) {
        try {
            XJdbc.executeUpdate(INSERT_SQL,
                    tt.getMaSP(),
                    tt.getMaKT(),
                    tt.getMaMauSac(),
                    tt.getChieuDaiTayCam(),
                    tt.getChieuDaiDayDeo(),
                    tt.getTongChieuDai(),
                    tt.getChatLieu(),
                    tt.getTrongLuong()
            );
            return true;
        } catch (Exception e) {
            System.err.println("Lỗi thêm mới ThuocTinhSanPham: " + e.getMessage());
            return false;
        }
    }

    // Cập nhật, trả về true nếu thành công
    public boolean update(ThuocTinhSanPham tt) {
        try {
            XJdbc.executeUpdate(UPDATE_SQL,
                    tt.getMaSP(),
                    tt.getMaKT(),
                    tt.getMaMauSac(),
                    tt.getChieuDaiTayCam(),
                    tt.getChieuDaiDayDeo(),
                    tt.getTongChieuDai(),
                    tt.getChatLieu(),
                    tt.getTrongLuong(),
                    tt.getMaSPCT()
            );
            return true;
        } catch (Exception e) {
            System.err.println("Lỗi cập nhật ThuocTinhSanPham: " + e.getMessage());
            return false;
        }
    }

    // Xóa, trả về true nếu thành công
    public boolean delete(int maSPCT) {
        try {
            XJdbc.executeUpdate(DELETE_SQL, maSPCT);
            return true;
        } catch (Exception e) {
            System.err.println("Lỗi xóa ThuocTinhSanPham: " + e.getMessage());
            return false;
        }
    }

    // Hàm đọc dữ liệu từ ResultSet vào entity
    private ThuocTinhSanPham readFromResultSet(ResultSet rs) throws Exception {
        ThuocTinhSanPham tt = new ThuocTinhSanPham();
        tt.setMaSPCT(rs.getInt("MaSPCT"));
        tt.setMaSP(rs.getInt("MaSP"));
        tt.setMaKT(rs.getString("MaKT"));
        tt.setMaMauSac(rs.getInt("MaMAUSAC"));
        tt.setChatLieu(rs.getString("ChatLieu"));
        tt.setChieuDaiTayCam(rs.getInt("ChieuDaiTayCam"));
        tt.setChieuDaiDayDeo(rs.getInt("ChieuDaiDayDeo"));
        tt.setTongChieuDai(rs.getInt("TongChieuDai"));
        tt.setTrongLuong(rs.getFloat("TrongLuong"));
        tt.setTenMau(rs.getString("TenMau"));
        tt.setTenKichThuoc(rs.getString("TenKichThuoc"));
        return tt;
    }

    // Lấy danh sách màu sắc (distinct TenMau)
    public List<String> getDistinctMauSac() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT ms.TenMau FROM SANPHAM_CT spct " +
                "LEFT JOIN MAUSAC ms ON spct.MaMAUSAC = ms.MaMAUSAC " +
                "WHERE ms.TenMau IS NOT NULL";
        try {
            ResultSet rs = XJdbc.executeQuery(sql);
            while (rs.next()) {
                list.add(rs.getString("TenMau"));
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy danh sách màu sắc: " + e.getMessage(), e);
        }
    }

    // Lấy danh sách kích thước (distinct MaKT)
    public List<String> getDistinctKichThuoc() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT MaKT FROM SANPHAM_CT WHERE MaKT IS NOT NULL";
        try {
            ResultSet rs = XJdbc.executeQuery(sql);
            while (rs.next()) {
                list.add(rs.getString("MaKT"));
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy danh sách kích thước: " + e.getMessage(), e);
        }
    }

    // Lấy danh sách chất liệu (distinct ChatLieu)
    public List<String> getDistinctChatLieu() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT ChatLieu FROM SANPHAM_CT WHERE ChatLieu IS NOT NULL";
        try {
            ResultSet rs = XJdbc.executeQuery(sql);
            while (rs.next()) {
                list.add(rs.getString("ChatLieu"));
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi lấy danh sách chất liệu: " + e.getMessage(), e);
        }
    }

    // Tìm kiếm thuộc tính sản phẩm theo màu, chất liệu, kích thước (có thể truyền null hoặc rỗng)
    public List<ThuocTinhSanPham> searchByProperties(String tenMau, String chatLieu, String kichThuoc) {
        List<ThuocTinhSanPham> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_ALL_SQL);
        List<Object> params = new ArrayList<>();

        boolean whereAdded = false;

        if (tenMau != null && !tenMau.isEmpty()) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("ms.TenMau = ?");
            params.add(tenMau);
            whereAdded = true;
        }
        if (chatLieu != null && !chatLieu.isEmpty()) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("spct.ChatLieu = ?");
            params.add(chatLieu);
            whereAdded = true;
        }
        if (kichThuoc != null && !kichThuoc.isEmpty()) {
            sql.append(whereAdded ? " AND " : " WHERE ");
            sql.append("spct.MaKT = ?");
            params.add(kichThuoc);
            whereAdded = true;
        }

        try {
            ResultSet rs = XJdbc.executeQuery(sql.toString(), params.toArray());
            while (rs.next()) {
                list.add(readFromResultSet(rs));
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi tìm kiếm ThuocTinhSanPham theo điều kiện: " + e.getMessage(), e);
        }
    }

}
