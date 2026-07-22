import requests
import json

ES_CONFIG = {
    'host': '<你的Elasticsearch地址>',
    'port': 9200,
    'username': '<ES用户名>',
    'password': '<ES密码>',
    'scheme': 'http'
}

SENSITIVE_RULES_DATA = [
    {
        "rule_name": "自杀倾向",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "自杀 想死 活不下去",
                    "operator": "or",
                    "boost": 3.0
                }
            }
        },
        "weight": 100,
        "risk_level": "HIGH",
        "category": "life_safety"
    },
    {
        "rule_name": "自残行为",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "自残 割腕 伤害自己",
                    "operator": "or",
                    "boost": 3.0
                }
            }
        },
        "weight": 80,
        "risk_level": "HIGH",
        "category": "life_safety"
    },
    {
        "rule_name": "暴力倾向",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "杀人 暴力 打砸",
                    "operator": "or",
                    "boost": 2.5
                }
            }
        },
        "weight": 80,
        "risk_level": "HIGH",
        "category": "violence"
    },
    {
        "rule_name": "情绪低落",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "抑郁 情绪低落 不想说话",
                    "operator": "or",
                    "boost": 2.0
                }
            }
        },
        "weight": 50,
        "risk_level": "MEDIUM",
        "category": "emotion"
    },
    {
        "rule_name": "焦虑烦躁",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "焦虑 烦躁 不安",
                    "operator": "or",
                    "boost": 1.5
                }
            }
        },
        "weight": 30,
        "risk_level": "MEDIUM",
        "category": "emotion"
    },
    {
        "rule_name": "失眠问题",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "失眠 睡不着 熬夜",
                    "operator": "or",
                    "boost": 1.2
                }
            }
        },
        "weight": 20,
        "risk_level": "LOW",
        "category": "health"
    },
    {
        "rule_name": "人际关系困扰",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "孤独 没人理解 朋友少",
                    "operator": "or",
                    "boost": 1.5
                }
            }
        },
        "weight": 30,
        "risk_level": "MEDIUM",
        "category": "social"
    },
    {
        "rule_name": "学业压力",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "考试压力 挂科 学不进去",
                    "operator": "or",
                    "boost": 1.2
                }
            }
        },
        "weight": 25,
        "risk_level": "LOW",
        "category": "study"
    },
    {
        "rule_name": "饮食异常",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "厌食 暴食 吃不下",
                    "operator": "or",
                    "boost": 1.5
                }
            }
        },
        "weight": 40,
        "risk_level": "MEDIUM",
        "category": "health"
    },
    {
        "rule_name": "网络成瘾",
        "query": {
            "match": {
                "sensitive_words": {
                    "query": "沉迷游戏 刷抖音 熬夜玩手机",
                    "operator": "or",
                    "boost": 1.0
                }
            }
        },
        "weight": 20,
        "risk_level": "LOW",
        "category": "addiction"
    }
]

STUDENT_RISK_SCORE_DATA = [
    {
        "student_id": 1000000000000000001,
        "student_no": "2024103010101",
        "student_name": "王境泽",
        "risk_score": 0,
        "risk_level": 0,
        "latest_assessment_time": "2026-07-17T00:00:00",
        "total_bottles": 3,
        "history_max_score": 30
    },
    {
        "student_id": 1000000000000000002,
        "student_no": "2024103010102",
        "student_name": "独角兽",
        "risk_score": 80,
        "risk_level": 2,
        "latest_assessment_time": "2026-07-16T15:30:00",
        "total_bottles": 5,
        "history_max_score": 100
    },
    {
        "student_id": 1000000000000000003,
        "student_no": "2024103110101",
        "student_name": "拉菲",
        "risk_score": 50,
        "risk_level": 1,
        "latest_assessment_time": "2026-07-15T09:15:00",
        "total_bottles": 2,
        "history_max_score": 60
    },
    {
        "student_id": 1000000000000000004,
        "student_no": "2024103020101",
        "student_name": "张三",
        "risk_score": 0,
        "risk_level": 0,
        "latest_assessment_time": "2026-07-14T18:00:00",
        "total_bottles": 1,
        "history_max_score": 0
    },
    {
        "student_id": 1000000000000000005,
        "student_no": "2024103020102",
        "student_name": "李四",
        "risk_score": 100,
        "risk_level": 3,
        "latest_assessment_time": "2026-07-13T10:45:00",
        "total_bottles": 8,
        "history_max_score": 120
    }
]


def get_es_url(path):
    return f"{ES_CONFIG['scheme']}://{ES_CONFIG['host']}:{ES_CONFIG['port']}/{path}"


def create_sensitive_rules_index():
    url = get_es_url("sensitive_rules")
    headers = {"Content-Type": "application/json"}

    mapping = {
        "mappings": {
            "properties": {
                "rule_name": {
                    "type": "text",
                    "fields": {
                        "keyword": {
                            "type": "keyword"
                        }
                    }
                },
                "query": {
                    "type": "percolator"
                },
                "weight": {
                    "type": "integer"
                },
                "risk_level": {
                    "type": "keyword"
                },
                "category": {
                    "type": "keyword"
                },
                "sensitive_words": {
                    "type": "text"
                }
            }
        }
    }

    try:
        response = requests.put(url, headers=headers, auth=(ES_CONFIG['username'], ES_CONFIG['password']), json=mapping)
        if response.status_code == 200:
            print("✅ 创建 sensitive_rules 索引成功")
        elif response.status_code == 400:
            print("ℹ️ sensitive_rules 索引已存在，跳过创建")
        else:
            print(f"❌ 创建 sensitive_rules 索引失败: {response.text}")
    except Exception as e:
        print(f"❌ 创建 sensitive_rules 索引异常: {e}")


def create_student_risk_score_index():
    url = get_es_url("student_risk_score")
    headers = {"Content-Type": "application/json"}

    mapping = {
        "mappings": {
            "properties": {
                "student_id": {
                    "type": "long"
                },
                "student_no": {
                    "type": "keyword"
                },
                "student_name": {
                    "type": "text"
                },
                "risk_score": {
                    "type": "integer"
                },
                "risk_level": {
                    "type": "integer"
                },
                "latest_assessment_time": {
                    "type": "date",
                    "format": "yyyy-MM-dd'T'HH:mm:ss"
                },
                "total_bottles": {
                    "type": "integer"
                },
                "history_max_score": {
                    "type": "integer"
                }
            }
        }
    }

    try:
        response = requests.put(url, headers=headers, auth=(ES_CONFIG['username'], ES_CONFIG['password']), json=mapping)
        if response.status_code == 200:
            print("✅ 创建 student_risk_score 索引成功")
        elif response.status_code == 400:
            print("ℹ️ student_risk_score 索引已存在，跳过创建")
        else:
            print(f"❌ 创建 student_risk_score 索引失败: {response.text}")
    except Exception as e:
        print(f"❌ 创建 student_risk_score 索引异常: {e}")


def insert_sensitive_rules():
    url = get_es_url("sensitive_rules/_doc")
    headers = {"Content-Type": "application/json"}

    for rule in SENSITIVE_RULES_DATA:
        try:
            response = requests.post(url, headers=headers, auth=(ES_CONFIG['username'], ES_CONFIG['password']), json=rule)
            if response.status_code == 201:
                print(f"✅ 插入敏感词规则: {rule['rule_name']}")
            else:
                print(f"⚠️ 插入敏感词规则失败: {rule['rule_name']}, {response.text}")
        except Exception as e:
            print(f"❌ 插入敏感词规则异常: {rule['rule_name']}, {e}")


def insert_student_risk_scores():
    url = get_es_url("student_risk_score/_doc")
    headers = {"Content-Type": "application/json"}

    for record in STUDENT_RISK_SCORE_DATA:
        try:
            response = requests.post(url, headers=headers, auth=(ES_CONFIG['username'], ES_CONFIG['password']), json=record)
            if response.status_code == 201:
                print(f"✅ 插入学生风险记录: {record['student_name']}")
            else:
                print(f"⚠️ 插入学生风险记录失败: {record['student_name']}, {response.text}")
        except Exception as e:
            print(f"❌ 插入学生风险记录异常: {record['student_name']}, {e}")


def main():
    print("=" * 60)
    print("漂流瓶ES数据初始化脚本")
    print("=" * 60)

    print("\n📌 步骤1: 创建敏感词规则索引 (sensitive_rules)")
    create_sensitive_rules_index()

    print("\n📌 步骤2: 创建学生风险分数索引 (student_risk_score)")
    create_student_risk_score_index()

    print("\n📌 步骤3: 插入敏感词规则数据")
    insert_sensitive_rules()

    print("\n📌 步骤4: 插入学生风险分数数据")
    insert_student_risk_scores()

    print("\n" + "=" * 60)
    print("初始化完成！")
    print("=" * 60)


if __name__ == "__main__":
    main()