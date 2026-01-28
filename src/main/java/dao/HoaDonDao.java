package dao;

import entity.GioHangChiTiet;
import entity.HoaDon;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class HoaDonDao {

    // SQL Queries
    private final String SELECT_ALL = """
        SELECT MaHD AS maHD, MaNV AS maNV, MaKH AS maKH, MaPhieu AS maPhieu,
               NgayTao AS ngayTao, TongTienTamTinh AS tongTienTamTinh,
               TongTienGiam AS tongTienGiam, TongTien AS tongTien,
               TrangThaiHoaDon AS trangThaiHoaDon
        FROM HOADON
    """;

    private final String INSERT = """
        INSERT INTO HOADON (MaNV, MaKH, MaPhieu, NgayTao,
                            TongTienTamTinh, TongTienGiam,
                            TongTien, TrangThaiHoaDon)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    """;

    private final String UPDATE = """
        UPDATE HOADON
        SET MaNV = ?, MaKH = ?, MaPhieu = ?, NgayTao = ?,
            TongTienTamTinh = ?, TongTienGiam = ?,
            TongTien = ?, TrangThaiHoaDon = ?
        WHERE MaHD = ?
    """;

    private final String DELETE = "DELETE FROM HOADON WHERE MaHD = ?";

    private final String FIND_BY_KEYWORD = """
        SELECT MaHD AS maHD, MaNV AS maNV, MaKH AS maKH, MaPhieu AS maPhieu,
               NgayTao AS ngayTao, TongTienTamTinh AS tongTienTamTinh,
               TongTienGiam AS tongTienGiam, TongTien AS tongTien,
               TrangThaiHoaDon AS trangThaiHoaDon
        FROM HOADON
        WHERE MaNV LIKE ? OR MaKH LIKE ? OR MaPhieu LIKE ?
    """;

    private final String FIND_BY_MAHD = """
        SELECT MaHD AS maHD, MaNV AS maNV, MaKH AS maKH, MaPhieu AS maPhieu,
               NgayTao AS ngayTao, TongTienTamTinh AS tongTienTamTinh,
               TongTienGiam AS tongTienGiam, TongTien AS tongTien,
               TrangThaiHoaDon AS trangThaiHoaDon
        FROM HOADON
        WHERE MaHD = ?
    """;

    // Get All Hóa Đơn
    public List<HoaDon> getAll() {
        return XQuery.getBeanList(HoaDon.class, SELECT_ALL);
    }

    // Insert Hóa Đơn
    public HoaDon insert(HoaDon h) {
        Object[] values = {
            h.getMaNV(),
            h.getMaKH(),
            h.getMaPhieu(),
            h.getNgayTao(),
            h.getTongTienTamTinh(),
            h.getTongTienGiam(),
            h.getTongTien(),
            h.getTrangThaiHoaDon()
        };
        XJdbc.executeUpdate(INSERT, values);
        return h;
    }

    // Update Hóa Đơn
    public HoaDon update(HoaDon h) {
        Object[] values = {
            h.getMaNV(),
            h.getMaKH(),
            h.getMaPhieu(),
            h.getNgayTao(),
            h.getTongTienTamTinh(),
            h.getTongTienGiam(),
            h.getTongTien(),
            h.getTrangThaiHoaDon(),
            h.getMaHD()
        };
        XJdbc.executeUpdate(UPDATE, values);
        return h;
    }

    // Delete by Object
    public HoaDon delete(HoaDon h) {
        return delete(h.getMaHD()) > 0 ? h : null;
    }

    // Delete by ID
    public int delete(int maHD) {
        return XJdbc.executeUpdate(DELETE, maHD);
    }

    // Tìm kiếm theo Keyword
    public List<HoaDon> findByKeyword(String keyword) {
        String kw = "%" + keyword + "%";
        return XQuery.getBeanList(HoaDon.class, FIND_BY_KEYWORD, kw, kw, kw);
    }

    // Tìm hóa đơn theo MaHD (Find 1)
    public HoaDon findByMaHD(int maHD) {
        List<HoaDon> list = XQuery.getBeanList(HoaDon.class, FIND_BY_MAHD, maHD);
        return list.isEmpty() ? null : list.get(0);
    }

    // Tìm kiếm (Search) theo MaHD (Trả về List)
    public List<HoaDon> search(int maHD) {
        return XQuery.getBeanList(HoaDon.class, FIND_BY_MAHD, maHD);
    }
    
//    private Connection conn = null;
//    
//    public HoaDonDao(){
//        conn = XJdbc.openConnection();
//    }
//    public int taoHoaDon(HoaDon hoaDon) {
//    int result = 0;
//    String sql = """
//                 INSERT INTO [dbo].[HOADON]
//                            ([MaKH]
//                            ,[TongTien]
//                            ,[TrangThaiHoaDon]
//                            ,[NgayTao])
//                      VALUES
//                            (?,?,?,?)
//                 """;
//    try (PreparedStatement ps = conn.prepareStatement(sql)) {
//        ps.setObject(1, hoaDon.getMaKH());
//        ps.setObject(2, hoaDon.getTongTien());
//        ps.setObject(3, hoaDon.getTrangThaiHoaDon());
//        ps.setObject(4, hoaDon.getNgayTao());
//        result = ps.executeUpdate();
//    } catch (SQLException e) {
//        e.printStackTrace(); 
//    }
//    return result;
//}
     private final String INSERT_SQL = """
        INSERT INTO HOADON (MaNV, MaKH, MaPhieu, NgayTao, TongTienTamTinh, TongTienGiam, TongTien, TrangThaiHoaDon)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    """;

    // Phương thức thêm hóa đơn vào cơ sở dữ liệu
    public void add(HoaDon hoaDon) {
        try (Connection conn = XJdbc.openConnection(); // Mở kết nối
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)) {

            // Gán các giá trị vào câu lệnh SQL
            stmt.setInt(1, hoaDon.getMaNV());  // Mã nhân viên
            stmt.setInt(2, hoaDon.getMaKH());  // Mã khách hàng
            stmt.setInt(3, hoaDon.getMaPhieu());  // Mã phiếu (có thể là null hoặc 0 nếu không có)
            stmt.setDate(4, Date.valueOf(hoaDon.getNgayTao()));  // Ngày tạo (LocalDate -> Date)
            stmt.setBigDecimal(5, hoaDon.getTongTienTamTinh());  // Tổng tiền tạm tính
            stmt.setBigDecimal(6, hoaDon.getTongTienGiam());  // Tổng tiền giảm
            stmt.setBigDecimal(7, hoaDon.getTongTien());  // Tổng tiền
            stmt.setString(8, hoaDon.getTrangThaiHoaDon());  // Trạng thái hóa đơn

            // Thực thi câu lệnh SQL
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi thêm hóa đơn vào cơ sở dữ liệu", e);
        }
    }
    public int getLatestHoaDon() {
    String sql = "SELECT MAX(MaHD) AS MaHD FROM HOADON";
    try (Connection conn = XJdbc.openConnection();  // Mở kết nối
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getInt("MaHD");  // Lấy giá trị MaHD mới nhất
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;  // Nếu không có hóa đơn nào, trả về 0
}
public void updateTrangThaiHoaDon(int maHD, String trangThai) {
    String sql = "UPDATE HOADON SET TrangThaiHoaDon = ? WHERE MaHD = ?";
    XJdbc.executeUpdate(sql, trangThai, maHD);
}
public int countHoaDonChuaThanhToan() {
    String sql = "SELECT COUNT(*) FROM HoaDon WHERE TrangThaiHoaDon = N'Chưa thanh toán'";
    try (
        Connection con = XJdbc.openConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()
    ) {
        if (rs.next()) {
            return rs.getInt(1);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return 0;
}

public void deleteHoaDon(int maHD) {
    String deleteCTHD = "DELETE FROM HOADON_CT WHERE MaHD = ?";
    String deleteHD = "DELETE FROM HOADON WHERE MaHD = ?";
    
    try (
        Connection con = XJdbc.openConnection();
        PreparedStatement psCT = con.prepareStatement(deleteCTHD);
        PreparedStatement psHD = con.prepareStatement(deleteHD);
    ) {
        // Xóa chi tiết hóa đơn trước
        psCT.setInt(1, maHD);
        psCT.executeUpdate();
        
        // Sau đó mới xóa hóa đơn
        psHD.setInt(1, maHD);
        psHD.executeUpdate();

    } catch (Exception e) {
        e.printStackTrace();
    }
}



}
