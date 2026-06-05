package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.HanfuCelebrity;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * 汉服名人服务接口
 */
public interface HanfuCelebrityService extends IService<HanfuCelebrity> {
    
    /**
     * 上传名人图片
     * @param file 图片文件
     * @return 图片访问路径
     */
    String uploadImage(MultipartFile file);
    
    /**
     * 删除名人信息（物理删除）
     * @param id 名人ID
     */
    void deleteCelebrity(Long id);
    
    /**
     * 获取名人列表（分页）
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    Page<HanfuCelebrity> getCelebrityList(Integer page, Integer size);
    
    /**
     * 获取名人详情
     * @param id 名人ID
     * @return 名人信息
     */
    HanfuCelebrity getCelebrityDetail(Long id);
    
    /**
     * 创建名人信息
     * @param celebrity 名人信息
     * @return 创建的名人信息
     */
    HanfuCelebrity createCelebrity(HanfuCelebrity celebrity);
    
    /**
     * 更新名人信息
     * @param id 名人ID
     * @param celebrity 名人信息
     * @return 更新后的名人信息
     */
    HanfuCelebrity updateCelebrity(Long id, HanfuCelebrity celebrity);
    
    /**
     * 逻辑删除名人信息
     * @param id 名人ID
     * @return 是否删除成功
     */
    boolean deleteCelebrityLogic(Long id);
    
    /**
     * 获取最新的名人列表
     * @param limit 限制数量
     * @return 名人列表
     */
    List<HanfuCelebrity> getLatestCelebrities(Integer limit);
} 