package com.hanfu.enums;

public enum ProductStatus {
    ON_SALE(1, "上架"),
    OFF_SALE(0, "下架");
    private final int code;
    private final String desc;  // 描述信息
    ProductStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    public int getCode() {
        return code;
    }
    public String getDesc() {
        return desc;
    }
    public static ProductStatus fromCode(int code) {
        for (ProductStatus status : ProductStatus.values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown product status code: " + code);
    }
}
