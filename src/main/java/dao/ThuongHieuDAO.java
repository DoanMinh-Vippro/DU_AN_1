/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import entity.ThuongHieu;
import java.util.List;
import util.XJdbc;
import util.XQuery;

/**
 *
 * @author ADMIN
 */
public class ThuongHieuDAO {
    private final String getIdByName = "SELECT MaTH,TenTH FROM THUONGHIEU WHERE TenTH = ?";

    String getAll="""
                  SELECT [MaTH]
                        ,[TenTH]
                    FROM [dbo].[THUONGHIEU]""";
    String findByID = """
                      SELECT [MaTH],[TenTH]
                      FROM [dbo].[THUONGHIEU] WHERE MaTH = ?""";
    String insert = """
                    INSERT INTO [dbo].[THUONGHIEU]
                               ([TenTH])
                         VALUES
                               (?)""";
    String update = """
                    UPDATE [dbo].[THUONGHIEU]
                       SET [TenTH] = ?
                     WHERE MaTH = ?""";
    String delete = """
                    DELETE FROM [dbo].[THUONGHIEU]
                          WHERE MaTH = ?""";
    public List<ThuongHieu> getAll(){
        return XQuery.getBeanList(ThuongHieu.class, getAll);
    }
    public ThuongHieu findByID(int math){
        return XQuery.getSingleBean(ThuongHieu.class, findByID, math);
    }
    public ThuongHieu getIdByName(String tenTH){
        return XQuery.getSingleBean(ThuongHieu.class, getIdByName, tenTH);
    }
    public ThuongHieu insert(ThuongHieu t){
        Object[] values = {
            t.getTenTH()
        }; XJdbc.executeUpdate(insert, values);
        return t;
    }
    public ThuongHieu update(ThuongHieu t){
        Object[] values = {
            t.getTenTH(),
            t.getMaTH()
        }; XJdbc.executeUpdate(update, values);
        return t;
    }
    public ThuongHieu delete(ThuongHieu t){
        Object[] values = {
            t.getMaTH()
        }; XJdbc.executeUpdate(delete, values);
        return t;
    }
}
