package com.hanfu.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemVO {
    /**
     * 购物车项ID
     */
    private Long id;

    /**
     * 汉服ID
     */
    private Long productId;

    /**
     * 汉服名称
     */
    private String name;

    /**
     * 汉服图片
     */
    private String image;

    /**
     * 汉服分类名称
     */
    private String categoryName;

    /**
     * 汉服单价
     */
    private BigDecimal price;

    /**
     * 购买数量
     */
    private Integer quantity;

    /**
     * 汉服库存
     */
    private Integer stock;
} 