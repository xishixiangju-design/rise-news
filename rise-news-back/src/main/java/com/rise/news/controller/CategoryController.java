package com.rise.news.controller;

import com.rise.news.common.Result;
import com.rise.news.entity.Category;
import com.rise.news.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public Result<List<Category>> getCategoryList() {
        List<Category> list = categoryService.list();
        return Result.success(list);
    }

    @PostMapping
    public Result<Boolean> addCategory(@RequestBody Category category) {
        return Result.success(categoryService.save(category));
    }

    @PutMapping("/{id}")
    public Result<Boolean> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        return Result.success(categoryService.updateById(category));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCategory(@PathVariable Long id) {
        return Result.success(categoryService.removeById(id));
    }
}
