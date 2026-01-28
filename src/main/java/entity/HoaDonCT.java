package entity;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HoaDonCT {
    private int maHD;
private String maSPCT;
private String tenSP;
private String thuongHieu;
private String xuatXu;
private String kichThuoc;
private String mauSac;
private String chatLieu;
private String trongLuong;
private int soLuong;
private BigDecimal donGia;
private BigDecimal thanhTien;

public HoaDonCT(int maHD, String maSPCT, String tenSP, String kichThuoc, String mauSac, int soLuong, BigDecimal donGia, BigDecimal thanhTien) {
    this.maHD = maHD;
    this.maSPCT = maSPCT;
    this.tenSP = tenSP;
    this.kichThuoc = kichThuoc;
    this.mauSac = mauSac;
    this.soLuong = soLuong;
    this.donGia = donGia;
    this.thanhTien = thanhTien;
}

}
