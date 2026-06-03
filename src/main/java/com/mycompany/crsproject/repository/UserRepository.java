package com.mycompany.crsproject.repository;

import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.util.FileStorageUtil;

import java.util.ArrayList;
import java.util.List;

public class UserRepository implements Repository<User> {

    private static final String FILE = "users.dat";

    @Override
    public List<User> findAll() {
        // always return a usable list (avoid null checks everywhere)
        List<User> users = FileStorageUtil.readList(FILE);
        return users == null ? new ArrayList<>() : users;
    }

    @Override
    public void saveAll(List<User> users) {
        // persist users list (store empty list instead of null)
        FileStorageUtil.writeList(FILE, users == null ? new ArrayList<>() : users);
    }

    @Override
    public void add(User user) {
        // ignore null inserts to keep stored data clean
        if (user == null) return;
        List<User> users = findAll();
        users.add(user);
        saveAll(users);
    }

    public User findByUsername(String username) {
        // username lookup is normalized to lowercase to avoid duplicates
        if (username == null) return null;

        String u = username.trim().toLowerCase();
        if (u.isEmpty()) return null;

        for (User user : findAll()) {
            if (user == null || user.getUsername() == null) continue;
            if (user.getUsername().trim().toLowerCase().equals(u)) {
                return user;
            }
        }
        return null;
    }

    public User findById(String id) {
        // find user by unique ID
        if (id == null || id.isBlank()) return null;
        String key = id.trim();

        for (User u : findAll()) {
            if (u == null || u.getId() == null) continue;
            if (u.getId().trim().equalsIgnoreCase(key)) {
                return u;
            }
        }
        return null;
    }

    public boolean update(User updatedUser) {
        // replace existing user record that matches by ID
        if (updatedUser == null) return false;
        if (updatedUser.getId() == null || updatedUser.getId().isBlank()) return false;

        String key = updatedUser.getId().trim();

        List<User> users = findAll();
        for (int i = 0; i < users.size(); i++) {
            User existing = users.get(i);
            if (existing == null || existing.getId() == null) continue;

            if (existing.getId().trim().equalsIgnoreCase(key)) {
                users.set(i, updatedUser);
                saveAll(users); // persist update immediately
                return true;
            }
        }
        return false;
    }
}
