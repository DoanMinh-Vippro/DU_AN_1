/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import entity.NhanVien;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import util.XJdbc;
import util.XQuery;

/**
 *
 * @author ADMIN
 */
public class NhanVienDao {

    // Lấy danh sách nhân viên kèm tài khoản theo trạng thái
    public List<NhanVien> getWithAccountByStatus(boolean status) {
        String sql = """
        SELECT nv.MaNV, nv.TenNV, nv.ChucVu, nv.Sdt, nv.Email,
               tk.TenDangNhap, tk.MatKhau,
               nv.Gioitinh, nv.TrangThai
        FROM NHANVIEN nv
        LEFT JOIN TAIKHOAN tk ON nv.MaNV = tk.MaNV
        WHERE nv.TrangThai = ?
    """;
        return XQuery.getBeanList(NhanVien.class, sql, status);
    }

    // Lấy tất cả nhân viên
    public List<NhanVien> getAll() {
        String sql = """
            SELECT MaNV, TenNV, ChucVu, Sdt, Email, Gioitinh, TrangThai
            FROM NHANVIEN
        """;
        return XQuery.getBeanList(NhanVien.class, sql);
    }

    // Chức Vụ
    public List<String> getAllChucVu() {
        List<String> list = new ArrayList<>();
        try {
            String sql = "SELECT DISTINCT ChucVu FROM NHANVIEN";
            ResultSet rs = XJdbc.query(sql);
            while (rs.next()) {
                list.add(rs.getString("ChucVu"));
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Hàm kiểm tra username tồn tại (trùng với MaNV khác)
    public boolean isUsernameExists(String tenDangNhap, int maNV) {
        String sql = "SELECT COUNT(*) FROM TAIKHOAN WHERE TenDangNhap = ? AND MaNV <> ?";
        try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setInt(2, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0; // Có username trùng (với nhân viên khác)
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean insert(NhanVien nv, String tenDangNhap, String matKhau) {
        String insertNhanVien = """
        INSERT INTO NHANVIEN (TenNV, ChucVu, Sdt, Email, Gioitinh, TrangThai)
        VALUES (?, ?, ?, ?, ?, ?)
    """;
        String insertTaiKhoan = """
        INSERT INTO TAIKHOAN (TenDangNhap, MatKhau, MaNV)
        VALUES (?, ?, ?)
    """;
        try (Connection conn = XJdbc.openConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement psNV = conn.prepareStatement(insertNhanVien, PreparedStatement.RETURN_GENERATED_KEYS);
            psNV.setString(1, nv.getTenNV());
            psNV.setString(2, nv.getChucVu());
            psNV.setString(3, nv.getSdt());
            psNV.setString(4, nv.getEmail());
            psNV.setBoolean(5, nv.isGioiTinh());
            psNV.setBoolean(6, nv.isTrangThai());
            psNV.executeUpdate();

            ResultSet rs = psNV.getGeneratedKeys();
            int maNV = -1;
            if (rs.next()) {
                maNV = rs.getInt(1);
            }

            PreparedStatement psTK = conn.prepareStatement(insertTaiKhoan);
            psTK.setString(1, tenDangNhap);
            psTK.setString(2, matKhau);
            psTK.setInt(3, maNV);
            psTK.executeUpdate();

            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cập nhật nhân viên kèm tài khoản, đã có kiểm tra trùng username ở controller
    public boolean updateWithAccount(NhanVien nv) {
        String updateNhanVien = """
        UPDATE NHANVIEN
        SET TenNV=?, ChucVu=?, Sdt=?, Email=?, Gioitinh=?, TrangThai=?
        WHERE MaNV=?
        """;
        String updateTaiKhoan = """
        UPDATE TAIKHOAN
        SET TenDangNhap=?, MatKhau=?
        WHERE MaNV=?
        """;

        try (Connection conn = XJdbc.openConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement psNV = conn.prepareStatement(updateNhanVien);
            psNV.setString(1, nv.getTenNV());
            psNV.setString(2, nv.getChucVu());
            psNV.setString(3, nv.getSdt());
            psNV.setString(4, nv.getEmail());
            psNV.setBoolean(5, nv.isGioiTinh());
            psNV.setBoolean(6, nv.isTrangThai());
            psNV.setInt(7, nv.getMaNV());
            psNV.executeUpdate();

            PreparedStatement psTK = conn.prepareStatement(updateTaiKhoan);
            psTK.setString(1, nv.getTenDangNhap());
            psTK.setString(2, nv.getMatKhau());
            psTK.setInt(3, nv.getMaNV());
            psTK.executeUpdate();

            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

//    // Xóa nhân viên + tài khoản liên quan
//    public boolean delete(int maNV) {
//        String sql1 = "DELETE FROM TAIKHOAN WHERE MaNV = ?";
//        String sql2 = "DELETE FROM NHANVIEN WHERE MaNV = ?";
//        try (Connection conn = XJdbc.openConnection()) {
//            conn.setAutoCommit(false);
//
//            PreparedStatement ps1 = conn.prepareStatement(sql1);
//            ps1.setInt(1, maNV);
//            ps1.executeUpdate();
//
//            PreparedStatement ps2 = conn.prepareStatement(sql2);
//            ps2.setInt(1, maNV);
//            ps2.executeUpdate();
//
//            conn.commit();
//            return true;
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return false;
//    }
    // Cập nhật trạng thái nghỉ làm
    public boolean setNghiLam(int maNV) {
        String sql = "UPDATE NHANVIEN SET TrangThai = 0 WHERE MaNV = ?";
        try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maNV);
            return ps.executeUpdate() > 0; // trả về true nếu cập nhật thành công
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tìm kiếm nhân viên
    public List<NhanVien> search(String keyword) {
        String key = "%" + keyword + "%";
        String sql = """
            SELECT MaNV, TenNV, ChucVu, Sdt, Email, Gioitinh, TrangThai
            FROM NHANVIEN
            WHERE TenNV LIKE ? OR MaNV LIKE ? OR Sdt LIKE ? OR Email LIKE ?
        """;
        return XQuery.getBeanList(NhanVien.class, sql, key, key, key, key);
    }

    // Lấy nhân viên kèm thông tin tài khoản
    public NhanVien getWithAccount(int maNV) {
        String sql = """
            SELECT nv.MaNV, nv.TenNV, nv.ChucVu, nv.Sdt, nv.Email,
                   tk.TenDangNhap, tk.MatKhau,
                   nv.Gioitinh, nv.TrangThai
            FROM NHANVIEN nv
            LEFT JOIN TAIKHOAN tk ON nv.MaNV = tk.MaNV
            WHERE nv.MaNV = ?
        """;
        List<NhanVien> list = XQuery.getBeanList(NhanVien.class, sql, maNV);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<NhanVien> getWithAccount() {
        String sql = """
            SELECT nv.MaNV, nv.TenNV, nv.ChucVu, nv.Sdt, nv.Email, nv.Gioitinh, nv.TrangThai,
                   tk.TenDangNhap, tk.MatKhau
            FROM NHANVIEN nv
            LEFT JOIN TAIKHOAN tk ON nv.MaNV = tk.MaNV
        """;
        return XQuery.getBeanList(NhanVien.class, sql);
    }

    public List<NhanVien> searchWithAccount(String keyword) {
        String key = "%" + keyword + "%";
        String sql = """
            SELECT nv.MaNV, nv.TenNV, nv.ChucVu, nv.Sdt, nv.Email, nv.Gioitinh, nv.TrangThai,
                   tk.TenDangNhap, tk.MatKhau
            FROM NHANVIEN nv
            LEFT JOIN TAIKHOAN tk ON nv.MaNV = tk.MaNV
            WHERE nv.TenNV LIKE ? OR nv.Sdt LIKE ? OR nv.Email LIKE ? OR tk.TenDangNhap LIKE ?
        """;
        return XQuery.getBeanList(NhanVien.class, sql, key, key, key, key);
    }

    public NhanVien findByTenNV(String tenNV) {
        String sql = "SELECT * FROM NHANVIEN WHERE TenNV = ?";
        try (Connection conn = XJdbc.openConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tenNV);  // Gán tên nhân viên vào câu lệnh SQL

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                // Nếu tìm thấy nhân viên, trả về đối tượng NhanVien
                return new NhanVien(
                        rs.getInt("MaNV"),
                        rs.getString("TenNV"),
                        rs.getString("ChucVu"),
                        rs.getString("Sdt"),
                        rs.getString("Email"),
                        rs.getBoolean("Gioitinh"),
                        rs.getBoolean("TrangThai"),
                        null, // Không lấy tên đăng nhập từ bảng TAIKHOAN
                        null // Không lấy mật khẩu từ bảng TAIKHOAN
                );
            }
            return null;  // Nếu không tìm thấy nhân viên
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi tìm nhân viên theo tên", e);
        }
    }

// Đăng nhập - trả về Nhân Viên (có cả tài khoản)
    public NhanVien login(String tenDangNhap, String matKhau) {
        String sql = """
        SELECT nv.MaNV, nv.TenNV, nv.ChucVu, nv.Sdt, nv.Email,
               nv.Gioitinh, nv.TrangThai,
               tk.TenDangNhap, tk.MatKhau
        FROM NHANVIEN nv
        JOIN TAIKHOAN tk ON nv.MaNV = tk.MaNV
        WHERE tk.TenDangNhap = ? AND tk.MatKhau = ?
    """;
        try (Connection conn = XJdbc.openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new NhanVien(
                        rs.getInt("MaNV"),
                        rs.getString("TenNV"),
                        rs.getString("ChucVu"),
                        rs.getString("Sdt"),
                        rs.getString("Email"),
                        rs.getBoolean("Gioitinh"),
                        rs.getBoolean("TrangThai"),
                        rs.getString("TenDangNhap"),
                        rs.getString("MatKhau")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public NhanVien findById(int maNV) {
    String sql = "SELECT MaNV, TenNV, ChucVu, Sdt, Email, Gioitinh, TrangThai " +
                 "FROM NHANVIEN WHERE MaNV = ?";
    List<NhanVien> list = XQuery.getBeanList(NhanVien.class, sql, maNV);
    return list.isEmpty() ? null : list.get(0);
}

}
