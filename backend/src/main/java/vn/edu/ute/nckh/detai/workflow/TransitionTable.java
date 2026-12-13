package vn.edu.ute.nckh.detai.workflow;

import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static vn.edu.ute.nckh.detai.entity.TrangThaiDeTai.*;

/**
 * Bảng chuyển trạng thái – cài ĐÚNG theo docs/WORKFLOW.md §3, dạng dữ liệu.
 * Role đặc biệt: "OWNER" = Chủ nhiệm đề tài; "SYSTEM" = job hệ thống.
 */
public final class TransitionTable {

    public record TransitionRule(TrangThaiDeTai to, Set<String> roles, boolean reasonRequired) {
    }

    public static final Map<TrangThaiDeTai, Map<String, TransitionRule>> RULES = new EnumMap<>(TrangThaiDeTai.class);

    private static void add(TrangThaiDeTai from, String action, TrangThaiDeTai to, boolean reason, String... roles) {
        RULES.computeIfAbsent(from, k -> new LinkedHashMap<>()).put(action, new TransitionRule(to, Set.of(roles), reason));
    }

    static {
        add(DRAFT, "submit", PROPOSED, false, "OWNER");
        add(PROPOSED, "return", DRAFT, true, "QLKH", "BCN_KHOA");
        add(PROPOSED, "screen_ok", SCREENED, false, "QLKH");
        add(SCREENED, "list_pass", LIST_APPROVED, false, "QLKH");
        add(SCREENED, "list_fail", REJECTED, true, "QLKH");
        add(LIST_APPROVED, "submit_proposal", PRELIMINARY_SUBMITTED, false, "OWNER");
        add(PRELIMINARY_SUBMITTED, "select_pass", SELECTION_APPROVED, false, "QLKH");
        add(PRELIMINARY_SUBMITTED, "select_fail", REJECTED, true, "QLKH");
        add(SELECTION_APPROVED, "sign_contract", CONTRACT_SIGNED, false, "QLKH");
        add(SELECTION_APPROVED, "contract_timeout", REJECTED, false, "QLKH", "SYSTEM");
        add(CONTRACT_SIGNED, "start", IN_PROGRESS, false, "QLKH", "SYSTEM");
        add(IN_PROGRESS, "request_change", MODIFICATION_REQUESTED, false, "OWNER");
        add(MODIFICATION_REQUESTED, "change_approved", IN_PROGRESS, false, "QLKH", "BGH");
        add(MODIFICATION_REQUESTED, "change_rejected", IN_PROGRESS, true, "QLKH", "BGH");
        add(IN_PROGRESS, "request_cancel", CANCELLATION_REQUESTED, true, "OWNER");
        add(CANCELLATION_REQUESTED, "cancel_approved", LIQUIDATED_EARLY, false, "QLKH", "BGH");
        add(CANCELLATION_REQUESTED, "cancel_rejected", IN_PROGRESS, true, "QLKH", "BGH");
        add(IN_PROGRESS, "request_acceptance", ACCEPTANCE_REQUESTED, false, "OWNER");
        add(ACCEPTANCE_REQUESTED, "acceptance_done", EVALUATED, false, "QLKH");
        add(EVALUATED, "result_pass", REVISION_REQUIRED, false, "QLKH", "SYSTEM");
        add(EVALUATED, "result_fail", LIQUIDATED, false, "QLKH");
        add(REVISION_REQUIRED, "handover_done", COMPLETED, false, "QLKH");
    }

    private TransitionTable() {
    }

    public static Map<String, TransitionRule> from(TrangThaiDeTai state) {
        return RULES.getOrDefault(state, Map.of());
    }
}
