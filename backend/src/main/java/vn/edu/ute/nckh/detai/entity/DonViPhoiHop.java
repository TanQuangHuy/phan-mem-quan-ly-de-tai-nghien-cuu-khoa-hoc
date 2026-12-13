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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.tailieu.entity.TaiLieuDuAn;

@Entity
@Table(name = "don_vi_phoi_hop")
@Getter
@Setter
@NoArgsConstructor
public class DonViPhoiHop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @Column(name = "ten_don_vi", nullable = false, length = 255)
    private String tenDonVi;

    @Column(name = "dia_chi", length = 255)
    private String diaChi;

    @Column(name = "dien_thoai", length = 30)
    private String dienThoai;

    @Column(name = "noi_dung_phoi_hop", columnDefinition = "TEXT")
    private String noiDungPhoiHop;

    @Column(name = "nguoi_dai_dien", length = 100)
    private String nguoiDaiDien;

    @Column(name = "cam_ket_su_dung_san_pham", nullable = false)
    private Boolean camKetSuDungSanPham = Boolean.FALSE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tai_lieu_bm02")
    private TaiLieuDuAn taiLieuBm02;
}
