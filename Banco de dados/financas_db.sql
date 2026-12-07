CREATE DATABASE  IF NOT EXISTS `financas_db` /*!40100 DEFAULT CHARACTER SET latin1 COLLATE latin1_swedish_ci */;
USE `financas_db`;
-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: financas_db
-- ------------------------------------------------------
-- Server version	5.5.5-10.4.27-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `categoria`
--

DROP TABLE IF EXISTS `categoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `nome` varchar(50) NOT NULL,
  `tipo` varchar(10) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `nome` (`nome`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categoria`
--

LOCK TABLES `categoria` WRITE;
/*!40000 ALTER TABLE `categoria` DISABLE KEYS */;
INSERT INTO `categoria` VALUES (1,'Salário','ENTRADA'),(2,'Freelance','ENTRADA'),(3,'Rendimentos','ENTRADA'),(4,'Férias','ENTRADA'),(5,'Décimo Terceiro','ENTRADA'),(6,'PLR','ENTRADA'),(7,'Saldo Anterior','ENTRADA'),(8,'Outras Entradas','ENTRADA'),(9,'Alimentação','SAIDA'),(10,'Moradia','SAIDA'),(11,'Transporte','SAIDA'),(12,'Saúde','SAIDA'),(13,'Educação','SAIDA'),(14,'Assinaturas','SAIDA'),(15,'Eletrônicos','SAIDA'),(16,'Vestuário','SAIDA'),(17,'Lazer','SAIDA'),(18,'Outras Saídas','SAIDA');
/*!40000 ALTER TABLE `categoria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `meio_pagamento`
--

DROP TABLE IF EXISTS `meio_pagamento`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `meio_pagamento` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `nome` varchar(30) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `nome` (`nome`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `meio_pagamento`
--

LOCK TABLES `meio_pagamento` WRITE;
/*!40000 ALTER TABLE `meio_pagamento` DISABLE KEYS */;
INSERT INTO `meio_pagamento` VALUES (6,'Boleto'),(2,'Cartão de Crédito'),(3,'Cartão de Débito'),(4,'Dinheiro'),(1,'Pix'),(5,'Transferência / TED');
/*!40000 ALTER TABLE `meio_pagamento` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tag`
--

DROP TABLE IF EXISTS `tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `nome` varchar(50) NOT NULL,
  `fk_usuario_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_tag_usuario` (`fk_usuario_id`),
  CONSTRAINT `fk_tag_usuario` FOREIGN KEY (`fk_usuario_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tag`
--

LOCK TABLES `tag` WRITE;
/*!40000 ALTER TABLE `tag` DISABLE KEYS */;
INSERT INTO `tag` VALUES (1,'Fixo',1),(2,'Casa',1),(3,'Filhos',1),(4,'Mercado',1),(5,'Cartão',1),(6,'Lazer',1);
/*!40000 ALTER TABLE `tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transacao`
--

DROP TABLE IF EXISTS `transacao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transacao` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `data_transacao` date NOT NULL,
  `descricao` varchar(150) NOT NULL,
  `valor` decimal(10,2) NOT NULL,
  `tipo` varchar(10) NOT NULL,
  `mes_referencia` varchar(7) NOT NULL,
  `bandeira` varchar(20) DEFAULT NULL,
  `parcela_atual` int(11) DEFAULT NULL,
  `total_parcelas` int(11) DEFAULT NULL,
  `fk_categoria_id` bigint(20) NOT NULL,
  `fk_meio_pagamento_id` bigint(20) NOT NULL,
  `fk_usuario_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_transacao_categoria` (`fk_categoria_id`),
  KEY `fk_transacao_meio_pagamento` (`fk_meio_pagamento_id`),
  KEY `fk_transacao_usuario` (`fk_usuario_id`),
  CONSTRAINT `fk_transacao_categoria` FOREIGN KEY (`fk_categoria_id`) REFERENCES `categoria` (`id`),
  CONSTRAINT `fk_transacao_meio_pagamento` FOREIGN KEY (`fk_meio_pagamento_id`) REFERENCES `meio_pagamento` (`id`),
  CONSTRAINT `fk_transacao_usuario` FOREIGN KEY (`fk_usuario_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transacao`
--

LOCK TABLES `transacao` WRITE;
/*!40000 ALTER TABLE `transacao` DISABLE KEYS */;
INSERT INTO `transacao` VALUES (1,'2026-12-05','Salário Líquido Dev Java Sênior',14800.00,'ENTRADA','2026-12',NULL,NULL,NULL,1,1,1),(2,'2026-12-05','Aluguel Apartamento 3 Quartos',3450.00,'SAIDA','2026-12',NULL,NULL,NULL,10,6,1),(3,'2026-12-07','Taxa de Condomínio',680.00,'SAIDA','2026-12',NULL,NULL,NULL,10,6,1),(4,'2026-12-08','Mensalidade Escolar - Filho (12 anos)',1380.00,'SAIDA','2026-12',NULL,NULL,NULL,13,6,1),(5,'2026-12-08','Mensalidade Escolar - Filha (9 anos)',1250.00,'SAIDA','2026-12',NULL,NULL,NULL,13,6,1),(6,'2026-12-10','Natação (Filha) e Inglês (Filho)',340.00,'SAIDA','2026-12',NULL,NULL,NULL,13,1,1),(7,'2026-12-10','Conta Energia Elétrica',315.40,'SAIDA','2026-12',NULL,NULL,NULL,10,1,1),(8,'2026-12-10','Internet Fibra 600MB (Home Office)',149.90,'SAIDA','2026-12',NULL,NULL,NULL,10,1,1),(9,'2026-12-11','Supermercado Compra do Mês (Família 4)',1980.50,'SAIDA','2026-12','Visa',NULL,NULL,9,2,1),(10,'2026-12-12','Abastecimento Veículo',285.00,'SAIDA','2026-12',NULL,NULL,NULL,11,3,1),(11,'2026-12-14','Farmácia (Vitaminas e Remédios Crianças)',264.80,'SAIDA','2026-12',NULL,NULL,NULL,12,3,1),(12,'2026-12-15','Lista Material Escolar e Uniformes 2027',366.67,'SAIDA','2026-12','Elo',1,6,13,2,1),(13,'2026-12-16','Revisão e Troca de Óleo do Carro',425.00,'SAIDA','2026-12','Visa',2,4,11,2,1),(14,'2026-12-18','2ª Parcela 13º Salário',6400.00,'ENTRADA','2026-12',NULL,NULL,NULL,1,1,1),(15,'2026-12-20','Cinema e Lanche no Shopping com a Patroa e as Crianças',248.90,'SAIDA','2026-12','Visa',NULL,NULL,17,2,1),(16,'2026-12-26','Combustível Viagem Fim de Ano',260.00,'SAIDA','2026-12',NULL,NULL,NULL,17,1,1),(17,'2026-12-28','Streaming Família (Netflix / Disney+)',89.90,'SAIDA','2026-12','Elo',NULL,NULL,17,2,1);
/*!40000 ALTER TABLE `transacao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transacao_tag`
--

DROP TABLE IF EXISTS `transacao_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transacao_tag` (
  `fk_transacao_id` bigint(20) NOT NULL,
  `fk_tag_id` bigint(20) NOT NULL,
  PRIMARY KEY (`fk_transacao_id`,`fk_tag_id`),
  KEY `fk_transacao_tag_tag` (`fk_tag_id`),
  CONSTRAINT `fk_transacao_tag_tag` FOREIGN KEY (`fk_tag_id`) REFERENCES `tag` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_transacao_tag_transacao` FOREIGN KEY (`fk_transacao_id`) REFERENCES `transacao` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transacao_tag`
--

LOCK TABLES `transacao_tag` WRITE;
/*!40000 ALTER TABLE `transacao_tag` DISABLE KEYS */;
INSERT INTO `transacao_tag` VALUES (1,1),(2,1),(2,2),(3,1),(3,2),(4,1),(4,3),(5,1),(5,3),(6,1),(6,3),(7,1),(7,2),(8,1),(8,2),(10,1),(11,3),(12,3),(12,5),(13,5),(15,3),(15,6),(17,1),(17,6);
/*!40000 ALTER TABLE `transacao_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `nome` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `perfil` varchar(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'Romário Martins','romariom@gmail.com','ADMIN'),(2,'Romario Martins','eusouromario@gmail.com','CLIENTE');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-06 22:17:16
