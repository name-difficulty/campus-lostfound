package com.campus.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.dto.ItemDTO;
import com.campus.lostfound.dto.ItemQueryDTO;
import com.campus.lostfound.entity.Item;

public interface ItemService {
    Page<Item> page(ItemQueryDTO dto);
    Item getById(Long id);
    void publish(ItemDTO dto, Long userId);
    void update(Long id, ItemDTO dto, Long userId);
    void delete(Long id, Long userId);
    void changeStatus(Long id, String status);
}
