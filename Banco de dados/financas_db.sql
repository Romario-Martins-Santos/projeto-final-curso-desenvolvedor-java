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
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tag`
--

LOCK TABLES `tag` WRITE;
/*!40000 ALTER TABLE `tag` DISABLE KEYS */;
INSERT INTO `tag` VALUES (1,'Fixo',1),(2,'Casa',1),(3,'Filhos',1),(4,'Mercado',1),(5,'Cartão',1),(6,'Lazer',1),(7,'Fixo',2),(8,'Casa',2),(9,'Mercado',2),(10,'Cartão',2),(11,'Lazer',2),(12,'Estudos',2),(13,'Fixo',4),(14,'Casa',4),(15,'Mercado',4),(16,'Cartão',4),(17,'Lazer',4),(18,'IR',4);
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
) ENGINE=InnoDB AUTO_INCREMENT=56 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transacao`
--

LOCK TABLES `transacao` WRITE;
/*!40000 ALTER TABLE `transacao` DISABLE KEYS */;
INSERT INTO `transacao` VALUES (1,'2026-12-05','Salário Líquido Dev Java Sênior',14800.00,'ENTRADA','2026-12',NULL,NULL,NULL,1,1,1),(2,'2026-12-05','Aluguel Apartamento 3 Quartos',3450.00,'SAIDA','2026-12',NULL,NULL,NULL,10,6,1),(3,'2026-12-07','Taxa de Condomínio',680.00,'SAIDA','2026-12',NULL,NULL,NULL,10,6,1),(4,'2026-12-08','Mensalidade Escolar - Filho (12 anos)',1380.00,'SAIDA','2026-12',NULL,NULL,NULL,13,6,1),(5,'2026-12-08','Mensalidade Escolar - Filha (9 anos)',1250.00,'SAIDA','2026-12',NULL,NULL,NULL,13,6,1),(6,'2026-12-10','Natação (Filha) e Inglês (Filho)',340.00,'SAIDA','2026-12',NULL,NULL,NULL,13,1,1),(7,'2026-12-10','Conta Energia Elétrica',315.40,'SAIDA','2026-12',NULL,NULL,NULL,10,1,1),(8,'2026-12-10','Internet Fibra 600MB (Home Office)',149.90,'SAIDA','2026-12',NULL,NULL,NULL,10,1,1),(9,'2026-12-11','Supermercado Compra do Mês (Família 4)',1980.50,'SAIDA','2026-12','Visa',NULL,NULL,9,2,1),(10,'2026-12-12','Abastecimento Veículo',285.00,'SAIDA','2026-12',NULL,NULL,NULL,11,3,1),(11,'2026-12-14','Farmácia (Vitaminas e Remédios Crianças)',264.80,'SAIDA','2026-12',NULL,NULL,NULL,12,3,1),(12,'2026-12-15','Lista Material Escolar e Uniformes 2027',366.67,'SAIDA','2026-12','Elo',1,6,13,2,1),(13,'2026-12-16','Revisão e Troca de Óleo do Carro',425.00,'SAIDA','2026-12','Visa',2,4,11,2,1),(14,'2026-12-18','2ª Parcela 13º Salário',6400.00,'ENTRADA','2026-12',NULL,NULL,NULL,1,1,1),(15,'2026-12-20','Cinema e Lanche no Shopping com a Patroa e as Crianças',248.90,'SAIDA','2026-12','Visa',NULL,NULL,17,2,1),(16,'2026-12-26','Combustível Viagem Fim de Ano',260.00,'SAIDA','2026-12',NULL,NULL,NULL,17,1,1),(17,'2026-12-28','Streaming Família (Netflix / Disney+)',89.90,'SAIDA','2026-12','Elo',NULL,NULL,17,2,1),(18,'2026-12-05','Salário Mensal - Analista Jr',4200.00,'ENTRADA','2026-12',NULL,NULL,NULL,1,5,2),(19,'2026-12-18','2ª Parcela 13º Salário',1850.00,'ENTRADA','2026-12',NULL,NULL,NULL,5,5,2),(20,'2026-12-10','Rendimento CDB Reserva de Emergência',84.50,'ENTRADA','2026-12',NULL,NULL,NULL,3,1,2),(21,'2026-12-14','Ajuste de landing page para cliente',450.00,'ENTRADA','2026-12',NULL,NULL,NULL,2,1,2),(22,'2026-12-05','Aluguel Apartamento 1 Quarto',1450.00,'SAIDA','2026-12',NULL,NULL,NULL,10,1,2),(23,'2026-12-10','Condomínio + Taxa de Água',380.00,'SAIDA','2026-12',NULL,NULL,NULL,10,6,2),(24,'2026-12-12','Conta de Energia Elétrica',118.40,'SAIDA','2026-12',NULL,NULL,NULL,10,1,2),(25,'2026-12-15','Internet Fibra 500MB',99.90,'SAIDA','2026-12',NULL,NULL,NULL,10,6,2),(26,'2026-12-06','Compras do mês - Supermercado',520.75,'SAIDA','2026-12',NULL,NULL,NULL,9,3,2),(27,'2026-12-13','Hortifruti e padaria da semana',86.30,'SAIDA','2026-12',NULL,NULL,NULL,9,1,2),(28,'2026-12-19','Hambúrguer artesanal delivery',64.90,'SAIDA','2026-12','Mastercard',NULL,NULL,9,2,2),(29,'2026-12-02','Recarga cartão metrô/ônibus',140.00,'SAIDA','2026-12',NULL,NULL,NULL,11,1,2),(30,'2026-12-11','Uber volta do escritório (chuva)',28.50,'SAIDA','2026-12','Visa',NULL,NULL,11,2,2),(31,'2026-12-08','Pós-graduação Engenharia de Software Java',249.90,'SAIDA','2026-12','Mastercard',3,12,13,2,2),(32,'2026-12-07','Streaming Música + Filmes',54.80,'SAIDA','2026-12','Visa',NULL,NULL,14,2,2),(33,'2026-12-05','Mensalidade Academia',109.90,'SAIDA','2026-12','Elo',NULL,NULL,12,2,2),(34,'2026-12-09','Farmácia - Vitaminas e analgésico',47.60,'SAIDA','2026-12',NULL,NULL,NULL,12,3,2),(35,'2026-12-20','Cinema e jantar com amigos',95.00,'SAIDA','2026-12',NULL,NULL,NULL,17,1,2),(36,'2026-12-16','Camisa social para trabalho',79.90,'SAIDA','2026-12','Visa',2,3,16,2,2),(37,'2026-12-26','Monitor Full HD Home Office (fatura jan/27)',149.83,'SAIDA','2027-01','Mastercard',1,6,15,2,2),(38,'2026-11-05','Salário mensal - Produtora Sambarilove',8500.00,'ENTRADA','2026-11',NULL,NULL,NULL,1,5,4),(39,'2026-11-12','Apresentação especial de samba-enredo',1650.00,'ENTRADA','2026-11',NULL,NULL,NULL,2,1,4),(40,'2026-11-10','Aluguel apartamento Ipanema',2350.00,'SAIDA','2026-11',NULL,NULL,NULL,10,6,4),(41,'2026-11-14','Compras do mês no supermercado',640.80,'SAIDA','2026-11','Mastercard',NULL,NULL,9,3,4),(42,'2026-11-19','Caixa de som portátil Bluetooth',450.00,'SAIDA','2026-11','Visa',1,5,15,2,4),(43,'2026-11-24','Roda de samba e petiscos na Lapa',390.00,'SAIDA','2026-11','Mastercard',NULL,NULL,17,2,4),(44,'2026-12-01','Saldo transferido de novembro',3200.00,'ENTRADA','2026-12',NULL,NULL,NULL,7,5,4),(45,'2026-12-05','Salário mensal - Produtora Sambarilove',8500.00,'ENTRADA','2026-12',NULL,NULL,NULL,1,5,4),(46,'2026-12-05','Segunda parcela do 13º salário',4250.00,'ENTRADA','2026-12',NULL,NULL,NULL,5,5,4),(47,'2026-12-08','Rendimento aplicação CDB',1200.00,'ENTRADA','2026-12',NULL,NULL,NULL,3,5,4),(48,'2026-12-08','Aluguel apartamento Ipanema',2350.00,'SAIDA','2026-12',NULL,NULL,NULL,10,6,4),(49,'2026-12-08','Plano de saúde individual',520.00,'SAIDA','2026-12',NULL,NULL,NULL,12,6,4),(50,'2026-12-09','Supermercado e feira da semana',715.40,'SAIDA','2026-12','Mastercard',NULL,NULL,9,3,4),(51,'2026-12-09','Caixa de som portátil Bluetooth',450.00,'SAIDA','2026-12','Visa',2,5,15,2,4),(52,'2026-12-09','Chapéu panamá e camisa social',320.00,'SAIDA','2026-12','Elo',1,3,16,2,4),(53,'2026-12-09','Streaming de música e filmes',119.90,'SAIDA','2026-12','Mastercard',NULL,NULL,14,2,4),(54,'2026-12-09','Corridas por aplicativo e metrô',280.00,'SAIDA','2026-12',NULL,NULL,NULL,11,1,4),(55,'2026-12-09','Confraternização com a turma da Escolinha',410.00,'SAIDA','2026-12',NULL,NULL,NULL,17,4,4);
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
INSERT INTO `transacao_tag` VALUES (1,1),(2,1),(2,2),(3,1),(3,2),(4,1),(4,3),(5,1),(5,3),(6,1),(6,3),(7,1),(7,2),(8,1),(8,2),(10,1),(11,3),(12,3),(12,5),(13,5),(15,3),(15,6),(17,1),(17,6),(18,7),(22,7),(22,8),(23,7),(23,8),(24,7),(24,8),(25,7),(25,8),(26,9),(27,9),(28,10),(28,11),(29,7),(30,10),(31,7),(31,10),(31,12),(32,7),(32,10),(33,7),(33,10),(35,11),(36,10),(37,8),(37,10),(38,13),(40,14),(41,15),(42,16),(43,17),(45,13),(48,14),(49,13),(49,18),(50,15),(51,16),(52,16),(53,17),(55,17);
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
  `senha` varchar(255) DEFAULT NULL,
  `perfil` varchar(20) NOT NULL,
  `cpf` varchar(14) DEFAULT NULL,
  `telefone` varchar(20) DEFAULT NULL,
  `data_nascimento` date DEFAULT NULL,
  `cep` varchar(9) DEFAULT NULL,
  `endereco` varchar(200) DEFAULT NULL,
  `cidade` varchar(100) DEFAULT NULL,
  `estado` varchar(2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `cpf` (`cpf`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'Romário Martins','romariom@gmail.com','$2b$12$kuPSkQfbkHvK58u9YjM0cOWKGRfQwNIJ6p08Xhe812.jRfTuqdcOa','ADMIN',NULL,NULL,NULL,NULL,NULL,NULL,NULL),(2,'Romario Martins','eusouromario@gmail.com',NULL,'CLIENTE',NULL,NULL,NULL,NULL,NULL,NULL,NULL),(3,'Prof. Raimundo Nonato','salario.oh@escolinha.com.br','$2a$10$kjLK7q2e6V7ahJaAKRkJJOKkF3uVNb0hmV8prBnb1JpTEh7xYQv1u','CLIENTE','010.010.010-10','(88) 91010-1010','1931-04-12','61940-000','Rua E o Salário Ó, 0 Bairro Conta Zerada','Maranguape','CE'),(4,'Armando Volta','armando.volta@escolinha.com.br','$2a$10$kjLK7q2e6V7ahJaAKRkJJOKkF3uVNb0hmV8prBnb1JpTEh7xYQv1u','CLIENTE','739.284.615-91','(21) 99765-4321','1968-08-22','22410-003','Rua Visconde de Pirajá, Ipanema','Rio de Janeiro','RJ');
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

-- Dump completed on 2026-12-09 14:21:42
