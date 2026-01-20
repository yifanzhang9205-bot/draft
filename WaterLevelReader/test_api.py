#!/usr/bin/env python3
"""
API连接测试脚本
用于验证您的API密钥是否正常工作
"""

import requests
import json
import time
import base64

# 您的API配置
API_KEY = "sk-NYeqAc4BRFv50cZKgBPQMMAuupoa80DThisLJB7mpJwHAutv"
API_URL = "https://api.bitcy.ai/v1/chat/completions"
CHANNEL_GROUP = "origin"

def test_basic_connection():
    """测试基本连接"""
    print("🔍 测试1: 基本连接...")
    
    headers = {
        "Authorization": f"Bearer {API_KEY}",
        "Content-Type": "application/json",
        "Channel": CHANNEL_GROUP
    }
    
    data = {
        "model": "gpt-3.5-turbo",
        "messages": [{"role": "user", "content": "Hello"}],
        "max_tokens": 10
    }
    
    try:
        start_time = time.time()
        response = requests.post(API_URL, headers=headers, json=data, timeout=30)
        response_time = (time.time() - start_time) * 1000
        
        if response.status_code == 200:
            print(f"✅ 基本连接成功!")
            print(f"   响应时间: {response_time:.0f}ms")
            print(f"   HTTP状态: {response.status_code}")
            return True
        else:
            print(f"❌ 连接失败: HTTP {response.status_code}")
            print(f"   错误信息: {response.text}")
            return False
            
    except Exception as e:
        print(f"❌ 连接异常: {str(e)}")
        return False

def test_text_chat():
    """测试文本对话"""
    print("\n🔍 测试2: 文本对话...")
    
    headers = {
        "Authorization": f"Bearer {API_KEY}",
        "Content-Type": "application/json",
        "Channel": CHANNEL_GROUP
    }
    
    data = {
        "model": "gpt-3.5-turbo",
        "messages": [{"role": "user", "content": "请回复'测试成功'"}],
        "max_tokens": 50,
        "temperature": 0.1
    }
    
    try:
        start_time = time.time()
        response = requests.post(API_URL, headers=headers, json=data, timeout=30)
        response_time = (time.time() - start_time) * 1000
        
        if response.status_code == 200:
            result = response.json()
            if "choices" in result and len(result["choices"]) > 0:
                content = result["choices"][0]["message"]["content"]
                print(f"✅ 文本对话成功!")
                print(f"   AI回复: {content}")
                print(f"   响应时间: {response_time:.0f}ms")
                return True
            else:
                print(f"❌ 文本对话失败: 无响应内容")
                return False
        else:
            print(f"❌ 文本对话失败: HTTP {response.status_code}")
            print(f"   错误信息: {response.text}")
            return False
            
    except Exception as e:
        print(f"❌ 文本对话异常: {str(e)}")
        return False

def test_vision_capability():
    """测试视觉识别能力"""
    print("\n🔍 测试3: 视觉识别...")
    
    headers = {
        "Authorization": f"Bearer {API_KEY}",
        "Content-Type": "application/json",
        "Channel": CHANNEL_GROUP
    }
    
    # 简单的测试图片 (1x1像素红色图片)
    test_image_base64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8/5+hHgAHggJ/PchI7wAAAABJRU5ErkJggg=="
    
    data = {
        "model": "gpt-4-vision-preview",
        "messages": [
            {
                "role": "user",
                "content": [
                    {"type": "text", "text": "这是什么颜色的图片？请简短回答。"},
                    {
                        "type": "image_url",
                        "image_url": {
                            "url": f"data:image/png;base64,{test_image_base64}"
                        }
                    }
                ]
            }
        ],
        "max_tokens": 100,
        "temperature": 0.1
    }
    
    try:
        start_time = time.time()
        response = requests.post(API_URL, headers=headers, json=data, timeout=60)
        response_time = (time.time() - start_time) * 1000
        
        if response.status_code == 200:
            result = response.json()
            if "choices" in result and len(result["choices"]) > 0:
                content = result["choices"][0]["message"]["content"]
                print(f"✅ 视觉识别成功!")
                print(f"   GPT-4V回复: {content}")
                print(f"   响应时间: {response_time:.0f}ms")
                return True
            else:
                print(f"❌ 视觉识别失败: 无响应内容")
                return False
        else:
            print(f"❌ 视觉识别失败: HTTP {response.status_code}")
            print(f"   错误信息: {response.text}")
            return False
            
    except Exception as e:
        print(f"❌ 视觉识别异常: {str(e)}")
        return False

def main():
    """主测试函数"""
    print("🚀 开始API连接测试...")
    print(f"API端点: {API_URL}")
    print(f"渠道分组: {CHANNEL_GROUP}")
    print(f"API密钥: {API_KEY[:20]}...")
    print("=" * 50)
    
    # 执行测试
    test1_passed = test_basic_connection()
    if not test1_passed:
        print("\n❌ 基本连接失败，停止后续测试")
        return
    
    test2_passed = test_text_chat()
    if not test2_passed:
        print("\n⚠️ 文本对话失败，但继续测试视觉功能")
    
    test3_passed = test_vision_capability()
    
    # 总结
    print("\n" + "=" * 50)
    print("📊 测试结果总结:")
    print(f"   基本连接: {'✅ 通过' if test1_passed else '❌ 失败'}")
    print(f"   文本对话: {'✅ 通过' if test2_passed else '❌ 失败'}")
    print(f"   视觉识别: {'✅ 通过' if test3_passed else '❌ 失败'}")
    
    if test1_passed and test2_passed and test3_passed:
        print("\n🎉 所有测试通过！您的API已完全可用！")
        print("💡 现在可以在Android应用中使用真实的AI水尺识别功能了！")
    elif test1_passed:
        print("\n⚠️ 部分功能可用，建议检查配置或联系API服务商")
    else:
        print("\n❌ API不可用，请检查密钥和网络连接")

if __name__ == "__main__":
    main()
    input("\n按回车键退出...")