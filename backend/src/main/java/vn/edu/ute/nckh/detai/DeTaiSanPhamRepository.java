package vn.edu.ute.nckh.detai;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.detai.entity.DeTaiSanPham;

import java.util.List;

public interface DeTaiSanPhamRepository extends JpaRepository<DeTaiSanPham, Long> {

    List<DeTaiSanPham> findByDeTai_IdDeTaiOrderByIdAsc(Long idDeTai);

    @Modifying
    @Query("DELETE FROM DeTaiSanPham s WHERE s.deTai.idDeTai = :idDeTai")
    void deleteAllByDeTaiId(@Param("idDeTai") Long idDeTai);
}
