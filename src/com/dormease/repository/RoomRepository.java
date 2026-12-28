package com.dormease.repository;

import com.dormease.model.Room;
import com.dormease.util.CsvUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Local UTF-8 CSV repository for rooms and bed capacities.
 */
public class RoomRepository {
    private static final String[] HEADER = {"id", "roomNumber", "floor", "type", "capacity", "monthlyRate", "status", "active"};
    private final Path file;

    public RoomRepository(Path dataDir) {
        this.file = dataDir.resolve("rooms.csv");
    }

    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        for (String[] row : CsvUtil.readAll(file, true)) {
            if (row.length < 8) {
                continue;
            }
            list.add(new Room(
                row[0], row[1], Integer.parseInt(row[2]), row[3],
                Integer.parseInt(row[4]), Double.parseDouble(row[5]),
                row[6], Boolean.parseBoolean(row[7])
            ));
        }
        return list;
    }

    public Room findById(String id) {
        for (Room r : findAll()) {
            if (r.getId().equals(id)) {
                return r;
            }
        }
        return null;
    }

    public void saveAll(List<Room> rooms) {
        List<String[]> rows = new ArrayList<>();
        for (Room r : rooms) {
            rows.add(new String[]{
                r.getId(), r.getRoomNumber(), String.valueOf(r.getFloor()), r.getType(),
                String.valueOf(r.getCapacity()), String.valueOf(r.getMonthlyRate()),
                r.getStatus(), String.valueOf(r.isActive())
            });
        }
        CsvUtil.writeAll(file, HEADER, rows);
    }
}
