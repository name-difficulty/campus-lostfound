package com.campus.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.common.R;
import com.campus.lostfound.dto.ItemDTO;
import com.campus.lostfound.dto.ItemQueryDTO;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.security.LoginUser;
import com.campus.lostfound.security.UserContext;
import com.campus.lostfound.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/item")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping("/list")
    public R<Page<Item>> list(ItemQueryDTO dto) {
        return R.ok(itemService.page(dto));
    }

    @GetMapping("/{id}")
    public R<Item> detail(@PathVariable Long id) {
        return R.ok(itemService.getById(id));
    }

    @PostMapping
    public R<Void> publish(@Valid @RequestBody ItemDTO dto) {
        LoginUser current = UserContext.get();
        itemService.publish(dto, current.getUserId());
        return R.ok("发布成功", null);
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody ItemDTO dto) {
        LoginUser current = UserContext.get();
        itemService.update(id, dto, current.getUserId());
        return R.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        LoginUser current = UserContext.get();
        itemService.delete(id, current.getUserId());
        return R.ok("删除成功", null);
    }
}
