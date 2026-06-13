---
title: Hướng Dẫn Sử Dụng Hệ Thống Knowledge Search (Vietnamese)
category: reference
project: ai-agent
service: Knowledge Search
tags: [usage, guide, vietnamese, mcp, lancedb, tutorial]
last_updated: 2026-06-13
source: system-wide
---

# Hướng Dẫn Sử Dụng Hệ Thống Knowledge Search

## Tình Trạng Hiện Tại

✅ **Hoàn Thành**:
- ✅ LanceDB đã indexed: **7,640 chunks** từ knowledge base
- ✅ MCP Server: Đã cấu hình xong
- ✅ 5 Tools: Sẵn sàng sử dụng
- ✅ Documentation: Đã tổ chức trong `.kiro/knowledge/`

⚠️ **Cần Làm**: Restart Kiro để kết nối MCP server

---

## 3 Cách Sử Dụng

### Cách 1: Qua Agent (Khuyến nghị - Dễ nhất) 🤖

**Bước 1**: Restart Kiro (đóng và mở lại)

**Bước 2**: Chat với Agent bằng tiếng Việt hoặc tiếng Anh:

```
Tìm kiếm trong knowledge base về payment processing
```

```
Search the knowledge base for order placement flow
```

```
Cho tôi thông tin về inventory management
```

```
Show me knowledge base statistics
```

Agent sẽ tự động:
1. Nhận diện câu hỏi
2. Gọi tool phù hợp
3. Trả về kết quả

### Cách 2: Qua Python Scripts 🐍

```bash
# Tìm kiếm cơ bản
python scripts\agent_search.py "payment processing"

# Tìm kiếm với filter theo service
python scripts\agent_search.py "order flow" --service architecture

# Giới hạn số kết quả
python scripts\agent_search.py "lancedb" --limit 3

# Tìm kiếm chi tiết hơn
python scripts\search.py "inventory management"

# Xem thống kê
python scripts\status.py
```

### Cách 3: Import Python Module 📦

```python
# Trong code Python của bạn
import sys
sys.path.append('F:/PROJECT/ai-agent/scripts')
from agent_search import search, get_context, search_multiple

# Tìm kiếm
results = search("payment processing", limit=5)
for r in results:
    print(f"{r['file_name']}: {r['similarity']}")

# Lấy context cho LLM
context = get_context("order placement", max_tokens=2000)
print(context)

# Tìm nhiều chủ đề
results = search_multiple(
    queries=["payment", "orders", "inventory"],
    limit_per_query=3
)
```

---

## 5 Tools Có Sẵn

| Tool | Mục Đích | Cách Dùng với Agent |
|------|----------|---------------------|
| **search_knowledge** | Tìm kiếm semantic | "Search KB for payment" |
| **get_context** | Lấy context cho LLM | "Get context about orders" |
| **search_multiple** | Tìm nhiều chủ đề | "Search payment, orders, inventory" |
| **list_services** | Liệt kê services | "What services are documented?" |
| **get_stats** | Xem thống kê | "Show KB stats" |

---

## Các Câu Prompt Mẫu

### Tìm Kiếm Cơ Bản
```
Tìm kiếm trong knowledge base về "payment processing"
```

```
Search the knowledge base for "order placement flow"
```

### Tìm Kiếm Có Filter
```
Search for "inventory" in architecture service
```

```
Tìm kiếm "lancedb" trong implementation service
```

### Lấy Context
```
Get me context about "payment processing" with max 2000 tokens
```

```
Cho tôi context về "order flow" tối đa 1500 tokens
```

### Tìm Nhiều Chủ Đề
```
Search for information about payment, orders, and inventory
```

```
Tìm kiếm về payment processing, order placement, inventory management
```

### Thống Kê
```
Show me knowledge base statistics
```

```
Cho tôi xem thống kê về knowledge base
```

```
What services are available in the knowledge base?
```

---

## Bảo Trì & Cập Nhật

### Khi Thêm Tài Liệu Mới

**Quan trọng**: Mỗi khi thêm file `.md` mới vào `.kiro/knowledge/`, phải rebuild index!

#### Cách 1: Quick Update (Khuyến nghị)
```bash
.kiro\knowledge\scripts\update_docs.bat
```

#### Cách 2: Manual Rebuild
```bash
python scripts\rebuild.py
```

### Kiểm Tra Trạng Thái
```bash
# Xem số chunks đã index
python scripts\status.py

# Test search để verify
python scripts\search.py "test query"
```

### Các Lệnh Hữu Ích
```bash
# Rebuild từ đầu (clean rebuild)
python scripts\rebuild.py

# Test search
python scripts\search.py "your query"

# Xem thống kê chi tiết
python scripts\status.py

# Test tất cả các query
python scripts\test_search.py

# Test agent API
python scripts\agent_search.py "test query"
```

---

## Cấu Hình MCP Server

**File cấu hình**: `C:\Users\vutam\.kiro\settings\mcp.json`

```json
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": [
        "F:/PROJECT/ai-agent/mcp_server/knowledge_search_server.py"
      ],
      "disabled": false,
      "autoApprove": [
        "search_knowledge",
        "get_context",
        "search_multiple",
        "list_services",
        "get_stats"
      ]
    }
  }
}
```

**Note**: Các tools đã được auto-approve (không cần xác nhận) vì chúng chỉ đọc dữ liệu.

---

## Kiến Trúc Hệ Thống

```
┌─────────────────┐
│  Bạn (Chat)     │ Hỏi câu hỏi
└────────┬────────┘
         │
┌────────▼────────┐
│  Kiro Agent     │ Quyết định dùng tool nào
└────────┬────────┘
         │ MCP Protocol
┌────────▼─────────────┐
│ knowledge-search     │ 5 tools
│    MCP Server        │
└────────┬─────────────┘
         │ Python API
┌────────▼─────────────┐
│ agent_search.py      │ Search logic
└────────┬─────────────┘
         │
┌────────▼─────────────┐
│ LanceDB              │ 7,640 chunks
│ Vector Database      │
└──────────────────────┘
```

---

## Troubleshooting

### Server Không Hiện?

1. **Kiểm tra config**:
   ```bash
   type C:\Users\vutam\.kiro\settings\mcp.json
   ```

2. **Restart Kiro** (không phải chỉ reconnect)

3. **Xem logs**: View → Output → MCP

### Tools Không Hoạt Động?

1. **Check database**:
   ```bash
   python scripts\status.py
   ```

2. **Nếu chưa có data**:
   ```bash
   python scripts\rebuild.py
   ```

### Import Errors?

```bash
# Cài đặt lại dependencies
pip install -r scripts\requirements.txt
pip install -r mcp_server\requirements.txt
```

---

## Cấu Trúc Documentation

Tất cả tài liệu được tổ chức trong `.kiro/knowledge/`:

```
.kiro/knowledge/
├── architecture/        ← System flows, diagrams
├── implementation/      ← Code details, patterns
├── troubleshooting/     ← Known issues, solutions
├── decisions/           ← Architecture decisions
├── references/          ← API docs, guides
├── playbooks/           ← How-to guides
├── systems/             ← System overviews
├── projects/            ← Project info
└── scripts/             ← Automation scripts
```

### Metadata Required

Mỗi file `.md` cần có frontmatter:

```yaml
---
title: Payment Processing Flow
category: architecture
project: ai-agent
service: payment
tags: [payment, spring-boot, api]
last_updated: 2026-06-13
source: docs/payment.md
---
```

---

## Next Steps

### Để Bắt Đầu Ngay:

1. ✅ **Setup hoàn tất** - Đã xong!
2. ⏭️ **Restart Kiro** - Làm ngay bây giờ
3. ⏭️ **Verify kết nối** - Check MCP panel
4. ⏭️ **Test tools** - Thử prompt mẫu
5. 🎯 **Sử dụng** - Agent có thể search KB!

### Câu Hỏi Test Đầu Tiên:

```
Search the knowledge base for payment processing
```

hoặc

```
Tìm kiếm trong knowledge base về payment processing
```

---

## Tài Liệu Liên Quan

- [MCP Quick Start](mcp-quick-start.md) - Quick start guide
- [MCP Setup Guide](mcp-setup-guide.md) - Chi tiết setup
- [MCP Knowledge Search](mcp-knowledge-search.md) - Technical docs
- [LanceDB Agent API](lancedb-agent-api.md) - Python API reference
- [LanceDB Usage Guide](lancedb-usage-guide.md) - Usage examples
- [Knowledge Base Maintenance](../playbooks/knowledge-base-maintenance.md) - Maintenance guide
- [Scripts Documentation](../scripts/README.md) - Automation scripts

---

## Ví Dụ Thực Tế

### Workflow Điển Hình

**Bạn**: "Tôi muốn hiểu payment processing flow hoạt động thế nào"

**Agent**:
1. Tự động gọi `search_knowledge("payment processing flow")`
2. Nhận 5 kết quả phù hợp nhất từ LanceDB
3. Trình bày kết quả với similarity scores
4. Tóm tắt thông tin

**Bạn**: "Cho tôi thêm context chi tiết về order placement"

**Agent**:
1. Gọi `get_context("order placement", max_tokens=2000)`
2. Lấy context đã format sẵn
3. Sử dụng context để trả lời chi tiết

---

## Ready to Go!

**Làm ngay:**
1. Restart Kiro
2. Thử prompt: `"Search the knowledge base for payment processing"`
3. Enjoy! 🎉

**Có thắc mắc?** Xem documentation trong `.kiro/knowledge/references/`
