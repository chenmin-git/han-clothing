package com.hanfu.service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.User;
import java.util.List;

public interface UserService extends IService<User> {
    // 用户认证相关
    User login(String username, String password);
    void register(User user);
    void updatePassword(Long userId, String oldPassword, String newPassword);
    User getCurrentUser();
    
    // 管理员相关
    Page<User> getUserList(Integer page, Integer size, String username, String role);
    void createUser(User user);
    void updateUser(User user);
    void deleteUser(Long id);
    void resetPassword(Long id);

    /**
     * 根据用户名查询用户ID列表
     */
    List<Long> getUserIdsByUsername(String username);
} 