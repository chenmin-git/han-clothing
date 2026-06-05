package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.HanfuProduct;
import com.hanfu.service.HanfuProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * 汉服控制器
 */
@RestController
@RequestMapping("/api/products")
public class HanfuProductController {

    @Autowired
    private HanfuProductService productService;

    /**
     * 获取汉服列表（分页）
     */
    @GetMapping
    public Result<Page<HanfuProduct>> getProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String dynasty,
            @RequestParam(required = false) String style,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sortBy) {
        Page<HanfuProduct> products = productService.getProductList(page, size, categoryId, dynasty, style, minPrice, maxPrice, sortBy,null);
        return Result.success(products);
    }



    /**
     * 获取汉服列表（分页）
     */
    @GetMapping("/on-sale/list")
    public Result<Page<HanfuProduct>> getProductListOnSale(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String dynasty,
            @RequestParam(required = false) String style,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sortBy) {
        Page<HanfuProduct> products = productService.getProductList(page, size, categoryId, dynasty, style, minPrice, maxPrice, sortBy,1);
        return Result.success(products);
    }


    /**
     * 获取汉服详情
     */
    @GetMapping("/{id}")
    public Result<HanfuProduct> getProductDetail(@PathVariable Long id) {
        HanfuProduct product = productService.getProductDetail(id);
        return Result.success(product);
    }

    /**
     * 获取相关汉服
     */
    @GetMapping("/{id}/related")
    public Result<List<HanfuProduct>> getRelatedProducts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "4") Integer limit) {
        List<HanfuProduct> products = productService.getRelatedProducts(id, limit);
        return Result.success(products);
    }

    /**
     * 创建汉服
     */
    @PostMapping
    public Result<HanfuProduct> createProduct(@RequestBody HanfuProduct product) {
        HanfuProduct created = productService.createProduct(product);
        return Result.success(created);
    }

    /**
     * 更新汉服
     */
    @PutMapping("/{id}")
    public Result<HanfuProduct> updateProduct(
            @PathVariable Long id,
            @RequestBody HanfuProduct product) {
        HanfuProduct updated = productService.updateProduct(id, product);
        return Result.success(updated);
    }

    /**
     * 删除汉服
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteProduct(@PathVariable Long id) {
        boolean success = productService.deleteProduct(id);
        return Result.success(success);
    }

    /**
     * 获取上架汉服列表
     */
    @GetMapping("/on-sale")
    public Result<List<HanfuProduct>> getOnSaleProducts() {
        List<HanfuProduct> products = productService.getOnSaleProducts();
        return Result.success(products);
    }

    /**
     * 根据朝代获取汉服列表
     */
    @GetMapping("/dynasty/{dynasty}")
    public Result<List<HanfuProduct>> getProductsByDynasty(@PathVariable String dynasty) {
        List<HanfuProduct> products = productService.getProductsByDynasty(dynasty);
        return Result.success(products);
    }

    /**
     * 根据款式获取汉服列表
     */
    @GetMapping("/style/{style}")
    public Result<List<HanfuProduct>> getProductsByStyle(@PathVariable String style) {
        List<HanfuProduct> products = productService.getProductsByStyle(style);
        return Result.success(products);
    }

    /**
     * 根据季节获取汉服列表
     */
    @GetMapping("/season/{season}")
    public Result<List<HanfuProduct>> getProductsBySeason(@PathVariable String season) {
        List<HanfuProduct> products = productService.getProductsBySeason(season);
        return Result.success(products);
    }

    /**
     * 更新汉服库存
     */
    @PutMapping("/{id}/stock")
    public Result<Boolean> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        boolean success = productService.updateStock(id, quantity);
        return Result.success(success);
    }

    /**
     * 更新汉服销量
     */
    @PutMapping("/{id}/sales")
    public Result<Boolean> updateSales(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        boolean success = productService.updateSales(id, quantity);
        return Result.success(success);
    }

    /**
     * 更新汉服状态
     */
    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        boolean success = productService.updateStatus(id, status);
        return Result.success(success);
    }

    /**
     * 搜索汉服
     */
    @GetMapping("/search")
    public Result<List<HanfuProduct>> searchProducts(@RequestParam String keyword) {
        List<HanfuProduct> products = productService.searchProducts(keyword);
        return Result.success(products);
    }
} 