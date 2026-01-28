    /*
     * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
     * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
     */
    package dao;

    import entity.KichThuoc;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
    import java.util.List;
import util.XJdbc;
    import util.XQuery;

    /**
     *
     * @author ADMIN
     */
    public class KichThuocDAO {
        String getAll = """
                        SELECT [MaKT]
                          FROM [dbo].[KICHTHUOC]""";
        String findByID = """
                          SELECT [MaKT]
                                 FROM [dbo].[KICHTHUOC]
                                 WHERE MaKT Like ?
                          """;
        String insert = """
                        INSERT INTO [dbo].[KICHTHUOC]
                                   ([MaKT])
                             VALUES
                                   (?)""";
        String update = """
                        UPDATE [dbo].[KICHTHUOC]
                           SET [MaKT] = ? 
                         WHERE MaKT = ?""";
        String delete = """
                        DELETE FROM [dbo].[KICHTHUOC]
                              WHERE MaKT = ?""";
        public List<KichThuoc> getAll(){
            return XQuery.getBeanList(KichThuoc.class, getAll);
        }
        public KichThuoc findByID(String makt){
            return XQuery.getSingleBean(KichThuoc.class, findByID, "%"+makt+"%");
        }
        public KichThuoc insert(KichThuoc k){
            Object[] values = {
                k.getMaKT()
            }; XJdbc.executeUpdate(insert, values);
            return k;
        }
        public KichThuoc update(KichThuoc k){
            Object[] values = {
                k.getMaKT(),
                k.getMaKT()
            }; XJdbc.executeUpdate(update, values);
            return k;
        }
        public KichThuoc delete(KichThuoc k){
            Object[] values = {
                k.getMaKT()
            }; XJdbc.executeUpdate(delete, values);
            return k;
        }
        public KichThuoc getByName(String maKT) {
    String sql = "SELECT * FROM KICHTHUOC WHERE MaKT = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, maKT);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            KichThuoc k = new KichThuoc();
            k.setMaKT(rs.getString("MaKT"));
            return k;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

public void delete(String maKT) {
    String sql = "DELETE FROM KICHTHUOC WHERE MaKT = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, maKT);
        ps.executeUpdate();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
// Tìm kích thước theo mã không phân biệt hoa thường
public KichThuoc getByNameIgnoreCase(String maKT) {
    String sql = "SELECT * FROM KICHTHUOC WHERE LOWER(MaKT) = LOWER(?)";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, maKT);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            KichThuoc k = new KichThuoc();
            k.setMaKT(rs.getString("MaKT"));
            return k;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

// Kiểm tra kích thước có đang được sử dụng trong SanPhamChiTiet hay không
public boolean isKichThuocInUse(String maKT) {
    String sql = "SELECT COUNT(*) FROM SanPhamChiTiet WHERE MaKT = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, maKT);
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
