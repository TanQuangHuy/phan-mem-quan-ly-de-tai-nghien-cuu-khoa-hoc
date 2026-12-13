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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.tailieu.entity.TaiLieuDuAn;

@Entity
@Table(name = "de_tai_san_pham")
@Getter
@Setter
@NoArgsConstructor
public class DeTaiSanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @Enumerated(EnumType.STRING)
    @Column(name = "nhom", nullable = false, columnDefinition = "ENUM('KHOA_HOC','DAO_TAO','UNG_DUNG','KHAC')")
    private NhomSanPham nhom;

    @Column(name = "loai", nullable = false, length = 50)
    private String loai;

    @Column(name = "ten_san_pham", nullable = false, length = 500)
    private String tenSanPham;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong = 1;

    @Column(name = "yeu_cau_khoa_hoc", columnDefinition = "TEXT")
    private String yeuCauKhoaHoc;

    @Column(name = "da_hoan_thanh", nullable = false)
    private Boolean daHoanThanh = Boolean.FALSE;

    @Column(name = "ket_qua_dat_duoc", columnDefinition = "TEXT")
    private String ketQuaDatDuoc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tai_lieu_minh_chung")
    private TaiLieuDuAn taiLieuMinhChung;
}
