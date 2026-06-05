package com.hanfu.controller;

import com.hanfu.common.Result;
import com.hanfu.entity.ShoppingCart;
import com.hanfu.service.ShoppingCartService;
import com.hanfu.service.UserService;
import com.hanfu.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class ShoppingCartController {
    private final ShoppingCartService cartService;
    private final UserService userService;

    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    public Result<List<CartItemVO>> list() {
        Long userId = userService.getCurrentUser().getId();
        return Result.success(cartService.getCartItems(userId));
    }

    /**
     * 添加汉服到购物车
     */
    @PostMapping("/add")
    public Result<ShoppingCart> addToCart(@RequestParam Long productId, @RequestParam Integer quantity) {
        Long userId = userService.getCurrentUser().getId();
        return Result.success(cartService.addToCart(userId, productId, quantity));
    }

    /**
     * 更新购物车汉服数量
     */
    @PutMapping("/update")
    public Result<Boolean> updateQuantity(@RequestParam Long productId, @RequestParam Integer quantity) {
        Long userId = userService.getCurrentUser().getId();
        return Result.success(cartService.updateQuantity(userId, productId, quantity));
    }

    /**
     * 从购物车移除汉服
     */
    @DeleteMapping("/remove")
    public Result<Boolean> removeFromCart(@RequestParam Long productId) {
        Long userId = userService.getCurrentUser().getId();
        return Result.success(cartService.removeFromCart(userId, productId));
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<Boolean> clearCart() {
        Long userId = userService.getCurrentUser().getId();
        return Result.success(cartService.clearCart(userId));
    }

    /**
     * 获取购物车汉服数量
     */
    @GetMapping("/count")
    public Result<Integer> getCartItemCount() {
        Long userId = userService.getCurrentUser().getId();
        return Result.success(cartService.getCartItemCount(userId));
    }
} 