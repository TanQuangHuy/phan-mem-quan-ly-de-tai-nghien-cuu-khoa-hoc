package vn.edu.ute.nckh.thongbao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.thongbao.entity.ThongBao;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Long> {

    Page<ThongBao> findByNguoiNhan_IdNguoiDungOrderByNgayTaoDesc(Long idNguoiNhan, Pageable pageable);

    long countByNguoiNhan_IdNguoiDungAndDaDocFalse(Long idNguoiNhan);

    @Modifying
    @Query("UPDATE ThongBao t SET t.daDoc = true WHERE t.nguoiNhan.idNguoiDung = :userId AND t.daDoc = false")
    int markAllAsRead(@Param("userId") Long userId);
}
