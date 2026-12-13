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

import java.time.LocalDate;

@Entity
@Table(
        name = "de_tai_tien_do",
        uniqueConstraints = @UniqueConstraint(name = "uq_td", columnNames = {"id_de_tai", "stt"})
)
@Getter
@Setter
@NoArgsConstructor
public class DeTaiTienDo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @Column(name = "stt", nullable = false)
    private Integer stt;

    @Column(name = "noi_dung_cong_viec", nullable = false, columnDefinition = "TEXT")
    private String noiDungCongViec;

    @Column(name = "san_pham", columnDefinition = "TEXT")
    private String sanPham;

    @Column(name = "tu_ngay")
    private LocalDate tuNgay;

    @Column(name = "den_ngay")
    private LocalDate denNgay;

    @Column(name = "nguoi_thuc_hien", length = 255)
    private String nguoiThucHien;

    @Column(name = "so_ngay_thuc_hien")
    private Integer soNgayThucHien;
}
