/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import entity.MauSac;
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
public class MauSacDAO {
    String getAll = """
                    SELECT [MaMAUSAC]
                          ,[TenMau]
                      FROM [dbo].[MAUSAC]""";
    String findByID = """
                    SELECT [MaMAUSAC]
                          ,[TenMau]
                      FROM [dbo].[MAUSAC] WHERE MaMAUSAC = ?""";
    private final String getIdByName = """
        SELECT [MaMAUSAC], [TenMau]
        FROM [dbo].[MAUSAC]
        WHERE TenMau = ?
    """;
    String insert = """
                    INSERT INTO [dbo].[MAUSAC]
                               ([TenMau])
                         VALUES
                               (?)""";
    String update = """
                    UPDATE [dbo].[MAUSAC]
                       SET [TenMau] = ?
                     WHERE MaMAUSAC = ?""";
    String delete = """
                    DELETE FROM [dbo].[MAUSAC]
                          WHERE MaMAUSAC = ?""";
    public List<MauSac> getAll(){
        return XQuery.getBeanList(MauSac.class, getAll);
    }
    public MauSac findByID(int mamau){
        return XQuery.getSingleBean(MauSac.class, findByID, mamau);
    }
    public MauSac getIdByName(String tenMau) {
        return XQuery.getSingleBean(MauSac.class, getIdByName, tenMau);
    }
    public MauSac insert(MauSac m){
        Object[] values = {
            m.getTenMau()
        }; XJdbc.executeUpdate(insert, values);
        return m;
    }
    public MauSac update(MauSac m){
        Object[] values = {
            m.getTenMau(),
            m.getMaMAUSAC()
        }; XJdbc.executeUpdate(update, values);
        return m;
    }
    public MauSac delete(MauSac m){
        Object[] values = {
            m.getMaMAUSAC()
        }; XJdbc.executeUpdate(delete, values);
        return m;
    }
    public MauSac getByName(String tenMau) {
    String sql = "SELECT * FROM MAUSAC WHERE TenMau = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, tenMau);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            MauSac m = new MauSac();
            m.setMaMAUSAC(rs.getInt("MaMAUSAC"));
            m.setTenMau(rs.getString("TenMau"));
            return m;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

public void delete(int maMau) {
    String sql = "DELETE FROM MAUSAC WHERE MaMAUSAC = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, maMau);
        ps.executeUpdate();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
public MauSac getByNameIgnoreCase(String tenMau) {
    String sql = "SELECT * FROM MAUSAC WHERE LOWER(TenMau) = LOWER(?)";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, tenMau.trim());
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                MauSac m = new MauSac();
                m.setMaMAUSAC(rs.getInt("MaMAUSAC"));
                m.setTenMau(rs.getString("TenMau"));
                return m;
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}
public boolean isMauSacInUse(int maMau) {
    String sql = "SELECT COUNT(*) FROM SANPHAMCHITIET WHERE MaMAUSAC = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, maMau);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0; // true nếu có ít nhất 1 SPCT dùng màu này
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}

}
