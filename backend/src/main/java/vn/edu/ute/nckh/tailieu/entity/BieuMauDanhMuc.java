package vn.edu.ute.nckh.tailieu.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bieu_mau_danh_muc")
@Getter
@Setter
@NoArgsConstructor
public class BieuMauDanhMuc {

    @Id
    @Column(name = "ma_bieu_mau", nullable = false, length = 20)
    private String maBieuMau;

    @Column(name = "ma_day_du", nullable = false, length = 40)
    private String maDayDu;

    @Column(name = "ten_bieu_mau", nullable = false, length = 255)
    private String tenBieuMau;

    @Column(name = "buoc_quy_trinh", length = 20)
    private String buocQuyTrinh;

    @Column(name = "noi_luu", length = 255)
    private String noiLuu;

    @Column(name = "thoi_gian_luu_nam")
    private Integer thoiGianLuuNam;
}
