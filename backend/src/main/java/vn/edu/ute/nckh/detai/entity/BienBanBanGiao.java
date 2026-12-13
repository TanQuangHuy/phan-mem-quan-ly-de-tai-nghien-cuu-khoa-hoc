package vn.edu.ute.nckh.detai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.tailieu.entity.TaiLieuDuAn;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bien_ban_ban_giao")
@Getter
@Setter
@NoArgsConstructor
public class BienBanBanGiao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ban_giao", nullable = false)
    private Long idBanGiao;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false, unique = true)
    private DeTai deTai;

    @Column(name = "ngay_ban_giao", nullable = false)
    private LocalDate ngayBanGiao;

    @Column(name = "don_vi_nhan", nullable = false, length = 255)
    private String donViNhan;

    @Column(name = "nguoi_nhan_ho_ten_chuc_vu", length = 255)
    private String nguoiNhanHoTenChucVu;

    @Column(name = "mo_ta_san_pham", columnDefinition = "TEXT")
    private String moTaSanPham;

    @Column(name = "gia_tri_kinh_phi", precision = 15, scale = 2)
    private BigDecimal giaTriKinhPhi;

    @Column(name = "canh_bao_bao_quan", columnDefinition = "TEXT")
    private String canhBaoBaoQuan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tai_lieu")
    private TaiLieuDuAn taiLieu;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;
}
