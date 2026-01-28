/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */package ui;

import controller.HoaDonCTConTroller;
import controller.HoaDonController;
import dao.HoaDonCTDao;
import dao.HoaDonDao;
import entity.HoaDon;
import entity.HoaDonCT;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
 import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import dao.KhachHangDAO;
import dao.NhanVienDao;
import java.io.FileOutputStream;
import java.io.File;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class HoaDon_Panel extends javax.swing.JPanel {

    HoaDonController HoaDonC;
    HoaDonCTConTroller HoaDonCT;
    HoaDonCTDao CT = new HoaDonCTDao();
    HoaDonDao hdDAO = new HoaDonDao();
    NhanVienDao nhanVienDao = new NhanVienDao();
    KhachHangDAO khachHangDAO = new KhachHangDAO();
    DefaultTableModel defaultTableModel = new DefaultTableModel();
    List<HoaDon> list = new ArrayList<>();

    public HoaDon_Panel() {
    initComponents();
    list = hdDAO.getAll();
    loadtble(list);
BanHangPanel1 banHangPanel = new BanHangPanel1();
banHangPanel.setHoaDonPanelExternal(this);  // 'this' là HoaDonPanel

    HoaDonC = new HoaDonController(
        tblHoaDon, tblhoaDonChiTiet1,
        btnTimKiem, txtTimKiem
    );

    HoaDonCT = new HoaDonCTConTroller(tblhoaDonChiTiet1);
    addTableHDClickEvent();
    addTableCTClickEvent();

    // ✅ Gọi sau khi đã khởi tạo HoaDonCT
    if (!list.isEmpty()) {
        int firstMaHD = list.get(0).getMaHD();
        HoaDonCT.loadTableAll();
    }
}
// Getter cho JTable
public JTable getTblHoaDonChiTiet() {
    return tblhoaDonChiTiet1;
}

// Getter cho controller
public HoaDonCTConTroller getHoaDonCTController() {
    return HoaDonCT;
}


    public void loadtble(List<HoaDon> hd) {
        defaultTableModel = (DefaultTableModel) tblHoaDon.getModel();
        defaultTableModel.setRowCount(0);
        for (HoaDon h : hd) {
            defaultTableModel.addRow(new Object[]{
                h.getMaHD(),
                h.getMaNV(),
                h.getMaKH(),
                h.getMaPhieu(),
                h.getNgayTao(),
                h.getTongTienTamTinh(),
                h.getTongTienGiam(),
                h.getTongTien(),
                h.getTrangThaiHoaDon()
            });
        }
    }

    private void loadtble1(List<HoaDonCT> ctList) {
        DefaultTableModel modelCT = (DefaultTableModel) tblhoaDonChiTiet1.getModel();
        modelCT.setRowCount(0);
        for (HoaDonCT ct : ctList) {
            modelCT.addRow(new Object[]{
                ct.getMaHD(),
                ct.getMaSPCT(),
                ct.getTenSP(),
                ct.getThuongHieu(),
                ct.getXuatXu(),
                ct.getKichThuoc(),
                ct.getMauSac(),
                ct.getChatLieu(),
                ct.getTrongLuong(),
                ct.getSoLuong(),
                ct.getDonGia(),
                ct.getThanhTien()
            });
        }
    }
    private void addTableHDClickEvent() {
    tblHoaDon.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 2) {
                int row = tblHoaDon.getSelectedRow();
                if (row != -1) {
                    int maHD = Integer.parseInt(tblHoaDon.getValueAt(row, 0).toString());

                    // Gọi controller để hiển thị danh sách chi tiết hóa đơn tương ứng
                    HoaDonCT.loadTableByMaHD(maHD);
                }
            }
        }
    });
}



    private void addTableCTClickEvent() {
    tblhoaDonChiTiet1.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            int row = tblhoaDonChiTiet1.getSelectedRow();
            if (row >= 0) {
                // Lấy giá trị từ bảng và kiểm tra nếu có null hoặc không hợp lệ
                try {
                    int maHD = Integer.parseInt(tblhoaDonChiTiet1.getValueAt(row, 0).toString());
                    String maSPCT = tblhoaDonChiTiet1.getValueAt(row, 1).toString();
                    String tenSP = tblhoaDonChiTiet1.getValueAt(row, 2).toString();
                    String thuongHieu = tblhoaDonChiTiet1.getValueAt(row, 3).toString();
                    String xuatXu = tblhoaDonChiTiet1.getValueAt(row, 4).toString();
                    String kichThuoc = tblhoaDonChiTiet1.getValueAt(row, 5).toString();
                    String mauSac = tblhoaDonChiTiet1.getValueAt(row, 6).toString();
                    String chatLieu = tblhoaDonChiTiet1.getValueAt(row, 7).toString();
                    String trongLuong = tblhoaDonChiTiet1.getValueAt(row, 8).toString();
                    int soLuong = Integer.parseInt(tblhoaDonChiTiet1.getValueAt(row, 9).toString());
                    BigDecimal donGia = new BigDecimal(tblhoaDonChiTiet1.getValueAt(row, 10).toString());
                    BigDecimal thanhTien = new BigDecimal(tblhoaDonChiTiet1.getValueAt(row, 11).toString());

                    // Tạo đối tượng HoaDonCT từ các giá trị đã lấy
                    HoaDonCT hoaDonCT = new HoaDonCT(
                            maHD,
                            String.valueOf(maSPCT), // `maSPCT` là String, nhưng vẫn có thể chuyển đổi từ int
                            tenSP,
                            thuongHieu,
                            xuatXu,
                            kichThuoc,
                            mauSac,
                            chatLieu,
                            trongLuong,
                            soLuong,
                            donGia,
                            thanhTien
                    );

                    // Nếu cần xử lý gì khi click chi tiết thì thêm ở đây
                    System.out.println(hoaDonCT);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Dữ liệu không hợp lệ, vui lòng kiểm tra lại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();  // In chi tiết lỗi ra console
                } catch (NullPointerException ex) {
                    JOptionPane.showMessageDialog(null, "Dữ liệu không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        }
    });
}


public class PdfHoaDonExporter {

    private static final Font TITLE = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
    private static final Font NORMAL = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL);
    private static final Font BOLD = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
    

    public static void export(HoaDon hoaDon, List<HoaDonCT> items, String filePath) throws Exception {
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(filePath));
        doc.open();

        // --- Tiêu đề ---
        Paragraph h = new Paragraph("HOA DON BAN HANG", TITLE);
        h.setAlignment(Element.ALIGN_CENTER);
        doc.add(h);
        doc.add(new Paragraph(" "));

        // --- Thông tin hóa đơn ---
        DateTimeFormatter dff = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        doc.add(new Paragraph("Ma HD: " + hoaDon.getMaHD(), NORMAL));
        doc.add(new Paragraph("Ngay tao: " + 
            (hoaDon.getNgayTao() == null ? "" : hoaDon.getNgayTao().format(dff)), NORMAL));
        doc.add(new Paragraph("Ma KH: " + hoaDon.getMaKH(), NORMAL));
        doc.add(new Paragraph("Ma NV: " + hoaDon.getMaNV(), NORMAL));
        if (hoaDon.getMaPhieu() > 0) {
            doc.add(new Paragraph("Ma phieu giam gia: " + hoaDon.getMaPhieu(), NORMAL));
        }
        doc.add(new Paragraph("Trang thai: " + safe(hoaDon.getTrangThaiHoaDon()), NORMAL));
        doc.add(new Paragraph(" "));

        // --- Bảng chi tiết sản phẩm ---
        PdfPTable table = new PdfPTable(new float[]{2.2f, 4.5f, 2f, 2f, 1.2f, 2.2f, 2.2f});
        table.setWidthPercentage(100);
        addHeader(table, "Ma SPCT");
        addHeader(table, "Ten SP");
        addHeader(table, "Kich thuoc");
        addHeader(table, "Mau sac");
        addHeader(table, "SL");
        addHeader(table, "Don gia");
        addHeader(table, "Thanh tien");

        NumberFormat vnd = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        for (HoaDonCT ct : items) {
            table.addCell(cellLeft(safe(ct.getMaSPCT())));
            table.addCell(cellLeft(safe(ct.getTenSP())));
            table.addCell(cellLeft(safe(ct.getKichThuoc())));
            table.addCell(cellLeft(safe(ct.getMauSac())));
            table.addCell(cellRight(String.valueOf(ct.getSoLuong())));
            table.addCell(cellRight(format(vnd, ct.getDonGia())));
            table.addCell(cellRight(format(vnd, ct.getThanhTien())));
        }
        doc.add(table);

        // --- Tổng hợp ---
        doc.add(new Paragraph(" "));
        BigDecimal tamTinh = nz(hoaDon.getTongTienTamTinh());
        BigDecimal giam = nz(hoaDon.getTongTienGiam());
        BigDecimal tong = nz(hoaDon.getTongTien());

        PdfPTable summary = new PdfPTable(new float[]{6.5f, 3.5f});
        summary.setWidthPercentage(100);
        summary.addCell(sumLabel("Tam tinh:"));
        summary.addCell(sumValue(format(vnd, tamTinh)));
        summary.addCell(sumLabel("Giam gia:"));
        summary.addCell(sumValue(format(vnd, giam)));
        summary.addCell(sumLabel("Tong cong:"));
        summary.addCell(sumValueBold(format(vnd, tong)));
        doc.add(summary);

        // --- Chữ ký ---
        doc.add(new Paragraph(" "));

        // tạo DAO mới để lấy tên KH + NV
        NhanVienDao nhanVienDao = new NhanVienDao();
        KhachHangDAO khachHangDao = new KhachHangDAO();

        String tenNV = safe(nhanVienDao.findById(hoaDon.getMaNV()).getTenNV());
        String tenKH = safe(khachHangDao.findByIdKhachHang(hoaDon.getMaKH()).getTenKH());

        PdfPTable signTable = new PdfPTable(2);
        signTable.setWidthPercentage(100);

        PdfPCell cellSeller = new PdfPCell(new Phrase(
            "Nguoi ban hang: " + tenNV + "\n\n____________________", NORMAL));
        cellSeller.setBorder(Rectangle.NO_BORDER);
        cellSeller.setHorizontalAlignment(Element.ALIGN_LEFT);
        cellSeller.setPaddingTop(20f);

        PdfPCell cellBuyer = new PdfPCell(new Phrase(
            "Nguoi mua hang: " + tenKH + "\n\n____________________", NORMAL));
        cellBuyer.setBorder(Rectangle.NO_BORDER);
        cellBuyer.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cellBuyer.setPaddingTop(20f);

        signTable.addCell(cellSeller);
        signTable.addCell(cellBuyer);
        doc.add(signTable);

        doc.close();
    }

    // ===== tiện ích =====
    private static String safe(String s) { return s == null ? "" : s; }
    private static BigDecimal nz(BigDecimal x) { return x == null ? BigDecimal.ZERO : x; }
    private static String format(NumberFormat nf, BigDecimal x) { return nf.format(nz(x)); }

    private static void addHeader(PdfPTable t, String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, BOLD));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setBackgroundColor(BaseColor.LIGHT_GRAY);
        c.setPadding(6f);
        t.addCell(c);
    }
    private static PdfPCell cellLeft(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, NORMAL));
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setPadding(5f);
        return c;
    }
    private static PdfPCell cellRight(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, NORMAL));
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(5f);
        return c;
    }
    private static PdfPCell sumLabel(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, BOLD));
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(4f);
        return c;
    }
    private static PdfPCell sumValue(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, NORMAL));
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(4f);
        return c;
    }
    private static PdfPCell sumValueBold(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, BOLD));
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(4f);
        return c;
    }
    

}
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblHoaDon = new javax.swing.JTable();
        jLabel15 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        txtTimKiem = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        btnInHoaDon = new javax.swing.JButton();
        tblHoaDonCt = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblhoaDonChiTiet1 = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        txtTimKiem2 = new javax.swing.JTextField();
        btnTimKiem2 = new javax.swing.JButton();

        setBackground(new java.awt.Color(102, 204, 255));
        setPreferredSize(new java.awt.Dimension(1175, 930));

        jPanel7.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblHoaDon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "MaHD", "MaNV", "MaKH", "MaPhieu", "NgayTao", "TienTamTinh", "TienGiam", "TongTien", "TrangThai"
            }
        ));
        jScrollPane2.setViewportView(tblHoaDon);

        jLabel15.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel15.setText("Danh Sach Hoa Don");

        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        btnTimKiem.setBackground(new java.awt.Color(204, 204, 204));
        btnTimKiem.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/search_1072154.png"))); // NOI18N
        btnTimKiem.setText("Tim Kiem");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtTimKiem, javax.swing.GroupLayout.DEFAULT_SIZE, 165, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnTimKiem)
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTimKiem))
                .addGap(14, 14, 14))
        );

        btnInHoaDon.setBackground(new java.awt.Color(204, 204, 204));
        btnInHoaDon.setIcon(new javax.swing.ImageIcon("C:\\Users\\ADMIN\\Downloads\\DuAnFinal 2\\DuAnFinal\\1 (3)\\1\\1\\1\\1\\Du_An_1 7\\Du_An_1 7\\Du_An_1 5\\Du_An_1 3\\Du_An_1\\Du_An_1\\src\\main\\resources\\icon\\recognition_8005723.png")); // NOI18N
        btnInHoaDon.setText("In hóa đơn");
        btnInHoaDon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInHoaDonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel7Layout.createSequentialGroup()
                            .addGap(301, 301, 301)
                            .addComponent(jLabel15))
                        .addGroup(jPanel7Layout.createSequentialGroup()
                            .addGap(22, 22, 22)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 770, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(58, 58, 58)
                        .addComponent(btnInHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(33, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel15)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(15, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnInHoaDon)
                        .addGap(39, 39, 39))))
        );

        tblHoaDonCt.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblhoaDonChiTiet1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "MaHD", "MaSPCT", "TenSP", "ThuongHieu", "XuatXu", "KichThuoc", "MauSac", "ChatLieu", "TrongLuong", "SoLuong", "DonGia", "ThanhTien"
            }
        ));
        tblhoaDonChiTiet1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblhoaDonChiTiet1MouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblhoaDonChiTiet1);

        jLabel6.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel6.setText("Danh Sach Hoa Don Chi Tiet");

        txtTimKiem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTimKiem2ActionPerformed(evt);
            }
        });

        btnTimKiem2.setBackground(new java.awt.Color(204, 204, 204));
        btnTimKiem2.setIcon(new javax.swing.ImageIcon("C:\\Users\\ADMIN\\Downloads\\DuAnFinal 2\\DuAnFinal\\1 (3)\\1\\1\\1\\1\\Du_An_1 7\\Du_An_1 7\\Du_An_1 5\\Du_An_1 3\\Du_An_1\\Du_An_1\\src\\main\\resources\\icon\\search_1072154.png")); // NOI18N
        btnTimKiem2.setText("TimKiem");
        btnTimKiem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiem2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout tblHoaDonCtLayout = new javax.swing.GroupLayout(tblHoaDonCt);
        tblHoaDonCt.setLayout(tblHoaDonCtLayout);
        tblHoaDonCtLayout.setHorizontalGroup(
            tblHoaDonCtLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, tblHoaDonCtLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(txtTimKiem2, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(btnTimKiem2)
                .addGap(54, 54, 54))
            .addGroup(tblHoaDonCtLayout.createSequentialGroup()
                .addGroup(tblHoaDonCtLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(tblHoaDonCtLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 941, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(tblHoaDonCtLayout.createSequentialGroup()
                        .addGap(357, 357, 357)
                        .addComponent(jLabel6)))
                .addContainerGap(37, Short.MAX_VALUE))
        );
        tblHoaDonCtLayout.setVerticalGroup(
            tblHoaDonCtLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, tblHoaDonCtLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 269, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(tblHoaDonCtLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTimKiem2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTimKiem2))
                .addContainerGap(33, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(tblHoaDonCt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(84, 84, 84)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(47, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(tblHoaDonCt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("HoaDon", jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1053, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(57, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addGap(26, 26, 26))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnTimKiem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiem2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTimKiem2ActionPerformed

    private void txtTimKiem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTimKiem2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTimKiem2ActionPerformed

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
String maStr = txtTimKiem.getText().trim();

    // Không nhập gì -> load toàn bộ
    if (maStr.isEmpty()) {
        list = hdDAO.getAll();
        loadtble(list);
        HoaDonCT.loadTableAll(); // load toàn bộ hóa đơn chi tiết
        return;
    }

    try {
        int maHD = Integer.parseInt(maStr);
        HoaDon hd = hdDAO.findByMaHD(maHD);

        if (hd != null) {
            // Tìm thấy hóa đơn
            List<HoaDon> ketQua = new ArrayList<>();
            ketQua.add(hd);
            loadtble(ketQua);

            // Chỉ load chi tiết của hóa đơn tìm được
            HoaDonCT.loadTableByMaHD(maHD);
        } else {
            // Không tìm thấy -> load toàn bộ
            JOptionPane.showMessageDialog(this, "Không tìm thấy hóa đơn có mã: " + maHD);
            list = hdDAO.getAll();
            loadtble(list);
            HoaDonCT.loadTableAll();
        }
    } catch (NumberFormatException e) {
        // Nhập không phải số -> báo lỗi & load toàn bộ
        JOptionPane.showMessageDialog(this, "Mã hóa đơn phải là số nguyên!");
        list = hdDAO.getAll();
        loadtble(list);
        HoaDonCT.loadTableAll();
    }

         // TODO add your handling code here:
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void tblhoaDonChiTiet1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblhoaDonChiTiet1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tblhoaDonChiTiet1MouseClicked

    private void btnInHoaDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInHoaDonActionPerformed
        // TODO add your handling code here:
        // TODO add your handling code here:
        int row = tblHoaDon.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần in!");
        return;
    }

    // cột 0 là MaHD trong fillTableHoaDon của bạn
    int maHD = Integer.parseInt(tblHoaDon.getValueAt(row, 0).toString());

    HoaDon hoaDon = hdDAO.findByMaHD(maHD);
    if (hoaDon == null) {
        JOptionPane.showMessageDialog(this, "Không tìm thấy dữ liệu hóa đơn #" + maHD);
        return;
    }

    List<HoaDonCT> items = CT.selectByMaHD(maHD);

    // Chọn nơi lưu file
    javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
    chooser.setSelectedFile(new java.io.File("HoaDon_" + maHD + ".pdf"));
    int ch = chooser.showSaveDialog(this);
    if (ch != javax.swing.JFileChooser.APPROVE_OPTION) return;

    String path = chooser.getSelectedFile().getAbsolutePath();
    if (!path.toLowerCase().endsWith(".pdf")) path += ".pdf";

    try {
        PdfHoaDonExporter.export(hoaDon, items, path);
        JOptionPane.showMessageDialog(this, "Đã xuất PDF: " + path);
        // mở luôn file nếu muốn
        try { java.awt.Desktop.getDesktop().open(new java.io.File(path)); } catch (Exception ignore) {}
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi in hóa đơn: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnInHoaDonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnInHoaDon;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnTimKiem2;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable tblHoaDon;
    private javax.swing.JPanel tblHoaDonCt;
    private javax.swing.JTable tblhoaDonChiTiet1;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JTextField txtTimKiem2;
    // End of variables declaration//GEN-END:variables
}
