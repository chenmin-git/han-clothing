package com.hanfu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.Address;
import java.util.List;

/**
 * 地址服务接口
 */
public interface AddressService extends IService<Address> {
    
    /**
     * 获取用户的所有地址
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> getUserAddresses(Long userId);
    
    /**
     * 获取用户的默认地址
     * @param userId 用户ID
     * @return 默认地址，如果没有则返回null
     */
    Address getDefaultAddress(Long userId);
    
    /**
     * 设置用户的默认地址
     * @param userId 用户ID
     * @param addressId 地址ID
     */
    void setDefaultAddress(Long userId, Long addressId);
    
    /**
     * 添加新地址
     * @param address 地址信息
     * @return 是否添加成功
     */
    boolean addAddress(Address address);
    
    /**
     * 更新地址信息
     * @param address 地址信息
     * @return 是否更新成功
     */
    boolean updateAddress(Address address);
    
    /**
     * 删除地址
     * @param id 地址ID
     * @return 是否删除成功
     */
    boolean deleteAddress(Long id);
} 