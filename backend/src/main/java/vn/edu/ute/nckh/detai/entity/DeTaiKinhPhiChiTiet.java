package vn.edu.ute.nckh.detai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(
        name = "de_tai_kinh_phi_chi_tiet",
        uniqueConstraints = @UniqueConstraint(name = "uq_kpct", columnNames = {"id_de_tai", "muc_chi"})
)
@Getter
@Setter
@NoArgsConstructor
public class DeTaiKinhPhiChiTiet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @JdbcTypeCode(SqlTypes.TINYINT)
    @Column(name = "muc_chi", nullable = false)
    private Integer mucChi;

    @Column(name = "ten_muc_chi", nullable = false, length = 255)
    private String tenMucChi;

    @Column(name = "so_ngay_cong", precision = 8, scale = 2)
    private BigDecimal soNgayCong;

    @Column(name = "tong_kinh_phi", nullable = false, precision = 15, scale = 2)
    private BigDecimal tongKinhPhi = BigDecimal.ZERO;

    @Column(name = "tu_quy_khcn", nullable = false, precision = 15, scale = 2)
    private BigDecimal tuQuyKhcn = BigDecimal.ZERO;

    @Column(name = "nguon_khac", nullable = false, precision = 15, scale = 2)
    private BigDecimal nguonKhac = BigDecimal.ZERO;

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;
}
