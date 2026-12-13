package vn.edu.ute.nckh.hoidong.entity;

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

@Entity
@Table(
        name = "thanh_vien_hoi_dong",
        uniqueConstraints = @UniqueConstraint(name = "uq_tvhd_hoi_nguoi", columnNames = {"id_hoi_dong", "id_nguoi_dung"})
)
@Getter
@Setter
@NoArgsConstructor
public class ThanhVienHoiDong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hoi_dong", nullable = false)
    private HoiDong hoiDong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @Enumerated(EnumType.STRING)
    @Column(name = "vi_tri_trong_hoi", nullable = false, columnDefinition = "ENUM('CHU_TICH','PHAN_BIEN_1','PHAN_BIEN_2','UY_VIEN','THU_KY')")
    private ViTriHoiDong viTriTrongHoi;

    @Column(name = "don_vi_cong_tac", length = 255)
    private String donViCongTac;

    @Column(name = "co_mat")
    private Boolean coMat;
}
