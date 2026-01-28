package entity;

import java.math.BigDecimal;

public class ThongKeDoanhThuNam {
    private int nam;
    private BigDecimal tongTien;
    private int tongSanPham;
    private int tongHoaDon;

    public ThongKeDoanhThuNam() {
    }

    public ThongKeDoanhThuNam(int nam, BigDecimal tongTien, int tongSanPham, int tongHoaDon) {
        this.nam = nam;
        this.tongTien = tongTien;
        this.tongSanPham = tongSanPham;
        this.tongHoaDon = tongHoaDon;
    }

    public int getNam() {
        return nam;
    }

    public void setNam(int nam) {
        this.nam = nam;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public int getTongSanPham() {
        return tongSanPham;
    }

    public void setTongSanPham(int tongSanPham) {
        this.tongSanPham = tongSanPham;
    }

    public int getTongHoaDon() {
        return tongHoaDon;
    }

    public void setTongHoaDon(int tongHoaDon) {
        this.tongHoaDon = tongHoaDon;
    }
}

