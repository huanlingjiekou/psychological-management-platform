-- MySQL dump 10.13  Distrib 9.4.0, for Linux (x86_64)
--
-- Host: localhost    Database: pmp_information_management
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
-- Table structure for table `class`
--

DROP TABLE IF EXISTS `class`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `class` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `class_name` varchar(100) NOT NULL COMMENT '班级名',
  `class_number` varchar(50) NOT NULL COMMENT '班级编号',
  `instructor_id` bigint DEFAULT NULL COMMENT '关联辅导员ID (逻辑外键)',
  `class_status` tinyint DEFAULT '0' COMMENT '状态 (0:正常, 1:解散, 2:毕业)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班级表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `class`
--

LOCK TABLES `class` WRITE;
/*!40000 ALTER TABLE `class` DISABLE KEYS */;
INSERT INTO `class` VALUES (2057336496051314690,'软件工程本科一班','2026000491',2057120650368487426,0,'2026-05-21 05:43:39'),(2058922494304555010,'机电工程本科一班','2026000528',2058922350892912641,0,'2026-05-25 14:45:52');
/*!40000 ALTER TABLE `class` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `instructor`
--

DROP TABLE IF EXISTS `instructor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `instructor` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID (关联user表)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='辅导员表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `instructor`
--

LOCK TABLES `instructor` WRITE;
/*!40000 ALTER TABLE `instructor` DISABLE KEYS */;
INSERT INTO `instructor` VALUES (2057120650368487426,2057120650368487425,'2026-05-20 15:25:56'),(2058922350892912641,2058922350892912640,'2026-05-25 14:45:18');
/*!40000 ALTER TABLE `instructor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `student`
--

DROP TABLE IF EXISTS `student`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `student` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID (关联user表)',
  `class_id` bigint DEFAULT NULL COMMENT '所属班级ID (关联class表)',
  `semester_id` bigint DEFAULT NULL COMMENT '学期ID (关联semester表)',
  `is_key_focus` tinyint(1) DEFAULT '0' COMMENT '是否为重点关注对象 (0:否, 1:是)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `is_history_key_focus` tinyint DEFAULT '0' COMMENT '是否有历史重点关注记录',
  `parent_contact` varchar(50) DEFAULT NULL COMMENT '家长联系方式',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学生表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `student`
--

LOCK TABLES `student` WRITE;
/*!40000 ALTER TABLE `student` DISABLE KEYS */;
INSERT INTO `student` VALUES (2057337319070228482,2057337319070228481,2057336496051314690,2057336496051314689,1,'2026-05-21 05:46:55',1,NULL),(2058922184890748930,2058922184890748929,2057336496051314690,2057336496051314689,0,'2026-05-25 14:44:38',0,NULL),(2058922988901076993,2058922988901076992,2058922494304555010,2057336496051314689,1,'2026-05-25 14:47:50',1,NULL),(2058926652399128577,2058926652399128576,2058922494304555010,2057336496051314689,1,'2026-05-25 15:02:23',1,NULL),(2058926883786248193,2058926883786248192,2058922494304555010,2057336496051314689,0,'2026-05-25 15:03:18',0,NULL);
/*!40000 ALTER TABLE `student` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-09  2:47:34


CREATE TABLE semester (
    id INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    semester_name VARCHAR(100) NOT NULL COMMENT '学期名 (semester_name)',
    start_time DATE DEFAULT NULL COMMENT '开始时间 (start_time)',
    end_time DATE DEFAULT NULL COMMENT '结束时间 (end_time)',
    total_weeks INT DEFAULT 0 COMMENT '总周数 (total_weeks)',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表';

-- 2. 创建学期周表 (semester_weeks)
CREATE TABLE semester_weeks (
    id INT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    semester_id INT NOT NULL COMMENT '来源semester表ID (semester_id) - 逻辑关联',
    week_number INT NOT NULL COMMENT '周数 (week_number)',
    week_start_date DATE DEFAULT NULL COMMENT '此周开始日期 (week_start_date)',
    week_end_date DATE DEFAULT NULL COMMENT '此周结束日期 (week_end_date)',
    PRIMARY KEY (id),
    -- 建议添加索引以加快查询速度（虽然不强制建立外键）
    INDEX idx_semester_id (semester_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期周表';



-- 2代加入
ALTER TABLE student ADD COLUMN is_history_key_focus TINYINT(1) DEFAULT 0 COMMENT '是否有重点关注记录 (0:否, 1:是)';

-- 2. 添加“入学时间/学期ID”字段 (关联 semester 表)
ALTER TABLE student ADD COLUMN semester_id BIGINT DEFAULT NULL COMMENT '入学学期ID (关联semester表)';

-- 3. 添加“家长联系方式”字段
ALTER TABLE student ADD COLUMN parent_contact VARCHAR(50) DEFAULT NULL COMMENT '家长联系方式';
