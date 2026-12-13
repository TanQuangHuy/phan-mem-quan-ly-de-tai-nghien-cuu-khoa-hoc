package vn.edu.ute.nckh.detai;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.detai.entity.DeTaiKinhPhiChiTiet;

import java.util.List;

public interface DeTaiKinhPhiChiTietRepository extends JpaRepository<DeTaiKinhPhiChiTiet, Long> {

    List<DeTaiKinhPhiChiTiet> findByDeTai_IdDeTaiOrderByMucChiAsc(Long idDeTai);

    @Modifying
    @Query("DELETE FROM DeTaiKinhPhiChiTiet k WHERE k.deTai.idDeTai = :idDeTai")
    void deleteAllByDeTaiId(@Param("idDeTai") Long idDeTai);
}
