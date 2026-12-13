package vn.edu.ute.nckh.detai;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.detai.entity.ThanhVienDeTai;

import java.util.Collection;
import java.util.List;

public interface ThanhVienDeTaiRepository extends JpaRepository<ThanhVienDeTai, Long> {

    @EntityGraph(attributePaths = {"nguoiDung", "nguoiDung.khoa"})
    List<ThanhVienDeTai> findByDeTai_IdDeTaiOrderByIdAsc(Long idDeTai);

    boolean existsByDeTai_IdDeTaiAndNguoiDung_IdNguoiDung(Long idDeTai, Long idNguoiDung);

    boolean existsByDeTai_IdDeTaiInAndNguoiDung_IdNguoiDung(Collection<Long> idDeTais, Long idNguoiDung);

    @Modifying
    @Query("DELETE FROM ThanhVienDeTai t WHERE t.deTai.idDeTai = :idDeTai")
    void deleteAllByDeTaiId(@Param("idDeTai") Long idDeTai);
}
