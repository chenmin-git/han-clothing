package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.Address;
import com.hanfu.mapper.AddressMapper;
import com.hanfu.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {
    
    @Override
    public List<Address> getUserAddresses(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return list(new LambdaQueryWrapper<Address>()
            .eq(Address::getUserId, userId)
            .orderByDesc(Address::getIsDefault)
            .orderByDesc(Address::getCreateTime));
    }
    
    @Override
    public Address getDefaultAddress(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return getOne(new LambdaQueryWrapper<Address>()
            .eq(Address::getUserId, userId)
            .eq(Address::getIsDefault, true));
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        if (userId == null || addressId == null) {
            throw new IllegalArgumentException("用户ID和地址ID不能为空");
        }
        
        // 1. 验证地址是否存在且属于该用户
        Address address = getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在或不属于该用户");
        }
        
        // 2. 取消其他地址的默认状态
        Address updateAddress = new Address();
        updateAddress.setIsDefault(false);
        update(updateAddress,
            new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, true));
        
        // 3. 设置新的默认地址
        Address defaultAddress = new Address();
        defaultAddress.setIsDefault(true);
        update(defaultAddress,
            new LambdaQueryWrapper<Address>()
                .eq(Address::getId, addressId)
                .eq(Address::getUserId, userId));
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addAddress(Address address) {
        if (address == null || address.getUserId() == null) {
            throw new IllegalArgumentException("地址信息或用户ID不能为空");
        }
        
        // 验证必填字段
        if (!StringUtils.hasText(address.getReceiverName()) ||
            !StringUtils.hasText(address.getReceiverPhone()) ||
            !StringUtils.hasText(address.getProvince()) ||
            !StringUtils.hasText(address.getCity()) ||
            !StringUtils.hasText(address.getDetailAddress())) {
            throw new IllegalArgumentException("地址信息不完整");
        }
        
        // 如果是第一个地址，设置为默认地址
        if (count(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, address.getUserId())) == 0) {
            address.setIsDefault(true);
        }
        
        // 如果district为空，设置为空字符串
        if (!StringUtils.hasText(address.getDistrict())) {
            address.setDistrict("");
        }
        
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());
        return save(address);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAddress(Address address) {
        if (address == null || address.getId() == null) {
            throw new IllegalArgumentException("地址信息或地址ID不能为空");
        }
        
        // 验证地址是否存在
        Address existingAddress = getById(address.getId());
        if (existingAddress == null) {
            throw new IllegalArgumentException("地址不存在");
        }
        
        // 验证必填字段
        if (!StringUtils.hasText(address.getReceiverName()) ||
            !StringUtils.hasText(address.getReceiverPhone()) ||
            !StringUtils.hasText(address.getProvince()) ||
            !StringUtils.hasText(address.getCity()) ||
            !StringUtils.hasText(address.getDetailAddress())) {
            throw new IllegalArgumentException("地址信息不完整");
        }
        
        // 如果district为空，设置为空字符串
        if (!StringUtils.hasText(address.getDistrict())) {
            address.setDistrict("");
        }
        
        address.setUpdateTime(LocalDateTime.now());
        return updateById(address);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAddress(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("地址ID不能为空");
        }
        
        // 验证地址是否存在
        Address address = getById(id);
        if (address == null) {
            throw new IllegalArgumentException("地址不存在");
        }
        
        return removeById(id);
    }
} 