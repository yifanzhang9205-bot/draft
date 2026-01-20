#!/usr/bin/env python3
"""
详细的API诊断工具
帮助找出API连接问题的具体原因
"""

import requests
import json
import time

# 你的API配置
API_KEY = "sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv"

# 可能的API端点 - 根据bitcy.ai提示更新
POSSIBLE_ENDPOINTS = [
    "https://api.bitcy.ai/v1/responses",  # bitcy.ai的实际端点
    "https://api.bitcy.ai/v1/chat/completions",  # 标准端点
    "https://bitcy.ai/v1/responses",
    "https://bitcy.ai/v1/chat/completions"
]

# 可能的渠道配置
POSSIBLE_CHANNELS = [
    "origin",
    "default", 
    None,  # 不使用Channel头
    "gpt"
]

def test_endpoint_and_channel(endpoint, channel, api_type="标准"):
    """测试特定端点和渠道组合"""
    print(f"\n🔍 测试: {endpoint}")
    print(f"   渠道: {channel if channel else '无'}")
    print(f"   类型: {api_type}")
    
    headers = {
        "Authorization": f"Bearer {API_KEY}",
        "Content-Type": "application/json"
    }
    
    if channel:
        headers["Channel"] = channel
    
    # 根据API类型调整请求
    if "responses" in endpoint:
        # 创建模型响应类型
        data = {
            "model": "gpt-3.5-turbo",
            "messages": [{"role": "user", "content": "test"}],
            "max_tokens": 5
        }
    else:
        # Chat类型
        data = {
            "model": "gpt-3.5-turbo", 
            "messages": [{"role": "user", "content": "test"}],
            "max_tokens": 5
        }
    
    try:
        response = requests.post(endpoint, headers=headers, json=data, timeout=10)
        
        print(f"   HTTP状态: {response.status_code}")
        
        if response.status_code == 200:
            print("   ✅ 成功!")
            result = response.json()
            if "choices" in result:
                print(f"   AI回复: {result['choices'][0]['message']['content']}")
            elif "data" in result:
                print(f"   响应数据: {str(result['data'])[:100]}")
            return True
        else:
            print(f"   ❌ 失败: {response.text[:200]}")
            return False
            
    except requests.exceptions.ConnectTimeout:
        print("   ❌ 连接超时")
        return False
    except requests.exceptions.ConnectionError:
        print("   ❌ 连接错误")
        return False
    except Exception as e:
        print(f"   ❌ 异常: {str(e)[:100]}")
        return False

def test_api_key_format():
    """测试API密钥格式"""
    print("🔍 检查API密钥格式...")
    
    key = API_KEY.strip()
    print(f"   长度: {len(key)} 字符")
    print(f"   开头: {key[:10]}...")
    print(f"   结尾: ...{key[-10:]}")
    
    if not key.startswith("sk-"):
        print("   ⚠️ 警告: API密钥不以'sk-'开头")
    
    if len(key) < 40:
        print("   ⚠️ 警告: API密钥长度可能不够")
    
    if " " in key:
        print("   ❌ 错误: API密钥包含空格")
        return False
    
    print("   ✅ 格式看起来正确")
    return True

def test_basic_connectivity():
    """测试基本网络连通性"""
    print("\n🔍 测试网络连通性...")
    
    test_urls = [
        "https://www.baidu.com",
        "https://api.openai.com", 
        "https://bitcy.ai"
    ]
    
    for url in test_urls:
        try:
            response = requests.get(url, timeout=5)
            print(f"   {url}: ✅ 可访问 (HTTP {response.status_code})")
        except:
            print(f"   {url}: ❌ 无法访问")

def main():
    """主诊断函数"""
    print("🚀 开始详细API诊断...")
    print("=" * 60)
    
    # 1. 检查API密钥格式
    if not test_api_key_format():
        print("\n❌ API密钥格式有问题，请检查")
        return
    
    # 2. 测试网络连通性
    test_basic_connectivity()
    
    # 3. 测试所有可能的端点和渠道组合
    print("\n🔍 测试所有可能的API配置...")
    print("=" * 60)
    
    success_found = False
    
    # 测试配置列表 - 基于bitcy.ai的API列表
    test_configs = [
        ("https://api.bitcy.ai/v1/chat/completions", "origin", "Chat(聊天)"),
        ("https://api.bitcy.ai/v1/chat/completions", None, "Chat(聊天)"),
        ("https://api.bitcy.ai/v1/responses", "origin", "创建模型响应"),
        ("https://api.bitcy.ai/v1/responses", None, "创建模型响应"),
        ("https://api.bitcy.ai/v1/chat/completions", "default", "Chat(聊天)"),
        ("https://api.bitcy.ai/v1/responses", "default", "创建模型响应"),
    ]
    
    for endpoint, channel, api_type in test_configs:
        if test_endpoint_and_channel(endpoint, channel, api_type):
            success_found = True
            print(f"\n🎉 找到工作的配置!")
            print(f"   端点: {endpoint}")
            print(f"   渠道: {channel if channel else '无'}")
            print(f"   类型: {api_type}")
            break
    
    if not success_found:
        print("\n❌ 所有配置都失败了")
        print("\n🔧 建议检查:")
        print("   1. API密钥是否正确")
        print("   2. 账户是否有余额")
        print("   3. 是否需要VPN")
        print("   4. 在bitcy.ai控制台中选择正确的API类型")
    
    print("\n" + "=" * 60)
    print("诊断完成!")

if __name__ == "__main__":
    main()
    input("\n按回车键退出...")