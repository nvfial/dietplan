-- ============================================================
-- 个人速食减脂饮食规划系统 - 完整数据库DDL + 种子数据
-- Database: dietplan
-- MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS dietplan DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dietplan;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- 1. 食材数据表 (ingredients)
-- 存储所有允许/禁用食材，包含精准营养参数
-- ============================================================
DROP TABLE IF EXISTS ingredients;
CREATE TABLE ingredients (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(64)   NOT NULL COMMENT '食材名称',
    category        VARCHAR(32)   NOT NULL COMMENT '食材分类：STAPLE-主食 / PROTEIN-蛋白 / VEGETABLE-蔬菜 / SIDE-辅餐',
    calories        DECIMAL(8,2)  NOT NULL COMMENT '每100g热量(kcal)',
    protein         DECIMAL(8,2)  NOT NULL COMMENT '每100g蛋白质(g)',
    fat             DECIMAL(8,2)  NOT NULL COMMENT '每100g脂肪(g)',
    carbs           DECIMAL(8,2)  NOT NULL COMMENT '每100g碳水(g)',
    sodium_raw      DECIMAL(8,2)  NOT NULL COMMENT '原始钠含量(mg/100g)，包装标注值',
    sodium_corrected DECIMAL(8,2) NOT NULL COMMENT '冲洗/浸泡后校正钠含量(mg/100g)',
    gi_value        INT           DEFAULT 0 COMMENT '血糖生成指数(GI)',
    is_forbidden    TINYINT(1)    DEFAULT 0 COMMENT '是否禁用食材：0-允许 1-禁用',
    applicable_meal VARCHAR(32)   DEFAULT 'BOTH' COMMENT '适用餐次：LUNCH-午餐 / DINNER-晚餐 / BOTH-均可',
    processing_note VARCHAR(256)  DEFAULT '' COMMENT '处理方式说明',
    standard_portion INT          DEFAULT 100 COMMENT '单餐标准分量(克)',
    created_at      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_forbidden (is_forbidden),
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食材数据表';

-- ============================================================
-- 2. 用户身体参数表 (user_profile)
-- 存储用户身体指标和营养目标
-- ============================================================
DROP TABLE IF EXISTS user_profile;
CREATE TABLE user_profile (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    nickname            VARCHAR(32)   DEFAULT '默认用户' COMMENT '昵称',
    height_cm           DECIMAL(5,1)  NOT NULL COMMENT '身高(cm)',
    weight_kg           DECIMAL(5,1)  NOT NULL COMMENT '体重(kg)',
    age                 INT           NOT NULL COMMENT '年龄',
    gender              VARCHAR(8)    NOT NULL COMMENT '性别：MALE-男 / FEMALE-女',
    activity_level      VARCHAR(16)   DEFAULT 'LIGHT' COMMENT '运动频率：SEDENTARY-久坐 / LIGHT-轻度 / MODERATE-中度 / ACTIVE-活跃',
    daily_tdee          INT           DEFAULT 0 COMMENT '每日总消耗(TDEE, kcal)，系统自动计算',
    target_calories     INT           NOT NULL COMMENT '每日目标热量(kcal)',
    target_protein_g    DECIMAL(8,2)  NOT NULL COMMENT '每日目标蛋白质(g)',
    max_sodium_mg       INT           NOT NULL COMMENT '每日允许最大钠摄入(mg)',
    target_cal_deficit  INT           DEFAULT 300 COMMENT '每日热量缺口(kcal)',
    dinner_mode_locked  TINYINT(1)    DEFAULT 1 COMMENT '晚餐是否锁定极简模式：0-否 1-是',
    created_at          DATETIME      DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户身体参数表';

-- ============================================================
-- 3. 配餐模板表 (meal_templates)
-- 存储18套午餐 + 1套晚餐固定组合
-- ============================================================
DROP TABLE IF EXISTS meal_templates;
CREATE TABLE meal_templates (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    name                VARCHAR(128)  NOT NULL COMMENT '模板名称',
    meal_type           VARCHAR(16)   NOT NULL COMMENT '餐次：BREAKFAST-早餐 / LUNCH-午餐 / DINNER-晚餐',
    staple_category     VARCHAR(32)   NOT NULL COMMENT '主食分类：RICE-白米饭 / BREAD-全麦面包 / CHICKPEA-鹰嘴豆 / NONE-无主食',
    total_calories      DECIMAL(8,2)  DEFAULT 0 COMMENT '总热量(kcal)，由系统自动计算',
    total_protein       DECIMAL(8,2)  DEFAULT 0 COMMENT '总蛋白质(g)，由系统自动计算',
    total_fat           DECIMAL(8,2)  DEFAULT 0 COMMENT '总脂肪(g)',
    total_carbs         DECIMAL(8,2)  DEFAULT 0 COMMENT '总碳水(g)',
    total_sodium        DECIMAL(8,2)  DEFAULT 0 COMMENT '总钠(mg)，使用校正后钠值',
    prep_instructions   TEXT          COMMENT '预处理步骤',
    storage_method      VARCHAR(256)  DEFAULT '' COMMENT '保存方式',
    heating_rule        VARCHAR(256)  DEFAULT '' COMMENT '加热规则：微波时间/常温即可',
    pack_method         VARCHAR(256)  DEFAULT '' COMMENT '分装方案',
    is_active           TINYINT(1)    DEFAULT 1 COMMENT '是否启用',
    created_at          DATETIME      DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_meal_type (meal_type),
    INDEX idx_staple (staple_category),
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配餐模板表';

-- ============================================================
-- 4. 配餐模板食材明细表 (meal_template_items)
-- 模板-食材多对多关联，含具体分量
-- ============================================================
DROP TABLE IF EXISTS meal_template_items;
CREATE TABLE meal_template_items (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_id     BIGINT         NOT NULL COMMENT '模板ID',
    ingredient_id   BIGINT         NOT NULL COMMENT '食材ID',
    portion_grams   INT            NOT NULL COMMENT '本餐分量(克)',
    sort_order      INT            DEFAULT 0 COMMENT '排序',
    INDEX idx_template (template_id),
    FOREIGN KEY (template_id) REFERENCES meal_templates(id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配餐模板食材明细表';

-- ============================================================
-- 5. 每日饮食记录表 (daily_diet_records)
-- 记录每日每餐实际摄入
-- ============================================================
DROP TABLE IF EXISTS daily_diet_records;
CREATE TABLE daily_diet_records (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_date         DATE          NOT NULL COMMENT '记录日期',
    meal_type           VARCHAR(16)   NOT NULL COMMENT '餐次',
    template_id         BIGINT        COMMENT '使用的模板ID',
    actual_calories     DECIMAL(8,2)  DEFAULT 0 COMMENT '实际摄入热量',
    actual_protein      DECIMAL(8,2)  DEFAULT 0 COMMENT '实际摄入蛋白质(g)',
    actual_fat          DECIMAL(8,2)  DEFAULT 0 COMMENT '实际摄入脂肪(g)',
    actual_carbs        DECIMAL(8,2)  DEFAULT 0 COMMENT '实际摄入碳水(g)',
    actual_sodium       DECIMAL(8,2)  DEFAULT 0 COMMENT '实际摄入钠(mg)',
    is_sodium_exceeded  TINYINT(1)    DEFAULT 0 COMMENT '是否钠超标',
    is_protein_low      TINYINT(1)    DEFAULT 0 COMMENT '是否蛋白不足',
    notes               VARCHAR(256)  DEFAULT '' COMMENT '备注',
    created_at          DATETIME      DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_date (record_date),
    INDEX idx_meal_date (record_date, meal_type),
    FOREIGN KEY (template_id) REFERENCES meal_templates(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日饮食记录表';

-- ============================================================
-- 6. 每周轮换计划表 (weekly_plans)
-- 自动生成7天不重复、主食均衡分配的菜单
-- ============================================================
DROP TABLE IF EXISTS weekly_plans;
CREATE TABLE weekly_plans (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    week_start_date DATE          NOT NULL COMMENT '周起始日期(周一)',
    day_of_week     INT           NOT NULL COMMENT '星期几：1-周一 ~ 7-周日',
    meal_type       VARCHAR(16)   NOT NULL COMMENT '餐次',
    template_id     BIGINT        NOT NULL COMMENT '选择的模板ID',
    is_locked       TINYINT(1)    DEFAULT 0 COMMENT '是否锁定(用户手动替换后锁定)',
    is_consumed     TINYINT(1)    DEFAULT 0 COMMENT '是否已食用',
    created_at      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_week_date (week_start_date),
    INDEX idx_day (week_start_date, day_of_week),
    UNIQUE KEY uk_week_day_meal (week_start_date, day_of_week, meal_type),
    FOREIGN KEY (template_id) REFERENCES meal_templates(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每周轮换计划表';

-- ============================================================
-- 7. 饮食预警记录表 (alert_logs)
-- 记录钠超标、蛋白不足、热量异常等预警
-- ============================================================
DROP TABLE IF EXISTS alert_logs;
CREATE TABLE alert_logs (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_date      DATE          NOT NULL COMMENT '预警日期',
    alert_type      VARCHAR(32)   NOT NULL COMMENT '预警类型：SODIUM_EXCEED-钠超标 / PROTEIN_LOW-蛋白不足 / CALORIE_GAP-热量缺口异常',
    alert_level     VARCHAR(16)   NOT NULL COMMENT '预警级别：WARN-警告 / CRITICAL-严重',
    alert_message   VARCHAR(512)  NOT NULL COMMENT '预警消息',
    current_value   DECIMAL(10,2) DEFAULT 0 COMMENT '当前值',
    threshold_value DECIMAL(10,2) DEFAULT 0 COMMENT '阈值',
    is_read         TINYINT(1)    DEFAULT 0 COMMENT '是否已读',
    created_at      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_date (alert_date),
    INDEX idx_type (alert_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食预警记录表';

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- ==================== 种子数据 =============================
-- ============================================================

-- ---------- 食材种子数据 ----------

-- 主食类 (STAPLE)
INSERT INTO ingredients (name, category, calories, protein, fat, carbs, sodium_raw, sodium_corrected, gi_value, is_forbidden, applicable_meal, processing_note, standard_portion) VALUES
('熟白米饭',     'STAPLE', 116, 2.6,  0.3, 25.9, 3,    3,    83, 0, 'LUNCH', '微波加热1分钟即可，口感软糯', 200),
('全麦吐司',     'STAPLE', 250, 8.0,  3.0, 48.0, 300,  300,  50, 0, 'BOTH',  '无需加热，开袋即食，常温保存', 100),
('清水鹰嘴豆',   'STAPLE', 139, 7.0,  2.5, 22.0, 250,  110,  30, 0, 'BOTH',  '罐头开罐清水冲洗+浸泡10分钟降钠', 150),
('即食紫薯',     'STAPLE', 82,  1.6,  0.2, 18.0, 5,    5,    44, 0, 'DINNER','开袋即食，可微波30秒加热', 150),
('即食甜玉米',   'STAPLE', 106, 3.3,  1.2, 22.0, 1,    1,    55, 0, 'BOTH',  '开袋即食，可微波30秒加热', 150);

-- 蛋白类 (PROTEIN)
INSERT INTO ingredients (name, category, calories, protein, fat, carbs, sodium_raw, sodium_corrected, gi_value, is_forbidden, applicable_meal, processing_note, standard_portion) VALUES
('低钠水浸金枪鱼', 'PROTEIN', 105, 23.0, 1.0,  0,   320,  144,  0,  0, 'BOTH',  '开罐沥水，清水冲洗10秒即可，切勿浸泡过久破坏口感', 150),
('即食低盐鸡胸',   'PROTEIN', 110, 23.0, 1.5,  1.0, 350,  157,  0,  0, 'BOTH',  '开袋切块或手撕，微波加热40秒更佳', 150),
('低盐卤牛肉',     'PROTEIN', 130, 26.0, 3.0,  0.5, 400,  180,  0,  0, 'LUNCH', '开袋切片，可冷食，微波20秒即可', 120),
('水煮蛋',         'PROTEIN', 143, 13.0, 9.5,  1.0, 140,  140,  0,  0, 'BOTH',  '去壳即食，可提前剥好分装', 100),
('乳清蛋白粉',     'PROTEIN', 380, 75.0, 2.0,  10.0,200,  200,  0,  0, 'DINNER','30g粉+250ml冷水摇匀，晚餐固定搭配', 30);

-- 蔬菜类 (VEGETABLE)
INSERT INTO ingredients (name, category, calories, protein, fat, carbs, sodium_raw, sodium_corrected, gi_value, is_forbidden, applicable_meal, processing_note, standard_portion) VALUES
('黄瓜',           'VEGETABLE', 15,  0.7,  0.1, 2.9,  5,    5,    15, 0, 'BOTH',  '洗净切片或切段，免煮即食', 150),
('小番茄',         'VEGETABLE', 18,  0.9,  0.2, 3.5,  5,    5,    30, 0, 'BOTH',  '清水冲洗即食', 150),
('清水玉米粒',     'VEGETABLE', 80,  2.5,  1.0, 18.0, 200,  90,   55, 0, 'BOTH',  '罐头沥水冲洗，可冷食或微波加热', 100),
('清水蘑菇片',     'VEGETABLE', 22,  2.0,  0.3, 3.0,  280,  126,  15, 0, 'BOTH',  '罐头沥水冲洗，微波加热1分钟更佳', 100),
('清水什锦蔬菜',   'VEGETABLE', 25,  1.5,  0.2, 4.0,  260,  117,  30, 0, 'BOTH',  '开罐沥水冲洗即可，免煮', 120),
('脱水裙带菜',     'VEGETABLE', 150, 15.0, 2.0, 25.0, 120,  120,  20, 0, 'BOTH',  '热水泡发5分钟或直接撒入即食', 10),
('低盐酸黄瓜',     'VEGETABLE', 12,  0.5,  0.1, 2.0,  800,  360,  20, 0, 'LUNCH', '直接取出即食，酸味开胃，注意控量', 40);

-- 辅餐类 (SIDE)
INSERT INTO ingredients (name, category, calories, protein, fat, carbs, sodium_raw, sodium_corrected, gi_value, is_forbidden, applicable_meal, processing_note, standard_portion) VALUES
('0蔗糖无糖酸奶',  'SIDE', 60,  4.0,  1.5, 6.0,  50,   50,   35, 0, 'BOTH',  '冷藏保存，开盖即食', 100),
('橄榄油',         'SIDE', 884, 0,    100,  0,    0,    0,    0,  0, 'BOTH',  '少量淋在沙拉上，控量使用', 5),
('黑胡椒',         'SIDE', 255, 10.0, 3.3, 64.0, 20,   20,   0,  0, 'BOTH',  '撒在蛋白食材上调味', 1),
('柠檬汁',         'SIDE', 25,  0.4,  0,   6.9,  1,    1,    20, 0, 'BOTH',  '挤在鱼类或沙拉上，去腥提鲜', 10);

-- 禁用食材 (is_forbidden=1，系统自动拦截)
INSERT INTO ingredients (name, category, calories, protein, fat, carbs, sodium_raw, sodium_corrected, gi_value, is_forbidden, applicable_meal, processing_note, standard_portion) VALUES
('高钠午餐肉罐头', 'PROTEIN', 290, 12.0, 25.0, 3.0, 1200, 1200, 0, 1, 'BOTH', '【禁用】钠含量过高，远超减脂标准', 0),
('油浸金枪鱼罐头', 'PROTEIN', 198, 23.0, 12.0, 0,   400,  400,  0, 1, 'BOTH', '【禁用】油脂过高，不利于减脂控卡', 0),
('茄汁高糖焗豆',   'STAPLE', 120, 5.0,  0.5, 24.0, 600,  600,  0, 1, 'BOTH', '【禁用】添加糖过高、钠含量超标', 0),
('高盐酱腌菜',     'VEGETABLE', 30, 1.0, 0.5, 5.0, 1500, 1500, 0, 1, 'BOTH', '【禁用】钠含量极高，严重超标', 0);

-- ---------- 18套午餐模板 + 1套晚餐模板 ----------

-- ======== A. 白米饭体系 (6套) ========
INSERT INTO meal_templates (name, meal_type, staple_category, prep_instructions, storage_method, heating_rule, pack_method) VALUES
('白米饭+低钠金枪鱼+什锦蔬菜+酸黄瓜', 'LUNCH', 'RICE',
 '1.金枪鱼开罐沥水，清水冲洗10秒控钠；2.什锦蔬菜开罐沥水冲洗；3.白米饭微波加热1分钟；4.酸黄瓜直接取出；5.全部放入分格便当盒',
 '冰袋+保温袋，到公司冰箱冷藏；常温可放4小时',
 '白米饭微波1分钟，金枪鱼/蔬菜冷食或微波30秒',
 '三分格便当盒：米饭格/蛋白格/蔬菜格，酸黄瓜放小调料格'),
('白米饭+低盐鸡胸+清水蘑菇+小番茄', 'LUNCH', 'RICE',
 '1.鸡胸开袋切厚片或手撕条；2.蘑菇开罐沥水冲洗，微波1分钟；3.白米饭微波1分钟；4.小番茄洗净对半切开',
 '冰袋+保温袋，冷藏保存',
 '白米饭/蘑菇微波1分钟，鸡胸可冷食热食均可，小番茄冷食',
 '三分格便当盒：米饭格/鸡胸格/蔬菜格'),
('白米饭+低盐卤牛肉+玉米粒+黄瓜', 'LUNCH', 'RICE',
 '1.卤牛肉开袋切薄片；2.玉米粒沥水冲洗；3.白米饭微波1分钟；4.黄瓜洗净切滚刀块',
 '冰袋+保温袋，冷藏保存',
 '白米饭微波1分钟，牛肉可冷食，玉米粒冷食，黄瓜冷食',
 '三分格便当盒：米饭格/牛肉格/玉米黄瓜格'),
('白米饭+鹰嘴豆混饭+水煮蛋+生菜', 'LUNCH', 'RICE',
 '1.鹰嘴豆开罐冲洗浸泡10分钟降钠；2.鸡蛋去壳对半切；3.白米饭与鹰嘴豆混合微波1分钟；4.生菜洗净撕碎铺底',
 '冰袋+保温袋，冷藏保存',
 '鹰嘴豆饭微波1分钟，蛋冷食，生菜冷食',
 '双格便当盒：鹰嘴豆饭格/蛋+生菜格'),
('白米饭+鸡胸+裙带菜+小番茄', 'LUNCH', 'RICE',
 '1.鸡胸开袋手撕；2.裙带菜热水泡发5分钟或直接撒入；3.白米饭微波1分钟；4.小番茄洗净',
 '冰袋+保温袋，冷藏保存',
 '白米饭微波1分钟，鸡胸冷食/微波40秒，裙带菜冷食，小番茄冷食',
 '三分格便当盒：米饭格/鸡胸格/蔬菜格'),
('白米饭+金枪鱼+蘑菇蔬菜', 'LUNCH', 'RICE',
 '1.金枪鱼开罐沥水冲洗10秒；2.蘑菇开罐沥水冲洗；3.白米饭微波1分钟；4.可加黑胡椒调味',
 '冰袋+保温袋，冷藏保存',
 '白米饭微波1分钟，金枪鱼/蘑菇冷食或微波30秒',
 '三分格便当盒：米饭格/金枪鱼格/蘑菇格');

-- ======== B. 全麦面包体系 (6套，冷食免加热) ========
INSERT INTO meal_templates (name, meal_type, staple_category, prep_instructions, storage_method, heating_rule, pack_method) VALUES
('全麦面包+金枪鱼+黄瓜番茄三明治', 'LUNCH', 'BREAD',
 '1.金枪鱼开罐沥水冲洗；2.全麦吐司2片；3.黄瓜切薄片，番茄切片；4.吐司夹金枪鱼+蔬菜，保鲜膜包紧',
 '常温或冷藏，建议当天食用',
 '无需加热，冷食三明治',
 '保鲜膜包裹后入便当盒，对半切方便携带'),
('全麦面包+低盐鸡胸+裙带菜', 'LUNCH', 'BREAD',
 '1.鸡胸开袋切薄片；2.裙带菜泡发或干撒；3.全麦吐司夹鸡胸片+裙带菜',
 '常温或冷藏',
 '无需加热，冷食三明治，鸡胸可微波40秒',
 '保鲜膜包裹入便当盒'),
('全麦面包+鹰嘴豆泥+水煮蛋生菜', 'LUNCH', 'BREAD',
 '1.鹰嘴豆开罐冲洗浸泡后沥干，叉子压成泥涂在吐司上；2.水煮蛋切片放于豆泥上；3.生菜撕碎铺顶',
 '常温或冷藏',
 '无需加热，冷食',
 '吐司叠加保鲜膜包裹入盒'),
('全麦面包+无糖酸奶+果蔬轻食', 'LUNCH', 'BREAD',
 '1.全麦吐司切小块蘸酸奶吃；2.黄瓜、小番茄洗净切好；3.酸奶单独装小盒',
 '酸奶需冷藏，蔬菜常温即可',
 '无需加热，冷食',
 '吐司/蔬菜/酸奶分格放置'),
('全麦面包+卤牛肉+蔬菜丁', 'LUNCH', 'BREAD',
 '1.卤牛肉切薄片；2.黄瓜切丁、番茄切丁混合；3.全麦吐司撕块搭配食用',
 '常温或冷藏',
 '无需加热，冷食',
 '三分格便当盒：吐司格/牛肉格/蔬菜丁格'),
('全麦面包+鸡蛋+什锦蔬菜', 'LUNCH', 'BREAD',
 '1.水煮蛋去壳切碎；2.什锦蔬菜沥水冲洗；3.蛋碎+蔬菜混合放在吐司上，撒黑胡椒',
 '常温或冷藏',
 '无需加热，冷食',
 '保鲜膜包裹入便当盒');

-- ======== C. 鹰嘴豆体系 (6套，低GI减脂) ========
INSERT INTO meal_templates (name, meal_type, staple_category, prep_instructions, storage_method, heating_rule, pack_method) VALUES
('鹰嘴豆+金枪鱼+综合果蔬沙拉', 'LUNCH', 'CHICKPEA',
 '1.鹰嘴豆开罐冲洗浸泡10分钟沥干；2.金枪鱼开罐沥水冲洗；3.黄瓜切片、番茄对半；4.全部混合，淋柠檬汁+橄榄油',
 '冷藏保存，沙拉碗加盖',
 '冷食沙拉，无需加热',
 '沙拉碗装盒，橄榄油柠檬汁单独小瓶'),
('鹰嘴豆+低盐卤牛肉+什锦蔬菜', 'LUNCH', 'CHICKPEA',
 '1.鹰嘴豆冲洗浸泡沥干；2.卤牛肉切薄片；3.什锦蔬菜沥水冲洗；4.混合装盘，撒黑胡椒',
 '冷藏保存',
 '冷食或微波1分钟（牛肉可加热），鹰嘴豆冷食/热食均可',
 '双格沙拉盒'),
('鹰嘴豆+双水煮蛋+绿叶菜', 'LUNCH', 'CHICKPEA',
 '1.鹰嘴豆冲洗浸泡沥干；2.水煮蛋去壳切4瓣；3.生菜或黄瓜铺底；4.鹰嘴豆和蛋摆放在蔬菜上',
 '冷藏保存',
 '冷食沙拉',
 '沙拉碗装盒'),
('鹰嘴豆+鸡胸+玉米粒番茄', 'LUNCH', 'CHICKPEA',
 '1.鹰嘴豆冲洗浸泡沥干；2.鸡胸开袋手撕/切条；3.玉米粒沥水；4.番茄对半切；5.混合装盘',
 '冷藏保存',
 '冷食或微波1分钟',
 '双格沙拉盒'),
('鹰嘴豆+无糖酸奶轻食碗', 'LUNCH', 'CHICKPEA',
 '1.鹰嘴豆冲洗浸泡沥干；2.鹰嘴豆+酸奶混合做基底；3.黄瓜/番茄切小丁放在上面',
 '酸奶需冷藏',
 '冷食轻食碗',
 '碗装加盖便当盒'),
('鹰嘴豆混合杂蔬低脂碗', 'LUNCH', 'CHICKPEA',
 '1.鹰嘴豆冲洗浸泡沥干；2.玉米粒/蘑菇/什锦蔬菜沥水混合；3.全部混合，淋柠檬汁',
 '冷藏保存',
 '冷食或微波1分钟',
 '碗装加盖便当盒');

-- ======== D. 晚餐固定模板 (1套，锁定) ========
INSERT INTO meal_templates (name, meal_type, staple_category, prep_instructions, storage_method, heating_rule, pack_method) VALUES
('晚餐固定极简：粗粮+蛋白粉+黄瓜小番茄', 'DINNER', 'NONE',
 '1.少量紫薯或玉米开袋即食(也可不吃)；2.30g蛋白粉+250ml冷水摇匀；3.黄瓜洗净切段，小番茄洗净',
 '蛋白粉常温，蔬菜常温或冷藏',
 '无需加热，蛋白粉冷水冲泡即喝',
 '简单分装：蛋白粉摇摇杯+蔬菜保鲜袋');

-- ---------- 模板食材明细 ----------
-- 使用变量方式不方便MySQL，直接用ID硬编码
-- 食材ID对应关系：
-- 1:熟白米饭 2:全麦吐司 3:清水鹰嘴豆 4:即食紫薯 5:即食甜玉米
-- 6:低钠水浸金枪鱼 7:即食低盐鸡胸 8:低盐卤牛肉 9:水煮蛋 10:乳清蛋白粉
-- 11:黄瓜 12:小番茄 13:清水玉米粒 14:清水蘑菇片 15:清水什锦蔬菜 16:脱水裙带菜 17:低盐酸黄瓜
-- 18:0蔗糖无糖酸奶 19:橄榄油 20:黑胡椒 21:柠檬汁

-- A1: 白米饭+低钠金枪鱼+什锦蔬菜+酸黄瓜 (模板1)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(1, 1, 200, 1), (1, 6, 200, 2), (1, 15, 120, 3), (1, 17, 40, 4), (1, 20, 1, 5);

-- A2: 白米饭+低盐鸡胸+清水蘑菇+小番茄 (模板2)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(2, 1, 200, 1), (2, 7, 180, 2), (2, 14, 100, 3), (2, 12, 150, 4), (2, 20, 1, 5);

-- A3: 白米饭+低盐卤牛肉+玉米粒+黄瓜 (模板3)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(3, 1, 200, 1), (3, 8, 130, 2), (3, 13, 100, 3), (3, 11, 150, 4), (3, 20, 1, 5);

-- A4: 白米饭+鹰嘴豆混饭+水煮蛋+生菜 (模板4)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(4, 1, 150, 1), (4, 3, 80, 2), (4, 9, 100, 3), (4, 11, 120, 4);

-- A5: 白米饭+鸡胸+裙带菜+小番茄 (模板5)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(5, 1, 200, 1), (5, 7, 180, 2), (5, 16, 10, 3), (5, 12, 150, 4);

-- A6: 白米饭+金枪鱼+蘑菇蔬菜 (模板6)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(6, 1, 200, 1), (6, 6, 200, 2), (6, 14, 100, 3), (6, 15, 80, 4), (6, 20, 1, 5);

-- B1: 全麦面包+金枪鱼+黄瓜番茄三明治 (模板7)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(7, 2, 100, 1), (7, 6, 180, 2), (7, 11, 80, 3), (7, 12, 80, 4), (7, 20, 1, 5);

-- B2: 全麦面包+低盐鸡胸+裙带菜 (模板8)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(8, 2, 100, 1), (8, 7, 180, 2), (8, 16, 10, 3), (8, 12, 100, 4);

-- B3: 全麦面包+鹰嘴豆泥+水煮蛋生菜 (模板9)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(9, 2, 100, 1), (9, 3, 80, 2), (9, 9, 100, 3), (9, 11, 100, 4);

-- B4: 全麦面包+无糖酸奶+果蔬轻食 (模板10)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(10, 2, 80, 1), (10, 18, 100, 2), (10, 11, 100, 3), (10, 12, 100, 4);

-- B5: 全麦面包+卤牛肉+蔬菜丁 (模板11)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(11, 2, 100, 1), (11, 8, 130, 2), (11, 11, 80, 3), (11, 12, 80, 4), (11, 20, 1, 5);

-- B6: 全麦面包+鸡蛋+什锦蔬菜 (模板12)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(12, 2, 100, 1), (12, 9, 100, 2), (12, 15, 120, 3), (12, 20, 1, 4);

-- C1: 鹰嘴豆+金枪鱼+综合果蔬沙拉 (模板13)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(13, 3, 150, 1), (13, 6, 180, 2), (13, 11, 100, 3), (13, 12, 100, 4), (13, 21, 10, 5), (13, 19, 5, 6);

-- C2: 鹰嘴豆+低盐卤牛肉+什锦蔬菜 (模板14)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(14, 3, 150, 1), (14, 8, 130, 2), (14, 15, 120, 3), (14, 20, 1, 4);

-- C3: 鹰嘴豆+双水煮蛋+绿叶菜 (模板15)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(15, 3, 150, 1), (15, 9, 200, 2), (15, 11, 150, 3), (15, 12, 80, 4);

-- C4: 鹰嘴豆+鸡胸+玉米粒番茄 (模板16)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(16, 3, 150, 1), (16, 7, 180, 2), (16, 13, 100, 3), (16, 12, 150, 4);

-- C5: 鹰嘴豆+无糖酸奶轻食碗 (模板17)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(17, 3, 150, 1), (17, 18, 100, 2), (17, 11, 80, 3), (17, 12, 80, 4);

-- C6: 鹰嘴豆混合杂蔬低脂碗 (模板18)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(18, 3, 150, 1), (18, 13, 80, 2), (18, 14, 80, 3), (18, 15, 80, 4), (18, 21, 10, 5);

-- D: 晚餐固定极简 (模板19)
INSERT INTO meal_template_items (template_id, ingredient_id, portion_grams, sort_order) VALUES
(19, 4, 100, 1), (19, 10, 30, 2), (19, 11, 150, 3), (19, 12, 100, 4);

-- ---------- 默认用户参数 (65kg男性减脂标准) ----------
INSERT INTO user_profile (nickname, height_cm, weight_kg, age, gender, activity_level, daily_tdee, target_calories, target_protein_g, max_sodium_mg, target_cal_deficit, dinner_mode_locked) VALUES
('默认用户', 172, 65, 25, 'MALE', 'LIGHT', 2100, 1750, 110, 2000, 350, 1);
