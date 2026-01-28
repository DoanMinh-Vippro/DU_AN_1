package entity;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SanPhamCT {
    private String maSPCT;    // Dùng String để lưu mã dạng CT01
    private String maSP;      // Dùng String để lưu mã SP dạng SP01
    private String maKT;      // FK đến KichThuoc
    private int maMAUSAC;     // FK đến MauSac
    private int chieuDaiTayCam;
    private int chieuDaiDayDeo;
    private int tongChieuDai;
    private int chatLieu;     // FK đến ChatLieu
    private float trongLuong;
    private BigDecimal donGia;
    private int soLuong;
    private boolean trangThai;
}
