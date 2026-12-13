package vn.edu.ute.nckh.baocao.entity;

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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "bao_cao_tien_do")
@Getter
@Setter
@NoArgsConstructor
public class BaoCaoTienDo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bao_cao", nullable = false)
    private Long idBaoCao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @Column(name = "ngay_bao_cao", nullable = false)
    private LocalDate ngayBaoCao;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_bieu_mau", nullable = false, columnDefinition = "ENUM('BM09','BM10')")
    private LoaiBieuMauBaoCao loaiBieuMau = LoaiBieuMauBaoCao.BM09;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoi_lap", nullable = false)
    private NguoiDung nguoiLap;

    @Column(name = "noi_dung_thuc_hien", nullable = false, columnDefinition = "TEXT")
    private String noiDungThucHien;

    @Column(name = "san_pham_da_xuat", columnDefinition = "TEXT")
    private String sanPhamDaXuat;

    @Column(name = "chi_phi_da_dung", precision = 15, scale = 2)
    private BigDecimal chiPhiDaDung = BigDecimal.ZERO;

    @Column(name = "tu_gia_nhan_danh_gia", columnDefinition = "TEXT")
    private String tuGiaNhanDanhGia;

    @Column(name = "ghi_chu_hoi_dong", columnDefinition = "TEXT")
    private String ghiChuHoiDong;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", columnDefinition = "ENUM('SUBMITTED','APPROVED','REJECTED')")
    private TrangThaiBaoCao trangThai = TrangThaiBaoCao.SUBMITTED;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "chi_tiet", columnDefinition = "JSON")
    private Map<String, Object> chiTiet;

    @Column(name = "id_hoi_dong")
    private Long idHoiDong;

    @Column(name = "ngay_hop")
    private LocalDate ngayHop;

    @Column(name = "dia_diem_hop", length = 255)
    private String diaDiemHop;

    @Column(name = "ket_luan", columnDefinition = "TEXT")
    private String ketLuan;
}
