package vn.edu.ute.nckh.danhgia.rules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** R3 (BM.06) – phiếu đánh giá thuyết minh 10 tiêu chí. */
public final class Bm06Rules {

    public record Criterion(String key, String name, int min, int max) {
    }

    public static final List<Criterion> CRITERIA = List.of(
            new Criterion("1", "Tổng quan tình hình nghiên cứu", 3, 10),
            new Criterion("2", "Tính cấp thiết của đề tài", 6, 10),
            new Criterion("3", "Mục tiêu của đề tài", 7, 10),
            new Criterion("4", "Cách tiếp cận và phương pháp nghiên cứu", 3, 5),
            new Criterion("5", "Nội dung nghiên cứu và tiến độ thực hiện", 10, 20),
            new Criterion("6", "Sản phẩm của đề tài", 12, 18),
            new Criterion("7", "Hiệu quả, phương thức chuyển giao và khả năng ứng dụng", 5, 10),
            new Criterion("8", "Kinh nghiệm, năng lực của CNĐT và người tham gia", 3, 5),
            new Criterion("9", "Tiềm lực của cơ quan chủ trì", 3, 5),
            new Criterion("10", "Tính hợp lý của dự toán kinh phí", 3, 7)
    );

    public static final BigDecimal PASS_TOTAL = new BigDecimal("55");

    private Bm06Rules() {
    }

    public record Evaluation(BigDecimal total, List<String> belowMin, boolean approved) {
    }

    /** Validate 0..max (min là ngưỡng đạt, không phải ràng buộc nhập). */
    public static Evaluation evaluate(Map<String, BigDecimal> scores) {
        BigDecimal total = BigDecimal.ZERO;
        List<String> below = new ArrayList<>();
        for (Criterion c : CRITERIA) {
            BigDecimal v = scores.get(c.key());
            if (v == null) {
                throw new IllegalArgumentException("Thiếu điểm tiêu chí " + c.key());
            }
            if (v.signum() < 0 || v.compareTo(BigDecimal.valueOf(c.max())) > 0) {
                throw new IllegalArgumentException("Điểm tiêu chí " + c.key() + " phải trong [0, " + c.max() + "]");
            }
            if (v.compareTo(BigDecimal.valueOf(c.min())) < 0) {
                below.add(c.key());
            }
            total = total.add(v);
        }
        boolean approved = total.compareTo(PASS_TOTAL) >= 0 && below.isEmpty();
        return new Evaluation(total.setScale(2, RoundingMode.HALF_UP), below, approved);
    }

    /** R4 bước 5: TB từng tiêu chí của các phiếu hợp lệ, trả về các tiêu chí TB < min. */
    public static List<String> criteriaBelowMinOnAverage(List<Map<String, BigDecimal>> validSheets) {
        List<String> below = new ArrayList<>();
        if (validSheets.isEmpty()) {
            return below;
        }
        Map<String, BigDecimal> sums = new LinkedHashMap<>();
        for (Map<String, BigDecimal> s : validSheets) {
            for (Criterion c : CRITERIA) {
                sums.merge(c.key(), s.getOrDefault(c.key(), BigDecimal.ZERO), BigDecimal::add);
            }
        }
        for (Criterion c : CRITERIA) {
            BigDecimal avg = sums.get(c.key()).divide(BigDecimal.valueOf(validSheets.size()), 2, RoundingMode.HALF_UP);
            if (avg.compareTo(BigDecimal.valueOf(c.min())) < 0) {
                below.add(c.key());
            }
        }
        return below;
    }
}
