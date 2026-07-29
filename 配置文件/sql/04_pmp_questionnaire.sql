-- MySQL dump 10.13  Distrib 9.4.0, for Linux (x86_64)
--
-- Host: localhost    Database: pmp_questionnaire
-- ------------------------------------------------------
-- Server version	9.4.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `ans_record`
--

DROP TABLE IF EXISTS `ans_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ans_record` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `que_plan_id` bigint DEFAULT NULL COMMENT '来源que_plan表 (关联计划ID)',
  `student_id` bigint DEFAULT NULL COMMENT '来源student表 (关联学生ID)',
  `que_templete_id` bigint DEFAULT NULL COMMENT '来源que_templete表 (冗余模板ID)',
  `ans_detail` json DEFAULT NULL COMMENT '回答JSON (具体答题内容)',
  `score` decimal(10,2) DEFAULT '0.00' COMMENT '分数',
  `submission_time` datetime DEFAULT NULL COMMENT '提交时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='回答记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `que_plan`
--

DROP TABLE IF EXISTS `que_plan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `que_plan` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `que_templete_id` bigint DEFAULT NULL COMMENT '来源que_templete表 (问卷模板ID)',
  `project_description` varchar(255) DEFAULT NULL COMMENT '计划描述',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `que_status` tinyint DEFAULT '0' COMMENT '状态 (0:未开始, 1:进行, 2:暂停, 3:结束)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `plan_name` varchar(50) NOT NULL COMMENT '问卷名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问卷计划表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `que_class_relation`
--

DROP TABLE IF EXISTS `que_class_relation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `que_class_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID (自增)',
  `class_id` bigint DEFAULT NULL COMMENT '班级ID',
  `que_plan_id` bigint DEFAULT NULL COMMENT '问卷计划ID',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问卷计划与班级关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `que_templete`
--

DROP TABLE IF EXISTS `que_templete`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `que_templete` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `questionnaire_number` varchar(50) DEFAULT NULL COMMENT '问卷编号',
  `que_template_name` varchar(100) DEFAULT NULL COMMENT '问卷模板名称',
  `que_tem_description` varchar(255) DEFAULT NULL COMMENT '问卷模板描述',
  `que_title` json DEFAULT NULL COMMENT '问卷题目JSON (存储题目结构)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问卷模板表';
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
