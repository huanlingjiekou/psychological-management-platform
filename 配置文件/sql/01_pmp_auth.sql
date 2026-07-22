-- MySQL dump 10.13  Distrib 9.4.0, for Linux (x86_64)
--
-- Host: localhost    Database: pmp_auth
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
-- Table structure for table `role_permission`
--

DROP TABLE IF EXISTS `role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permission` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `role_name` varchar(50) NOT NULL COMMENT '角色名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_permission`
--

LOCK TABLES `role_permission` WRITE;
/*!40000 ALTER TABLE `role_permission` DISABLE KEYS */;
/*!40000 ALTER TABLE `role_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `account` varchar(50) NOT NULL COMMENT '账号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `phone_number` varchar(20) DEFAULT NULL COMMENT '手机号',
  `gender` tinyint(1) DEFAULT NULL COMMENT '性别 (0:女 1:男)',
  `role_id` bigint DEFAULT NULL COMMENT '关联角色ID (逻辑外键)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (2024103010102,'admin','$2a$10$w/PLP1gmzCbrQC2cMKOCVObWpgTuZYt5Dd7FMiOhOKOr1MqGi8UeK','admin','123',0,3,'2026-05-20 13:26:34'),(2057120649902845953,'2026000829','$2a$10$JvaDBjJhGj7.PiEcdQgwIOW3Zx5D7nJa6izyrwgPIB5IW9FKJv4pm','辅导员1',NULL,1,1,'2026-05-20 15:25:56'),(2057337318856323074,'2024103010101','$2a$10$/yoKHfUgWH1fG/WzsfGFQ.uNsFNgCCNe.TuvzMnojIKF/.3OLriSe','王境泽',NULL,1,2,'2026-05-21 05:46:55'),(2058922184752238594,'2024103010102','$2a$10$O2DFlfXQ2V4KUdCvXLE5TeCOkUvz9RbxtPBBtse59TmryR4U8uytu','独角兽',NULL,0,2,'2026-05-25 14:44:38'),(2058922350892814337,'2026000935','$2a$10$YOsyL9anEDRIQGUC41ftxOy77WoyBBiC96gbSXPj73jO8HkAme8C6','辅导员2',NULL,1,1,'2026-05-25 14:45:18'),(2058922988900978689,'2024103110101','$2a$10$5QxK5LThoKBPZgh1t2hYg.w5u6HWURfhEGxPKHLuI32ZziLjtD23C','拉菲',NULL,1,2,'2026-05-25 14:47:50'),(2058926652197703681,'2024103110102','$2a$10$Ra38Cgg8KTd9H6jmgm4l5.6tRu37UCEkhghOrrsgRPEdpFTt7PApy','长门',NULL,0,2,'2026-05-25 15:02:23'),(2058926882339164161,'2024103110103','$2a$10$yX0VEyrPfokVAHATdsrHTOIm/UGkJGXc1JIt6BfPJIyWOVace0HZW','标枪',NULL,0,2,'2026-05-25 15:03:18');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-09  2:47:02
