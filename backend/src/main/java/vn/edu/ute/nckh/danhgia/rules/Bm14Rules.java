package vn.edu.ute.nckh.danhgia.rules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

/** R5 (BM.14) và R6 xếp loại nghiệm thu. */
public final class Bm14Rules {

    public static final Map<String, Integer> MAX = new LinkedHashMap<>();

    static {
        MAX.put("1.1", 15);
        MAX.put("1.2", 15);
        MAX.put("1.3", 5);
        MAX.put("1.4", 5);
        MAX.put("1.5", 10);
        MAX.put("2.1", 10);
        MAX.put("2.2", 10);
        MAX.put("3.1", 10);
        MAX.put("3.2", 5);
        MAX.put("3.3", 5);
        MAX.put("4", 5);
        MAX.put("5", 5);
    }

    public enum Grade { EXCELLENT, GOOD, FAIR, AVERAGE, KHONG_DAT }

    private Bm14Rules() {
    }

    public static BigDecimal total(Map<String, BigDecimal> scores) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> e : MAX.entrySet()) {
            BigDecimal v = scores.get(e.getKey());
            if (v == null) {
                throw new IllegalArgumentException("Thiếu điểm tiêu chí " + e.getKey());
            }
            if (v.signum() < 0 || v.compareTo(BigDecimal.valueOf(e.getValue())) > 0) {
                throw new IllegalArgumentException("Điểm tiêu chí " + e.getKey() + " phải trong [0, " + e.getValue() + "]");
            }
            total = total.add(v);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public static Grade grade(BigDecimal finalAvg) {
        if (finalAvg.compareTo(new BigDecimal("95")) >= 0) return Grade.EXCELLENT;
        if (finalAvg.compareTo(new BigDecimal("85")) >= 0) return Grade.GOOD;
        if (finalAvg.compareTo(new BigDecimal("70")) >= 0) return Grade.FAIR;
        if (finalAvg.compareTo(new BigDecimal("50")) >= 0) return Grade.AVERAGE;
        return Grade.KHONG_DAT;
    }
}
