DROP DATABASE IF EXISTS campus_startup;
CREATE DATABASE campus_startup DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_startup;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  real_name VARCHAR(50) NOT NULL,
  role VARCHAR(20) NOT NULL COMMENT 'ADMIN/TEACHER/STUDENT',
  avatar VARCHAR(500),
  phone VARCHAR(30),
  email VARCHAR(100),
  student_no VARCHAR(50),
  college VARCHAR(100),
  major VARCHAR(100),
  bio VARCHAR(500),
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_role (role),
  INDEX idx_user_status (status)
) ENGINE=InnoDB;

CREATE TABLE category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL,
  icon VARCHAR(50),
  description VARCHAR(300),
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE project (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT NOT NULL,
  teacher_id BIGINT NOT NULL,
  title VARCHAR(120) NOT NULL,
  summary VARCHAR(500),
  cover_url VARCHAR(1000),
  description LONGTEXT,
  innovation LONGTEXT,
  stage VARCHAR(30) NOT NULL DEFAULT 'IDEA',
  team_size INT NOT NULL DEFAULT 1,
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  featured TINYINT NOT NULL DEFAULT 0,
  view_count INT NOT NULL DEFAULT 0,
  created_by BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_project_category (category_id),
  INDEX idx_project_teacher (teacher_id),
  INDEX idx_project_status (status),
  CONSTRAINT fk_project_category FOREIGN KEY (category_id) REFERENCES category(id),
  CONSTRAINT fk_project_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user(id)
) ENGINE=InnoDB;

CREATE TABLE project_member (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  role_in_project VARCHAR(60) NOT NULL DEFAULT '成员',
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_project_user (project_id, user_id),
  CONSTRAINT fk_member_project FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE,
  CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE competition (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(160) NOT NULL,
  organizer VARCHAR(120),
  level VARCHAR(30) DEFAULT '校级',
  start_date DATE,
  end_date DATE,
  registration_deadline DATE,
  cover_url VARCHAR(1000),
  content LONGTEXT,
  status VARCHAR(30) NOT NULL DEFAULT 'PUBLISHED',
  created_by BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_competition_deadline (registration_deadline)
) ENGINE=InnoDB;

CREATE TABLE registration (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  competition_id BIGINT,
  reason VARCHAR(1000),
  contact VARCHAR(100),
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  review_note VARCHAR(500),
  reviewer_id BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reviewed_at DATETIME,
  UNIQUE KEY uk_registration (project_id, user_id, competition_id),
  CONSTRAINT fk_registration_project FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE,
  CONSTRAINT fk_registration_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_registration_competition FOREIGN KEY (competition_id) REFERENCES competition(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE favorite (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  project_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_favorite (user_id, project_id),
  CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_favorite_project FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id BIGINT NOT NULL,
  teacher_id BIGINT NOT NULL,
  title VARCHAR(160) NOT NULL,
  content TEXT,
  due_date DATETIME,
  status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_task_project FOREIGN KEY (project_id) REFERENCES project(id) ON DELETE CASCADE,
  CONSTRAINT fk_task_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user(id)
) ENGINE=InnoDB;

CREATE TABLE task_submission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  title VARCHAR(160) NOT NULL,
  summary TEXT,
  file_url VARCHAR(1000),
  file_name VARCHAR(255),
  status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
  review_note VARCHAR(500),
  reviewer_id BIGINT,
  submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reviewed_at DATETIME,
  CONSTRAINT fk_submission_task FOREIGN KEY (task_id) REFERENCES task(id) ON DELETE CASCADE,
  CONSTRAINT fk_submission_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  category_id BIGINT,
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  view_count INT NOT NULL DEFAULT 0,
  status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_question_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_question_category FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE answer (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  question_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  content TEXT NOT NULL,
  is_accepted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES question(id) ON DELETE CASCADE,
  CONSTRAINT fk_answer_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE announcement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  summary VARCHAR(500),
  content LONGTEXT,
  cover_url VARCHAR(1000),
  pinned TINYINT NOT NULL DEFAULT 0,
  status VARCHAR(30) NOT NULL DEFAULT 'PUBLISHED',
  published_at DATETIME,
  created_by BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE promotion (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  summary VARCHAR(500),
  content LONGTEXT,
  cover_url VARCHAR(1000),
  student_name VARCHAR(60),
  project_name VARCHAR(160),
  status VARCHAR(30) NOT NULL DEFAULT 'PUBLISHED',
  created_by BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE banner (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(160) NOT NULL,
  subtitle VARCHAR(300),
  image_url VARCHAR(1000),
  link_url VARCHAR(1000),
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE certification (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  type VARCHAR(50) NOT NULL DEFAULT '创业导师',
  real_name VARCHAR(60) NOT NULL,
  id_card VARCHAR(30),
  organization VARCHAR(160),
  attachment_url VARCHAR(1000),
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  review_note VARCHAR(500),
  reviewer_id BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reviewed_at DATETIME,
  CONSTRAINT fk_cert_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Password for every demo account is 123456
SET @pwd = '$2b$12$kIaTULvlHGY7MTtJA.yi6uS0RhNC03ZKqEKbLguvWLbi9dQwljWzC';

INSERT INTO sys_user (id,username,password,real_name,role,avatar,phone,email,student_no,college,major,bio,status) VALUES
(1,'admin',@pwd,'周明远','ADMIN','https://api.dicebear.com/9.x/notionists/svg?seed=admin','13800000001','admin@campuslaunch.cn',NULL,'创新创业学院','平台运营','负责平台内容、审核与数据治理。',1),
(2,'teacher1',@pwd,'陈思源','TEACHER','https://api.dicebear.com/9.x/notionists/svg?seed=teacher1','13800000002','chen@campuslaunch.cn',NULL,'商学院','创业管理','关注校园项目的可持续商业模式与落地验证。',1),
(3,'teacher2',@pwd,'林若岚','TEACHER','https://api.dicebear.com/9.x/notionists/svg?seed=teacher2','13800000003','lin@campuslaunch.cn',NULL,'设计学院','产品设计','产品体验、品牌叙事与服务设计导师。',1),
(4,'student1',@pwd,'许知夏','STUDENT','https://api.dicebear.com/9.x/notionists/svg?seed=student1','13900000001','xuzhixia@campus.edu.cn','20240001','计算机学院','数字媒体技术','正在把 AI 日程工具做成真正好用的校园产品。',1),
(5,'student2',@pwd,'江屿','STUDENT','https://api.dicebear.com/9.x/notionists/svg?seed=student2','13900000002','jiangyu@campus.edu.cn','20240002','机械工程学院','工业设计','专注校园循环消费和硬件产品。',1),
(6,'student3',@pwd,'唐可','STUDENT','https://api.dicebear.com/9.x/notionists/svg?seed=student3','13900000003','tangke@campus.edu.cn','20240003','美术学院','视觉传达','品牌设计与青年文化观察。',1),
(7,'student4',@pwd,'顾言','STUDENT','https://api.dicebear.com/9.x/notionists/svg?seed=student4','13900000004','guyan@campus.edu.cn','20240004','外国语学院','商务英语','想把校园创新故事讲给更多人听。',1),
(8,'student5',@pwd,'陆星野','STUDENT','https://api.dicebear.com/9.x/notionists/svg?seed=student5','13900000005','luxingye@campus.edu.cn','20240005','经济管理学院','市场营销','研究用户增长与校园渠道运营。',1),
(9,'student6',@pwd,'宋听雨','STUDENT','https://api.dicebear.com/9.x/notionists/svg?seed=student6','13900000006','songtingyu@campus.edu.cn','20240006','人工智能学院','数据科学','数据产品与智能推荐方向。',1);

INSERT INTO category (id,name,icon,description,sort_order,status) VALUES
(1,'数字科技','cpu','AI、软件、数据与智能硬件项目',10,1),
(2,'绿色生活','leaf','循环经济、环保材料与可持续消费',20,1),
(3,'文化创意','palette','设计、内容、文旅与青年文化',30,1),
(4,'社会创新','heart-handshake','公益、教育与社区服务创新',40,1),
(5,'智能制造','bot','机器人、工业设计与先进制造',50,1);

INSERT INTO project (id,category_id,teacher_id,title,summary,cover_url,description,innovation,stage,team_size,status,featured,view_count,created_by,created_at) VALUES
(1,1,2,'拾光日程','用 AI 把课程、任务和小组协作自动排进一张真正可执行的日程。','https://images.unsplash.com/photo-1519389950473-47ba0277781c?auto=format&fit=crop&w=1200&q=85','拾光日程面向大学生和校园社团，整合课表、DDL、会议和任务，通过大模型理解自然语言输入，自动生成可调整的一周行动建议。产品已完成校园内测，覆盖 6 所高校的 420 名学生。','把“待办清单”升级为理解时间预算与精力节奏的智能调度器，降低校园协作中的沟通成本。','PROTOTYPE',6,'APPROVED',1,1840,4,'2026-09-08 09:30:00'),
(2,2,3,'第二片叶','把咖啡渣与校园落叶转化为可降解文创周边，让废弃物重新进入校园生活。','https://images.unsplash.com/photo-1497250681960-ef046c08a56e?auto=format&fit=crop&w=1200&q=85','第二片叶与校园咖啡店、后勤部门合作回收咖啡渣和落叶，经过干燥、粉碎与材料配比，制作杯垫、花盆和纪念卡片。项目希望建立一套校园级可追溯循环材料系统。','材料配方与校园回收链路结合，每件产品都附带材料来源和减碳数据。','GROWING',5,'APPROVED',1,1275,5,'2026-08-20 10:00:00'),
(3,3,3,'巷口放映室','回收校园记忆，把毕业影像做成可以带走的城市文化小展。','https://images.unsplash.com/photo-1485846234645-a62644f84728?auto=format&fit=crop&w=1200&q=85','巷口放映室是一支由影像、策展和视觉设计学生组成的团队。团队以校园周边街区为拍摄对象，制作微纪录片、声音地图和快闪展，并探索面向校友与游客的文化产品。','把校园内容生产、街区文化调研和线下策展串成可复用的青年文化 IP。','IDEA',7,'APPROVED',1,930,6,'2026-10-02 14:20:00'),
(4,4,2,'星火伴学','为县域中学生提供可持续的朋辈职业启蒙和在线陪伴计划。','https://images.unsplash.com/photo-1509062522246-3755977927d7?auto=format&fit=crop&w=1200&q=85','星火伴学连接高校志愿者与县域中学，通过职业故事、兴趣工作坊和一对一陪伴，帮助学生建立更开阔的职业想象。平台正在验证课程包、志愿者培训和效果评估体系。','以高校社团为供给节点，建立低成本、可复制、可量化的朋辈教育服务网络。','PROTOTYPE',12,'APPROVED',0,760,4,'2026-07-16 16:10:00'),
(5,5,3,'灵枢夹具','用模块化柔性夹具降低小批量制造中的换线时间。','https://images.unsplash.com/photo-1581092160562-40aa08e78837?auto=format&fit=crop&w=1200&q=85','灵枢夹具面向高校实验室和创客空间，设计可快速重组的模块化夹具，让多品种、小批量零件加工更省时。团队已完成 3 轮结构迭代，并制作首批样件。','以标准化接口和参数化结构替代单一用途夹具，兼容常见桌面加工设备。','PROTOTYPE',4,'APPROVED',0,640,5,'2026-11-01 11:00:00'),
(6,2,2,'余味计划','把食堂临期食材变成可预订的校园共享餐，减少浪费也降低学生餐费。','https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=1200&q=85','余味计划与校园食堂试点“余量餐包”预订。学生可在固定时段以更低价格预订，平台根据销量和库存数据动态调整供应，并记录食物浪费减少量。','把减少食物浪费与真实学生福利连接起来，并通过数据看板提升食堂运营效率。','IDEA',5,'APPROVED',0,815,9,'2026-11-08 09:10:00'),
(7,3,3,'纸间剧场','用可拼装的纸艺套件，让孩子们自己搭出属于本地的故事舞台。','https://images.unsplash.com/photo-1513364776144-60967b0f800f?auto=format&fit=crop&w=1200&q=85','纸间剧场将地方民间故事转化为纸艺舞台套件，配合线上故事音频和线下共创工作坊，服务亲子家庭与学校美育课程。团队正在开发第一套正式产品。','把地方文化内容、动手搭建与数字音频结合，形成持续更新的内容产品。','IDEA',4,'PENDING',0,120,6,'2026-12-06 15:00:00'),
(8,1,2,'潮汐数据站','把校园开放数据变成学生看得懂、用得上的轻量数据产品。','https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=1200&q=85','潮汐数据站聚合公开的校园学习、生活与活动数据，通过可视化卡片和提醒服务帮助学生做选择。团队正在验证数据授权、隐私保护和可持续运营方式。','以隐私优先的方式做校园数据产品，让数据回到学生日常决策中。','IDEA',3,'PENDING',0,96,9,'2026-12-10 10:40:00');

INSERT INTO project_member (project_id,user_id,role_in_project,joined_at) VALUES
(1,4,'项目负责人','2026-09-08 09:30:00'),(1,9,'数据与算法','2026-09-10 12:00:00'),(1,6,'产品设计','2026-09-12 12:00:00'),
(2,5,'项目负责人','2026-08-20 10:00:00'),(2,6,'品牌设计','2026-08-22 10:00:00'),
(3,6,'项目负责人','2026-10-02 14:20:00'),(3,7,'内容策划','2026-10-04 11:00:00'),
(4,4,'技术负责人','2026-07-16 16:10:00'),(4,8,'运营负责人','2026-07-18 13:00:00'),
(5,5,'项目负责人','2026-11-01 11:00:00'),(6,9,'项目负责人','2026-11-08 09:10:00');

INSERT INTO competition (id,title,organizer,level,start_date,end_date,registration_deadline,cover_url,content,status,created_by,created_at) VALUES
(1,'2027 校园创新马拉松','创新创业学院','校级','2027-01-16','2027-01-18','2027-01-10','https://images.unsplash.com/photo-1552664730-d307ca884978?auto=format&fit=crop&w=1200&q=85','48 小时组队挑战真实校园议题。提供导师陪跑、用户调研工作坊和路演训练，优秀团队将进入孵化计划。','PUBLISHED',1,'2026-11-20 09:00:00'),
(2,'中国国际大学生创新大赛校内选拔','教务处、创新创业学院','国家级','2027-03-01','2027-06-30','2027-02-20','https://images.unsplash.com/photo-1523580494863-6f3031224c94?auto=format&fit=crop&w=1200&q=85','面向全校征集高教主赛道、青年红色筑梦之旅和产业命题赛道项目。分阶段开展材料打磨、模拟答辩和专家辅导。','PUBLISHED',1,'2026-11-25 10:20:00'),
(3,'青年绿色商业挑战赛','商学院','省级','2027-02-10','2027-04-20','2027-01-31','https://images.unsplash.com/photo-1473341304170-971dccb5ac1e?auto=format&fit=crop&w=1200&q=85','寻找能够兼顾商业价值与环境影响的青年方案。重点关注循环材料、低碳校园与可持续消费。','PUBLISHED',1,'2026-12-01 14:30:00'),
(4,'创客开放日：从想法到样机','工程训练中心','校级','2027-01-05','2027-01-05','2026-12-28','https://images.unsplash.com/photo-1581092918056-0c4c3acd3789?auto=format&fit=crop&w=1200&q=85','一天完成需求拆解、原型草图与快速验证。开放 3D 打印、激光切割和电子工作台。','PUBLISHED',1,'2026-12-05 11:10:00'),
(5,'校园品牌叙事工作坊','设计学院','院级','2027-01-12','2027-01-13','2027-01-06','https://images.unsplash.com/photo-1531058020387-3be344556be6?auto=format&fit=crop&w=1200&q=85','两天工作坊，帮助项目团队梳理品牌定位、内容策略和一分钟路演故事。','PUBLISHED',1,'2026-12-08 16:00:00');

INSERT INTO registration (id,project_id,user_id,competition_id,reason,contact,status,review_note,reviewer_id,created_at,reviewed_at) VALUES
(1,1,5,1,'希望加入产品增长和用户研究环节，补充真实用户反馈。','微信 jiangyu2024','APPROVED','欢迎加入，先从内测访谈开始。',2,'2026-12-01 09:20:00','2026-12-02 10:00:00'),
(2,1,8,2,'有校园渠道运营经验，希望负责赛事期间的推广与用户增长。','微信 luxingye','PENDING',NULL,NULL,'2026-12-10 15:30:00',NULL),
(3,2,4,3,'希望负责循环材料数据记录和产品介绍页面。','微信 xuzhixia','PENDING',NULL,NULL,'2026-12-11 11:00:00',NULL),
(4,3,8,1,'想把项目的校园文化内容做成可传播的活动。','微信 luxingye','REJECTED','本轮团队角色已满，欢迎关注下一期招募。',3,'2026-12-03 14:20:00','2026-12-04 09:00:00'),
(5,4,6,2,'可以负责视觉设计和课程材料。','微信 tangke','APPROVED','设计方向非常匹配，请联系项目负责人。',2,'2026-11-28 10:10:00','2026-11-29 15:30:00'),
(6,5,9,4,'希望用数据分析方法帮助优化换线流程。','微信 songtingyu','APPROVED','加入后先完成现有样件数据整理。',3,'2026-12-07 08:40:00','2026-12-08 12:00:00'),
(7,6,4,3,'希望参与食物浪费数据看板搭建。','微信 xuzhixia','PENDING',NULL,NULL,'2026-12-12 17:20:00',NULL);

INSERT INTO favorite (user_id,project_id,created_at) VALUES
(4,1,'2026-11-28 10:00:00'),(4,4,'2026-11-28 10:05:00'),(5,2,'2026-11-27 09:30:00'),(6,3,'2026-11-29 11:20:00'),(7,3,'2026-11-30 13:10:00'),(8,1,'2026-12-01 10:20:00'),(9,2,'2026-12-02 15:30:00'),(9,6,'2026-12-03 09:40:00');

INSERT INTO task (id,project_id,teacher_id,title,content,due_date,status,created_at) VALUES
(1,1,2,'完成 10 位学生的日程访谈','每位成员至少完成 2 次访谈，记录当前替代方案、最常丢失的任务和高频协作场景。周五前提交访谈摘要。','2026-12-18 18:00:00','OPEN','2026-12-05 09:00:00'),
(2,1,2,'整理一周调度算法说明','用流程图说明课程、截止日期、专注时段和团队会议的优先级，并标注还需要验证的假设。','2026-12-22 18:00:00','OPEN','2026-12-08 10:30:00'),
(3,2,3,'制作材料来源卡片','整理咖啡渣与落叶的回收、处理和成品链路，形成可用于展陈的材料来源卡片。','2026-12-19 18:00:00','OPEN','2026-12-04 14:00:00'),
(4,3,3,'完成街区声音地图初版','选择校园周边 2 条街区，收集 8 段真实环境声音并完成文字说明。','2026-12-20 18:00:00','OPEN','2026-12-07 16:20:00'),
(5,4,2,'职业故事课程包大纲','搭建 6 节职业启蒙课程的结构，每节包含目标、活动、材料和评估方式。','2026-12-25 18:00:00','OPEN','2026-12-09 11:00:00'),
(6,5,3,'样件加工数据记录','记录 3 组零件的装夹时间、换线时间和加工误差，整理成对比表。','2026-12-16 18:00:00','CLOSED','2026-11-25 09:00:00');

INSERT INTO task_submission (id,task_id,user_id,title,summary,file_url,file_name,status,review_note,reviewer_id,submitted_at,reviewed_at) VALUES
(1,6,5,'灵枢夹具首轮加工数据','已完成 3 组样件记录，平均换线时间从 18 分钟降至 11 分钟。','/uploads/demo-fixture-data.txt','灵枢夹具首轮加工数据.txt','APPROVED','数据完整，注意补充误差测量方法。',3,'2026-12-01 15:20:00','2026-12-02 09:30:00'),
(2,1,4,'拾光日程访谈摘要 01','访谈了 4 位同学，发现最大问题是任务分散在群聊、课程平台和备忘录中。',NULL,NULL,'SUBMITTED',NULL,NULL,'2026-12-10 20:10:00',NULL),
(3,3,6,'第二片叶材料卡片草稿','已经完成两版视觉方向，等待导师确认材质样本的呈现方式。',NULL,NULL,'SUBMITTED',NULL,NULL,'2026-12-11 16:40:00',NULL),
(4,4,7,'巷口声音地图采样清单','完成 5 段声音采样，补充了街边店铺与行人的口述内容。',NULL,NULL,'REJECTED','缺少 3 段，请在截止日期前补齐。',3,'2026-12-09 10:00:00','2026-12-10 11:20:00');

INSERT INTO question (id,user_id,category_id,title,content,view_count,status,created_at) VALUES
(1,4,1,'第一次做校园用户访谈，应该问多少人才够？','我们做了 5 次访谈，但每个人的说法都不太一样。想知道在校创业项目什么时候可以认为需求已经被验证。',186,'RESOLVED','2026-11-18 10:20:00'),
(2,5,2,'小批量环保材料怎样控制成本？','我们想做校园循环材料产品，但小批量打样成本很高，不知道怎么找到更合适的供应商和定价方式。',142,'OPEN','2026-11-25 14:30:00'),
(3,6,3,'团队没有专职运营，品牌内容应该先做哪里？','目前只有 3 个人，分别负责产品、设计和开发。想听听在早期阶段最值得投入的内容渠道。',98,'OPEN','2026-12-02 09:50:00'),
(4,8,4,'创业项目报名被拒后还能换项目参加吗？','之前报名了一个项目但没有通过，想了解是否还能参加其他团队或下一次比赛。',77,'RESOLVED','2026-12-05 15:10:00'),
(5,9,1,'如何判断一个校园数据产品是否合规？','我们想用公开数据做校园生活看板，担心隐私和授权问题，应该从哪些边界开始确认？',134,'OPEN','2026-12-08 11:40:00');

INSERT INTO answer (question_id,user_id,content,is_accepted,created_at) VALUES
(1,2,'先不追求样本量，先看是否出现稳定重复的行为和替代方案。建议围绕最近一次真实经历追问，而不是问“你会不会用”。当访谈开始重复、且你能明确画出用户决策路径时，就可以进入原型验证。',1,'2026-11-18 16:20:00'),
(1,9,'补充一点：把每次访谈的原始证据保留下来，后续做需求优先级会很有用。',0,'2026-11-19 09:10:00'),
(2,3,'可以从一两款核心产品开始，把材料成本、加工时间、损耗率和包装成本拆开。先找愿意共同开发的小供应商，不要一开始追求完整 SKU。',0,'2026-11-26 11:00:00'),
(3,2,'早期最值得投入的是能直接带来信任和使用反馈的内容。先做项目进展、用户故事和一分钟介绍，再考虑更重的栏目化运营。',0,'2026-12-02 14:10:00'),
(4,1,'可以。报名审核是项目与具体活动之间的流程，不会限制你参与其他项目；如果同一活动允许重复报名，请先联系活动负责人确认。',1,'2026-12-05 17:00:00');

INSERT INTO announcement (id,title,summary,content,cover_url,pinned,status,published_at,created_by,created_at) VALUES
(1,'2027 校园创新马拉松报名开启','48 小时组队挑战真实校园议题，报名截止 1 月 10 日。','<p>2027 校园创新马拉松将于 1 月 16 日至 18 日举行。本次活动设置校园生活、绿色校园、学习体验和社会创新四个议题。</p><p>你可以带着已有项目参加，也可以在现场组队。平台已开放报名入口，请在活动详情中提交你的参与理由。</p>','https://images.unsplash.com/photo-1552664730-d307ca884978?auto=format&fit=crop&w=1200&q=85',1,'PUBLISHED','2026-12-10 10:00:00',1,'2026-12-10 10:00:00'),
(2,'平台导师认证入口更新','教师认证材料支持在线上传，审核周期约为 3 个工作日。','<p>为方便导师参与项目辅导，平台更新了教师认证流程。完成认证后，教师可以创建项目、发布任务并审核学生成果。</p>','https://images.unsplash.com/photo-1521737604893-d14cc237f11d?auto=format&fit=crop&w=1200&q=85',0,'PUBLISHED','2026-12-06 09:00:00',1,'2026-12-06 09:00:00'),
(3,'创新创业项目库新增 5 个项目','本期项目覆盖数字科技、绿色生活、文化创意、社会创新和智能制造。','<p>项目库已更新。你可以在项目页面按分类浏览，收藏感兴趣的项目，并向项目负责人发起报名申请。</p>','https://images.unsplash.com/photo-1556761175-b413da4baf72?auto=format&fit=crop&w=1200&q=85',0,'PUBLISHED','2026-11-28 15:00:00',1,'2026-11-28 15:00:00'),
(4,'关于提交任务成果的说明','成果文件支持 PDF、Word、PPT、ZIP 和图片格式，单个文件不超过 20MB。','<p>请在任务截止日期前提交成果。提交时请填写成果摘要，方便导师快速了解你的工作内容。</p>','https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1200&q=85',0,'PUBLISHED','2026-11-20 11:30:00',1,'2026-11-20 11:30:00');

INSERT INTO promotion (id,title,summary,content,cover_url,student_name,project_name,status,created_by,created_at) VALUES
(1,'她把校园落叶做成了可带走的纪念品','第二片叶用一杯咖啡渣和一片落叶，讲了一个关于循环的故事。','<p>在校园咖啡店的后厨，每天都会产生大量咖啡渣。江屿和团队把这些被忽略的废弃物变成杯垫、花盆和纪念卡片。</p><p>他们不只做产品，也在记录每一份材料的来源。对团队来说，循环不是一个口号，而是一条可以被看见、被追溯的链路。</p>','https://images.unsplash.com/photo-1497250681960-ef046c08a56e?auto=format&fit=crop&w=1200&q=85','江屿','第二片叶','PUBLISHED',1,'2026-12-04 09:00:00'),
(2,'一个日程工具，如何理解大学生的忙乱','拾光日程正在尝试把分散的校园协作重新组织起来。','<p>课程、作业、社团和实习安排往往散落在不同平台。拾光日程希望通过自然语言输入和智能调度，让学生更快做出下一步行动。</p>','https://images.unsplash.com/photo-1519389950473-47ba0277781c?auto=format&fit=crop&w=1200&q=85','许知夏','拾光日程','PUBLISHED',1,'2026-11-29 09:00:00'),
(3,'从一间放映室出发，记录校园周边的声音','巷口放映室把镜头转向了那些经常被路过的街区。','<p>这支由影像、策展和设计学生组成的团队，正在制作一组关于校园周边街区的微纪录片和声音地图。</p>','https://images.unsplash.com/photo-1485846234645-a62644f84728?auto=format&fit=crop&w=1200&q=85','唐可','巷口放映室','PUBLISHED',1,'2026-11-22 09:00:00');

INSERT INTO banner (id,title,subtitle,image_url,link_url,sort_order,status,created_at) VALUES
(1,'把想法，发射到真实世界','从校园项目库到导师陪跑，让每一步验证都有回应。','https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=1800&q=85','/#/projects',10,1,'2026-11-01 09:00:00'),
(2,'2027 创新马拉松','48 小时，找到队友，也找到第一个愿意使用你产品的人。','https://images.unsplash.com/photo-1552664730-d307ca884978?auto=format&fit=crop&w=1800&q=85','/#/competitions',20,1,'2026-11-02 09:00:00'),
(3,'导师认证，开启陪跑','让有经验的老师成为校园创业项目的同行者。','https://images.unsplash.com/photo-1521737604893-d14cc237f11d?auto=format&fit=crop&w=1800&q=85','/#/login',30,1,'2026-11-03 09:00:00');

INSERT INTO certification (id,user_id,type,real_name,id_card,organization,attachment_url,status,review_note,reviewer_id,created_at,reviewed_at) VALUES
(1,2,'创业导师','陈思源','320***********0012','商学院','/uploads/demo-certification.txt','APPROVED','资料完整，认证通过。',1,'2026-10-10 10:00:00','2026-10-12 14:00:00'),
(2,3,'创业导师','林若岚','320***********0188','设计学院','/uploads/demo-certification.txt','APPROVED','资料完整，认证通过。',1,'2026-10-11 11:00:00','2026-10-12 14:10:00');
