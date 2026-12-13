package vn.edu.ute.nckh.tailieu;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.tailieu.entity.TaiLieuDuAn;
import vn.edu.ute.nckh.tailieu.entity.TrangThaiTaiLieu;

import java.util.List;
import java.util.Optional;

public interface TaiLieuDuAnRepository extends JpaRepository<TaiLieuDuAn, Long> {

    @EntityGraph(attributePaths = {"bieuMauDanhMuc", "taiLenBoi"})
    List<TaiLieuDuAn> findByDeTai_IdDeTaiOrderByNgayTaoDesc(Long idDeTai);

    @EntityGraph(attributePaths = {"bieuMauDanhMuc", "taiLenBoi"})
    List<TaiLieuDuAn> findByDeTai_IdDeTaiAndBieuMauDanhMuc_MaBieuMauOrderByPhienBanDesc(Long idDeTai, String maBieuMau);

    Optional<TaiLieuDuAn> findFirstByDeTai_IdDeTaiAndBieuMauDanhMuc_MaBieuMauOrderByPhienBanDesc(Long idDeTai, String maBieuMau);

    boolean existsByDeTai_IdDeTaiAndBieuMauDanhMuc_MaBieuMauAndTrangThaiNot(Long idDeTai, String maBieuMau, TrangThaiTaiLieu excluded);
}
