package com.hanfu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.ShoppingCart;
import com.hanfu.vo.CartItemVO;
import java.util.List;

/**
 * 购物车服务接口
 */
public interface ShoppingCartService extends IService<ShoppingCart> {
    
    /**
     * 获取购物车列表
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartItemVO> getCartItems(Long userId);
    
    /**
     * 添加汉服到购物车
     * @param userId 用户ID
     * @param productId 汉服ID
     * @param quantity 数量
     * @return 购物车项
     */
    ShoppingCart addToCart(Long userId, Long productId, Integer quantity);
    
    /**
     * 更新购物车汉服数量
     * @param userId 用户ID
     * @param productId 汉服ID
     * @param quantity 数量
     * @return 是否更新成功
     */
    Boolean updateQuantity(Long userId, Long productId, Integer quantity);
    
    /**
     * 从购物车移除汉服
     * @param userId 用户ID
     * @param productId 汉服ID
     * @return 是否移除成功
     */
    Boolean removeFromCart(Long userId, Long productId);
    
    /**
     * 清空购物车
     * @param userId 用户ID
     * @return 是否清空成功
     */
    Boolean clearCart(Long userId);
    
    /**
     * 获取购物车汉服数量
     * @param userId 用户ID
     * @return 汉服数量
     */
    Integer getCartItemCount(Long userId);
} 