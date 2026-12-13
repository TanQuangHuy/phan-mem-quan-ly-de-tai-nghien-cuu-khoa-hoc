package vn.edu.ute.nckh.khoa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import vn.edu.ute.nckh.khoa.entity.Khoa;

import java.util.Optional;

public interface KhoaRepository extends JpaRepository<Khoa, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT k FROM Khoa k WHERE k.maKhoa = :maKhoa")
    Optional<Khoa> findByMaKhoaForUpdate(@Param("maKhoa") String maKhoa);
}
