package vn.edu.ute.nckh.hoidong;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.hoidong.entity.HoiDongDeTai;
import vn.edu.ute.nckh.hoidong.entity.HoiDongDeTaiId;
import vn.edu.ute.nckh.hoidong.entity.LoaiHoiDong;

import java.util.List;
import java.util.Optional;

public interface HoiDongDeTaiRepository extends JpaRepository<HoiDongDeTai, HoiDongDeTaiId> {

    @EntityGraph(attributePaths = {"deTai", "deTai.chuNhiem", "deTai.khoa", "hoiDong"})
    List<HoiDongDeTai> findByHoiDong_IdHoiDong(Long idHoiDong);

    @EntityGraph(attributePaths = {"hoiDong", "hoiDong.quyetDinh"})
    List<HoiDongDeTai> findByDeTai_IdDeTai(Long idDeTai);

    @EntityGraph(attributePaths = {"hoiDong", "hoiDong.quyetDinh"})
    List<HoiDongDeTai> findByDeTai_IdDeTaiAndHoiDong_LoaiHoiDong(Long idDeTai, LoaiHoiDong loaiHoiDong);

    Optional<HoiDongDeTai> findFirstByDeTai_IdDeTaiAndHoiDong_LoaiHoiDongAndDaChotTrueOrderByNgayChotDesc(Long idDeTai, LoaiHoiDong loaiHoiDong);

    @Query("""
            SELECT COUNT(hddt) > 0
            FROM HoiDongDeTai hddt
            JOIN ThanhVienHoiDong tv ON tv.hoiDong.idHoiDong = hddt.hoiDong.idHoiDong
            WHERE hddt.deTai.idDeTai = :idDeTai AND tv.nguoiDung.idNguoiDung = :userId
            """)
    boolean isUserAssignedToTopicViaCouncil(@Param("idDeTai") Long idDeTai, @Param("userId") Long userId);

    @Query("""
            SELECT DISTINCT hddt.deTai.idDeTai
            FROM HoiDongDeTai hddt
            JOIN ThanhVienHoiDong tv ON tv.hoiDong.idHoiDong = hddt.hoiDong.idHoiDong
            WHERE tv.nguoiDung.idNguoiDung = :userId
            """)
    List<Long> findTopicIdsAssignedToCouncilMember(@Param("userId") Long userId);
}
