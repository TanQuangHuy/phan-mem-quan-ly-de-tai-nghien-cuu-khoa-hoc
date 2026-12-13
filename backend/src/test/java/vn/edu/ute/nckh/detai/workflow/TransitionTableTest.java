package vn.edu.ute.nckh.detai.workflow;

import org.junit.jupiter.api.Test;
import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.edu.ute.nckh.detai.entity.TrangThaiDeTai.*;

class TransitionTableTest {

    @Test
    void definesAllWorkflowActionsWithTheirDocumentedSourceAndTarget() {
        assertRule(DRAFT, "submit", PROPOSED, Set.of("OWNER"));
        assertRule(PROPOSED, "return", DRAFT, Set.of("QLKH", "BCN_KHOA"));
        assertRule(PROPOSED, "screen_ok", SCREENED, Set.of("QLKH"));
        assertRule(SCREENED, "list_pass", LIST_APPROVED, Set.of("QLKH"));
        assertRule(SCREENED, "list_fail", REJECTED, Set.of("QLKH"));
        assertRule(LIST_APPROVED, "submit_proposal", PRELIMINARY_SUBMITTED, Set.of("OWNER"));
        assertRule(PRELIMINARY_SUBMITTED, "select_pass", SELECTION_APPROVED, Set.of("QLKH"));
        assertRule(PRELIMINARY_SUBMITTED, "select_fail", REJECTED, Set.of("QLKH"));
        assertRule(SELECTION_APPROVED, "sign_contract", CONTRACT_SIGNED, Set.of("QLKH"));
        assertRule(SELECTION_APPROVED, "contract_timeout", REJECTED, Set.of("QLKH", "SYSTEM"));
        assertRule(CONTRACT_SIGNED, "start", IN_PROGRESS, Set.of("QLKH", "SYSTEM"));
        assertRule(IN_PROGRESS, "request_change", MODIFICATION_REQUESTED, Set.of("OWNER"));
        assertRule(MODIFICATION_REQUESTED, "change_approved", IN_PROGRESS, Set.of("QLKH", "BGH"));
        assertRule(MODIFICATION_REQUESTED, "change_rejected", IN_PROGRESS, Set.of("QLKH", "BGH"));
        assertRule(IN_PROGRESS, "request_cancel", CANCELLATION_REQUESTED, Set.of("OWNER"));
        assertRule(CANCELLATION_REQUESTED, "cancel_approved", LIQUIDATED_EARLY, Set.of("QLKH", "BGH"));
        assertRule(CANCELLATION_REQUESTED, "cancel_rejected", IN_PROGRESS, Set.of("QLKH", "BGH"));
        assertRule(IN_PROGRESS, "request_acceptance", ACCEPTANCE_REQUESTED, Set.of("OWNER"));
        assertRule(ACCEPTANCE_REQUESTED, "acceptance_done", EVALUATED, Set.of("QLKH"));
        assertRule(EVALUATED, "result_pass", REVISION_REQUIRED, Set.of("QLKH", "SYSTEM"));
        assertRule(EVALUATED, "result_fail", LIQUIDATED, Set.of("QLKH"));
        assertRule(REVISION_REQUIRED, "handover_done", COMPLETED, Set.of("QLKH"));

        assertThat(TransitionTable.RULES.values()).allSatisfy(actions -> assertThat(actions).isNotEmpty());
        assertThat(TransitionTable.RULES.values().stream().mapToInt(Map::size).sum()).isEqualTo(22);
    }

    @Test
    void terminalStatesHaveNoOutgoingActions() {
        assertThat(TransitionTable.from(COMPLETED)).isEmpty();
        assertThat(TransitionTable.from(LIQUIDATED)).isEmpty();
        assertThat(TransitionTable.from(LIQUIDATED_EARLY)).isEmpty();
        assertThat(TransitionTable.from(REJECTED)).isEmpty();
    }

    private static void assertRule(TrangThaiDeTai from, String action, TrangThaiDeTai to, Set<String> roles) {
        TransitionTable.TransitionRule rule = TransitionTable.from(from).get(action);
        assertThat(rule).as("%s --%s--> %s", from, action, to).isNotNull();
        assertThat(rule.to()).isEqualTo(to);
        assertThat(rule.roles()).isEqualTo(roles);
    }
}
