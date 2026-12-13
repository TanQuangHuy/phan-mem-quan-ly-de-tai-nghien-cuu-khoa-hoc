package vn.edu.ute.nckh.detai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.edu.ute.nckh.dotdangky.entity.DotDangKy;
import vn.edu.ute.nckh.khoa.entity.Khoa;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "de_tai")
@Getter
@Setter
@NoArgsConstructor
public class DeTai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_de_tai", nullable = false)
    private Long idDeTai;

    @Column(name = "ma_de_tai", nullable = false, unique = true, length = 50)
    private String maDeTai;

    @Column(name = "tieu_de", nullable = false, length = 500)
    private String tieuDe;

    @Column(name = "linh_vuc", nullable = false, length = 100)
    private String linhVuc;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_nghien_cuu", nullable = false, columnDefinition = "ENUM('CO_BAN','UNG_DUNG','TRIEN_KHAI')")
    private LoaiNghienCuu loaiNghienCuu;

    @Column(name = "thoi_gian_thuc_hien", nullable = false)
    private Integer thoiGianThucHien;

    @Column(name = "tong_khoan", precision = 15, scale = 2)
    private BigDecimal tongKhoan = BigDecimal.ZERO;

    @Column(name = "khoan_duoc_cap", precision = 15, scale = 2)
    private BigDecimal khoanDuocCap = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dot", nullable = false)
    private DotDangKy dotDangKy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_khoa", nullable = false)
    private Khoa khoa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_chu_nhiem", nullable = false)
    private NguoiDung chuNhiem;

    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    @Column(
            name = "trang_thai",
            nullable = false,
            columnDefinition = "ENUM('DRAFT','PROPOSED','SCREENED','LIST_APPROVED','PRELIMINARY_SUBMITTED','SELECTION_APPROVED','CONTRACT_SIGNED','IN_PROGRESS','MODIFICATION_REQUESTED','ACCEPTANCE_REQUESTED','EVALUATED','REVISION_REQUIRED','LIQUIDATED','COMPLETED','REJECTED','CANCELLATION_REQUESTED','LIQUIDATED_EARLY')"
    )
    private TrangThaiDeTai trangThai = TrangThaiDeTai.DRAFT;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Column(name = "ngay_cap_nhat", insertable = false, updatable = false)
    private LocalDateTime ngayCapNhat;

    @Column(name = "tinh_cap_thiet", columnDefinition = "TEXT")
    private String tinhCapThiet;

    @Column(name = "muc_tieu", columnDefinition = "TEXT")
    private String mucTieu;

    @Column(name = "noi_dung_chinh", columnDefinition = "TEXT")
    private String noiDungChinh;

    @Column(name = "hieu_qua_du_kien", columnDefinition = "TEXT")
    private String hieuQuaDuKien;

    @Column(name = "ket_qua_du_kien", columnDefinition = "TEXT")
    private String ketQuaDuKien;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "thuyet_minh", columnDefinition = "JSON")
    private Map<String, Object> thuyetMinh;

    @Column(name = "thoi_gian_bat_dau")
    private LocalDate thoiGianBatDau;

    @Column(name = "thoi_gian_ket_thuc")
    private LocalDate thoiGianKetThuc;

    @Column(name = "so_thang_gia_han", nullable = false)
    private Integer soThangGiaHan = 0;

    @Column(name = "ngay_nop")
    private LocalDateTime ngayNop;

    @Column(name = "ly_do_tra_lai", columnDefinition = "TEXT")
    private String lyDoTraLai;

    @Column(name = "ly_do_loai", columnDefinition = "TEXT")
    private String lyDoLoai;

    @Column(name = "diem_tb_tuyen_chon", precision = 5, scale = 2)
    private BigDecimal diemTbTuyenChon;

    @Column(name = "diem_tb_nghiem_thu", precision = 5, scale = 2)
    private BigDecimal diemTbNghiemThu;

    @Enumerated(EnumType.STRING)
    @Column(name = "xep_loai_nghiem_thu", columnDefinition = "ENUM('EXCELLENT','GOOD','FAIR','AVERAGE','KHONG_DAT')")
    private XepLoaiNghiemThu xepLoaiNghiemThu;

    @Column(name = "ngay_nghiem_thu")
    private LocalDate ngayNghiemThu;

    @Column(name = "so_xac_nhan_hoan_thanh", length = 50)
    private String soXacNhanHoanThanh;

    @Column(name = "da_quyet_toan", nullable = false)
    private Boolean daQuyetToan = Boolean.FALSE;

    @Column(name = "ngay_quyet_toan")
    private LocalDate ngayQuyetToan;

    @Column(name = "da_dong_ho_so", nullable = false)
    private Boolean daDongHoSo = Boolean.FALSE;

    @Column(name = "ngay_dong_ho_so")
    private LocalDate ngayDongHoSo;

    /**
     * Chỉ được gọi từ DeTaiWorkflowService.transition() theo CLAUDE.md §2.
     */
    public void transitionTo(TrangThaiDeTai nextStatus) {
        this.trangThai = nextStatus;
    }
}
