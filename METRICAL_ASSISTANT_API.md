# 格律助手API使用指南

## 功能介绍

格律助手使用AI技术检查古诗词的格律，包括：
- **平仄分析**：检查每句的平仄是否符合格律要求
- **押韵分析**：检查韵脚字是否符合韵部
- **对仗分析**（律诗）：检查颔联和颈联的对仗是否工整
- **格律评分**：0-100分的综合评分
- **改进建议**：AI生成的格律改进建议

## API接口

### 1. 完整格律检查（POST方法）

**接口**：`POST /api/metrical/check`

**请求体示例**：
```json
{
  "content": "床前明月光，疑是地上霜。举头望明月，低头思故乡。",
  "poemType": "五绝",
  "rhymeScheme": "",
  "strictMode": false
}
```

**请求参数说明**：
- `content`：诗词内容（必填）
- `poemType`：诗词类型，可选值：五绝、七绝、五律、七律（必填）
- `rhymeScheme`：韵部（可选），如"阳平"、"江阳"等
- `strictMode`：是否严格检查（可选），默认false

**响应示例**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "originalContent": "床前明月光，疑是地上霜。举头望明月，低头思故乡。",
    "isMetricalCorrect": true,
    "score": 95,
    "analysis": {
      "toneAnalysis": {
        "isCorrect": true,
        "lineTones": [
          {
            "sentence": "床前明月光",
            "tonePattern": "平平平仄平",
            "isCorrect": true,
            "errorPositions": []
          }
        ],
        "errors": []
      },
      "rhymeAnalysis": {
        "isCorrect": true,
        "rhymeWords": ["光", "霜", "乡"],
        "rhymeScheme": "江阳",
        "errors": []
      },
      "parallelismAnalysis": null
    },
    "suggestions": [
      "格律整体符合要求，建议注意第三句'明月'重复",
      "韵脚押韵准确，符合江阳韵部"
    ]
  }
}
```

### 2. 简化格律检查（GET方法）

**接口**：`GET /api/metrical/check`

**请求参数**：
- `content`：诗词内容
- `poemType`：诗词类型
- `strictMode`：是否严格检查（默认false）

**请求示例**：
```
GET /api/metrical/check?content=床前明月光，疑是地上霜。举头望明月，低头思故乡。&poemType=五绝&strictMode=false
```

**响应**：同POST方法

### 3. 获取改进建议

**接口**：`GET /api/metrical/suggestions`

**请求参数**：
- `content`：诗词内容
- `poemType`：诗词类型

**请求示例**：
```
GET /api/metrical/suggestions?content=床前明月光，疑是地上霜。举头望明月，低头思故乡。&poemType=五绝
```

**响应示例**：
```json
{
  "code": 200,
  "message": "success",
  "data": "- 第一句平仄格式正确\n- 第三句'明月'重复，建议修改\n- 韵脚押韵准确\n- 整体格律符合要求"
}
```

## 配置说明

在 `application.yml` 中配置：

```yaml
# 格律助手AI配置
metrical:
  llm:
    api-key: ${feihualing.llm.api-key}  # 使用飞花令的API Key
    api-url: ${feihualing.llm.api-url}  # 使用飞花令的API URL
    model: Qwen2.5-14B-Instruct
    temperature: 0.3  # 较低温度以获得更准确的分析
    max-retries: 3
```

如果不配置，会自动使用飞花令的AI配置。

## 测试命令

### Windows (curl)

```bash
# POST方法测试
curl -X POST http://localhost:8080/api/metrical/check ^
  -H "Content-Type: application/json" ^
  -d "{\"content\":\"床前明月光，疑是地上霜。举头望明月，低头思故乡。\",\"poemType\":\"五绝\",\"strictMode\":false}"

# GET方法测试
curl "http://localhost:8080/api/metrical/check?content=床前明月光，疑是地上霜。举头望明月，低头思故乡。&poemType=五绝&strictMode=false"

# 获取建议
curl "http://localhost:8080/api/metrical/suggestions?content=床前明月光，疑是地上霜。举头望明月，低头思故乡。&poemType=五绝"
```

### PowerShell

```powershell
# POST方法测试
$body = @{
    content = "床前明月光，疑是地上霜。举头望明月，低头思故乡。"
    poemType = "五绝"
    strictMode = $false
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/metrical/check" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

## 支持的诗词类型

- **五绝**：五言绝句（4句，每句5字）
- **七绝**：七言绝句（4句，每句7字）
- **五律**：五言律诗（8句，每句5字）
- **七律**：七言律诗（8句，每句7字）

## 严格模式 vs 宽松模式

- **严格模式**（strictMode=true）：严格按照传统格律标准检查
- **宽松模式**（strictMode=false，默认）：允许少量不符合格律的情况，60分以上视为合格

## 技术实现

- 使用 LangChain4j 集成 AI 模型
- 支持 OpenAI 兼容的 API
- 自动解析 JSON 响应
- 容错处理和降级方案

## 注意事项

1. AI响应可能略有差异，格律分析仅供参考
2. 建议多次检查以获得更准确的结果
3. 对于生僻字或特殊情况，可能需要人工确认
4. API调用可能需要几秒钟时间，请耐心等待

## 示例代码

### Java (使用RestTemplate)

```java
RestTemplate restTemplate = new RestTemplate();

// 构建请求
MetricalCheckRequest request = new MetricalCheckRequest();
request.setContent("床前明月光，疑是地上霜。举头望明月，低头思故乡。");
request.setPoemType("五绝");
request.setStrictMode(false);

// 发送请求
String url = "http://localhost:8080/api/metrical/check";
Result<MetricalCheckResponse> response = restTemplate.postForObject(url, request, Result.class);

System.out.println("格律是否正确: " + response.getData().isMetricalCorrect());
System.out.println("得分: " + response.getData().getScore());
```

### JavaScript (使用fetch)

```javascript
const response = await fetch('http://localhost:8080/api/metrical/check', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    content: '床前明月光，疑是地上霜。举头望明月，低头思故乡。',
    poemType: '五绝',
    strictMode: false
  })
});

const result = await response.json();
console.log('格律是否正确:', result.data.isMetricalCorrect);
console.log('得分:', result.data.score);
```

## 更新日志

### 2025-01-07
- ✅ 初始版本发布
- ✅ 支持五绝、七绝、五律、七律格律检查
- ✅ 平仄、押韵、对仗分析
- ✅ AI格律评分和改进建议
