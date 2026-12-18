package com.campus.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.dto.ItemDTO;
import com.campus.lostfound.dto.ItemQueryDTO;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;

    @Override
    public Page<Item> page(ItemQueryDTO dto) {
        Page<Item> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<Item> qw = new LambdaQueryWrapper<>();
        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            qw.like(Item::getTitle, dto.getTitle());
        }
        if (dto.getType() != null && !dto.getType().isBlank()) {
            qw.eq(Item::getType, dto.getType());
        }
        if (dto.getCategoryId() != null) {
            qw.eq(Item::getCategoryId, dto.getCategoryId());
        }
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            qw.eq(Item::getStatus, dto.getStatus());
        }
        qw.eq(Item::getStatus, "online").or().isNull(Item::getStatus);
        qw.orderByDesc(Item::getCreateTime);
        return itemMapper.selectPage(page, qw);
    }

    @Override
    public Item getById(Long id) {
        Item item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("启事不存在");
        }
        return item;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(ItemDTO dto, Long userId) {
        Item item = new Item();
        copyFrom(item, dto);
        item.setUserId(userId);
        item.setStatus("online");
        itemMapper.insert(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ItemDTO dto, Long userId) {
        Item item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("启事不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("只能修改自己发布的启事");
        }
        copyFrom(item, dto);
        itemMapper.updateById(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        Item item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("启事不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己发布的启事");
        }
        itemMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, String status) {
        Item item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("启事不存在");
        }
        item.setStatus(status);
        itemMapper.updateById(item);
    }

    private void copyFrom(Item item, ItemDTO dto) {
        item.setTitle(dto.getTitle());
        item.setType(dto.getType());
        item.setCategoryId(dto.getCategoryId());
        item.setLocation(dto.getLocation());
        item.setHappenTime(dto.getHappenTime());
        item.setDescription(dto.getDescription());
        item.setImageUrl(dto.getImageUrl());
    }
}
