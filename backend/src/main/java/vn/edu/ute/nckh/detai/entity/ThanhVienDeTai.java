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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;

@Entity
@Table(
        name = "thanh_vien_de_tai",
        uniqueConstraints = @UniqueConstraint(name = "uq_tvdt_de_nguoi", columnNames = {"id_de_tai", "id_nguoi_dung"})
)
@Getter
@Setter
@NoArgsConstructor
public class ThanhVienDeTai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @Enumerated(EnumType.STRING)
    @Column(name = "vai_tro_thanh_vien", nullable = false, columnDefinition = "ENUM('CHU_NHIEM','THANH_VIEN_CHINH','THANH_VIEN','THU_KY_KHOA_HOC','GVHD')")
    private VaiTroThanhVien vaiTroThanhVien;

    @Column(name = "nhiem_vu", columnDefinition = "TEXT")
    private String nhiemVu;

    @Column(name = "so_ngay_lam_viec")
    private Integer soNgayLamViec = 0;

    @Column(name = "don_vi_cong_tac_tai_thoi_diem", length = 255)
    private String donViCongTacTaiThoiDiem;

    @Column(name = "he_so", precision = 6, scale = 3)
    private BigDecimal heSo;

    @Column(name = "thanh_tien", precision = 15, scale = 2)
    private BigDecimal thanhTien;
}
