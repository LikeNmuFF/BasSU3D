package com.dormease.repository;

import com.dormease.model.User;
import com.dormease.util.CsvUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Local UTF-8 CSV repository for user accounts (salted SHA-256 hashes only).
 */
public class UserRepository {
    private static final String[] HEADER = {"id", "username", "passwordHash", "fullName", "role", "active"};
    private final Path file;

    public UserRepository(Path dataDir) {
        this.file = dataDir.resolve("users.csv");
    }

    public Path getFile() {
        return file;
    }

    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        for (String[] row : CsvUtil.readAll(file, true)) {
            if (row.length < 6) {
                continue;
            }
            list.add(new User(row[0], row[1], row[2], row[3], row[4], Boolean.parseBoolean(row[5])));
        }
        return list;
    }

    public User findByUsername(String username) {
        for (User u : findAll()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public User findById(String id) {
        for (User u : findAll()) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    public void saveAll(List<User> users) {
        List<String[]> rows = new ArrayList<>();
        for (User u : users) {
            rows.add(new String[]{
                u.getId(), u.getUsername(), u.getPasswordHash(),
                u.getFullName(), u.getRole(), String.valueOf(u.isActive())
            });
        }
        CsvUtil.writeAll(file, HEADER, rows);
    }
}
