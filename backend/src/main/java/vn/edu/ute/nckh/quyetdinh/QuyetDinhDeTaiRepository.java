package vn.edu.ute.nckh.quyetdinh;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.quyetdinh.entity.LoaiQuyetDinh;
import vn.edu.ute.nckh.quyetdinh.entity.QuyetDinhDeTai;
import vn.edu.ute.nckh.quyetdinh.entity.QuyetDinhDeTaiId;

import java.util.List;

public interface QuyetDinhDeTaiRepository extends JpaRepository<QuyetDinhDeTai, QuyetDinhDeTaiId> {

    @EntityGraph(attributePaths = {"deTai", "quyetDinh"})
    List<QuyetDinhDeTai> findByQuyetDinh_IdQuyetDinh(Long idQuyetDinh);

    @EntityGraph(attributePaths = {"quyetDinh"})
    List<QuyetDinhDeTai> findByDeTai_IdDeTai(Long idDeTai);

    boolean existsByDeTai_IdDeTaiAndQuyetDinh_LoaiQuyetDinh(Long idDeTai, LoaiQuyetDinh loaiQuyetDinh);

    @Modifying
    @Query("DELETE FROM QuyetDinhDeTai q WHERE q.quyetDinh.idQuyetDinh = :idQd")
    void deleteAllByQuyetDinhId(@Param("idQd") Long idQd);
}
