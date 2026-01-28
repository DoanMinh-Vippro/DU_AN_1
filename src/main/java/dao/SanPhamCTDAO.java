package dao;

import entity.SanPhamCT;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class SanPhamCTDAO {

    // Lấy tất cả
    private final String getAll = """
        SELECT 
            spct.MaSPCT,
            spct.MaSP,
            spct.MaKT,
            spct.MaMAUSAC,
            spct.ChieuDaiTayCam,
            spct.ChieuDaiDayDeo,
            spct.TongChieuDai,
            spct.ChatLieu,
            spct.TrongLuong,
            spct.DonGia,
            spct.SoLuong,
            spct.TrangThai
        FROM SANPHAM_CT spct
    """;

    // Insert
    private final String insert = """
        INSERT INTO [dbo].[SANPHAM_CT]
            ([MaSPCT],[MaSP], [MaKT], [MaMAUSAC],
             [ChieuDaiTayCam], [ChieuDaiDayDeo], [TongChieuDai],
             [ChatLieu], [TrongLuong], [DonGia], [SoLuong], [TrangThai])
        VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
    """;

    // Update
    private final String update = """
        UPDATE [dbo].[SANPHAM_CT]
        SET
            [MaSP] = ?,
            [MaKT] = ?,
            [MaMAUSAC] = ?,
            [ChieuDaiTayCam] = ?,
            [ChieuDaiDayDeo] = ?,
            [TongChieuDai] = ?,
            [ChatLieu] = ?,
            [TrongLuong] = ?,
            [DonGia] = ?,
            [SoLuong] = ?,
            [TrangThai] = ?
        WHERE [MaSPCT] = ?
    """;

    // Delete
    private final String delete = """
        DELETE FROM [dbo].[SANPHAM_CT]
        WHERE MaSPCT = ?
    """;

    // Search theo tên sản phẩm (JOIN để lọc)
    private final String searchByTenSP = """
        SELECT 
            spct.MaSPCT,
            spct.MaSP,
            spct.MaKT,
            spct.MaMAUSAC,
            spct.ChieuDaiTayCam,
            spct.ChieuDaiDayDeo,
            spct.TongChieuDai,
            spct.ChatLieu,
            spct.TrongLuong,
            spct.DonGia,
            spct.SoLuong,
            spct.TrangThai
        FROM SANPHAM_CT spct
        JOIN SANPHAM sp ON spct.MaSP = sp.MaSP
        WHERE sp.TenSP LIKE ?
    """;

    // Search theo màu sắc
    private final String searchByMauSac = """
        SELECT 
            spct.MaSPCT,
            spct.MaSP,
            spct.MaKT,
            spct.MaMAUSAC,
            spct.ChieuDaiTayCam,
            spct.ChieuDaiDayDeo,
            spct.TongChieuDai,
            spct.ChatLieu,
            spct.TrongLuong,
            spct.DonGia,
            spct.SoLuong,
            spct.TrangThai
        FROM SANPHAM_CT spct
        JOIN MAUSAC ms ON spct.MaMAUSAC = ms.MaMAUSAC
        WHERE ms.TenMau = ?
    """;
    public boolean existsByMaSP(String maSP) {
    String sql = "SELECT COUNT(*) FROM SANPHAM_CT WHERE MaSP = ?";
    Object o = XQuery.getSingleValue(sql, maSP); // giả sử XQuery trả về Object
    if (o == null) return false;
    if (o instanceof Number) {
        return ((Number) o).intValue() > 0;
    }
    try {
        return Integer.parseInt(o.toString()) > 0;
    } catch (NumberFormatException ex) {
        ex.printStackTrace();
        return false;
    }
}

    // ========================= Các hàm DAO =========================

    public List<SanPhamCT> getAll() {
        return XQuery.getBeanList(SanPhamCT.class, getAll);
    }

    public List<SanPhamCT> searchByTenSP(String tenSP) {
        return XQuery.getBeanList(SanPhamCT.class, searchByTenSP, "%" + tenSP + "%");
    }

    public List<SanPhamCT> searchByMauSac(String tenMau) {
        return XQuery.getBeanList(SanPhamCT.class, searchByMauSac, tenMau);
    }

    public SanPhamCT insert(SanPhamCT c) {
        Object[] values = {
            c.getMaSPCT(),
            c.getMaSP(),
            c.getMaKT(),
            c.getMaMAUSAC(),
            c.getChieuDaiTayCam(),
            c.getChieuDaiDayDeo(),
            c.getTongChieuDai(),
            c.getChatLieu(),
            c.getTrongLuong(),
            c.getDonGia(),
            c.getSoLuong(),
            c.isTrangThai()
        };
        XJdbc.executeUpdate(insert, values);
        return c;
    }

    public SanPhamCT update(SanPhamCT c) {
        Object[] values = {
            c.getMaSP(),
            c.getMaKT(),
            c.getMaMAUSAC(),
            c.getChieuDaiTayCam(),
            c.getChieuDaiDayDeo(),
            c.getTongChieuDai(),
            c.getChatLieu(),
            c.getTrongLuong(),
            c.getDonGia(),
            c.getSoLuong(),
            c.isTrangThai(),
            c.getMaSPCT()
        };
        XJdbc.executeUpdate(update, values);
        return c;
    }

    public SanPhamCT delete(SanPhamCT c) {
        Object[] values = { c.getMaSPCT() };
        XJdbc.executeUpdate(delete, values);
        return c;
    }
    public boolean existsDuplicate(SanPhamCT spct) {
    String sql = """
        SELECT COUNT(*) 
        FROM SANPHAM_CT 
        WHERE MaSP = ? 
          AND (MaKT = ? OR (MaKT IS NULL AND ? IS NULL))
          AND MaMAUSAC = ? 
          AND (ChatLieu = ? OR (ChatLieu IS NULL AND ? IS NULL))
          AND (ChieuDaiTayCam = ? OR (ChieuDaiTayCam IS NULL AND ? IS NULL))
          AND (ChieuDaiDayDeo = ? OR (ChieuDaiDayDeo IS NULL AND ? IS NULL))
          AND (TongChieuDai = ? OR (TongChieuDai IS NULL AND ? IS NULL))
          AND (TrongLuong = ? OR (TrongLuong IS NULL AND ? IS NULL))
    """;
    Object o = XQuery.getSingleValue(sql,
        spct.getMaSP(),
        spct.getMaKT(), spct.getMaKT(),
        spct.getMaMAUSAC(),
        spct.getChatLieu(), spct.getChatLieu(),
        spct.getChieuDaiTayCam(), spct.getChieuDaiTayCam(),
        spct.getChieuDaiDayDeo(), spct.getChieuDaiDayDeo(),
        spct.getTongChieuDai(), spct.getTongChieuDai(),
        spct.getTrongLuong(), spct.getTrongLuong()
    );
    if (o == null) return false;
    return Integer.parseInt(o.toString()) > 0;
}

        // Lấy danh sách sản phẩm chi tiết theo mã sản phẩm
    public List<SanPhamCT> getByMaSP(String maSP) {
        String sql = """
            SELECT 
                spct.MaSPCT,
                spct.MaSP,
                spct.MaKT,
                spct.MaMAUSAC,
                spct.ChieuDaiTayCam,
                spct.ChieuDaiDayDeo,
                spct.TongChieuDai,
                spct.ChatLieu,
                spct.TrongLuong,
                spct.DonGia,
                spct.SoLuong,
                spct.TrangThai
            FROM SANPHAM_CT spct
            WHERE spct.MaSP = ?
        """;
        return XQuery.getBeanList(SanPhamCT.class, sql, maSP);
    }
    // Lấy sản phẩm chi tiết theo mã SPCT
public SanPhamCT findByID(String maSPCT) {
    String sql = """
        SELECT 
            spct.MaSPCT,
            spct.MaSP,
            spct.MaKT,
            spct.MaMAUSAC,
            spct.ChieuDaiTayCam,
            spct.ChieuDaiDayDeo,
            spct.TongChieuDai,
            spct.ChatLieu,
            spct.TrongLuong,
            spct.DonGia,
            spct.SoLuong,
            spct.TrangThai
        FROM SANPHAM_CT spct
        WHERE spct.MaSPCT = ?
    """;
    return XQuery.getSingleBean(SanPhamCT.class, sql, maSPCT);
}

    // Cập nhật số lượng tồn kho theo mã SPCT
    public void updateSoLuong(String maSPCT, int soLuongMoi) {
        String sql = "UPDATE SANPHAM_CT SET SoLuong = ? WHERE MaSPCT = ?";
        XJdbc.executeUpdate(sql, soLuongMoi, maSPCT);
    }

}
