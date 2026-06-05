package com.hanfu.controller;

import com.hanfu.common.Result;
import com.hanfu.entity.Address;
import com.hanfu.service.AddressService;
import com.hanfu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final UserService userService;

    @GetMapping
    public Result<List<Address>> getUserAddresses() {
        Long userId = userService.getCurrentUser().getId();
        return Result.success(addressService.getUserAddresses(userId));
    }

    @PostMapping
    public Result<Void> addAddress(@RequestBody Address address) {
        Long userId = userService.getCurrentUser().getId();
        address.setUserId(userId);
        addressService.addAddress(address);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(@PathVariable Long id) {
        addressService.deleteAddress(id);
        return Result.success();
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefaultAddress(@PathVariable Long id) {
        Long userId = userService.getCurrentUser().getId();
        addressService.setDefaultAddress(userId, id);
        return Result.success();
    }
} 