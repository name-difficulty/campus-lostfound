package com.campus.lostfound.controller;

import com.campus.lostfound.common.R;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/category/list")
    public R<List<Category>> list() {
        return R.ok(categoryService.listAll());
    }

    @PostMapping("/admin/category")
    public R<Void> add(@RequestBody Category category) {
        categoryService.add(category);
        return R.ok("新增成功", null);
    }

    @DeleteMapping("/admin/category/{id}")
    public R<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return R.ok("删除成功", null);
    }
}
