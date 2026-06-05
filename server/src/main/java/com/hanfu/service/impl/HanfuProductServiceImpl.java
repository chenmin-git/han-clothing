package com.hanfu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.HanfuProduct;
import com.hanfu.mapper.HanfuProductMapper;
import com.hanfu.service.FileUploadService;
import com.hanfu.service.HanfuProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HanfuProductServiceImpl extends ServiceImpl<HanfuProductMapper, HanfuProduct> implements HanfuProductService {
    
    private final FileUploadService fileUploadService;

    @Override
    public String uploadImage(MultipartFile file) {
        return fileUploadService.uploadProductImage(file);
    }

    @Override
    public Page<HanfuProduct> getProductList(Integer page, Integer size, Long categoryId, String dynasty, String style,
            BigDecimal minPrice, BigDecimal maxPrice, String sortBy,Integer status) {
        Page<HanfuProduct> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<HanfuProduct> queryWrapper = new LambdaQueryWrapper<>();
        
        // 添加分类ID查询条件
        if (categoryId != null) {
            queryWrapper.eq(HanfuProduct::getCategoryId, categoryId);
        }
        
        // 添加朝代查询条件
        if (StringUtils.hasText(dynasty)) {
            queryWrapper.like(HanfuProduct::getDynasty, dynasty);
        }
        
        // 添加款式查询条件
        if (StringUtils.hasText(style)) {
            queryWrapper.like(HanfuProduct::getStyle, style);
        }
        
        // 添加价格范围查询条件
        if (minPrice != null) {
            queryWrapper.ge(HanfuProduct::getPrice, minPrice);
        }
        if (maxPrice != null) {
            queryWrapper.le(HanfuProduct::getPrice, maxPrice);
        }
        
        // 添加排序条件
        if (StringUtils.hasText(sortBy)) {
            switch (sortBy.toLowerCase()) {
                case "price_asc":
                    queryWrapper.orderByAsc(HanfuProduct::getPrice);
                    break;
                case "price_desc":
                    queryWrapper.orderByDesc(HanfuProduct::getPrice);
                    break;
                case "sales_desc":
                    queryWrapper.orderByDesc(HanfuProduct::getSales);
                    break;
                default:
                    queryWrapper.orderByDesc(HanfuProduct::getCreateTime);
                    break;
            }
        } else {
            // 默认按创建时间降序
            queryWrapper.orderByDesc(HanfuProduct::getCreateTime);
        }
        if (status != null) {
            queryWrapper.eq(HanfuProduct::getStatus, status);
        }
        
        return this.page(pageInfo, queryWrapper);
    }
    
    @Override
    public HanfuProduct getProductDetail(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("汉服ID不能为空");
        }
        return getById(id);
    }
    
    @Override
    public List<HanfuProduct> getRelatedProducts(Long id, Integer limit) {
        if (id == null) {
            throw new IllegalArgumentException("汉服ID不能为空");
        }

        // 获取当前汉服信息
        HanfuProduct currentProduct = getById(id);
        if (currentProduct == null) {
            throw new IllegalArgumentException("汉服不存在");
        }

        // 构建查询条件
        LambdaQueryWrapper<HanfuProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(HanfuProduct::getId, id)
               .eq(HanfuProduct::getDynasty, currentProduct.getDynasty())
               .eq(HanfuProduct::getStyle, currentProduct.getStyle())
               .orderByDesc(HanfuProduct::getSales)
               .last("LIMIT " + (limit != null ? limit : 4));

        return list(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HanfuProduct createProduct(HanfuProduct product) {
        if (product == null) {
            throw new IllegalArgumentException("汉服信息不能为空");
        }

        // 验证必填字段
        if (!StringUtils.hasText(product.getName())) {
            throw new IllegalArgumentException("汉服名称不能为空");
        }

        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        save(product);
        return product;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HanfuProduct updateProduct(Long id, HanfuProduct product) {
        if (id == null || product == null) {
            throw new IllegalArgumentException("汉服ID和更新信息不能为空");
        }

        // 验证汉服是否存在
        HanfuProduct existingProduct = getById(id);
        if (existingProduct == null) {
            throw new IllegalArgumentException("汉服不存在");
        }

        // 验证必填字段
        if (!StringUtils.hasText(product.getName())) {
            throw new IllegalArgumentException("汉服名称不能为空");
        }

        product.setId(id);
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        return product;
    }
    
    @Override
    @Transactional
    public boolean deleteProduct(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("汉服ID不能为空");
        }

        // 验证汉服是否存在
        HanfuProduct product = getById(id);
        if (product == null) {
            throw new IllegalArgumentException("汉服不存在");
        }

        // 删除汉服图片
        if (product.getImages() != null) {
            fileUploadService.deleteFile(product.getImages());
        }

        // 删除汉服
        return removeById(id);
    }

    @Override
    public List<HanfuProduct> getOnSaleProducts() {
        LambdaQueryWrapper<HanfuProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HanfuProduct::getStatus, 1)
               .orderByDesc(HanfuProduct::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<HanfuProduct> getProductsByDynasty(String dynasty) {
        if (!StringUtils.hasText(dynasty)) {
            throw new IllegalArgumentException("朝代不能为空");
        }

        LambdaQueryWrapper<HanfuProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HanfuProduct::getDynasty, dynasty)
               .orderByDesc(HanfuProduct::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<HanfuProduct> getProductsByStyle(String style) {
        if (!StringUtils.hasText(style)) {
            throw new IllegalArgumentException("款式不能为空");
        }

        LambdaQueryWrapper<HanfuProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HanfuProduct::getStyle, style)
               .orderByDesc(HanfuProduct::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<HanfuProduct> getProductsBySeason(String season) {
        if (!StringUtils.hasText(season)) {
            throw new IllegalArgumentException("季节不能为空");
        }

        LambdaQueryWrapper<HanfuProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HanfuProduct::getSeason, season)
               .orderByDesc(HanfuProduct::getCreateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStock(Long id, Integer quantity) {
        if (id == null || quantity == null) {
            throw new IllegalArgumentException("汉服ID和数量不能为空");
        }

        // 验证汉服是否存在
        HanfuProduct product = getById(id);
        if (product == null) {
            throw new IllegalArgumentException("汉服不存在");
        }

        // 更新库存
        product.setStock(product.getStock() + quantity);
        product.setUpdateTime(LocalDateTime.now());
        return updateById(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSales(Long id, Integer quantity) {
        if (id == null || quantity == null) {
            throw new IllegalArgumentException("汉服ID和数量不能为空");
        }

        // 验证汉服是否存在
        HanfuProduct product = getById(id);
        if (product == null) {
            throw new IllegalArgumentException("汉服不存在");
        }

        // 更新销量
        product.setSales(product.getSales() + quantity);
        product.setUpdateTime(LocalDateTime.now());
        return updateById(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("汉服ID和状态不能为空");
        }

        // 验证汉服是否存在
        HanfuProduct product = getById(id);
        if (product == null) {
            throw new IllegalArgumentException("汉服不存在");
        }

        // 更新状态
        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());
        return updateById(product);
    }

    @Override
    public List<HanfuProduct> searchProducts(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            throw new IllegalArgumentException("搜索关键词不能为空");
        }

        LambdaQueryWrapper<HanfuProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(HanfuProduct::getName, keyword)
               .or()
               .like(HanfuProduct::getDescription, keyword)
               .orderByDesc(HanfuProduct::getCreateTime);
        return list(wrapper);
    }
} 