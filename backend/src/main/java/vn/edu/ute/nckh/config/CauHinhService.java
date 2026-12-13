package vn.edu.ute.nckh.config;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.edu.ute.nckh.config.entity.CauHinhHeThong;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CauHinhService {

    private final CauHinhHeThongRepository repository;

    public String getString(String key, String defaultVal) {
        return repository.findById(key).map(CauHinhHeThong::getGiaTri).orElse(defaultVal);
    }

    public int getInt(String key, int defaultVal) {
        try {
            return Integer.parseInt(getString(key, String.valueOf(defaultVal)).trim());
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public BigDecimal getDecimal(String key, String defaultVal) {
        try {
            return new BigDecimal(getString(key, defaultVal).trim());
        } catch (Exception e) {
            return new BigDecimal(defaultVal);
        }
    }
}
