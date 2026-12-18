package com.campus.lostfound.service;

import com.campus.lostfound.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> listAll();
    void add(Category category);
    void delete(Long id);
}
