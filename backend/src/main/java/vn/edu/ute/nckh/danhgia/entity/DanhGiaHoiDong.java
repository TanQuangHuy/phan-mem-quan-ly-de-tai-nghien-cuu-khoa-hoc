package vn.edu.ute.nckh.danhgia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.edu.ute.nckh.hoidong.entity.KetQuaHoiDong;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Theo quy ước CLAUDE.md §11: không map FK ghép (fk_dg_tv, fk_dg_hddt) thành quan hệ JPA;
 * giữ các cột ID thuần và kiểm tra ràng buộc ở tầng service.
 */
@Entity
@Table(
        name = "danh_gia_hoi_dong",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_dg_phieu",
                columnNames = {"id_hoi_dong", "id_de_tai", "id_nguoi_danh_gia", "loai_bieu_mau"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class DanhGiaHoiDong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_danh_gia", nullable = false)
    private Long idDanhGia;

    @Column(name = "id_hoi_dong", nullable = false)
    private Long idHoiDong;

    @Column(name = "id_de_tai", nullable = false)
    private Long idDeTai;

    @Column(name = "id_nguoi_danh_gia", nullable = false)
    private Long idNguoiDanhGia;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_bieu_mau", nullable = false, columnDefinition = "ENUM('BM04','BM06','BM14','BM15','BM18')")
    private LoaiBieuMauDanhGia loaiBieuMau;

    @Column(name = "diem_tong", precision = 5, scale = 2)
    private BigDecimal diemTong;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_ket_qua", columnDefinition = "ENUM('DAT','KHONG_DAT','EXCELLENT','GOOD','FAIR','AVERAGE')")
    private KetQuaHoiDong trangThaiKetQua;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "chi_tiet_diem", columnDefinition = "JSON")
    private Map<String, Object> chiTietDiem;

    @Column(name = "ghi_chu", columnDefinition = "TEXT")
    private String ghiChu;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Column(name = "hop_le")
    private Boolean hopLe;

    @Column(name = "da_chot", nullable = false)
    private Boolean daChot = Boolean.FALSE;

    @Column(name = "ngay_chot")
    private LocalDateTime ngayChot;
}
