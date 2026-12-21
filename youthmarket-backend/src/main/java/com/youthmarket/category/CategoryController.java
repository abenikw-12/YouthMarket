package com.youthmarket.category;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.common.AppException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class CategoryController {

    public record CategoryRequest(
            @NotBlank(message = "Category name is required") String name,
            String description,
            String imageUrl,
            UUID parentId,
            Boolean active
    ) {}

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<Category>>> listCategories() {
        return ResponseEntity.ok(ApiResponse.ok(categoryRepository.findByActiveTrue()));
    }

    @PostMapping("/admin/categories")
    public ResponseEntity<ApiResponse<Category>> createCategory(@Valid @RequestBody CategoryRequest req) {
        Category c = new Category();
        c.setName(req.name().trim());
        c.setSlug(req.name().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "")
                + "-" + UUID.randomUUID().toString().substring(0, 4));
        c.setDescription(req.description());
        c.setImageUrl(req.imageUrl());
        c.setParentId(req.parentId());
        c.setActive(req.active() == null || req.active());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Category created", categoryRepository.save(c)));
    }

    @PutMapping("/admin/categories/{id}")
    public ResponseEntity<ApiResponse<Category>> updateCategory(@PathVariable UUID id, @Valid @RequestBody CategoryRequest req) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException("Category not found", HttpStatus.NOT_FOUND));
        c.setName(req.name().trim());
        c.setDescription(req.description());
        c.setImageUrl(req.imageUrl());
        c.setParentId(req.parentId());
        if (req.active() != null) c.setActive(req.active());
        return ResponseEntity.ok(ApiResponse.ok("Category updated", categoryRepository.save(c)));
    }
}
