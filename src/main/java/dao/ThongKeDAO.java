package dao;

import entity.ThongKeDoanhThu;
import entity.ThongKeDoanhThuNam;
import entity.ThongKeSanPhamBanChay;
import entity.ThongKeTheoNhanVien;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;
import util.XJdbc;

public class ThongKeDAO {

    // ======================= DOANH THU THEO KHOẢNG NGÀY =======================
    public List<ThongKeDoanhThu> getDoanhThuTheoNgay(Date tuNgay, Date denNgay) {
        List<ThongKeDoanhThu> list = new ArrayList<>();
        String sql = """
        SELECT 
            HD.NgayTao AS Ngay,
            SUM(HDCT.SoLuong * HDCT.DonGia) AS DoanhThu
        FROM HOADON HD
        JOIN HOADON_CT HDCT ON HD.MaHD = HDCT.MaHD
        WHERE HD.TrangThaiHoaDon = N'Đã thanh toán'
          AND HD.NgayTao BETWEEN ? AND ?
        GROUP BY HD.NgayTao
        ORDER BY HD.NgayTao
    """;

        try (ResultSet rs = XJdbc.query(sql, tuNgay, denNgay)) {
            while (rs.next()) {
                list.add(new ThongKeDoanhThu(
                        rs.getDate("Ngay").toLocalDate(),
                        rs.getBigDecimal("DoanhThu")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thống kê doanh thu theo khoảng ngày", e);
        }
        return list;
    }

    // ======================= TOP 10 SẢN PHẨM BÁN CHẠY =======================
    public List<ThongKeSanPhamBanChay> getTop10SanPhamBanChay() {
        List<ThongKeSanPhamBanChay> list = new ArrayList<>();
        String sql = """
            SELECT TOP 10 
                SPCT.MaSPCT,
                SP.TenSP,
                SUM(HDCT.SoLuong) AS SoLuongBan,
                SPCT.ChatLieu,
                MS.TenMau,
                SPCT.MaKT,
                SPCT.SoLuong AS SoLuongTon
            FROM HOADON_CT HDCT
            JOIN SANPHAM_CT SPCT ON HDCT.MaSPCT = SPCT.MaSPCT
            JOIN SANPHAM SP ON SPCT.MaSP = SP.MaSP
            JOIN MAUSAC MS ON SPCT.MaMAUSAC = MS.MaMAUSAC
            JOIN HOADON HD ON HD.MaHD = HDCT.MaHD
            WHERE HD.TrangThaiHoaDon = N'Đã thanh toán'
            GROUP BY SPCT.MaSPCT, SP.TenSP, SPCT.ChatLieu, MS.TenMau, SPCT.MaKT, SPCT.SoLuong
            ORDER BY SoLuongBan DESC;
        """;

        try (ResultSet rs = XJdbc.query(sql)) {
            while (rs.next()) {
                list.add(new ThongKeSanPhamBanChay(
                        rs.getString("MaSPCT"),
                        rs.getString("TenSP"),
                        rs.getInt("SoLuongBan"),
                        rs.getString("ChatLieu"),
                        rs.getString("TenMau"),
                        rs.getString("MaKT"),
                        rs.getInt("SoLuongTon")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thống kê top sản phẩm bán chạy", e);
        }

        return list;
    }

    // ======================= THỐNG KÊ THEO NHÂN VIÊN =======================
    public List<ThongKeTheoNhanVien> getThongKeNhanVien() {
        List<ThongKeTheoNhanVien> list = new ArrayList<>();
        String sql = """
            SELECT 
                NV.MaNV, 
                NV.TenNV, 
                COUNT(HD.MaHD) AS SoHoaDon, 
                SUM(HD.TongTien) AS TongDoanhThu
            FROM HOADON HD
            JOIN NHANVIEN NV ON HD.MaNV = NV.MaNV
            WHERE HD.TrangThaiHoaDon = N'Đã thanh toán'
            GROUP BY NV.MaNV, NV.TenNV
            ORDER BY TongDoanhThu DESC;
        """;

        try (ResultSet rs = XJdbc.query(sql)) {
            while (rs.next()) {
                list.add(new ThongKeTheoNhanVien(
                        rs.getInt("MaNV"),
                        rs.getString("TenNV"),
                        rs.getInt("SoHoaDon"),
                        rs.getBigDecimal("TongDoanhThu")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thống kê theo nhân viên", e);
        }

        return list;
    }

    // ======================= TỔNG DOANH THU THEO NĂM =======================
    public ThongKeDoanhThuNam getTongDoanhThuTheoNam(int nam) {
        String sql = """
            SELECT 
                YEAR(HD.NgayTao) AS Nam,
                SUM(CT.SoLuong * CT.DonGia) AS TongTien,
                SUM(CT.SoLuong) AS TongSanPham,
                COUNT(DISTINCT HD.MaHD) AS TongHoaDon
            FROM HOADON HD
            JOIN HOADON_CT CT ON HD.MaHD = CT.MaHD
            WHERE YEAR(HD.NgayTao) = ?
              AND HD.TrangThaiHoaDon = N'Đã thanh toán'
            GROUP BY YEAR(HD.NgayTao)
        """;

        try (ResultSet rs = XJdbc.query(sql, nam)) {
            if (rs.next()) {
                BigDecimal tongTien = rs.getBigDecimal("TongTien");
                int tongSanPham = rs.getInt("TongSanPham");
                int tongHoaDon = rs.getInt("TongHoaDon");
                return new ThongKeDoanhThuNam(nam, tongTien, tongSanPham, tongHoaDon);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thống kê tổng doanh thu theo năm", e);
        }
        return null;
    }
}
