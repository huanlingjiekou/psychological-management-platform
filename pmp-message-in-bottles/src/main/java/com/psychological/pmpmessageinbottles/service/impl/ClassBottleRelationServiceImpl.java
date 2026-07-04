package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpmessageinbottles.domain.po.ClassBottleRelation;
import com.psychological.pmpmessageinbottles.enums.ClassBottleRelationStatusEnum;
import com.psychological.pmpmessageinbottles.mapper.ClassBottleRelationMapper;
import com.psychological.pmpmessageinbottles.service.IClassBottleRelationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClassBottleRelationServiceImpl extends ServiceImpl<ClassBottleRelationMapper, ClassBottleRelation> implements IClassBottleRelationService {

    @Override
    public ClassBottleRelation createRelation(Long bottleId, Long classId, Long userId) {
        if (bottleId == null) {
            throw new IllegalArgumentException("漂流瓶ID不能为空");
        }

        ClassBottleRelation exist = this.getOne(
                new LambdaQueryWrapper<ClassBottleRelation>()
                        .eq(ClassBottleRelation::getBottleId, bottleId)
        );
        if (exist != null) {
            log.warn("漂流瓶{}已存在班级关联，跳过创建", bottleId);
            return exist;
        }

        LocalDateTime now = LocalDateTime.now();
        ClassBottleRelation relation = new ClassBottleRelation();
        relation.setBottleId(bottleId);
        relation.setClassId(classId);
        relation.setUserId(userId);
        relation.setStatus(ClassBottleRelationStatusEnum.PENDING);
        relation.setCreateTime(now);
        relation.setUpdateTime(now);

        this.save(relation);
        log.info("创建班级-漂流瓶关联: bottleId={}, classId={}, userId={}", bottleId, classId, userId);

        return relation;
    }

    @Override
    public IPage<ClassBottleRelation> pageByClassAndStatus(Long classId, ClassBottleRelationStatusEnum status, Page<ClassBottleRelation> page) {
        LambdaQueryWrapper<ClassBottleRelation> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(ClassBottleRelation::getClassId, classId);
        }
        if (status != null) {
            wrapper.eq(ClassBottleRelation::getStatus, status);
        }
        wrapper.orderByDesc(ClassBottleRelation::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<ClassBottleRelation> listByClassAndStatus(Long classId, ClassBottleRelationStatusEnum status) {
        LambdaQueryWrapper<ClassBottleRelation> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(ClassBottleRelation::getClassId, classId);
        }
        if (status != null) {
            wrapper.eq(ClassBottleRelation::getStatus, status);
        }
        wrapper.orderByDesc(ClassBottleRelation::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public void updateStatus(Long bottleId, ClassBottleRelationStatusEnum status) {
        if (bottleId == null || status == null) {
            return;
        }
        ClassBottleRelation relation = this.getOne(
                new LambdaQueryWrapper<ClassBottleRelation>()
                        .eq(ClassBottleRelation::getBottleId, bottleId)
        );
        if (relation == null) {
            log.warn("漂流瓶{}无班级关联，无法更新状态", bottleId);
            return;
        }
        relation.setStatus(status);
        relation.setUpdateTime(LocalDateTime.now());
        this.updateById(relation);
        log.info("更新漂流瓶{}关联状态为: {}", bottleId, status);
    }
}
