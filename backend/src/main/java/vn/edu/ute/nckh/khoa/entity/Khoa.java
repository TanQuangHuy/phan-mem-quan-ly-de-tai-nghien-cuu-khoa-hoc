package vn.edu.ute.nckh.khoa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "khoa")
@Getter
@Setter
@NoArgsConstructor
public class Khoa {

    @Id
    @Column(name = "ma_khoa", nullable = false, length = 20)
    private String maKhoa;

    @Column(name = "ten_khoa", nullable = false, length = 255)
    private String tenKhoa;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_khoa", nullable = false, columnDefinition = "ENUM('KHOA','PHONG','TRUNG_TAM')")
    private LoaiKhoa loaiKhoa;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;
}
