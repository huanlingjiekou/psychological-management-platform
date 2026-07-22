import pymysql
from datetime import datetime, timedelta

# 1. 数据库连接配置（请根据实际情况修改）
DB_CONFIG = {
    'host': '<你的数据库地址>',
    'port': 3306,
    'user': '<数据库用户名>',
    'password': '<数据库密码>',
    'database': 'pmp_information_management',
    'charset': 'utf8mb4'
}

# 2. 近9年学期数据（使用简单的自增ID作为演示）
SEMESTER_DATA = [
    # --- 原有数据 (2017 - 2025) ---
    (1, '2017-2018学年第一学期', '2017-09-04', '2018-01-21', 20),
    (2, '2017-2018学年第二学期', '2018-02-26', '2018-07-08', 20),
    (3, '2018-2019学年第一学期', '2018-09-03', '2019-01-20', 20),
    (4, '2018-2019学年第二学期', '2019-02-25', '2019-07-07', 20),
    (5, '2019-2020学年第一学期', '2019-09-02', '2020-01-19', 20),
    (6, '2019-2020学年第二学期', '2020-03-02', '2020-07-12', 20),
    (7, '2020-2021学年第一学期', '2020-09-07', '2021-01-24', 20),
    (8, '2020-2021学年第二学期', '2021-03-01', '2021-07-11', 20),
    (9, '2021-2022学年第一学期', '2021-09-06', '2022-01-23', 20),
    (10, '2021-2022学年第二学期', '2022-02-28', '2022-07-10', 20),
    (11, '2022-2023学年第一学期', '2022-09-05', '2023-01-22', 20),
    (12, '2022-2023学年第二学期', '2023-02-27', '2023-07-09', 20),
    (13, '2023-2024学年第一学期', '2023-09-04', '2024-01-21', 20),
    (14, '2023-2024学年第二学期', '2024-02-26', '2024-07-07', 20),
    (15, '2024-2025学年第一学期', '2024-09-02', '2025-01-19', 20),
    (16, '2024-2025学年第二学期', '2025-02-24', '2025-07-06', 20),

    # --- 新增数据 (2025 - 2029) ---
    # 2025-2026学年
    (17, '2025-2026学年第一学期', '2025-09-01', '2026-01-18', 20),
    (18, '2025-2026学年第二学期', '2026-03-02', '2026-07-05', 20),
    
    # 2026-2027学年
    (19, '2026-2027学年第一学期', '2026-08-31', '2027-01-17', 20),
    (20, '2026-2027学年第二学期', '2027-03-01', '2027-07-04', 20),
    
    # 2027-2028学年
    (21, '2027-2028学年第一学期', '2027-08-30', '2028-01-16', 20),
    (22, '2027-2028学年第二学期', '2028-02-28', '2028-07-02', 20),
    
    # 2028-2029学年
    (23, '2028-2029学年第一学期', '2028-09-04', '2029-01-21', 20),
    (24, '2028-2029学年第二学期', '2029-02-26', '2029-07-01', 20),
]

def init_all_data():
    connection = None
    try:
        # 建立数据库连接
        connection = pymysql.connect(**DB_CONFIG)
        cursor = connection.cursor()
        
        # ================= 步骤 1: 插入学期表数据 =================
        print("⏳ 正在插入学期表数据...")
        semester_sql = """
            INSERT INTO semester (id, semester_name, start_time, end_time, total_weeks) 
            VALUES (%s, %s, %s, %s, %s)
        """
        cursor.executemany(semester_sql, SEMESTER_DATA)
        connection.commit()
        print(f"✅ 成功插入 {cursor.rowcount} 条学期数据！\n")
        
        # ================= 步骤 2: 生成并插入学期周表数据 =================
        print("⏳ 正在计算并插入学期周表数据...")
        week_sql = """
            INSERT INTO semester_weeks (id, semester_id, week_number, week_start_date, week_end_date) 
            VALUES (%s, %s, %s, %s, %s)
        """
        
        week_records = []
        # 使用一个简单的自增ID生成器（实际生产建议替换为雪花算法）
        week_id_counter = 1 
        
        for sem in SEMESTER_DATA:
            sem_id = sem[0]
            start_date = datetime.strptime(sem[2], '%Y-%m-%d').date()
            total_weeks = sem[4]
            
            # 循环生成该学期的每一周
            for week_num in range(1, total_weeks + 1):
                week_start = start_date + timedelta(weeks=(week_num - 1))
                week_end = week_start + timedelta(days=6)  # 一周为7天，结束日期为开始日期+6天
                
                week_records.append((
                    week_id_counter,
                    sem_id,
                    week_num,
                    week_start,
                    week_end
                ))
                week_id_counter += 1
                
        # 批量插入学期周数据
        cursor.executemany(week_sql, week_records)
        connection.commit()
        print(f"✅ 成功插入 {len(week_records)} 条学期周数据！\n")
        
    except pymysql.MySQLError as e:
        print(f"❌ 数据库操作出错: {e}")
        if connection:
            connection.rollback()  # 发生错误时回滚事务
            
    finally:
        if connection:
            cursor.close()
            connection.close()
            print("🔒 数据库连接已关闭")

if __name__ == "__main__":
    init_all_data()