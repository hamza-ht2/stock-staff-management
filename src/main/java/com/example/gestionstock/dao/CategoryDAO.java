package com.example.gestionstock.dao;

import com.example.gestionstock.model.Category;
import com.example.gestionstock.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public List<Category> findAll() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT id, name, parent FROM categories";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name"), rs.getString("parent")));
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        return list;
    }

    public Category findById(int id) {
        String sql = "SELECT id, name, parent FROM categories WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Category(rs.getInt("id"), rs.getString("name"), rs.getString("parent"));
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        return null;
    }
}