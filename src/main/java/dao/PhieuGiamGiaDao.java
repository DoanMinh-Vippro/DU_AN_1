package dao;

import entity.PhieuGiamGia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class PhieuGiamGiaDao {

    String getAll = """
        SELECT [MaPhieu], [LoaiGiamGia], [NgayTao], [NgayHetHan],
               [GiaTriGiam], [MucGiamToiDa], [DieuKien], [TrangThai]
        FROM PHIEUGIAMGIA
    """;

    String insert = """
        INSERT INTO PHIEUGIAMGIA ([LoaiGiamGia], [NgayTao], [NgayHetHan],
                                  [GiaTriGiam], [MucGiamToiDa], [DieuKien], [TrangThai])
        VALUES (?, ?, ?, ?, ?, ?, ?)
    """;

    String update = """
        UPDATE PHIEUGIAMGIA
        SET [LoaiGiamGia] = ?, [NgayTao] = ?, [NgayHetHan] = ?,
            [GiaTriGiam] = ?, [MucGiamToiDa] = ?, [DieuKien] = ?, [TrangThai] = ?
        WHERE [MaPhieu] = ?
    """;

    String delete = "DELETE FROM PHIEUGIAMGIA WHERE MaPhieu = ?";

    String findByKeyword = """
        SELECT [MaPhieu], [LoaiGiamGia], [NgayTao], [NgayHetHan],
               [GiaTriGiam], [MucGiamToiDa], [DieuKien], [TrangThai]
        FROM PHIEUGIAMGIA
        WHERE MaPhieu LIKE ? OR DieuKien LIKE ?
    """;

    String findById = """
        SELECT [MaPhieu], [LoaiGiamGia], [NgayTao], [NgayHetHan],
               [GiaTriGiam], [MucGiamToiDa], [DieuKien], [TrangThai]
        FROM PHIEUGIAMGIA
        WHERE MaPhieu = ?
    """;

    // Lấy tất cả
    public List<PhieuGiamGia> getAll() {
        return XQuery.getBeanList(PhieuGiamGia.class, getAll);
    }

    // Thêm mới
    public PhieuGiamGia insert(PhieuGiamGia p) {
        Object[] values = {
            p.getLoaiGiamGia(),
            p.getNgayTao(),
            p.getNgayHetHan(),
            p.getGiaTriGiam(),
            p.getMucGiamToiDa(),
            p.getDieuKien(),
            p.isTrangThai()
        };
        XJdbc.executeUpdate(insert, values);
        return p;
    }

    // Cập nhật
    public PhieuGiamGia update(PhieuGiamGia p) {
        Object[] values = {
            p.getLoaiGiamGia(),
            p.getNgayTao(),
            p.getNgayHetHan(),
            p.getGiaTriGiam(),
            p.getMucGiamToiDa(),
            p.getDieuKien(),
            p.isTrangThai(),
            p.getMaPhieu()
        };
        XJdbc.executeUpdate(update, values);
        return p;
    }

    // Xóa theo đối tượng
    public PhieuGiamGia delete(PhieuGiamGia p) {
        XJdbc.executeUpdate(delete, p.getMaPhieu());
        return p;
    }

    // Xóa theo mã
    public int delete(int maPhieu) {
        return XJdbc.executeUpdate(delete, maPhieu);
    }

    // Tìm kiếm theo từ khóa
    public List<PhieuGiamGia> findByKeyword(String keyword) {
        String kw = "%" + keyword + "%";
        return XQuery.getBeanList(PhieuGiamGia.class, findByKeyword, kw, kw);
    }

    // Tìm kiếm theo mã Phiếu
    public PhieuGiamGia findById(int maPhieu) {
        List<PhieuGiamGia> list = XQuery.getBeanList(PhieuGiamGia.class, findById, maPhieu);
        return list.isEmpty() ? null : list.get(0);
    }
    // Phương thức tìm phiếu giảm giá theo mã phiếu
     public static PhieuGiamGia findById1(int maPhieu) {
        String sql = "SELECT * FROM PHIEUGIAMGIA WHERE MaPhieu = ?";
        try (Connection conn = XJdbc.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPhieu); // Set mã phiếu vào câu lệnh SQL

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Chuyển kết quả từ ResultSet thành đối tượng PhieuGiamGia
                return new PhieuGiamGia(
                    rs.getInt("MaPhieu"),
                    rs.getString("LoaiGiamGia"),
                    rs.getDate("NgayTao").toLocalDate(),
                    rs.getDate("NgayHetHan").toLocalDate(),
                    rs.getFloat("GiaTriGiam"),
                    rs.getFloat("MucGiamToiDa"),
                    rs.getString("DieuKien"),
                    rs.getBoolean("TrangThai")
                );
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null; // Nếu không tìm thấy phiếu giảm giá
    }
     public static List<Integer> getAllMaPhieu() {
        List<Integer> maPhieuList = new ArrayList<>();
        String sql = "SELECT MaPhieu FROM PHIEUGIAMGIA";

        try (Connection conn = XJdbc.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                maPhieuList.add(rs.getInt("MaPhieu"));  // Thêm mã phiếu vào danh sách
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return maPhieuList;
    }
}
