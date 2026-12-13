package vn.edu.ute.nckh.config.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cau_hinh_he_thong")
@Getter
@Setter
@NoArgsConstructor
public class CauHinhHeThong {

    @Id
    @Column(name = "khoa_cau_hinh", nullable = false, length = 100)
    private String khoaCauHinh;

    @Column(name = "gia_tri", nullable = false, length = 500)
    private String giaTri;

    @Column(name = "mo_ta", length = 255)
    private String moTa;
}
