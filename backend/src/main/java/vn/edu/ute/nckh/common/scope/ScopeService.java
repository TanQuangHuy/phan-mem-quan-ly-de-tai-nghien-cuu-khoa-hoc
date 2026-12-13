package vn.edu.ute.nckh.common.scope;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.detai.ThanhVienDeTaiRepository;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.hoidong.HoiDongDeTaiRepository;
import vn.edu.ute.nckh.hoidong.ThanhVienHoiDongRepository;
import vn.edu.ute.nckh.hoidong.entity.HoiDong;
import vn.edu.ute.nckh.security.SecurityUser;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScopeService {

    private final ThanhVienDeTaiRepository thanhVienDeTaiRepository;
    private final HoiDongDeTaiRepository hoiDongDeTaiRepository;
    private final ThanhVienHoiDongRepository thanhVienHoiDongRepository;

    public boolean hasGlobalView(SecurityUser actor) {
        return actor.hasAnyRole("ADMIN", "QLKH", "BGH", "KH_TC");
    }

    public void assertCanViewDeTai(DeTai deTai, SecurityUser actor) {
        if (canViewDeTai(deTai, actor)) {
            return;
        }
        throw new BusinessException("SCOPE_403", "Bạn không có quyền truy cập đề tài ngoài phạm vi được phân quyền", HttpStatus.FORBIDDEN);
    }

    public boolean canViewDeTai(DeTai deTai, SecurityUser actor) {
        if (hasGlobalView(actor)) {
            return true;
        }
        if (deTai.getChuNhiem() != null && actor.getId().equals(deTai.getChuNhiem().getIdNguoiDung())) {
            return true;
        }
        if (actor.hasRole("BCN_KHOA") && actor.getMaKhoa() != null
                && deTai.getKhoa() != null && actor.getMaKhoa().equals(deTai.getKhoa().getMaKhoa())) {
            return true;
        }
        if (thanhVienDeTaiRepository.existsByDeTai_IdDeTaiAndNguoiDung_IdNguoiDung(deTai.getIdDeTai(), actor.getId())) {
            return true;
        }
        if (actor.hasRole("HOI_DONG")
                && hoiDongDeTaiRepository.isUserAssignedToTopicViaCouncil(deTai.getIdDeTai(), actor.getId())) {
            return true;
        }
        return false;
    }

    public void assertIsChuNhiem(DeTai deTai, SecurityUser actor) {
        if (deTai.getChuNhiem() == null || !actor.getId().equals(deTai.getChuNhiem().getIdNguoiDung())) {
            throw new BusinessException("SCOPE_403", "Chỉ Chủ nhiệm đề tài mới được thực hiện thao tác này", HttpStatus.FORBIDDEN);
        }
    }

    public void assertCanManageKhoaDeTai(DeTai deTai, SecurityUser actor) {
        if (actor.hasAnyRole("ADMIN", "QLKH")) {
            return;
        }
        if (actor.hasRole("BCN_KHOA") && actor.getMaKhoa() != null
                && deTai.getKhoa() != null && actor.getMaKhoa().equals(deTai.getKhoa().getMaKhoa())) {
            return;
        }
        throw new BusinessException("SCOPE_403", "Chỉ Ban chủ nhiệm đúng Khoa quản lý đề tài mới được phép thao tác", HttpStatus.FORBIDDEN);
    }

    public void assertCanViewHoiDong(HoiDong hoiDong, SecurityUser actor) {
        if (hasGlobalView(actor)) {
            return;
        }
        if (actor.hasRole("BCN_KHOA") && actor.getMaKhoa() != null
                && hoiDong.getKhoa() != null && actor.getMaKhoa().equals(hoiDong.getKhoa().getMaKhoa())) {
            return;
        }
        if (thanhVienHoiDongRepository.existsByHoiDong_IdHoiDongAndNguoiDung_IdNguoiDung(hoiDong.getIdHoiDong(), actor.getId())) {
            return;
        }
        throw new BusinessException("SCOPE_403", "Bạn không có quyền truy cập hội đồng này", HttpStatus.FORBIDDEN);
    }

    public Specification<DeTai> buildDeTaiScopeSpecification(SecurityUser actor) {
        if (hasGlobalView(actor)) {
            return (root, query, cb) -> cb.conjunction();
        }
        List<Long> councilTopicIds = actor.hasRole("HOI_DONG")
                ? hoiDongDeTaiRepository.findTopicIdsAssignedToCouncilMember(actor.getId())
                : List.of();

        return (root, query, cb) -> {
            List<Predicate> allowed = new ArrayList<>();
            allowed.add(cb.equal(root.get("chuNhiem").get("idNguoiDung"), actor.getId()));

            if (actor.hasRole("BCN_KHOA") && actor.getMaKhoa() != null) {
                allowed.add(cb.equal(root.get("khoa").get("maKhoa"), actor.getMaKhoa()));
            }
            if (!councilTopicIds.isEmpty()) {
                allowed.add(root.get("idDeTai").in(councilTopicIds));
            }
            var sub = query.subquery(Long.class);
            var tvRoot = sub.from(vn.edu.ute.nckh.detai.entity.ThanhVienDeTai.class);
            sub.select(tvRoot.get("deTai").get("idDeTai"))
                    .where(cb.equal(tvRoot.get("nguoiDung").get("idNguoiDung"), actor.getId()));
            allowed.add(root.get("idDeTai").in(sub));

            return cb.or(allowed.toArray(new Predicate[0]));
        };
    }
}
