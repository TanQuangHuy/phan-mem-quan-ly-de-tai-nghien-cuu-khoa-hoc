package vn.edu.ute.nckh.user;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.user.entity.NguoiDungVaiTro;

import java.util.Collection;
import java.util.List;

public interface NguoiDungVaiTroRepository extends JpaRepository<NguoiDungVaiTro, Long> {

    @EntityGraph(attributePaths = {"vaiTro"})
    List<NguoiDungVaiTro> findByNguoiDung_IdNguoiDung(Long idNguoiDung);

    @EntityGraph(attributePaths = {"vaiTro", "nguoiDung", "nguoiDung.khoa"})
    List<NguoiDungVaiTro> findByVaiTro_MaVaiTroIn(Collection<String> maVaiTros);

    @Modifying
    @Query("DELETE FROM NguoiDungVaiTro n WHERE n.nguoiDung.idNguoiDung = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
