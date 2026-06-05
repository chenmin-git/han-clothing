package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.ShoppingCart;
import com.hanfu.entity.HanfuProduct;
import com.hanfu.mapper.ShoppingCartMapper;
import com.hanfu.service.ShoppingCartService;
import com.hanfu.service.HanfuProductService;
import com.hanfu.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements ShoppingCartService {
    
    private final ShoppingCartMapper cartMapper;
    private final HanfuProductService productService;

    @Override
    public List<CartItemVO> getCartItems(Long userId) {
        // 1. 获取购物车列表
        List<ShoppingCart> cartItems = cartMapper.selectList(
            new LambdaQueryWrapper<ShoppingCart>()
                .eq(ShoppingCart::getUserId, userId)
        );

        if (cartItems.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 获取所有汉服ID
        List<Long> productIds = cartItems.stream()
            .map(ShoppingCart::getProductId)
            .collect(Collectors.toList());

        // 3. 批量查询汉服信息
        List<HanfuProduct> products = productService.listByIds(productIds);
        Map<Long, HanfuProduct> productMap = products.stream()
            .collect(Collectors.toMap(HanfuProduct::getId, product -> product));

        // 4. 获取所有分类ID
        List<Long> categoryIds = products.stream()
            .map(HanfuProduct::getCategoryId)
            .distinct()
            .collect(Collectors.toList());

        // 5. 批量查询分类信息
        List<HanfuProduct> categories = productService.listByIds(categoryIds);
        Map<Long, String> categoryNameMap = categories.stream()
            .collect(Collectors.toMap(HanfuProduct::getCategoryId, HanfuProduct::getName));

        // 6. 组装VO对象
        return cartItems.stream().map(cart -> {
            CartItemVO vo = new CartItemVO();
            HanfuProduct product = productMap.get(cart.getProductId());
            
            vo.setId(cart.getId());
            vo.setProductId(cart.getProductId());
            vo.setQuantity(cart.getQuantity());
            
            if (product != null) {
                vo.setName(product.getName());
                vo.setImage(product.getImages());
                vo.setPrice(product.getPrice());
                vo.setStock(product.getStock());
                vo.setCategoryName(categoryNameMap.get(product.getCategoryId()));
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShoppingCart addToCart(Long userId, Long productId, Integer quantity) {
        // 参数验证
        if (userId == null || productId == null || quantity == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("汉服数量必须大于0");
        }
        
        // 验证汉服是否存在且有库存
        HanfuProduct product = productService.getById(productId);
        if (product == null) {
            throw new IllegalArgumentException("汉服不存在");
        }
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("汉服库存不足");
        }
        
        // 检查购物车是否已存在该汉服
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId)
               .eq(ShoppingCart::getProductId, productId);
        
        ShoppingCart cartItem = getOne(wrapper);
        if (cartItem != null) {
            // 更新数量
            int newQuantity = cartItem.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new IllegalArgumentException("汉服库存不足");
            }
            
            cartItem.setQuantity(newQuantity);
            cartItem.setUpdateTime(LocalDateTime.now());
            updateById(cartItem);
            return cartItem;
        }
        
        // 新增购物车项
        cartItem = new ShoppingCart();
        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartItem.setQuantity(quantity);
        cartItem.setCreateTime(LocalDateTime.now());
        cartItem.setUpdateTime(LocalDateTime.now());
        save(cartItem);
        
        return cartItem;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateQuantity(Long userId, Long productId, Integer quantity) {
        // 参数验证
        if (userId == null || productId == null || quantity == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("汉服数量必须大于0");
        }
        
        // 验证汉服是否存在且有库存
        HanfuProduct product = productService.getById(productId);
        if (product == null) {
            throw new IllegalArgumentException("汉服不存在");
        }
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("汉服库存不足");
        }
        
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId)
               .eq(ShoppingCart::getProductId, productId);
        
        ShoppingCart cartItem = getOne(wrapper);
        if (cartItem == null) {
            throw new IllegalArgumentException("购物车中不存在该汉服");
        }
        
        cartItem.setQuantity(quantity);
        cartItem.setUpdateTime(LocalDateTime.now());
        return updateById(cartItem);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeFromCart(Long userId, Long productId) {
        // 参数验证
        if (userId == null || productId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId)
               .eq(ShoppingCart::getProductId, productId);
        
        ShoppingCart cartItem = getOne(wrapper);
        if (cartItem == null) {
            throw new IllegalArgumentException("购物车中不存在该汉服");
        }
        
        return removeById(cartItem.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean clearCart(Long userId) {
        // 参数验证
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        
        return remove(wrapper);
    }
    
    @Override
    public Integer getCartItemCount(Long userId) {
        // 参数验证
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        return Math.toIntExact(count(wrapper));
    }
} 