package entity;

public class ThongKeSanPhamBanChay {
    private String maSPCT;
    private String tenSP;
    private int soLuongBan;
    private String chatLieu;
    private String tenMau;
    private String maKT;
    private int soLuongTon;

    public ThongKeSanPhamBanChay() {
    }

    public ThongKeSanPhamBanChay(String maSPCT, String tenSP, int soLuongBan, String chatLieu, String tenMau, String maKT, int soLuongTon) {
        this.maSPCT = maSPCT;
        this.tenSP = tenSP;
        this.soLuongBan = soLuongBan;
        this.chatLieu = chatLieu;
        this.tenMau = tenMau;
        this.maKT = maKT;
        this.soLuongTon = soLuongTon;
    }

    public String getMaSPCT() {
        return maSPCT;
    }

    public void setMaSPCT(String maSPCT) {
        this.maSPCT = maSPCT;
    }

    public String getTenSP() {
        return tenSP;
    }

    public void setTenSP(String tenSP) {
        this.tenSP = tenSP;
    }

    public int getSoLuongBan() {
        return soLuongBan;
    }

    public void setSoLuongBan(int soLuongBan) {
        this.soLuongBan = soLuongBan;
    }

    public String getChatLieu() {
        return chatLieu;
    }

    public void setChatLieu(String chatLieu) {
        this.chatLieu = chatLieu;
    }

    public String getTenMau() {
        return tenMau;
    }

    public void setTenMau(String tenMau) {
        this.tenMau = tenMau;
    }

    public String getMaKT() {
        return maKT;
    }

    public void setMaKT(String maKT) {
        this.maKT = maKT;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }
}
