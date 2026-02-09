-- ============================================
-- GestureGuide DB 덤프 (MySQL)
-- Database: E202
-- 생성일: 2026-02-09
-- ============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 1. 테이블 생성 (DDL)
-- ============================================

-- accounts 테이블 (사용자 계정)
CREATE TABLE IF NOT EXISTS `accounts` (
    `account_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `email` VARCHAR(255) NOT NULL UNIQUE,
    `username` VARCHAR(100) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `delete_check` BOOLEAN DEFAULT FALSE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- gestures 테이블 (제스처 정의)
CREATE TABLE IF NOT EXISTS `gestures` (
    `gesture_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `gesture_code` INT NOT NULL,
    `gesture_name` VARCHAR(100) NOT NULL,
    `gesture_description` TEXT,
    `image_url` VARCHAR(500),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- actions 테이블 (기능/액션 정의)
CREATE TABLE IF NOT EXISTS `actions` (
    `action_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `action_name` VARCHAR(100) NOT NULL,
    `category` VARCHAR(100),
    `action_description` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- mappings 테이블 (매핑셋/프리셋)
CREATE TABLE IF NOT EXISTS `mappings` (
    `mapping_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `account_id` BIGINT NOT NULL,
    `mapping_name` VARCHAR(200) NOT NULL,
    `is_active` BOOLEAN DEFAULT FALSE,
    `is_default` BOOLEAN DEFAULT FALSE,
    `change_type` VARCHAR(50),
    `note` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`account_id`) REFERENCES `accounts`(`account_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- mapping_items 테이블 (매핑 항목: 제스처-액션 매핑)
CREATE TABLE IF NOT EXISTS `mapping_items` (
    `mapping_item_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `mapping_id` BIGINT NOT NULL,
    `gesture_id` BIGINT NOT NULL,
    `action_id` BIGINT NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`mapping_id`) REFERENCES `mappings`(`mapping_id`) ON DELETE CASCADE,
    FOREIGN KEY (`gesture_id`) REFERENCES `gestures`(`gesture_id`) ON DELETE CASCADE,
    FOREIGN KEY (`action_id`) REFERENCES `actions`(`action_id`) ON DELETE CASCADE,
    UNIQUE KEY `unique_mapping_gesture` (`mapping_id`, `gesture_id`),
    UNIQUE KEY `unique_mapping_action` (`mapping_id`, `action_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- presentations 테이블 (프레젠테이션 기록)
CREATE TABLE IF NOT EXISTS `presentations` (
    `presentation_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `account_id` BIGINT NOT NULL,
    `title` VARCHAR(300),
    `started_at` TIMESTAMP NULL,
    `ended_at` TIMESTAMP NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`account_id`) REFERENCES `accounts`(`account_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- presentation_audios 테이블 (프레젠테이션 오디오)
CREATE TABLE IF NOT EXISTS `presentation_audios` (
    `audio_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `presentation_id` BIGINT NOT NULL,
    `s3_key` VARCHAR(500),
    `duration_ms` INT,
    `sample_rate` INT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`presentation_id`) REFERENCES `presentations`(`presentation_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- presentation_scripts 테이블 (프레젠테이션 스크립트)
CREATE TABLE IF NOT EXISTS `presentation_scripts` (
    `script_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `presentation_id` BIGINT NOT NULL,
    `script_text` TEXT,
    `version` INT DEFAULT 1,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`presentation_id`) REFERENCES `presentations`(`presentation_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- feedbacks 테이블 (프레젠테이션 피드백)
CREATE TABLE IF NOT EXISTS `feedbacks` (
    `feedback_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `presentation_id` BIGINT NOT NULL,
    `alignment_status` VARCHAR(50) DEFAULT 'PENDING',
    `alignment_match_score` DECIMAL(5,2),
    `alignment_error_message` TEXT,
    `summary` TEXT,
    `alignment_omission` TEXT,
    `alignment_speed` TEXT,
    `alignment_pronun` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `finished_at` TIMESTAMP NULL,
    FOREIGN KEY (`presentation_id`) REFERENCES `presentations`(`presentation_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- 2. 초기 데이터 (DML)
-- ============================================

-- 제스처 기본 데이터
INSERT INTO `gestures` (`gesture_id`, `gesture_code`, `gesture_name`, `gesture_description`) VALUES
(1, 1, 'Swipe Left', 'Swipe left gesture'),
(2, 2, 'Swipe Right', 'Swipe right gesture'),
(3, 3, 'Swipe Up', 'Swipe up gesture'),
(4, 4, 'Swipe Down', 'Swipe down gesture'),
(5, 5, 'Double Tap', 'Double tap gesture');

-- 액션(기능) 기본 데이터
INSERT INTO `actions` (`action_id`, `action_name`, `category`, `action_description`) VALUES
(1, 'Next Slide', 'PPT', 'Move to next slide'),
(2, 'Previous Slide', 'PPT', 'Move to previous slide'),
(3, 'Start Presentation', 'PPT', 'Start presentation'),
(4, 'End Presentation', 'PPT', 'End presentation'),
(5, 'Toggle Laser', 'PPT', 'Toggle laser pointer');

SET FOREIGN_KEY_CHECKS = 1;
