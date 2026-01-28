
package dao;

import entity.XuatXu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class XuatXuDAO {
    String getAll = """
                    SELECT [MaXX]
                          ,[TenXX]
                      FROM [dbo].[XUATXU]""";
    String findByID = """
                      SELECT [MaXX]
                            ,[TenXX]
                        FROM [dbo].[XUATXU] WHERE MaXX = ?""";
    private final String getIdByName = """
        SELECT [MaXX], [TenXX]
        FROM [dbo].[XUATXU]
        WHERE TenXX = ?
    """;
    String insert = """
                    INSERT INTO [dbo].[XUATXU]
                               ([TenXX])
                         VALUES
                               (?)""";
    String update = """
                    UPDATE [dbo].[XUATXU]
                       SET [TenXX] = ?
                     WHERE MaXX = ?""";
    String deleete = """
                     DELETE FROM [dbo].[XUATXU]
                           WHERE MaXX = ?""";
    public List<XuatXu> getAll(){
        return XQuery.getBeanList(XuatXu.class, getAll);
    }
    public XuatXu findByID(int maxx){
        return XQuery.getSingleBean(XuatXu.class, findByID, maxx);
    }
     public XuatXu getIdByName(String tenXX) {
        return XQuery.getSingleBean(XuatXu.class, getIdByName, tenXX);
    }
     public XuatXu insert(XuatXu x){
        Object[] values = {
            x.getTenXX()
        }; XJdbc.executeUpdate(insert, values);
        return x;
    }
     public XuatXu update(XuatXu x){
        Object[] values = {
            x.getTenXX(),
            x.getMaXX()
        }; XJdbc.executeUpdate(update, values);
        return x;
    }
     public XuatXu delete(XuatXu x){
        Object[] values = {
            x.getMaXX()
        }; XJdbc.executeUpdate(deleete, values);
        return x;
    }
     public XuatXu getByName(String tenXX) {
    String sql = "SELECT * FROM XUATXU WHERE TenXX = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, tenXX);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            XuatXu x = new XuatXu();
            x.setMaXX(rs.getInt("MaXX"));
            x.setTenXX(rs.getString("TenXX"));
            return x;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

public void delete(String maXX) {
    String sql = "DELETE FROM XUATXU WHERE MaXX = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, maXX);
        ps.executeUpdate();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
// Tìm xuất xứ theo tên không phân biệt hoa/thường
public XuatXu getByNameIgnoreCase(String tenXX) {
    String sql = "SELECT * FROM XUATXU WHERE LOWER(TenXX) = LOWER(?)";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, tenXX);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            XuatXu x = new XuatXu();
            x.setMaXX(rs.getInt("MaXX"));
            x.setTenXX(rs.getString("TenXX"));
            return x;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

// Kiểm tra xuất xứ có đang được sử dụng trong SanPhamChiTiet hay không
public boolean isXuatXuInUse(int maXX) {
    String sql = "SELECT COUNT(*) FROM SanPhamChiTiet WHERE MaXX = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, maXX);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}

}
