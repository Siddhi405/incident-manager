CREATE TABLE `incident` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `ai_summary` varchar(5000) DEFAULT NULL,
   `description` varchar(5000) DEFAULT NULL,
   `severity` varchar(255) DEFAULT NULL,
   `status` varchar(255) DEFAULT NULL,
   `title` varchar(255) DEFAULT NULL,
   `created_at` datetime(6) DEFAULT NULL,
   `sla_deadline` datetime(6) DEFAULT NULL,
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

 CREATE TABLE `incident_log` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `incident_id` bigint DEFAULT NULL,
    `new_status` varchar(255) DEFAULT NULL,
    `old_status` varchar(255) DEFAULT NULL,
    `updated_at` datetime(6) DEFAULT NULL,
    `updated_by` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`)
  ) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci