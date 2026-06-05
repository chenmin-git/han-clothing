package com.hanfu.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.entity.HanfuActivity;
import com.hanfu.entity.HanfuProduct;
import com.hanfu.entity.HanfuCelebrity;
import com.hanfu.entity.HanfuCraft;
import com.hanfu.entity.HanfuHistory;
import com.hanfu.entity.ForumTopic;
import com.hanfu.mapper.HanfuActivityMapper;
import com.hanfu.mapper.HanfuProductMapper;
import com.hanfu.mapper.HanfuCelebrityMapper;
import com.hanfu.mapper.HanfuCraftMapper;
import com.hanfu.mapper.HanfuHistoryMapper;
import com.hanfu.mapper.ForumTopicMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Configuration
@RequiredArgsConstructor
public class FavoriteConfiguration {
    
    private final HanfuActivityMapper activityMapper;
    private final HanfuProductMapper productMapper;
    private final HanfuCelebrityMapper celebrityMapper;
    private final HanfuCraftMapper craftMapper;
    private final HanfuHistoryMapper historyMapper;
    private final ForumTopicMapper topicMapper;
    
    @Bean
    public Map<String, Function<Long, ?>> targetCheckers() {
        Map<String, Function<Long, ?>> checkers = new HashMap<>();
        checkers.put("activity", activityMapper::selectById);
        checkers.put("product", productMapper::selectById);
        checkers.put("celebrity", celebrityMapper::selectById);
        checkers.put("craft", craftMapper::selectById);
        checkers.put("history", historyMapper::selectById);
        checkers.put("topic", topicMapper::selectById);
        return checkers;
    }
    
    @Bean
    @SuppressWarnings("unchecked")
    public Map<String, Function<List<Long>, Page<Object>>> targetLoaders() {
        Map<String, Function<List<Long>, Page<Object>>> loaders = new HashMap<>();
        
        // 活动加载器
        loaders.put("activity", ids -> {
            Page<HanfuActivity> page = activityMapper.selectPage(
                new Page<>(1, ids.size()),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<HanfuActivity>()
                    .in(HanfuActivity::getId, ids)
            );
            return (Page<Object>) (Page<?>) page;
        });
        
        // 商品加载器
        loaders.put("product", ids -> {
            Page<HanfuProduct> page = productMapper.selectPage(
                new Page<>(1, ids.size()),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<HanfuProduct>()
                    .in(HanfuProduct::getId, ids)
            );
            return (Page<Object>) (Page<?>) page;
        });
        
        // 名人加载器
        loaders.put("celebrity", ids -> {
            Page<HanfuCelebrity> page = celebrityMapper.selectPage(
                new Page<>(1, ids.size()),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<HanfuCelebrity>()
                    .in(HanfuCelebrity::getId, ids)
            );
            return (Page<Object>) (Page<?>) page;
        });
        
        // 工艺加载器
        loaders.put("craft", ids -> {
            Page<HanfuCraft> page = craftMapper.selectPage(
                new Page<>(1, ids.size()),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<HanfuCraft>()
                    .in(HanfuCraft::getId, ids)
            );
            return (Page<Object>) (Page<?>) page;
        });
        
        // 历史加载器
        loaders.put("history", ids -> {
            Page<HanfuHistory> page = historyMapper.selectPage(
                new Page<>(1, ids.size()),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<HanfuHistory>()
                    .in(HanfuHistory::getId, ids)
            );
            return (Page<Object>) (Page<?>) page;
        });
        
        // 主题加载器
        loaders.put("topic", ids -> {
            Page<ForumTopic> page = topicMapper.selectPage(
                new Page<>(1, ids.size()),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ForumTopic>()
                    .in(ForumTopic::getId, ids)
            );
            return (Page<Object>) (Page<?>) page;
        });
        
        return loaders;
    }
}