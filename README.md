# AI-Enhanced Food Ordering Platform 🍜

A production-grade food ordering backend system built with Spring Boot, featuring an AI-powered dish recommendation engine using RAG (Retrieval-Augmented Generation) architecture.

## ✨ Features

### 🤖 AI-Powered Recommendation (RAG)
- Multi-field MySQL retrieval (name, description, tags) to fetch relevant dishes
- Structured context injection into prompts to ground LLM responses in real data
- DeepSeek LLM integration for natural language recommendations
- Supports one-click model switching (DeepSeek / Tongyi Qianwen / any OpenAI-compatible API)
- ~400-500 tokens per query, hallucination effectively mitigated

### ⚡ Async Order Processing
- Redis List as a message queue to decouple order submission from database writes
- `@Scheduled` consumer processes orders every 100ms
- Load tested: **5,256 QPS** at 100 concurrent users, **19ms** avg response, **zero failures**

### 🚀 Performance & Caching
- Redis caching with TTL + change-triggered invalidation
- High-frequency interface response time reduced by ~**80%**

### 🔐 Authentication & Security
- BCrypt password hashing (replaces MD5) to mitigate credential stuffing
- JWT stateless authentication with auto token renewal (renews when < 30 min remaining)

### 🔍 Search
- Elasticsearch full-text search across **1,000+** items
- Multi-field weighted scoring, fuzzy matching, filtering, and pagination

### 📦 API
- **35+** RESTful APIs covering authentication, ordering, product search, cart, and order management

---

## 🛠 Tech Stack

| Category | Technology |
|---|---|
| Backend | Spring Boot, MyBatis-Plus |
| Database | MySQL, Redis, Elasticsearch |
| AI / LLM | DeepSeek LLM, RAG, Prompt Engineering |
| Auth | JWT, BCrypt |
| DevOps | Docker, Docker Compose |

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- MySQL 8.0+
- Redis 6.0+
- Elasticsearch 7.x (optional, for search)
- DeepSeek API Key

### Configuration

Edit `src/main/resources/application.yml`:

```yaml