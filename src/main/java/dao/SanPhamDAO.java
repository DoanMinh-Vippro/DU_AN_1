package dao;

import entity.SanPham;
import java.sql.ResultSet;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class SanPhamDAO {
    // SELECT
    private final String getAll = "SELECT MaSP, TenSP, MoTa, MaTH, MaXX FROM SANPHAM";
    private final String findByID = "SELECT MaSP, TenSP, MoTa, MaTH, MaXX FROM SANPHAM WHERE MaSP = ?";

    // INSERT (không truyền MaSP, giả sử DB tự sinh)
    private final String insert = """
    INSERT INTO [dbo].[SANPHAM]
        ([MaSP], [TenSP], [MoTa], [MaTH], [MaXX])
    VALUES (?, ?, ?, ?, ?)
""";

    // UPDATE
    private final String update = """
        UPDATE [dbo].[SANPHAM]
        SET [TenSP] = ?, [MoTa] = ?, [MaTH] = ?, [MaXX] = ?
        WHERE MaSP = ?
    """;

    // DELETE
    private final String delete = "DELETE FROM [dbo].[SANPHAM] WHERE MaSP = ?";

    // GET ID BY NAME
    private final String getIdByName = """
        SELECT [MaSP], [TenSP], [MoTa], [MaTH], [MaXX]
        FROM [dbo].[SANPHAM]
        WHERE TenSP = ?
    """;

    private final String searchByThuongHieu = """
        SELECT sp.MaSP, sp.TenSP, sp.MoTa, th.MaTH, xx.MaXX
        FROM SANPHAM sp
        JOIN THUONGHIEU th ON sp.MaTH = th.MaTH
        JOIN XUATXU xx ON sp.MaXX = xx.MaXX
        WHERE th.TenTH = ?
    """;

    private final String searchByXuatXu = """
        SELECT sp.MaSP, sp.TenSP, sp.MoTa, th.MaTH, xx.MaXX
        FROM SANPHAM sp
        JOIN THUONGHIEU th ON sp.MaTH = th.MaTH
        JOIN XUATXU xx ON sp.MaXX = xx.MaXX
        WHERE xx.TenXX = ?
    """;

    public List<SanPham> searchByXuatXu(String tenXX) {
        return XQuery.getBeanList(SanPham.class, searchByXuatXu, tenXX);
    }

    public List<SanPham> searchByThuongHieu(String tenTH) {
        return XQuery.getBeanList(SanPham.class, searchByThuongHieu, tenTH);
    }

    public SanPham getIdByName(String tenSP) {
        return XQuery.getSingleBean(SanPham.class, getIdByName, tenSP);
    }

    public List<SanPham> getAll() {
        return XQuery.getBeanList(SanPham.class, getAll);
    }

    public SanPham findByID(String maSP) {
        return XQuery.getSingleBean(SanPham.class, findByID, maSP);
    }

    public SanPham insert(SanPham sp) {
        Object[] values = {
            sp.getMaSP(),
            sp.getTenSP(),
            sp.getMoTa(),
            sp.getMaTH(),
            sp.getMaXX()
        };
        XJdbc.executeUpdate(insert, values);
        return sp;
    }

    public SanPham update(SanPham sp) {
        Object[] values = {
            sp.getTenSP(),
            sp.getMoTa(),
            sp.getMaTH(),
            sp.getMaXX(),
            sp.getMaSP()
        };
        XJdbc.executeUpdate(update, values);
        return sp;
    }

    public void delete(String maSP) {
        XJdbc.executeUpdate(delete, maSP);
    }

    public SanPham getByMaSP(String maSP) {
        String sql = "SELECT * FROM SanPham WHERE MaSP = ?";
        return XQuery.getSingleBean(SanPham.class, sql, maSP);
    }

    private final String searchSQL = """
        SELECT sp.MaSP, sp.TenSP, sp.MoTa, sp.MaTH, sp.MaXX
        FROM SANPHAM sp
        JOIN THUONGHIEU th ON sp.MaTH = th.MaTH
        JOIN XUATXU xx ON sp.MaXX = xx.MaXX
        WHERE (? IS NULL 
               OR sp.TenSP LIKE '%' + ? + '%'
               OR th.TenTH LIKE '%' + ? + '%'
               OR xx.TenXX LIKE '%' + ? + '%')
    """;

    public List<SanPham> search(String keyword) {
        return XQuery.getBeanList(SanPham.class, searchSQL, keyword, keyword, keyword, keyword);
    }

    // ================== HÀM LẤY MÃ SP CUỐI CÙNG ==================
    public String getLastMaSP() {
        String sql = "SELECT TOP 1 MaSP FROM SANPHAM ORDER BY MaSP DESC";
        try {
            ResultSet rs = XJdbc.query(sql);
            if (rs.next()) {
                return rs.getString("MaSP");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
