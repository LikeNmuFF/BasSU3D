package com.dormease.repository;

import com.dormease.model.SystemSettings;
import com.dormease.util.CsvUtil;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

/**
 * Local UTF-8 CSV repository for utility rates and late-fee settings.
 */
public class SettingsRepository {
    private static final String[] HEADER = {
        "defaultElectricityFee", "defaultWaterFee", "gracePeriodDays", "dailyLateFee"
    };
    private final Path file;

    public SettingsRepository(Path dataDir) {
        this.file = dataDir.resolve("settings.csv");
    }

    public SystemSettings load() {
        List<String[]> rows = CsvUtil.readAll(file, true);
        if (rows.isEmpty() || rows.get(0).length < 4) {
            return SystemSettings.defaults();
        }
        String[] r = rows.get(0);
        return new SystemSettings(
            Double.parseDouble(r[0]),
            Double.parseDouble(r[1]),
            Integer.parseInt(r[2]),
            Double.parseDouble(r[3])
        );
    }

    public void save(SystemSettings settings) {
        String[] row = {
            String.valueOf(settings.getDefaultElectricityFee()),
            String.valueOf(settings.getDefaultWaterFee()),
            String.valueOf(settings.getGracePeriodDays()),
            String.valueOf(settings.getDailyLateFee())
        };
        CsvUtil.writeAll(file, HEADER, Collections.singletonList(row));
    }
}
