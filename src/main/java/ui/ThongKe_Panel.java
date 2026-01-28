package ui;

import com.toedter.calendar.JYearChooser;
import controller.ThongKeController;
import dao.ThongKeDAO;
import entity.ThongKeDoanhThu;
import entity.ThongKeDoanhThuNam;
import entity.ThongKeSanPhamBanChay;
import entity.ThongKeTheoNhanVien;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import util.XDate;

public final class ThongKe_Panel extends javax.swing.JPanel {

    ThongKeDAO dao = new ThongKeDAO();
    private ThongKeController controller = new ThongKeController();
    private JYearChooser jYearChooser1;

    public ThongKe_Panel() {
        initComponents();
        init();        
        fillYearChooser();
        capNhatTongTheoNam();
        fillTableDoanhThuTheoNgay();
        loadSanPhamBanChay();
        loadThongKeNhanVien();
        ycNam.addPropertyChangeListener("year", new java.beans.PropertyChangeListener() {
        @Override
        public void propertyChange(java.beans.PropertyChangeEvent evt) {
            capNhatTongTheoNam(); // gọi lại hàm update khi đổi năm
        }
    });
    }

    private void init() {
        // Gán ngày mặc định
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        dcTuNgay.setDate(cal.getTime());
        dcDenNgay.setDate(new Date());

        // Bắt sự kiện đổi ngày => load lại dữ liệu
        dcTuNgay.getDateEditor().addPropertyChangeListener("date", (evt) -> {
            fillTableDoanhThuTheoNgay();
        });

        dcDenNgay.getDateEditor().addPropertyChangeListener("date", (evt) -> {
            fillTableDoanhThuTheoNgay();
        });

        // Load mặc định lần đầu
        fillTableDoanhThuTheoNgay();
    }
//--------------------------------------------------------------------------------------------------------

    public void fillTableDoanhThuTheoNgay() {
        Date tuNgayUtil = dcTuNgay.getDate();
        Date denNgayUtil = dcDenNgay.getDate();

        if (tuNgayUtil == null || denNgayUtil == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc!");
            return; // không chạy tiếp nếu thiếu ngày
        }

        java.sql.Date tuNgay = new java.sql.Date(tuNgayUtil.getTime());
        java.sql.Date denNgay = new java.sql.Date(denNgayUtil.getTime());

        List<ThongKeDoanhThu> list = controller.getDoanhThuTheoNgay(tuNgay, denNgay);

        DefaultTableModel model = (DefaultTableModel) tbldoanhthu.getModel();
        model.setRowCount(0);
        for (ThongKeDoanhThu tk : list) {
            model.addRow(new Object[]{
                tk.getNgay(),
                tk.getDoanhThu()
            });
        }

    }

//--------------------------------------------------------------------------------------------------------
    private void loadSanPhamBanChay() {
        List<ThongKeSanPhamBanChay> list = controller.getTop10SanPhamBanChay();
        DefaultTableModel model = (DefaultTableModel) tblsanphambanchay.getModel();
        model.setRowCount(0);

        for (ThongKeSanPhamBanChay sp : list) {
            model.addRow(new Object[]{
                sp.getMaSPCT(),
                sp.getTenSP(),
                sp.getSoLuongBan(),
                sp.getChatLieu(),
                sp.getTenMau(),
                sp.getMaKT(),
                sp.getSoLuongTon()
            });
        }
    }
//--------------------------------------------------------------------------------------------------------

    private void loadThongKeNhanVien() {
        List<ThongKeTheoNhanVien> list = controller.getThongKeNhanVien();

        DefaultTableModel model = (DefaultTableModel) tblthongkenhanvien.getModel();
        model.setRowCount(0);

        for (ThongKeTheoNhanVien nv : list) {
            model.addRow(new Object[]{
                nv.getMaNV(),
                nv.getTenNV(),
                nv.getSoHoaDon(),
                XDate.formatCurrency(nv.getTongDoanhThu())
            });
        }

    }
//--------------------------------------------------------------------------------------------------------

    private void capNhatTongTheoNam() {
        int nam = ycNam.getYear();
        ThongKeDoanhThuNam thongKe = controller.getTongDoanhThuTheoNam(nam);

        if (thongKe != null) {
            txttongtien.setText(XDate.formatCurrency(thongKe.getTongTien()));
            txttongsanpham.setText(String.valueOf(thongKe.getTongSanPham()));
            txttonghoadon.setText(String.valueOf(thongKe.getTongHoaDon()));
        } else {
            txttongtien.setText("0 VND");
            txttongsanpham.setText("0");
            txttonghoadon.setText("0");
        }
    }

//--------------------------------------------------------------------------------------------------------

    public class ExportExcel {

        public static void exportTableToExcel(JTable table) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Chọn nơi lưu file Excel");
            int userSelection = fileChooser.showSaveDialog(null);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                // Nếu không có đuôi .xlsx thì tự thêm
                if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".xlsx");
                }

                try (Workbook workbook = new XSSFWorkbook()) {
                    Sheet sheet = workbook.createSheet("ThongKe");

                    TableModel model = table.getModel();

                    // --- Ghi header ---
                    Row headerRow = sheet.createRow(0);
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        Cell cell = headerRow.createCell(col);
                        cell.setCellValue(model.getColumnName(col));

                        // style header
                        CellStyle style = workbook.createCellStyle();
                        Font font = workbook.createFont();
                        font.setBold(true);
                        style.setFont(font);
                        cell.setCellStyle(style);
                    }

                    // --- Ghi dữ liệu ---
                    for (int row = 0; row < model.getRowCount(); row++) {
                        Row excelRow = sheet.createRow(row + 1);
                        for (int col = 0; col < model.getColumnCount(); col++) {
                            Object value = model.getValueAt(row, col);
                            Cell cell = excelRow.createCell(col);
                            cell.setCellValue(value != null ? value.toString() : "");
                        }
                    }

                    // Auto resize cột
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        sheet.autoSizeColumn(col);
                    }

                    // --- Lưu file ---
                    try (FileOutputStream out = new FileOutputStream(fileToSave)) {
                        workbook.write(out);
                    }

                    JOptionPane.showMessageDialog(null, "Xuất Excel thành công!\n" + fileToSave.getAbsolutePath());
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Lỗi khi xuất Excel: " + ex.getMessage());
                }
            }
        }
    }

    // Không cần DefaultComboBoxModel nữa, chỉ cần set year vào JYearChooser
private void fillYearChooser() {
    int nam = ycNam.getYear();  // Lấy năm được chọn

   
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel5 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        tbnExcel = new javax.swing.JButton();
        dcTuNgay = new com.toedter.calendar.JDateChooser();
        lbltongtien = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        txttongtien = new javax.swing.JTextField();
        dcDenNgay = new com.toedter.calendar.JDateChooser();
        lbltongsp = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        txttongsanpham = new javax.swing.JTextField();
        ycNam = new com.toedter.calendar.JYearChooser();
        jTabbedPane6 = new javax.swing.JTabbedPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tbldoanhthu = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        tblsanphambanchay = new javax.swing.JTable();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane8 = new javax.swing.JScrollPane();
        tblthongkenhanvien = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();
        lbltonghd = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        txttonghoadon = new javax.swing.JTextField();

        setBackground(new java.awt.Color(102, 204, 255));
        setPreferredSize(new java.awt.Dimension(1175, 930));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Năm:");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Đến ngày:");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Từ ngày:");

        tbnExcel.setBackground(new java.awt.Color(204, 204, 204));
        tbnExcel.setText("Xuất file Excel");
        tbnExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tbnExcelActionPerformed(evt);
            }
        });

        lbltongtien.setBackground(new java.awt.Color(255, 153, 51));

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(255, 255, 255));
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("TỔNG TIỀN");

        txttongtien.setBackground(new java.awt.Color(255, 153, 102));
        txttongtien.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txttongtien.setForeground(new java.awt.Color(255, 255, 0));
        txttongtien.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        javax.swing.GroupLayout lbltongtienLayout = new javax.swing.GroupLayout(lbltongtien);
        lbltongtien.setLayout(lbltongtienLayout);
        lbltongtienLayout.setHorizontalGroup(
            lbltongtienLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lbltongtienLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(lbltongtienLayout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(txttongtien, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(37, Short.MAX_VALUE))
        );
        lbltongtienLayout.setVerticalGroup(
            lbltongtienLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lbltongtienLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(txttongtien, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lbltongsp.setBackground(new java.awt.Color(255, 153, 51));

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(255, 255, 255));
        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel25.setText("TỔNG SẢN PHẨM ĐÃ BÁN");

        txttongsanpham.setBackground(new java.awt.Color(255, 153, 102));
        txttongsanpham.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txttongsanpham.setForeground(new java.awt.Color(255, 255, 0));
        txttongsanpham.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txttongsanpham.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttongsanphamActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout lbltongspLayout = new javax.swing.GroupLayout(lbltongsp);
        lbltongsp.setLayout(lbltongspLayout);
        lbltongspLayout.setHorizontalGroup(
            lbltongspLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lbltongspLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, 306, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, lbltongspLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(txttongsanpham, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29))
        );
        lbltongspLayout.setVerticalGroup(
            lbltongspLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lbltongspLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(txttongsanpham, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(31, Short.MAX_VALUE))
        );

        tbldoanhthu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Ngày", "Doanh thu"
            }
        ));
        jScrollPane6.setViewportView(tbldoanhthu);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("DOANH THU");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 1101, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(316, 316, 316)
                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 482, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(307, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 405, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(48, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel1);

        jTabbedPane6.addTab("Doanh thu", jScrollPane1);

        tblsanphambanchay.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã SPCT", "Tên SP", "Số lượng bán", "Chất liệu", "Tên màu", "Mã kích thước", "Số lượng"
            }
        ));
        jScrollPane7.setViewportView(tblsanphambanchay);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("THÔNG TIN SẢN PHẨM BÁN CHẠY");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.DEFAULT_SIZE, 1107, Short.MAX_VALUE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(561, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel7)
                .addGap(26, 26, 26)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 391, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
        );

        jScrollPane2.setViewportView(jPanel2);

        jTabbedPane6.addTab("Sản phẩm bán chạy", jScrollPane2);

        tblthongkenhanvien.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Mã NV	", "Tên NV	", "Số hóa đơn	", "Tổng doanh thu  "
            }
        ));
        jScrollPane8.setViewportView(tblthongkenhanvien);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("THỐNG KÊ THEO NHÂN VIÊN");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 1105, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 1105, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(563, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel9)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 399, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(48, Short.MAX_VALUE))
        );

        jScrollPane4.setViewportView(jPanel3);

        jTabbedPane6.addTab("Thống kê nhân viên", jScrollPane4);

        lbltonghd.setBackground(new java.awt.Color(255, 153, 51));

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(255, 255, 255));
        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel24.setText("TỔNG HÓA ĐƠN");

        txttonghoadon.setBackground(new java.awt.Color(255, 153, 102));
        txttonghoadon.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txttonghoadon.setForeground(new java.awt.Color(255, 255, 0));
        txttonghoadon.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        javax.swing.GroupLayout lbltonghdLayout = new javax.swing.GroupLayout(lbltonghd);
        lbltonghd.setLayout(lbltonghdLayout);
        lbltonghdLayout.setHorizontalGroup(
            lbltonghdLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lbltonghdLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel24, javax.swing.GroupLayout.DEFAULT_SIZE, 294, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, lbltonghdLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(txttonghoadon, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );
        lbltonghdLayout.setVerticalGroup(
            lbltonghdLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lbltonghdLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(txttonghoadon, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jTabbedPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 1124, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lbltongtien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(49, 49, 49)
                                .addComponent(lbltongsp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(49, 49, 49)
                                .addComponent(lbltonghd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(34, 34, 34)
                                .addComponent(ycNam, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(91, 91, 91)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(dcTuNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(65, 65, 65)
                                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(dcDenNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(tbnExcel)
                                .addGap(30, 30, 30)))))
                .addContainerGap(45, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbltongsp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbltongtien, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbltonghd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 153, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(dcTuNgay, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dcDenNgay, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel15)
                    .addComponent(jLabel5)
                    .addComponent(jLabel8)
                    .addComponent(tbnExcel, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                    .addComponent(ycNam, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jTabbedPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 509, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void tbnExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tbnExcelActionPerformed
        ExportExcel.exportTableToExcel(tbldoanhthu);
    }//GEN-LAST:event_tbnExcelActionPerformed

    private void txttongsanphamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttongsanphamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txttongsanphamActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser dcDenNgay;
    private com.toedter.calendar.JDateChooser dcTuNgay;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JTabbedPane jTabbedPane6;
    private javax.swing.JPanel lbltonghd;
    private javax.swing.JPanel lbltongsp;
    private javax.swing.JPanel lbltongtien;
    private javax.swing.JTable tbldoanhthu;
    private javax.swing.JTable tblsanphambanchay;
    private javax.swing.JTable tblthongkenhanvien;
    private javax.swing.JButton tbnExcel;
    private javax.swing.JTextField txttonghoadon;
    private javax.swing.JTextField txttongsanpham;
    private javax.swing.JTextField txttongtien;
    private com.toedter.calendar.JYearChooser ycNam;
    // End of variables declaration//GEN-END:variables
}
