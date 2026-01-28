package entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ThongKeDoanhThu {

    private LocalDate ngay;
    private BigDecimal doanhThu;

    public ThongKeDoanhThu() {
    }

    public ThongKeDoanhThu(LocalDate ngay, BigDecimal doanhThu) {
        this.ngay = ngay;
        this.doanhThu = doanhThu;
    }

    public LocalDate getNgay() {
        return ngay;
    }

    public void setNgay(LocalDate ngay) {
        this.ngay = ngay;
    }

    public BigDecimal getDoanhThu() {
        return doanhThu;
    }

    public void setDoanhThu(BigDecimal doanhThu) {
        this.doanhThu = doanhThu;
    }

    public String getNgayFormatted() {
        return ngay != null ? ngay.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";
    }
}
