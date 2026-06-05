package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.HanfuProduct;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.util.List;

/**
 * 汉服服务接口
 */
public interface HanfuProductService extends IService<HanfuProduct> {
    
    /**
     * 上传汉服图片
     * @param file 图片文件
     * @return 图片访问路径
     */
    String uploadImage(MultipartFile file);
    
    /**
     * 获取汉服列表（分页）
     */
    Page<HanfuProduct> getProductList(Integer page, Integer size, Long categoryId, String dynasty, String style, 
            BigDecimal minPrice, BigDecimal maxPrice, String sortBy,Integer status);
    
    /**
     * 获取汉服详情
     */
    HanfuProduct getProductDetail(Long id);
    
    /**
     * 获取相关汉服
     */
    List<HanfuProduct> getRelatedProducts(Long id, Integer limit);
    
    /**
     * 创建汉服
     */
    HanfuProduct createProduct(HanfuProduct product);
    
    /**
     * 更新汉服
     */
    HanfuProduct updateProduct(Long id, HanfuProduct product);
    
    /**
     * 删除汉服
     */
    boolean deleteProduct(Long id);
    
    /**
     * 获取上架汉服列表
     * @return 汉服列表
     */
    List<HanfuProduct> getOnSaleProducts();
    
    /**
     * 根据朝代获取汉服列表
     * @param dynasty 朝代
     * @return 汉服列表
     */
    List<HanfuProduct> getProductsByDynasty(String dynasty);
    
    /**
     * 根据款式获取汉服列表
     * @param style 款式
     * @return 汉服列表
     */
    List<HanfuProduct> getProductsByStyle(String style);
    
    /**
     * 根据季节获取汉服列表
     * @param season 季节
     * @return 汉服列表
     */
    List<HanfuProduct> getProductsBySeason(String season);
    
    /**
     * 更新汉服库存
     * @param id 汉服ID
     * @param quantity 数量
     * @return 是否成功
     */
    boolean updateStock(Long id, Integer quantity);
    
    /**
     * 更新汉服销量
     * @param id 汉服ID
     * @param quantity 数量
     * @return 是否成功
     */
    boolean updateSales(Long id, Integer quantity);
    
    /**
     * 更新汉服状态
     * @param id 汉服ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateStatus(Long id, Integer status);
    
    /**
     * 搜索汉服
     * @param keyword 关键词
     * @return 汉服列表
     */
    List<HanfuProduct> searchProducts(String keyword);
} 