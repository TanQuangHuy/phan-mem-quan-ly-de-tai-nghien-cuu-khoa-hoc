package vn.edu.ute.nckh.danhgia;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.danhgia.entity.DanhGiaHoiDong;
import vn.edu.ute.nckh.danhgia.entity.LoaiBieuMauDanhGia;

import java.util.List;
import java.util.Optional;

public interface DanhGiaHoiDongRepository extends JpaRepository<DanhGiaHoiDong, Long> {

    List<DanhGiaHoiDong> findByIdHoiDongAndIdDeTai(Long idHoiDong, Long idDeTai);

    List<DanhGiaHoiDong> findByIdHoiDongAndIdDeTaiAndLoaiBieuMau(Long idHoiDong, Long idDeTai, LoaiBieuMauDanhGia loaiBieuMau);

    List<DanhGiaHoiDong> findByIdHoiDong(Long idHoiDong);

    List<DanhGiaHoiDong> findByIdDeTai(Long idDeTai);

    Optional<DanhGiaHoiDong> findByIdHoiDongAndIdDeTaiAndIdNguoiDanhGiaAndLoaiBieuMau(
            Long idHoiDong, Long idDeTai, Long idNguoiDanhGia, LoaiBieuMauDanhGia loaiBieuMau
    );
}
