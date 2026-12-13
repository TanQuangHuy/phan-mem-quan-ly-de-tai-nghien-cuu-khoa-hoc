package vn.edu.ute.nckh.hoidong;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.hoidong.entity.ThanhVienHoiDong;

import java.util.List;
import java.util.Optional;

public interface ThanhVienHoiDongRepository extends JpaRepository<ThanhVienHoiDong, Long> {

    @EntityGraph(attributePaths = {"nguoiDung", "nguoiDung.khoa"})
    List<ThanhVienHoiDong> findByHoiDong_IdHoiDongOrderByIdAsc(Long idHoiDong);

    Optional<ThanhVienHoiDong> findByHoiDong_IdHoiDongAndNguoiDung_IdNguoiDung(Long idHoiDong, Long idNguoiDung);

    boolean existsByHoiDong_IdHoiDongAndNguoiDung_IdNguoiDung(Long idHoiDong, Long idNguoiDung);

    @Query("SELECT t.hoiDong.idHoiDong FROM ThanhVienHoiDong t WHERE t.nguoiDung.idNguoiDung = :userId")
    List<Long> findCouncilIdsByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM ThanhVienHoiDong t WHERE t.hoiDong.idHoiDong = :idHoiDong")
    void deleteAllByHoiDongId(@Param("idHoiDong") Long idHoiDong);
}
