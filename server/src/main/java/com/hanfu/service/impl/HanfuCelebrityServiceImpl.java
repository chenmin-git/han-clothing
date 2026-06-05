package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.HanfuCelebrity;
import com.hanfu.mapper.HanfuCelebrityMapper;
import com.hanfu.service.FileUploadService;
import com.hanfu.service.HanfuCelebrityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HanfuCelebrityServiceImpl extends ServiceImpl<HanfuCelebrityMapper, HanfuCelebrity> implements HanfuCelebrityService {

    private final FileUploadService fileUploadService;

    @Override
    public String uploadImage(MultipartFile file) {
        return fileUploadService.uploadCelebrityImage(file);
    }

    @Override
    @Transactional
    public void deleteCelebrity(Long id) {
        HanfuCelebrity celebrity = this.getById(id);
        if (celebrity != null && celebrity.getImage() != null) {
            fileUploadService.deleteFile(celebrity.getImage());
        }
        this.removeById(id);
    }

    @Override
    public Page<HanfuCelebrity> getCelebrityList(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }

        LambdaQueryWrapper<HanfuCelebrity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HanfuCelebrity::getDeleted, false)
               .orderByDesc(HanfuCelebrity::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }
    
    @Override
    public HanfuCelebrity getCelebrityDetail(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("名人ID不能为空");
        }

        LambdaQueryWrapper<HanfuCelebrity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HanfuCelebrity::getId, id)
               .eq(HanfuCelebrity::getDeleted, false);
        return getOne(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HanfuCelebrity createCelebrity(HanfuCelebrity celebrity) {
        if (celebrity == null) {
            throw new IllegalArgumentException("名人信息不能为空");
        }

        // 验证必填字段
        if (!StringUtils.hasText(celebrity.getName())) {
            throw new IllegalArgumentException("名人姓名不能为空");
        }

        celebrity.setDeleted(false);
        celebrity.setCreateTime(LocalDateTime.now());
        celebrity.setUpdateTime(LocalDateTime.now());
        save(celebrity);
        return celebrity;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HanfuCelebrity updateCelebrity(Long id, HanfuCelebrity celebrity) {
        if (id == null || celebrity == null) {
            throw new IllegalArgumentException("名人ID和更新信息不能为空");
        }

        // 验证名人是否存在
        HanfuCelebrity existingCelebrity = getById(id);
        if (existingCelebrity == null) {
            throw new IllegalArgumentException("名人不存在");
        }

        // 验证必填字段
        if (!StringUtils.hasText(celebrity.getName())) {
            throw new IllegalArgumentException("名人姓名不能为空");
        }

        celebrity.setId(id);
        celebrity.setUpdateTime(LocalDateTime.now());
        updateById(celebrity);
        return celebrity;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCelebrityLogic(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("名人ID不能为空");
        }

        // 验证名人是否存在
        HanfuCelebrity celebrity = getById(id);
        if (celebrity == null) {
            throw new IllegalArgumentException("名人不存在");
        }

        HanfuCelebrity updateCelebrity = new HanfuCelebrity();
        updateCelebrity.setId(id);
        updateCelebrity.setDeleted(true);
        updateCelebrity.setUpdateTime(LocalDateTime.now());
        return updateById(updateCelebrity);
    }
    
    @Override
    public List<HanfuCelebrity> getLatestCelebrities(Integer limit) {
        if (limit == null || limit < 1) {
            limit = 10;
        }

        LambdaQueryWrapper<HanfuCelebrity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HanfuCelebrity::getDeleted, false)
               .orderByDesc(HanfuCelebrity::getCreateTime)
               .last("LIMIT " + limit);
        return list(wrapper);
    }

} 