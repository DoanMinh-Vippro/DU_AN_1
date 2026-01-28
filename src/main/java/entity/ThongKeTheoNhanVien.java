package entity;

import java.math.BigDecimal;

public class ThongKeTheoNhanVien {
    private int maNV;
    private String tenNV;
    private int soHoaDon;
    private BigDecimal tongDoanhThu;

    public ThongKeTheoNhanVien() {
    }

    public ThongKeTheoNhanVien(int maNV, String tenNV, int soHoaDon, BigDecimal tongDoanhThu) {
        this.maNV = maNV;
        this.tenNV = tenNV;
        this.soHoaDon = soHoaDon;
        this.tongDoanhThu = tongDoanhThu;
    }

    public int getMaNV() {
        return maNV;
    }

    public void setMaNV(int maNV) {
        this.maNV = maNV;
    }

    public String getTenNV() {
        return tenNV;
    }

    public void setTenNV(String tenNV) {
        this.tenNV = tenNV;
    }

    public int getSoHoaDon() {
        return soHoaDon;
    }

    public void setSoHoaDon(int soHoaDon) {
        this.soHoaDon = soHoaDon;
    }

    public BigDecimal getTongDoanhThu() {
        return tongDoanhThu;
    }

    public void setTongDoanhThu(BigDecimal tongDoanhThu) {
        this.tongDoanhThu = tongDoanhThu;
    }
}
