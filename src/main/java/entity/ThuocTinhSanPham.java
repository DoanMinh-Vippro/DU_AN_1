package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThuocTinhSanPham {
    private int maSPCT;
    private int maSP;
    private String maKT;
    private int maMauSac;
    private String chatLieu;
    private int chieuDaiTayCam;
    private int chieuDaiDayDeo;
    private int tongChieuDai;
    private float trongLuong;

    // Trường mới để hiển thị
    private String tenMau;
    private String tenKichThuoc;

    
}
