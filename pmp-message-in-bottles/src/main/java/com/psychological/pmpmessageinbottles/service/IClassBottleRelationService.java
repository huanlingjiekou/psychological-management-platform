package com.psychological.pmpmessageinbottles.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpmessageinbottles.domain.po.ClassBottleRelation;
import com.psychological.pmpmessageinbottles.enums.ClassBottleRelationStatusEnum;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IClassBottleRelationService extends IService<ClassBottleRelation> {

    ClassBottleRelation createRelation(Long bottleId, Long classId, Long userId);

    IPage<ClassBottleRelation> pageByClassAndStatus(Long classId, ClassBottleRelationStatusEnum status, Page<ClassBottleRelation> page);

    List<ClassBottleRelation> listByClassAndStatus(Long classId, ClassBottleRelationStatusEnum status);

    void updateStatus(Long bottleId, ClassBottleRelationStatusEnum status);
}
