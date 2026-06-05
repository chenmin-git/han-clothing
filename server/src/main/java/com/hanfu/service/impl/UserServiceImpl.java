package com.hanfu.service.impl;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.User;
import com.hanfu.mapper.UserMapper;
import com.hanfu.service.UserService;
import io.micrometer.common.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User login(String username, String password) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getPassword, password));
        if (user != null) {
            StpUtil.login(user.getId());
            // 设置用户角色
            StpUtil.getSession().set("role", user.getRole());
            // 设置角色列表
            StpUtil.getSession().set("roleList", new String[]{user.getRole()});
        }
        return user;
    }

    @Override
    @Transactional
    public void register(User user) {
        // 检查用户名是否已存在
        if (this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername())) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        // 设置默认角色
        user.setRole("user");
        this.save(user);
    }

    @Override
    @Transactional
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null || !user.getPassword().equals(oldPassword)) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(newPassword);
        this.updateById(user);
    }

    @Override
    public User getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        return this.getById(userId);
    }
    
    @Override
    public Page<User> getUserList(Integer page, Integer size, String username, String role) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        // 添加查询条件
        if (StringUtils.isNotBlank(username)) {
            queryWrapper.like(User::getUsername, username);
        }
        if (StringUtils.isNotBlank(role)) {
            queryWrapper.eq(User::getRole, role);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc(User::getCreateTime);
        
        // 执行分页查询
        return baseMapper.selectPage(pageParam, queryWrapper);
    }
    
    @Override
    @Transactional
    public void createUser(User user) {
        // 检查用户名是否已存在
        if (this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername())) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        this.save(user);
    }
    
    @Override
    @Transactional
    public void updateUser(User user) {
        // 检查用户名是否已存在（排除自身）
        if (this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername())
                .ne(User::getId, user.getId())) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        this.updateById(user);
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        this.removeById(id);
    }
    
    @Override
    @Transactional
    public void resetPassword(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 重置为默认密码
        user.setPassword("123456");
        this.updateById(user);
    }

    @Override
    public List<Long> getUserIdsByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(User::getUsername, username)
                .select(User::getId);
        return listObjs(wrapper, obj -> ((Long) obj));
    }
} 