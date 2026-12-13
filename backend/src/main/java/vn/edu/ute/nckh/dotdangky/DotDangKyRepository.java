package vn.edu.ute.nckh.dotdangky;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.dotdangky.entity.DotDangKy;

import java.time.LocalDate;
import java.util.List;

public interface DotDangKyRepository extends JpaRepository<DotDangKy, Long>, JpaSpecificationExecutor<DotDangKy> {

    @Modifying
    @Query("UPDATE DotDangKy d SET d.trangThaiMo = false WHERE d.trangThaiMo = true AND d.ngayKetThuc < :today")
    int closeExpiredPeriods(@Param("today") LocalDate today);

    List<DotDangKy> findByTrangThaiMoTrueAndNgayKetThucBefore(LocalDate today);
}
