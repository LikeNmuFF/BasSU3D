package com.dormease.repository;

import com.dormease.model.Tenant;
import com.dormease.util.CsvUtil;
import com.dormease.util.DateUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Local UTF-8 CSV repository for tenant profiles and lease contracts.
 */
public class TenantRepository {
    private static final String[] HEADER = {
        "id", "fullName", "contactNumber", "emergencyContact", "roomId",
        "bedLabel", "moveInDate", "contractEndDate", "securityDeposit", "status"
    };
    private final Path file;

    public TenantRepository(Path dataDir) {
        this.file = dataDir.resolve("tenants.csv");
    }

    public List<Tenant> findAll() {
        List<Tenant> list = new ArrayList<>();
        for (String[] row : CsvUtil.readAll(file, true)) {
            if (row.length < 10) {
                continue;
            }
            list.add(new Tenant(
                row[0], row[1], row[2], row[3], row[4], row[5],
                DateUtil.parse(row[6]), DateUtil.parse(row[7]),
                Double.parseDouble(row[8]), row[9]
            ));
        }
        return list;
    }

    public Tenant findById(String id) {
        for (Tenant t : findAll()) {
            if (t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    public void saveAll(List<Tenant> tenants) {
        List<String[]> rows = new ArrayList<>();
        for (Tenant t : tenants) {
            rows.add(new String[]{
                t.getId(), t.getFullName(), t.getContactNumber(), t.getEmergencyContact(),
                t.getRoomId(), t.getBedLabel(), DateUtil.format(t.getMoveInDate()),
                DateUtil.format(t.getContractEndDate()), String.valueOf(t.getSecurityDeposit()),
                t.getStatus()
            });
        }
        CsvUtil.writeAll(file, HEADER, rows);
    }
}
