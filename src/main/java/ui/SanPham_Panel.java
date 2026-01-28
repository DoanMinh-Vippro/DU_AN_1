package ui;

import controller.SanPhamController;
import dao.ChatLieuDAO;
import dao.KichThuocDAO;
import dao.MauSacDAO;
import dao.SanPhamCTDAO;
import dao.SanPhamDAO;
import dao.ThuongHieuDAO;
import dao.XuatXuDAO;
import entity.ChatLieu;
import entity.KichThuoc;
import entity.MauSac;
import entity.SanPham;
import entity.SanPhamCT;
import entity.ThuongHieu;
import entity.XuatXu;
import dao.BanHangDAO;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class SanPham_Panel extends javax.swing.JPanel {
    SanPhamController spl;
    DefaultTableModel defaultTableModel = new DefaultTableModel();
    DefaultTableModel model = new DefaultTableModel();
    DefaultTableModel tableModel = new DefaultTableModel();
    List<SanPham> list = new ArrayList<>();
    List<SanPhamCT> lct = new ArrayList<>();
    List<MauSac> lms = new ArrayList<>();
    List<XuatXu> lxx = new ArrayList<>();
    List<ChatLieu> lcl = new ArrayList<>();
    List<KichThuoc> lkt = new ArrayList<>();
    SanPhamDAO spDAO = new SanPhamDAO();
    SanPhamCTDAO spctDAO = new SanPhamCTDAO();
    ThuongHieuDAO thDAO = new ThuongHieuDAO();
    XuatXuDAO xxDAO = new XuatXuDAO();
    MauSacDAO msDAO = new MauSacDAO();
    KichThuocDAO ktDAO = new KichThuocDAO();
    ChatLieuDAO clDAO = new ChatLieuDAO();
    BanHangDAO bhDAO = new BanHangDAO();
    BanHangPanel1 bhUI;

    public SanPham_Panel() {
        initComponents();
        bhUI = new BanHangPanel1();
        txtTenThuocTinh.setEditable(false);
        txtMaSP2.setEditable(false);
        tblSanPham.setDefaultEditor(Object.class, null);

        spl = new SanPhamController(tblSanPham, txtMaSP, txtSP, txtMoTa, txtSearchSP, 
                                    btnThem, btnSua, btnXoa, btnLammoi, cboTH, cboMauSac);
        
        list = spDAO.getAll();
        lct = spctDAO.getAll();
        
        loadTable(spDAO.getAll());
        loadTableCT(lct);
        clearTable();
        loadCboSP();
        loadCboTH();
        loadCboXX();
        loadCboMS();
        loadCboCL();
        fillTxt(0);
        fillTxtCT(0);
        loadCboKT();
        
    }

    private void loadCboTH(){
        List<ThuongHieu> lth = thDAO.getAll();
        cboTH.removeAllItems();
        for (ThuongHieu th : lth) {
            cboTH.addItem(th.getTenTH());
        }
    }

    private void loadCboXX(){
        List<XuatXu> lxx = xxDAO.getAll();
        cboXX.removeAllItems();
        for (XuatXu xx : lxx) {
            cboXX.addItem(xx.getTenXX());
        }
    }

    private void loadCboSP(){
        List<SanPham> sp = spDAO.getAll();
        cboSP.removeAllItems();
        for (SanPham s : sp) {
            cboSP.addItem(s.getTenSP());
        }
    }

    private void loadCboMS(){
        List<MauSac> ms = msDAO.getAll();
        cboMauSac.removeAllItems();
        for (MauSac m : ms) {
            cboMauSac.addItem(m.getTenMau());
        }
    }
    private void loadCboKT(){
        List<KichThuoc> kt = ktDAO.getAll();
        cboKT.removeAllItems();
        for (KichThuoc k : kt) {
            cboKT.addItem(k.getMaKT());
        }
    }
    private void loadCboCL(){
        List<ChatLieu> c = clDAO.getAll();
        cboCL.removeAllItems();
        for (ChatLieu cl : c) {
            cboCL.addItem(cl.getTenChatLieu());
        }
    }
        private void clearTable() {
    tableModel = (DefaultTableModel) tblThuocTinh.getModel();
    tableModel.setRowCount(0);
}

    private void loadTableCT(List<SanPhamCT> lct) {
    model = (DefaultTableModel) tblSanphamCT.getModel();
    model.setRowCount(0);
    for (SanPhamCT s : lct) {
        model.addRow(new Object[]{
            s.getMaSPCT(),
            s.getMaSP(),
            spDAO.findByID(s.getMaSP()).getTenSP(),
            ktDAO.findByID(s.getMaKT()).getMaKT(),
            msDAO.findByID(s.getMaMAUSAC()).getTenMau(),
            s.getChieuDaiTayCam(),
            s.getChieuDaiDayDeo(),
            s.getTongChieuDai(),
            clDAO.findByID(s.getChatLieu()).getTenChatLieu(),
            s.getTrongLuong(),
            s.getDonGia(),
            s.getSoLuong(), // Vẫn hiển thị số lượng thực tế
            // Nếu số lượng = 0 → luôn là "Hết Hàng", ngược lại thì theo trạng thái
            s.getSoLuong() == 0 ? "Hết Hàng" : (s.isTrangThai() ? "Còn Hàng" : "Hết Hàng")
        });
    }
}


    private void loadTable(List<SanPham> l){
        defaultTableModel = (DefaultTableModel) tblSanPham.getModel();
        defaultTableModel.setRowCount(0);
        list = spDAO.getAll();
        for (SanPham sp : l) {
            defaultTableModel.addRow(new Object[]{
                sp.getMaSP(),
                sp.getTenSP(),
                sp.getMoTa(),
                thDAO.findByID(sp.getMaTH()).getTenTH(),
                xxDAO.findByID(sp.getMaXX()).getTenXX(),
            });
        }
    }

    private void fillTxt(int index){
        SanPham s = list.get(index);
        txtMaSP.setText(String.valueOf(s.getMaSP()));
        txtSP.setText(s.getTenSP());
        txtMoTa.setText(s.getMoTa());
        cboTH.setSelectedItem(thDAO.findByID(s.getMaTH()).getTenTH());
        cboXX.setSelectedItem(xxDAO.findByID(s.getMaXX()).getTenXX());
    }

private void timKiemSanPham() {
    String keyword = txtSearchSP.getText().trim();
    if (keyword.isEmpty()) {
        keyword = null; // để câu SQL load toàn bộ
    }
    List<SanPham> list = spDAO.search(keyword);
    defaultTableModel.setRowCount(0); // Xóa dữ liệu cũ

    for (SanPham sp : list) {
        String tenTH = "Không xác định";
        if (sp.getMaTH() != 0) {
            var th = thDAO.findByID(sp.getMaTH());
            if (th != null) tenTH = th.getTenTH();
        }

        String tenXX = "Không xác định";
        if (sp.getMaXX() != 0) {
            var xx = xxDAO.findByID(sp.getMaXX());
            if (xx != null) tenXX = xx.getTenXX();
        }

        defaultTableModel.addRow(new Object[]{
            sp.getMaSP(),
            sp.getTenSP(),
            sp.getMoTa(),
            tenTH,
            tenXX
        });
    }
}

    private void fillTxtCT(int index){
    SanPhamCT ct = lct.get(index);

    txtSPCT.setText(String.valueOf(ct.getMaSPCT()));
    txtMaSP2.setText(ct.getMaSP());
    cboSP.setSelectedItem(spDAO.findByID(ct.getMaSP()).getTenSP());
    cboMauSac.setSelectedItem(msDAO.findByID(ct.getMaMAUSAC()).getTenMau());
    cboKT.setSelectedItem(ktDAO.findByID(ct.getMaKT()));
    txtSoluong.setText(String.valueOf(ct.getSoLuong()));
    txtDongia.setText(String.valueOf(ct.getDonGia()));
    txtTaycam.setText(String.valueOf(ct.getChieuDaiTayCam()));
    txtDaydeo.setText(String.valueOf(ct.getChieuDaiDayDeo()));
    txtTongCD.setText(String.valueOf(ct.getTongChieuDai()));
    cboCL.setSelectedItem(clDAO.findByID(ct.getChatLieu()).getTenChatLieu());
    txtTrongluong.setText(String.valueOf(ct.getTrongLuong()));

    // Trạng thái: nếu số lượng = 0 thì luôn là hết hàng
    if (ct.getSoLuong() == 0) {
        rdoHet.setSelected(true);
    } else {
        if (ct.isTrangThai()) {
            rdoCon.setSelected(true);
        } else {
            rdoHet.setSelected(true);
        }
    }
}


    private SanPhamCT getValue() {
    try {
        // Kiểm tra rỗng
        if (txtSPCT.getText().trim().isEmpty()
                || txtSoluong.getText().trim().isEmpty()
                || txtDongia.getText().trim().isEmpty()
                || txtTaycam.getText().trim().isEmpty()
                || txtDaydeo.getText().trim().isEmpty()
                || txtTongCD.getText().trim().isEmpty()
                || txtTrongluong.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin.");
            return null;
        }
        
        // ✅ Kiểm tra định dạng mã SPCT: CT + 2 chữ số trở lên
String maSPCTInput = txtSPCT.getText().trim();
if (!maSPCTInput.matches("^CT\\d{2,}$")) {
    JOptionPane.showMessageDialog(this, "Mã SPCT phải có định dạng CTxx (ví dụ: CT01, CT100).");
    return null;
}
        
        // Parse và kiểm tra giá trị không âm
        int soLuong = Integer.parseInt(txtSoluong.getText().trim());
        if (soLuong < 0) {
            JOptionPane.showMessageDialog(this, "Số lượng không được âm.");
            return null;
        }

        BigDecimal donGia = new BigDecimal(txtDongia.getText().trim());
        if (donGia.compareTo(BigDecimal.ZERO) < 0) {
            JOptionPane.showMessageDialog(this, "Đơn giá không được âm.");
            return null;
        }

        int chieuDaiTayCam = Integer.parseInt(txtTaycam.getText().trim());
        if (chieuDaiTayCam < 0) {
            JOptionPane.showMessageDialog(this, "Chiều dài tay cầm không được âm.");
            return null;
        }

        int chieuDaiDayDeo = Integer.parseInt(txtDaydeo.getText().trim());
        if (chieuDaiDayDeo < 0) {
            JOptionPane.showMessageDialog(this, "Chiều dài dây đeo không được âm.");
            return null;
        }

        int tongChieuDai = Integer.parseInt(txtTongCD.getText().trim());
        if (tongChieuDai < 0) {
            JOptionPane.showMessageDialog(this, "Tổng chiều dài không được âm.");
            return null;
        }

        float trongLuong = Float.parseFloat(txtTrongluong.getText().trim());
        if (trongLuong < 0) {
            JOptionPane.showMessageDialog(this, "Trọng lượng không được âm.");
            return null;
        }

        // Lấy dữ liệu từ các ComboBox và Field khác
        String maSPCT = txtSPCT.getText().trim();
        String maSP = spDAO.getIdByName(cboSP.getSelectedItem().toString()).getMaSP();
        int maTH = thDAO.getIdByName(cboTH.getSelectedItem().toString()).getMaTH();
        int maXX = xxDAO.getIdByName(cboXX.getSelectedItem().toString()).getMaXX();
        int maMS = msDAO.getIdByName(cboMauSac.getSelectedItem().toString()).getMaMAUSAC();
        int maCL = clDAO.getIdByName(cboCL.getSelectedItem().toString()).getChatLieu();
        String maKT = cboKT.getSelectedItem().toString();

        // Sửa: set trạng thái dựa vào số lượng, nếu số lượng == 0 thì hết hàng
        boolean trangThai = soLuong > 0 ? rdoCon.isSelected() : false;

        return new SanPhamCT(maSPCT, maSP, maKT, maMS, chieuDaiTayCam,
                             chieuDaiDayDeo, tongChieuDai, maCL,
                             trongLuong, donGia, soLuong, trangThai);
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đúng định dạng số.");
        return null;
    }
}





    // Hàm lọc theo combobox SP + Màu
    private void locSanPhamCT() {
        String tenSP = cboSP.getSelectedItem() != null ? cboSP.getSelectedItem().toString() : "";
        String tenMau = cboMauSac.getSelectedItem() != null ? cboMauSac.getSelectedItem().toString() : "";
        List<SanPhamCT> listLoc = spctDAO.searchByMauSac(tenMau);
        loadTableCT(listLoc);
    }

private void timKiem() {
    String keyword = txtSearchCT.getText().trim();
    if (keyword.isEmpty()) {
        keyword = null;
    }
    List<SanPhamCT> list = bhDAO.search(keyword);
    model.setRowCount(0); // Xóa dữ liệu cũ

    for (SanPhamCT s : list) {
        // Lấy tên từ các DAO phụ
        String tenSP = "Không xác định";
        if (s.getMaSP() != null && !s.getMaSP().trim().isEmpty()) {
            var sp = spDAO.findByID(s.getMaSP());
            if (sp != null) tenSP = sp.getTenSP();
        }

        String tenMau = "Không xác định";
        if (s.getMaMAUSAC() != 0) {
            var ms = msDAO.findByID(s.getMaMAUSAC());
            if (ms != null) tenMau = ms.getTenMau();
        }

        String tenChatLieu = "Không xác định";
        if (s.getChatLieu() != 0) {
            var cl = clDAO.findByID(s.getChatLieu());
            if (cl != null) tenChatLieu = cl.getTenChatLieu();
        }

        String maKT = s.getMaKT() != null ? s.getMaKT() : "Không xác định";

        // Thêm dữ liệu vào bảng
        model.addRow(new Object[]{
            s.getMaSPCT(),
            tenSP,
            maKT,
            tenMau,
            s.getChieuDaiTayCam(),
            s.getChieuDaiDayDeo(),
            s.getTongChieuDai(),
            tenChatLieu,
            s.getTrongLuong(),
            s.getDonGia(),
            s.getSoLuong(),
            s.isTrangThai() ? "Còn Hàng" : "Hết Hàng"
        });
    }
}


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLammoi = new javax.swing.JButton();
        txtMaSP = new javax.swing.JTextField();
        txtSP = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtMoTa = new javax.swing.JTextPane();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSanPham = new javax.swing.JTable();
        txtSearchSP = new javax.swing.JTextField();
        cboTH = new javax.swing.JComboBox<>();
        cboXX = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txtTaycam = new javax.swing.JTextField();
        txtDongia = new javax.swing.JTextField();
        txtDaydeo = new javax.swing.JTextField();
        txtTongCD = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        txtTrongluong = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        rdoCon = new javax.swing.JRadioButton();
        rdoHet = new javax.swing.JRadioButton();
        txtSPCT = new javax.swing.JTextField();
        cboKT = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        txtSoluong = new javax.swing.JTextField();
        cboCL = new javax.swing.JComboBox<>();
        cboSP = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();
        txtMaSP2 = new javax.swing.JTextField();
        cboMauSac = new javax.swing.JComboBox<>();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        txtSearchCT = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel24 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblSanphamCT = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        rdoMS = new javax.swing.JRadioButton();
        rdoChatLieu = new javax.swing.JRadioButton();
        rdoKT = new javax.swing.JRadioButton();
        rdoXX = new javax.swing.JRadioButton();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        txtThuocTinh = new javax.swing.JTextField();
        txtTenThuocTinh = new javax.swing.JTextField();
        btnThemThuocTinh = new javax.swing.JButton();
        btnSuaThuocTinh = new javax.swing.JButton();
        btnXoaThuocTinh = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        rdoAll = new javax.swing.JRadioButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblThuocTinh = new javax.swing.JTable();

        setBackground(new java.awt.Color(102, 204, 255));

        jTabbedPane1.setBackground(new java.awt.Color(204, 204, 204));
        jTabbedPane1.setPreferredSize(new java.awt.Dimension(1175, 930));

        jPanel4.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Mã Sản Phẩm:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Tên Sản Phẩm:");

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        btnThem.setBackground(new java.awt.Color(204, 204, 204));
        btnThem.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnThem.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/plus_2623098.png"))); // NOI18N
        btnThem.setText("Thêm SP");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });

        btnSua.setBackground(new java.awt.Color(204, 204, 204));
        btnSua.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/exchange_1156675 (1).png"))); // NOI18N
        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });

        btnXoa.setBackground(new java.awt.Color(204, 204, 204));
        btnXoa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnXoa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/trash-bin_7760012.png"))); // NOI18N
        btnXoa.setText("Xóa SP");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        btnLammoi.setBackground(new java.awt.Color(204, 204, 204));
        btnLammoi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLammoi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/refresh_4595276.png"))); // NOI18N
        btnLammoi.setText("Làm Mới");
        btnLammoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLammoiActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnThem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnSua, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLammoi, javax.swing.GroupLayout.DEFAULT_SIZE, 115, Short.MAX_VALUE))
                .addGap(30, 30, 30))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28))
        );

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel20.setText("Mo Ta");

        jScrollPane3.setViewportView(txtMoTa);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(15, 15, 15))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel20)
                            .addComponent(jLabel2))
                        .addGap(18, 18, 18)))
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(txtMaSP, javax.swing.GroupLayout.DEFAULT_SIZE, 261, Short.MAX_VALUE)
                    .addComponent(txtSP)
                    .addComponent(jScrollPane3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtMaSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(29, 29, 29)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel20)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblSanPham.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã Sản Phẩm", "Tên Sản Phẩm", "Mo Ta", "Thương Hiệu", "Xuất Xứ"
            }
        ));
        tblSanPham.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSanPhamMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSanPham);

        txtSearchSP.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        txtSearchSP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchSPActionPerformed(evt);
            }
        });
        txtSearchSP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchSPKeyReleased(evt);
            }
        });

        cboTH.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboTH.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboTHItemStateChanged(evt);
            }
        });

        cboXX.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboXX.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboXXItemStateChanged(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Thương Hiệu");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("Xuất Xứ");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel25.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/search_1072154.png"))); // NOI18N
        jLabel25.setText("Tìm kiếm");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboTH, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 188, Short.MAX_VALUE)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cboXX, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(134, 134, 134))
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(89, 89, 89)
                        .addComponent(jLabel25)
                        .addGap(18, 18, 18)
                        .addComponent(txtSearchSP, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 870, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(131, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addGap(58, 58, 58)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboTH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboXX, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9))
                .addGap(72, 72, 72)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearchSP, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel25))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(109, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Sản Phẩm", jPanel1);

        jPanel7.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel6.setText("Mã Sản Phẩm Chi Tiết");

        jLabel7.setText("Tên SP");

        jLabel10.setText("Kích Thước");

        jLabel11.setText("Màu Sắc");

        jLabel12.setText("Đơn Giá");

        jLabel13.setText("Chiều Dài Tay Cầm");

        jLabel14.setText("Chiều Dài Dây Đeo ");

        jLabel15.setText("Tổng Chiều Dài");

        jLabel16.setText("Chất Liệu");

        jLabel17.setText("Trọng Lượng");

        jLabel19.setText("Trạng Thái");

        buttonGroup1.add(rdoCon);
        rdoCon.setText("Còn Hàng");

        buttonGroup1.add(rdoHet);
        rdoHet.setText("Hết Hàng");

        txtSPCT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSPCTActionPerformed(evt);
            }
        });

        cboKT.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboKT.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboKTItemStateChanged(evt);
            }
        });
        cboKT.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cboKTMouseClicked(evt);
            }
        });

        jLabel18.setText("Số Lượng");

        txtSoluong.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSoluongKeyReleased(evt);
            }
        });

        cboCL.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboCL.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboCLItemStateChanged(evt);
            }
        });

        cboSP.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboSP.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboSPItemStateChanged(evt);
            }
        });
        cboSP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cboSPMouseClicked(evt);
            }
        });
        cboSP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboSPActionPerformed(evt);
            }
        });

        jLabel23.setText("Mã Sản Phẩm");

        txtMaSP2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMaSP2ActionPerformed(evt);
            }
        });

        cboMauSac.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboMauSac.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cboMauSacItemStateChanged(evt);
            }
        });
        cboMauSac.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cboMauSacMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jLabel16)
                    .addComponent(jLabel7)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11)
                    .addComponent(jLabel23))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtMaSP2)
                    .addComponent(cboSP, 0, 209, Short.MAX_VALUE)
                    .addComponent(cboKT, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtSPCT)
                    .addComponent(cboCL, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cboMauSac, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel14, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel15, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addGap(26, 26, 26)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtTaycam, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                            .addComponent(txtDongia)
                            .addComponent(txtDaydeo)
                            .addComponent(txtTongCD)))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(jLabel19)
                                .addGap(26, 26, 26)
                                .addComponent(rdoCon)
                                .addGap(18, 18, 18)
                                .addComponent(rdoHet))
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel18)
                                    .addComponent(jLabel17))
                                .addGap(27, 27, 27)
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtTrongluong, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                                        .addComponent(txtSoluong, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(2, 2, 2)))))))
                .addGap(85, 85, 85))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtDongia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(txtSPCT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel13)
                            .addComponent(txtTaycam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel23)
                            .addComponent(txtMaSP2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)))
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel14)
                            .addComponent(txtDaydeo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel15)
                            .addComponent(txtTongCD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel18)
                            .addComponent(txtSoluong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtTrongluong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel17)))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(cboSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(cboKT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(cboMauSac, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel16)
                            .addComponent(cboCL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(rdoCon)
                    .addComponent(rdoHet))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jPanel8.setBackground(new java.awt.Color(204, 204, 204));
        jPanel8.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jPanel9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        txtSearchCT.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSearchCT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchCTActionPerformed(evt);
            }
        });
        txtSearchCT.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchCTKeyReleased(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(204, 204, 204));
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/plus_2623098.png"))); // NOI18N
        jButton1.setText("Them");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(204, 204, 204));
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/exchange_1156675 (1).png"))); // NOI18N
        jButton2.setText("Sua");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(204, 204, 204));
        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/trash-bin_7760012.png"))); // NOI18N
        jButton3.setText("Xoa");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel24.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel24.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/search_1072154.png"))); // NOI18N
        jLabel24.setText("Tìm Kiếm");

        jButton4.setBackground(new java.awt.Color(204, 204, 204));
        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/refresh_4595276.png"))); // NOI18N
        jButton4.setText("Làm Mới");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(jLabel24)
                .addGap(18, 18, 18)
                .addComponent(txtSearchCT, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(74, 74, 74)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(52, 52, 52)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4))
                .addGap(280, 280, 280))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtSearchCT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel24)))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Lọc sản phảm chi tiết");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        tblSanphamCT.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã Sản Phẩm Chi Tiết", "Mã Sản Phẩm", "Sản Phẩm", "Kích thước", "Màu sắc", "Tay cầm", "Dây đeo", "Tổng chiều dài", "Chất liệu", "Trọng lượng", "Đơn giá", "Số lượng", "Trạng Thái"
            }
        ));
        tblSanphamCT.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSanphamCTMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblSanphamCT);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Danh Mục Sản Phẩm");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Thông Tin Sản Phẩm");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 942, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addGap(6, 6, 6)
                                    .addComponent(jLabel3)
                                    .addGap(801, 801, 801))
                                .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addContainerGap(96, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44))
        );

        jTabbedPane1.addTab("Sản Phẩm Chi Tiết", jPanel2);

        jPanel11.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        buttonGroup1.add(rdoMS);
        rdoMS.setText("Màu Sắc");
        rdoMS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                rdoMSMouseClicked(evt);
            }
        });
        rdoMS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoMSActionPerformed(evt);
            }
        });

        buttonGroup1.add(rdoChatLieu);
        rdoChatLieu.setText("Chất Liệu");
        rdoChatLieu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                rdoChatLieuMouseClicked(evt);
            }
        });

        buttonGroup1.add(rdoKT);
        rdoKT.setText("Kích Thước ");
        rdoKT.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                rdoKTMouseClicked(evt);
            }
        });

        buttonGroup1.add(rdoXX);
        rdoXX.setText("Xuất Xứ");
        rdoXX.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                rdoXXMouseClicked(evt);
            }
        });
        rdoXX.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdoXXActionPerformed(evt);
            }
        });

        jLabel21.setText("Tên Thuộc Tính");

        jLabel22.setText("Loại Thuộc Tính");

        txtThuocTinh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtThuocTinhActionPerformed(evt);
            }
        });

        txtTenThuocTinh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTenThuocTinhActionPerformed(evt);
            }
        });

        btnThemThuocTinh.setBackground(new java.awt.Color(204, 204, 204));
        btnThemThuocTinh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/plus_2623098.png"))); // NOI18N
        btnThemThuocTinh.setText("Thêm");
        btnThemThuocTinh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemThuocTinhActionPerformed(evt);
            }
        });

        btnSuaThuocTinh.setBackground(new java.awt.Color(204, 204, 204));
        btnSuaThuocTinh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/exchange_1156675 (1).png"))); // NOI18N
        btnSuaThuocTinh.setText("Sửa");
        btnSuaThuocTinh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaThuocTinhActionPerformed(evt);
            }
        });

        btnXoaThuocTinh.setBackground(new java.awt.Color(204, 204, 204));
        btnXoaThuocTinh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/trash-bin_7760012.png"))); // NOI18N
        btnXoaThuocTinh.setText("Xóa");
        btnXoaThuocTinh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaThuocTinhActionPerformed(evt);
            }
        });

        jButton8.setBackground(new java.awt.Color(204, 204, 204));
        jButton8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/refresh_4595276.png"))); // NOI18N
        jButton8.setText("Làm Mới");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        buttonGroup1.add(rdoAll);
        rdoAll.setText("Tất Cả");
        rdoAll.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                rdoAllMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addComponent(rdoKT)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(rdoChatLieu)
                            .addComponent(rdoMS))
                        .addGap(64, 64, 64)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(rdoXX)
                            .addComponent(rdoAll))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel11Layout.createSequentialGroup()
                                .addComponent(jLabel21)
                                .addGap(18, 18, 18)
                                .addComponent(txtThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel11Layout.createSequentialGroup()
                                .addComponent(jLabel22)
                                .addGap(18, 18, 18)
                                .addComponent(txtTenThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(90, 90, 90)))
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnXoaThuocTinh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnThemThuocTinh))
                .addGap(42, 42, 42)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnSuaThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(51, 51, 51))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGap(62, 62, 62)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnThemThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSuaThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(28, 28, 28)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnXoaThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel11Layout.createSequentialGroup()
                                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(rdoMS)
                                    .addComponent(rdoAll))
                                .addGap(28, 28, 28)
                                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(rdoChatLieu)
                                    .addComponent(rdoXX)))
                            .addGroup(jPanel11Layout.createSequentialGroup()
                                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel21)
                                    .addComponent(txtThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel22)
                                    .addComponent(txtTenThuocTinh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(18, 18, 18)
                        .addComponent(rdoKT)))
                .addContainerGap(65, Short.MAX_VALUE))
        );

        tblThuocTinh.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Stt", "Tên Thuộc Tính", "Loại Thuộc Tính"
            }
        ));
        tblThuocTinh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblThuocTinhMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblThuocTinh);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel11, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGap(0, 120, Short.MAX_VALUE)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 892, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(32, 32, 32))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(203, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Thuộc Tính Sản Phẩm", jPanel10);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1050, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 747, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(37, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void tblSanPhamMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSanPhamMouseClicked
    int index = tblSanPham.getSelectedRow();
        if (index < 0) return; // Không chọn dòng nào thì thoát

        if (evt.getClickCount() == 1) {
            // Click 1 lần -> Fill dữ liệu + combobox đúng giá trị
            fillTxt(index);
        } 
        else if (evt.getClickCount() == 2) {
            // Double click -> Load chi tiết
            String tenSP = tblSanPham.getValueAt(index, 1).toString();
            List<SanPhamCT> listCT = spctDAO.searchByTenSP(tenSP);
            loadTableCT(listCT);
            jTabbedPane1.setSelectedIndex(1);
        }
    
    }//GEN-LAST:event_tblSanPhamMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
int confirm = JOptionPane.showConfirmDialog(this,
        "Bạn có muốn thêm sản phẩm này không?",
        "Xác nhận thêm sản phẩm",
        JOptionPane.YES_NO_OPTION);

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            String maSP = txtMaSP.getText().trim();

            // Check trống
            if (maSP.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mã sản phẩm!");
                return;
            }

            // Check trùng mã
            if (spDAO.getByMaSP(maSP) != null) {
                JOptionPane.showMessageDialog(this, "Mã sản phẩm đã tồn tại!");
                return;
            }

            // Gọi Controller
            if (spl.btnThem()) {  // chỉ hiện thông báo khi trả về true
                loadTable(spDAO.getAll()); 
                loadCboSP();
                JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thất bại: " + ex.getMessage());
        }
    }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        int index = tblSanPham.getSelectedRow();
    if (index < 0) {
        JOptionPane.showMessageDialog(this, "Chọn dòng để sửa");
        return;
    }

    // Validate rỗng
    if (txtMaSP.getText().trim().isEmpty() ||
        txtSP.getText().trim().isEmpty() ||
        txtMoTa.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin");
        return;
    }

    // Validate định dạng mã sản phẩm
    if (!txtMaSP.getText().trim().matches("^SP\\d{2,}$")) {
        JOptionPane.showMessageDialog(this, "Mã sản phẩm không đúng định dạng (VD: SP01)");
        return;
    }

    // Validate độ dài
    if (txtSP.getText().trim().length() > 50) {
        JOptionPane.showMessageDialog(this, "Tên sản phẩm không được quá 50 ký tự");
        return;
    }
    if (txtMoTa.getText().trim().length() > 255) {
        JOptionPane.showMessageDialog(this, "Mô tả không được quá 255 ký tự");
        return;
    }

    // Validate combobox
    if (cboTH.getSelectedIndex() == 0 ||
        cboXX.getSelectedIndex() == 0) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn thương hiệu và xuất xứ");
        return;
    }

    // Xác nhận sửa
    int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn sửa sản phẩm này?",
            "Xác nhận sửa",
            JOptionPane.YES_NO_OPTION);

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            spl.btnSua();
            loadTable(spDAO.getAll()); // load lại bảng sản phẩm
            loadCboSP(); // load lại cbo bên sản phẩm chi tiết
            JOptionPane.showMessageDialog(this, "Sửa thành công!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sửa thất bại: " + ex.getMessage());
        }
    }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
      int index = tblSanPham.getSelectedRow();
    if (index < 0) {
        JOptionPane.showMessageDialog(this, "Chọn dòng để xóa");
        return;
    }

    String maSP = txtMaSP.getText().trim();
    SanPham sp = spDAO.findByID(maSP);
    if (sp == null) {
        JOptionPane.showMessageDialog(this, "Sản phẩm này không tồn tại hoặc đã bị xóa");
        return;
    }

    // Kiểm tra ràng buộc khóa ngoại trước khi xóa
    if (spctDAO.existsByMaSP(maSP)) {
        JOptionPane.showMessageDialog(
            this, 
            "Không thể xóa vì sản phẩm đang tồn tại trong Sản phẩm Chi Tiết!",
            "Lỗi ràng buộc dữ liệu",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Bạn có chắc muốn xóa sản phẩm \"" + sp.getTenSP() + "\"?",
        "Xác nhận xóa",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            spl.btnXoa(); // Gọi controller để xóa sản phẩm
            loadTable(spDAO.getAll()); // Load lại bảng
            loadCboSP();
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Xóa thất bại: " + ex.getMessage());
        }
    }
    

    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLammoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLammoiActionPerformed
        loadTable(spDAO.getAll());
        txtSP.setText("");
        txtMaSP.setText("");
        txtMoTa.setText("");
        txtSearchSP.setText("");
    }//GEN-LAST:event_btnLammoiActionPerformed

    private void txtSearchSPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchSPActionPerformed
 
    }//GEN-LAST:event_txtSearchSPActionPerformed

    private void tblSanphamCTMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSanphamCTMouseClicked
int row = tblSanphamCT.getSelectedRow();
    if (row < 0) return;

    // Lấy mã SPCT từ bảng tại dòng được chọn
    String maSPCT = tblSanphamCT.getValueAt(row, 0).toString();

    // Tìm đối tượng SanPhamCT tương ứng trong lct
    for (int i = 0; i < lct.size(); i++) {
        if (lct.get(i).getMaSPCT().equalsIgnoreCase(maSPCT)) {
            fillTxtCT(i); // Chỉ gọi fill nếu tìm đúng index trong lct
            break;
        }
    }

    }//GEN-LAST:event_tblSanphamCTMouseClicked

    private void txtSPCTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSPCTActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSPCTActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
int confirm = JOptionPane.showConfirmDialog(
    this,
    "Bạn có chắc muốn thêm sản phẩm này không?",
    "Xác nhận",
    JOptionPane.YES_NO_OPTION
);

if (confirm == JOptionPane.YES_OPTION) {
    SanPhamCT c = getValue();
    if (c == null) return;

    // 🟡 Tự động đặt trạng thái dựa vào số lượng
    if (c.getSoLuong() == 0) {
        c.setTrangThai(false); // Hết hàng
    } else {
        c.setTrangThai(true);  // Còn hàng
    }

    // 1A. Validate trùng MaSPCT
    for (SanPhamCT spct : lct) {
        if (spct.getMaSPCT().equalsIgnoreCase(c.getMaSPCT())) {
            JOptionPane.showMessageDialog(this, "Mã sản phẩm chi tiết đã tồn tại!");
            return;
        }
    }

    // 1B. Validate trùng các thuộc tính chính
    for (SanPhamCT spct : lct) {
        boolean same =
            spct.getMaSP().equals(c.getMaSP()) &&
            spct.getMaMAUSAC() == c.getMaMAUSAC() &&
            (spct.getMaKT() == null ? c.getMaKT() == null : spct.getMaKT().equals(c.getMaKT())) &&
            spct.getChatLieu() == c.getChatLieu() &&
            spct.getChieuDaiTayCam() == c.getChieuDaiTayCam() &&
            spct.getChieuDaiDayDeo() == c.getChieuDaiDayDeo() &&
            spct.getTongChieuDai() == c.getTongChieuDai() &&
            Float.compare(spct.getTrongLuong(), c.getTrongLuong()) == 0;

        if (same) {
            JOptionPane.showMessageDialog(this, "Sản phẩm chi tiết này đã tồn tại!");
            return;
        }
    }

    // 2. Insert
    spctDAO.insert(c);

    // 3. Load lại danh sách theo MaSP vừa thêm
    lct = spctDAO.getByMaSP(c.getMaSP());
    loadTableCT(lct);

    // 4. Fill form với sản phẩm vừa thêm (vị trí cuối cùng)
    fillTxtCT(lct.size() - 1);
    bhUI.LoabTableSP(lct);

    JOptionPane.showMessageDialog(this, "Thêm thành công");
}

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
// Sự kiện nút sửa sản phẩm chi tiết
int selectedRow = tblSanphamCT.getSelectedRow();
if (selectedRow == -1) { // không chọn dòng nào
    JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm chi tiết cần sửa!");
    return;
}

String maspct = txtSPCT.getText().trim(); // giữ nguyên kiểu String
if (maspct.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Vui lòng nhập mã sản phẩm chi tiết!");
    return;
}

int confirm = JOptionPane.showConfirmDialog(
    this,
    "Bạn có chắc muốn sửa sản phẩm chi tiết có mã " + maspct + " không?",
    "Xác nhận",
    JOptionPane.YES_NO_OPTION
);

if (confirm == JOptionPane.YES_OPTION) {
    SanPhamCT c = getValue();
    if (c == null) return; // nếu getValue trả về null do lỗi validate

    // 1. Validate trùng (bỏ qua bản ghi đang sửa)
    for (SanPhamCT spct : lct) {
        boolean same = 
            !spct.getMaSPCT().equals(c.getMaSPCT()) && // bỏ qua chính nó
            spct.getMaSP().equals(c.getMaSP()) &&
            spct.getMaMAUSAC() == c.getMaMAUSAC() &&
            ((spct.getMaKT() == null && c.getMaKT() == null) || 
             (spct.getMaKT() != null && spct.getMaKT().equals(c.getMaKT()))) &&
            spct.getChatLieu() == c.getChatLieu() &&
            spct.getChieuDaiTayCam() == c.getChieuDaiTayCam() &&
            spct.getChieuDaiDayDeo() == c.getChieuDaiDayDeo() &&
            spct.getTongChieuDai() == c.getTongChieuDai() &&
            Float.compare(spct.getTrongLuong(), c.getTrongLuong()) == 0;

        if (same) {
            JOptionPane.showMessageDialog(this, "Sản phẩm chi tiết này đã tồn tại!");
            return;
        }
    }

    // 2. Nếu số lượng = 0 thì trạng thái luôn là "Hết Hàng"
    if (c.getSoLuong() == 0) {
        c.setTrangThai(false);
    }

    // 3. Update vào DB
    spctDAO.update(c);

    // 4. Load lại danh sách theo MaSP vừa sửa
    lct = spctDAO.getByMaSP(c.getMaSP());
    loadTableCT(lct);

    // 5. Fill form với sản phẩm vừa sửa
    for (int i = 0; i < lct.size(); i++) {
        if (lct.get(i).getMaSPCT().equals(c.getMaSPCT())) {
            fillTxtCT(i);
            break;
        }
    }
    bhUI.LoabTableSP(lct);

    JOptionPane.showMessageDialog(this, "Sửa thành công");
}


    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
// Kiểm tra có chọn dòng chưa
int selectedRow = tblSanphamCT.getSelectedRow();
if (selectedRow < 0) {
    JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm chi tiết cần xóa!");
    return;
}

String maspct = txtSPCT.getText().trim(); // giữ dạng String
if (maspct.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Mã sản phẩm chi tiết không hợp lệ!");
    return;
}

int confirm = JOptionPane.showConfirmDialog(
    this,
    "Bạn có chắc muốn xóa sản phẩm chi tiết có mã " + maspct + " không?",
    "Xác nhận",
    JOptionPane.YES_NO_OPTION
);

if (confirm == JOptionPane.YES_OPTION) {
    try {
        // Tốt nhất là lấy MaSPCT trực tiếp từ danh sách lct theo selectedRow, tránh sai lệch form
        SanPhamCT c = lct.get(selectedRow);
        spctDAO.delete(c); // Thực hiện xóa

        // Load lại danh sách theo sản phẩm hiện tại
        lct = spctDAO.getByMaSP(c.getMaSP());
        loadTableCT(lct);
    bhUI.LoabTableSP(lct);

        JOptionPane.showMessageDialog(this, "Xóa thành công");
    } catch (Exception ex) {
        // Kiểm tra lỗi ràng buộc từ SQL Server
        if (ex.getMessage().contains("FK__HOADON_CT__MaSPC")) {
            JOptionPane.showMessageDialog(
                this,
                "Không thể xóa sản phẩm chi tiết này vì đã được sử dụng trong hóa đơn.",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Xóa thất bại: " + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

    }//GEN-LAST:event_jButton3ActionPerformed

    private void cboTHItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboTHItemStateChanged

    }//GEN-LAST:event_cboTHItemStateChanged

    private void cboXXItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboXXItemStateChanged

    }//GEN-LAST:event_cboXXItemStateChanged

    private void tblThuocTinhMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblThuocTinhMouseClicked
        
    if (evt.getClickCount() == 1) {
        fillTxt();
    }
}

private void fillTxt() {
    int index = tblThuocTinh.getSelectedRow();
    if (index < 0) return;

    String ma = tblThuocTinh.getValueAt(index, 1).toString();
    String ten = tblThuocTinh.getValueAt(index, 2).toString();

    txtThuocTinh.setText(ma);
    txtTenThuocTinh.setText(ten);

    }//GEN-LAST:event_tblThuocTinhMouseClicked

    private void cboKTItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboKTItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cboKTItemStateChanged

    private void cboKTMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cboKTMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_cboKTMouseClicked

    private void txtThuocTinhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtThuocTinhActionPerformed
        JOptionPane.showMessageDialog(this, ERROR);
    }//GEN-LAST:event_txtThuocTinhActionPerformed

    private void txtTenThuocTinhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTenThuocTinhActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTenThuocTinhActionPerformed

    private void rdoXXActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoXXActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdoXXActionPerformed

    private void rdoMSMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_rdoMSMouseClicked
        lms = msDAO.getAll();
        loadMauSac();
    }//GEN-LAST:event_rdoMSMouseClicked

    private void rdoMSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoMSActionPerformed
      
    }//GEN-LAST:event_rdoMSActionPerformed

    private void rdoChatLieuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_rdoChatLieuMouseClicked
        lcl = clDAO.getAll();
        loadChatLieu();
    }//GEN-LAST:event_rdoChatLieuMouseClicked

    private void rdoKTMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_rdoKTMouseClicked
        lkt = ktDAO.getAll();
        loadkichthuoc();
    }//GEN-LAST:event_rdoKTMouseClicked

    private void rdoXXMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_rdoXXMouseClicked
        lxx = xxDAO.getAll();
        loadxuatxu();
    }//GEN-LAST:event_rdoXXMouseClicked

    private void rdoAllMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_rdoAllMouseClicked
        loadAllThuocTinh();
    }//GEN-LAST:event_rdoAllMouseClicked

    private void cboCLItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboCLItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cboCLItemStateChanged

    private void btnThemThuocTinhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemThuocTinhActionPerformed
String thuocTinh = txtThuocTinh.getText().trim();

    // 1. Kiểm tra đã chọn loại thuộc tính chưa
    if (!rdoMS.isSelected() && !rdoChatLieu.isSelected() && !rdoKT.isSelected() && !rdoXX.isSelected()) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn loại thuộc tính trước khi thêm!");
        return;
    }

    // 2. Kiểm tra tên thuộc tính có trống không
    if (thuocTinh.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Tên thuộc tính không được để trống!");
        return;
    }

    // 3. Kiểm tra định dạng (chỉ chứa chữ cái và khoảng trắng)
    if (!thuocTinh.matches("^[\\p{L}\\s]+$")) {
        JOptionPane.showMessageDialog(this, "Tên thuộc tính chỉ được chứa chữ cái!");
        txtThuocTinh.requestFocus();
        return;
    }

    // 4. Kiểm tra theo từng loại thuộc tính
    if (rdoMS.isSelected()) {
        String[] mauHopLe = {"đỏ", "vàng", "xanh", "đen", "trắng", "nâu", "hồng", "tím", "cam", "xám"};
        boolean hopLe = Arrays.stream(mauHopLe).anyMatch(m -> m.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Màu không hợp lệ! Vui lòng nhập như: Đỏ, Vàng, Xanh...");
            return;
        }
    } else if (rdoChatLieu.isSelected()) {
        String[] chatLieuHopLe = {"da bò", "da cá sấu", "vải", "nhựa", "kim loại", "gỗ"};
        boolean hopLe = Arrays.stream(chatLieuHopLe).anyMatch(cl -> cl.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Chất liệu không hợp lệ! Vui lòng nhập như: Da bò, Vải, Gỗ...");
            return;
        }
    } else if (rdoKT.isSelected()) {
        String[] kichThuocHopLe = {"S", "M", "L", "XL", "XXL"};
        boolean hopLe = Arrays.stream(kichThuocHopLe).anyMatch(kt -> kt.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Kích thước không hợp lệ! Chỉ chấp nhận S, M, L, XL, XXL.");
            return;
        }
    } else if (rdoXX.isSelected()) {
        String[] xuatXuHopLe = {"việt nam", "hàn quốc", "nhật bản", "trung quốc", "mỹ", "anh", "pháp", "đức"};
        boolean hopLe = Arrays.stream(xuatXuHopLe).anyMatch(xx -> xx.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Xuất xứ không hợp lệ! Vui lòng nhập tên quốc gia hợp lệ.");
            return;
        }
    }

    // 5. Xác nhận người dùng
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn thêm thuộc tính này?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
    );
    if (confirm != JOptionPane.YES_OPTION) {
        return; // Người dùng chọn No
    }

    // 6. Thêm vào DB và load lại list
    if (rdoMS.isSelected()) {
        MauSac m = new MauSac();
        m.setTenMau(thuocTinh);
        msDAO.insert(m);
        lms = msDAO.getAll();
        loadCboMS();
        loadMauSac();
    } else if (rdoChatLieu.isSelected()) {
        ChatLieu c = new ChatLieu();
        c.setTenChatLieu(thuocTinh);
        clDAO.insert(c);
        lcl = clDAO.getAll();
        loadCboCL();
        loadChatLieu();
    } else if (rdoKT.isSelected()) {
        KichThuoc k = new KichThuoc();
        k.setMaKT(thuocTinh.toUpperCase());
        ktDAO.insert(k);
        lkt = ktDAO.getAll();
        loadCboKT();
        loadkichthuoc();
    } else if (rdoXX.isSelected()) {
        XuatXu x = new XuatXu();
        x.setTenXX(thuocTinh);
        xxDAO.insert(x);
        lxx = xxDAO.getAll();
        loadCboXX();
        loadxuatxu();
    }

    // 7. Reset field và thông báo
    txtThuocTinh.setText("");
    JOptionPane.showMessageDialog(this, "Thêm thuộc tính thành công!");
    }//GEN-LAST:event_btnThemThuocTinhActionPerformed

    private void btnSuaThuocTinhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaThuocTinhActionPerformed
String thuocTinh = txtThuocTinh.getText().trim();

    // 1. Kiểm tra đã chọn loại thuộc tính chưa
    if (!rdoMS.isSelected() && !rdoChatLieu.isSelected() && !rdoKT.isSelected() && !rdoXX.isSelected()) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn loại thuộc tính trước khi sửa!");
        return;
    }

    // 2. Kiểm tra tên thuộc tính có trống không
    if (thuocTinh.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Tên thuộc tính không được để trống!");
        return;
    }

    // 3. Kiểm tra định dạng (chỉ chứa chữ cái và khoảng trắng)
    if (!thuocTinh.matches("^[\\p{L}\\s]+$")) {
        JOptionPane.showMessageDialog(this, "Tên thuộc tính chỉ được chứa chữ cái!");
        txtThuocTinh.requestFocus();
        return;
    }

    // 4. Kiểm tra theo từng loại thuộc tính
    if (rdoMS.isSelected()) {
        String[] mauHopLe = {"đỏ", "vàng", "xanh", "đen", "trắng", "nâu", "hồng", "tím", "cam", "xám"};
        boolean hopLe = Arrays.stream(mauHopLe).anyMatch(m -> m.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Màu không hợp lệ! Vui lòng nhập như: Đỏ, Vàng, Xanh...");
            return;
        }
    } else if (rdoChatLieu.isSelected()) {
        String[] chatLieuHopLe = {"da bò", "da cá sấu", "vải", "nhựa", "kim loại", "gỗ"};
        boolean hopLe = Arrays.stream(chatLieuHopLe).anyMatch(cl -> cl.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Chất liệu không hợp lệ! Vui lòng nhập như: Da bò, Vải, Gỗ...");
            return;
        }
    } else if (rdoKT.isSelected()) {
        String[] kichThuocHopLe = {"S", "M", "L", "XL", "XXL"};
        boolean hopLe = Arrays.stream(kichThuocHopLe).anyMatch(kt -> kt.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Kích thước không hợp lệ! Chỉ chấp nhận S, M, L, XL, XXL.");
            return;
        }
    } else if (rdoXX.isSelected()) {
        String[] xuatXuHopLe = {"việt nam", "hàn quốc", "nhật bản", "trung quốc", "mỹ", "anh", "pháp", "đức"};
        boolean hopLe = Arrays.stream(xuatXuHopLe).anyMatch(xx -> xx.equalsIgnoreCase(thuocTinh));
        if (!hopLe) {
            JOptionPane.showMessageDialog(this, "Xuất xứ không hợp lệ! Vui lòng nhập tên quốc gia hợp lệ.");
            return;
        }
    }

    // 5. Xác nhận người dùng
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn sửa thuộc tính này?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
    );
    if (confirm != JOptionPane.YES_OPTION) {
        return; // Người dùng chọn No
    }

    // 6. Cập nhật vào DB và load lại list
    if (rdoMS.isSelected()) {
        MauSac m = new MauSac();
        m.setTenMau(thuocTinh);
        msDAO.update(m);
        lms = msDAO.getAll();
        loadCboMS();
        loadMauSac();
    } else if (rdoChatLieu.isSelected()) {
        ChatLieu c = new ChatLieu();
        c.setTenChatLieu(thuocTinh);
        clDAO.update(c);
        lcl = clDAO.getAll();
        loadCboCL();
        loadChatLieu();
    } else if (rdoKT.isSelected()) {
        KichThuoc k = new KichThuoc();
        k.setMaKT(thuocTinh.toUpperCase()); // Ép viết hoa kích thước
        ktDAO.update(k);
        lkt = ktDAO.getAll();
        loadCboKT();
        loadkichthuoc();
    } else if (rdoXX.isSelected()) {
        XuatXu x = new XuatXu();
        x.setTenXX(thuocTinh);
        xxDAO.update(x);
        lxx = xxDAO.getAll();
        loadCboXX();
        loadxuatxu();
    }

    // 7. Reset textfield sau khi sửa
    txtThuocTinh.setText("");
    JOptionPane.showMessageDialog(this, "Sửa thuộc tính thành công!");
    }//GEN-LAST:event_btnSuaThuocTinhActionPerformed

    private void btnXoaThuocTinhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaThuocTinhActionPerformed
 
        String thuocTinh = txtThuocTinh.getText().trim();

    // 1. Kiểm tra đã chọn loại thuộc tính chưa
    if (!rdoMS.isSelected() && !rdoChatLieu.isSelected() && !rdoKT.isSelected() && !rdoXX.isSelected()) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn loại thuộc tính trước khi xóa!");
        return;
    }

    // 2. Kiểm tra tên thuộc tính có trống không
    if (thuocTinh.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Tên thuộc tính không được để trống!");
        return;
    }

    // 3. Xác nhận người dùng
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa thuộc tính này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
    );
    if (confirm != JOptionPane.YES_OPTION) {
        return; // Người dùng chọn No
    }

    // Chuẩn hóa tên nhập vào (so sánh ignore case)
    String tenTimKiem = thuocTinh.toLowerCase();

    // 4. Xóa thuộc tính từ DB (có kiểm tra đang sử dụng hay không)
    if (rdoMS.isSelected()) {
        MauSac m = msDAO.getByNameIgnoreCase(tenTimKiem);
        if (m == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy màu sắc này!");
            return;
        }
        // Check đang dùng
        if (msDAO.isMauSacInUse(m.getMaMAUSAC())) {
            JOptionPane.showMessageDialog(this, "Không thể xóa! Màu sắc này đang được sử dụng trong sản phẩm.");
            return;
        }
        msDAO.delete(m.getMaMAUSAC());
        lms = msDAO.getAll();
        loadCboMS();
        loadMauSac();

    } else if (rdoChatLieu.isSelected()) {
        ChatLieu c = clDAO.getByNameIgnoreCase(tenTimKiem);
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy chất liệu này!");
            return;
        }
        if (clDAO.isChatLieuInUse(c.getChatLieu())) {
            JOptionPane.showMessageDialog(this, "Không thể xóa! Chất liệu này đang được sử dụng trong sản phẩm.");
            return;
        }
        clDAO.delete(c);
        lcl = clDAO.getAll();
        loadCboCL();
        loadChatLieu();

    } else if (rdoKT.isSelected()) {
        KichThuoc k = ktDAO.getByNameIgnoreCase(tenTimKiem);
        if (k == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy kích thước này!");
            return;
        }
        if (ktDAO.isKichThuocInUse(k.getMaKT())) {
            JOptionPane.showMessageDialog(this, "Không thể xóa! Kích thước này đang được sử dụng trong sản phẩm.");
            return;
        }
        ktDAO.delete(k.getMaKT());
        lkt = ktDAO.getAll();
        loadCboKT();
        loadkichthuoc();

    } else if (rdoXX.isSelected()) {
        XuatXu x = xxDAO.getByNameIgnoreCase(tenTimKiem);
        if (x == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy xuất xứ này!");
            return;
        }
        if (xxDAO.isXuatXuInUse(x.getMaXX())) {
            JOptionPane.showMessageDialog(this, "Không thể xóa! Xuất xứ này đang được sử dụng trong sản phẩm.");
            return;
        }
        xxDAO.delete(x);
        lxx = xxDAO.getAll();
        loadCboXX();
        loadxuatxu();
    }

    // 5. Reset textfield sau khi xóa
    txtThuocTinh.setText("");
    JOptionPane.showMessageDialog(this, "Xóa thuộc tính thành công!");

    }//GEN-LAST:event_btnXoaThuocTinhActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
    txtThuocTinh.setText("");
    txtTenThuocTinh.setText("");
    buttonGroup1.clearSelection();
    DefaultTableModel model = (DefaultTableModel) tblThuocTinh.getModel();
    model.setRowCount(0);
    }//GEN-LAST:event_jButton8ActionPerformed

    private void cboSPItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboSPItemStateChanged
 // TODO add your handling code here:
        
    }//GEN-LAST:event_cboSPItemStateChanged

    private void cboSPMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cboSPMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_cboSPMouseClicked

    private void txtMaSP2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaSP2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaSP2ActionPerformed

    private void cboMauSacItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cboMauSacItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cboMauSacItemStateChanged

    private void cboMauSacMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cboMauSacMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_cboMauSacMouseClicked

    private void txtSearchCTKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchCTKeyReleased
        timKiem();
    }//GEN-LAST:event_txtSearchCTKeyReleased

    private void cboSPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboSPActionPerformed
        String tenSP = (String) cboSP.getSelectedItem(); // Lấy tên sản phẩm được chọn
    
    if (tenSP != null) {
        SanPham sp = spDAO.getIdByName(tenSP); // Tìm sản phẩm theo tên
        
        if (sp != null) {
            txtMaSP2.setText(sp.getMaSP()); // Hiển thị mã sản phẩm
        } else {
            txtMaSP2.setText(""); // Trường hợp không tìm thấy
        }
    }
// TODO add your handling code here:
    }//GEN-LAST:event_cboSPActionPerformed

    private void txtSoluongKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSoluongKeyReleased
try {
        int soLuong = Integer.parseInt(txtSoluong.getText().trim());
        if (soLuong <= 0) {
            rdoHet.setSelected(true);
        } else {
            rdoCon.setSelected(true);
        }
    } catch (NumberFormatException e) {
        // Nếu người dùng đang nhập số mà chưa xong, hoặc xóa hết → không đổi trạng thái
    }        // TODO add your handling code here:
    }//GEN-LAST:event_txtSoluongKeyReleased

    private void txtSearchCTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchCTActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchCTActionPerformed

    private void txtSearchSPKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchSPKeyReleased
        timKiemSanPham();
    }//GEN-LAST:event_txtSearchSPKeyReleased

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        loadTableCT(spctDAO.getAll());
        txtSPCT.setText("");
        txtMaSP2.setText("");
        txtTaycam.setText("");
        txtDaydeo.setText("");
        txtTongCD.setText("");
        txtDongia.setText("");
        txtSoluong.setText("");
        txtTrongluong.setText("");
    }//GEN-LAST:event_jButton4ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnSuaThuocTinh;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnThemThuocTinh;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnXoaThuocTinh;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JComboBox<String> cboCL;
    private javax.swing.JComboBox<String> cboKT;
    private javax.swing.JComboBox<String> cboMauSac;
    private javax.swing.JComboBox<String> cboSP;
    private javax.swing.JComboBox<String> cboTH;
    private javax.swing.JComboBox<String> cboXX;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton8;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JRadioButton rdoAll;
    private javax.swing.JRadioButton rdoChatLieu;
    private javax.swing.JRadioButton rdoCon;
    private javax.swing.JRadioButton rdoHet;
    private javax.swing.JRadioButton rdoKT;
    private javax.swing.JRadioButton rdoMS;
    private javax.swing.JRadioButton rdoXX;
    private javax.swing.JTable tblSanPham;
    private javax.swing.JTable tblSanphamCT;
    private javax.swing.JTable tblThuocTinh;
    private javax.swing.JTextField txtDaydeo;
    private javax.swing.JTextField txtDongia;
    private javax.swing.JTextField txtMaSP;
    private javax.swing.JTextField txtMaSP2;
    private javax.swing.JTextPane txtMoTa;
    private javax.swing.JTextField txtSP;
    private javax.swing.JTextField txtSPCT;
    private javax.swing.JTextField txtSearchCT;
    private javax.swing.JTextField txtSearchSP;
    private javax.swing.JTextField txtSoluong;
    private javax.swing.JTextField txtTaycam;
    private javax.swing.JTextField txtTenThuocTinh;
    private javax.swing.JTextField txtThuocTinh;
    private javax.swing.JTextField txtTongCD;
    private javax.swing.JTextField txtTrongluong;
    // End of variables declaration//GEN-END:variables

    
    private void loadMauSac(){
             tableModel = (DefaultTableModel) tblThuocTinh.getModel();
    tableModel.setRowCount(0);
    int stt = 1;
        for (MauSac m: lms) {
            tableModel.addRow(new Object[]{
                stt++,
                m.getTenMau(),
                "Màu Sắc"
            });
        }
    }
    //chta lieu
    private void loadChatLieu(){
        tableModel = (DefaultTableModel) tblThuocTinh.getModel();
    tableModel.setRowCount(0);
    int stt = 1;
        for (ChatLieu c: lcl) {
            tableModel.addRow(new Object[]{
                stt++,
                c.getTenChatLieu(),
                "Chất Liệu"
            });
        }
    }
    //kich thuoc
    private void loadkichthuoc(){
        tableModel = (DefaultTableModel) tblThuocTinh.getModel();
    tableModel.setRowCount(0);
    int stt = 1;
        for (KichThuoc k: lkt) {
            tableModel.addRow(new Object[]{
                stt++,
                k.getMaKT(),
                "Kich Thuoc"
            });
        }
    }
    //xuat xu
    private void loadxuatxu(){
        tableModel = (DefaultTableModel) tblThuocTinh.getModel();
    tableModel.setRowCount(0);
    int stt = 1;
        for (XuatXu x: lxx) {
            tableModel.addRow(new Object[]{
                stt++,
                x.getTenXX(),
                "Xuất Xứ"
            });
        }
    }
    // tat ca
    private void loadAllThuocTinh() {
    DefaultTableModel model = (DefaultTableModel) tblThuocTinh.getModel();
    model.setRowCount(0);
    int stt = 1;

    for (MauSac m : msDAO.getAll()) {
        model.addRow(new Object[]{stt++, m.getTenMau(), "Màu sắc"});
    }
    for (ChatLieu c: clDAO.getAll()) {
        model.addRow(new Object[]{stt++, c.getTenChatLieu(), "Chất liệu"});
    }
    for (KichThuoc k : ktDAO.getAll()) {
        model.addRow(new Object[]{stt++, k.getMaKT(), "Kích thước"});
    }
    for (XuatXu x : xxDAO.getAll()) {
        model.addRow(new Object[]{stt++, x.getTenXX(), "Xuất xứ"});
    }
}

    
    
}
