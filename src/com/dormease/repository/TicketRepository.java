package com.dormease.repository;

import com.dormease.model.MaintenanceTicket;
import com.dormease.util.CsvUtil;
import com.dormease.util.DateUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Local UTF-8 CSV repository for maintenance and repair tickets.
 */
public class TicketRepository {
    private static final String[] HEADER = {
        "id", "roomId", "tenantId", "dateLogged", "category", "priority", "notes", "repairCost", "status"
    };
    private final Path file;

    public TicketRepository(Path dataDir) {
        this.file = dataDir.resolve("tickets.csv");
    }

    public List<MaintenanceTicket> findAll() {
        List<MaintenanceTicket> list = new ArrayList<>();
        for (String[] row : CsvUtil.readAll(file, true)) {
            if (row.length < 9) {
                continue;
            }
            list.add(new MaintenanceTicket(
                row[0], row[1], row[2], DateUtil.parse(row[3]),
                row[4], row[5], row[6], Double.parseDouble(row[7]), row[8]
            ));
        }
        return list;
    }

    public void saveAll(List<MaintenanceTicket> tickets) {
        List<String[]> rows = new ArrayList<>();
        for (MaintenanceTicket t : tickets) {
            rows.add(new String[]{
                t.getId(), t.getRoomId(), t.getTenantId() == null ? "" : t.getTenantId(),
                DateUtil.format(t.getDateLogged()), t.getCategory(), t.getPriority(),
                t.getNotes(), String.valueOf(t.getRepairCost()), t.getStatus()
            });
        }
        CsvUtil.writeAll(file, HEADER, rows);
    }
}
