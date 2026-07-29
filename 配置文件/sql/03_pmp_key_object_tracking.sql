-- MySQL dump 10.13  Distrib 9.4.0, for Linux (x86_64)
--
-- Host: localhost    Database: pmp_key_object_tracking
-- ------------------------------------------------------
-- Server version	9.4.0


CREATE TABLE `weekly_report` (
                                 `id` BIGINT NOT NULL COMMENT '主键ID（非自增）',
                                 `semester_weeks_id` BIGINT DEFAULT NULL COMMENT '学期周次ID',
                                 `next_step` VARCHAR(500) DEFAULT NULL COMMENT '下一步拟采取措施',
                                 `week_score` DECIMAL(5,2) DEFAULT NULL COMMENT '本周分值',
                                 `sleep_diet` VARCHAR(255) DEFAULT NULL COMMENT '睡眠饮食情况',
                                 `learning_state` VARCHAR(255) DEFAULT NULL COMMENT '学习状态',
                                 `overview_of_recent` TEXT DEFAULT NULL COMMENT '近况概述',
                                 `interpersonal_relationships` TEXT DEFAULT NULL COMMENT '人际关系',
                                 `crisis_situation` TEXT DEFAULT NULL COMMENT '危机情况',
                                 `important_events` TEXT DEFAULT NULL COMMENT '重要生活事件',
                                 `seeking_help` VARCHAR(255) DEFAULT NULL COMMENT '自助或求助行为',
                                 `add_info_id` BIGINT DEFAULT NULL COMMENT '重点关注附加信息ID（关联 additional_info_of_key_focus.id）',
                                 `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='周报表';


CREATE TABLE `additional_info_of_key_focus` (
                                                `id` BIGINT NOT NULL COMMENT '主键ID（非自增）',
                                                `student_id` BIGINT NOT NULL COMMENT '来源Student表ID',
                                                `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
                                                `basic_information` TEXT DEFAULT NULL COMMENT '基本情况',
                                                `consultation_intention` VARCHAR(255) DEFAULT NULL COMMENT '咨询意愿',
                                                `add_weekly_reporting_time` DATETIME DEFAULT NULL COMMENT '加入周报时间',
                                                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                PRIMARY KEY (`id`),
                                                KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='重点关注对象附加信息表';

CREATE TABLE `home_school_communication_report` (
                                                    `id` BIGINT NOT NULL COMMENT '主键ID（非自增）',
                                                    `start_semester_weeks_id` BIGINT DEFAULT NULL COMMENT '起始周ID（来源学期周）',
                                                    `end_semester_weeks_id` BIGINT DEFAULT NULL COMMENT '结束周ID（来源学期周）',
                                                    `note` TEXT DEFAULT NULL COMMENT '备注',
                                                    `communication_form` VARCHAR(100) DEFAULT NULL COMMENT '家校沟通形式',
                                                    `communication_time` DATETIME DEFAULT NULL COMMENT '家校沟通时间',
                                                    `add_info_id` BIGINT DEFAULT NULL COMMENT '关联重点关注信息ID（关联 additional_info_of_key_focus.id）',
                                                    `record_of_communication` TEXT DEFAULT NULL COMMENT '家校沟通内容记录',
                                                    `participants_in_communication` VARCHAR(255) DEFAULT NULL COMMENT '家校沟通参与者',
                                                    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家校汇报表';