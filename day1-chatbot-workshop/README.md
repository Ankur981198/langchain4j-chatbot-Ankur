# Day 1 Chatbot Workshop - LangChain4j Chatbot

## Implementation Details

Framework: Spring Boot 3.5.0 with Java 17.

AI model provider: Google Gemini through LangChain4j.

High-level flow:

1. User opens the web chat at `http://localhost:8080` or sends `POST /api/chat`.
2. `ChatController` receives the request.
3. `ChatApplicationService` validates input, applies temperature and max token settings, and calls the AI service.
4. `ChatAssistant` is a LangChain4j `@AiService` with system prompt instructions and chat memory.
5. LangChain4j sends the request to the configured Gemini model.
6. If the model needs product or calculation data, it automatically calls `@Tool` methods in `WorkshopTools`.
7. The API returns the AI answer, model settings used, tool calls recorded, and fallback status.

## Features

AI Service Layer:

`ChatAssistant` is annotated with `@AiService`. It behaves like a normal Java service interface, while LangChain4j creates the implementation that talks to the AI model.

Prompt Strategy:

The `@SystemMessage` prompt tells the chatbot to be concise, ask clarifying questions, use simple examples, use tools for product/calculation questions, and avoid inventing data.

Tool / Function Usage:

`WorkshopTools` contains `@Tool` methods:

- `getProductDetails` fetches SKU price, stock, and warranty.
- `calculateOrderTotal` calculates subtotal, discount, tax, and final total.

Model Parameter Configuration:

The request supports:

- `temperature`: controls predictable vs creative responses.
- `maxTokens`: controls maximum response length.

The app has defaults in `src/main/resources/application.yml`, and each request can override them.

## Setup

Prerequisites:

- Java 17
- Maven 3.9+
- Gemini API key from Google AI Studio

Run locally:

```bash
export GEMINI_API_KEY="your-gemini-api-key"
cd day1-chatbot-workshop
mvn spring-boot:run
```

Run with Docker:

```bash
cd day1-chatbot-workshop
docker build -t langchain4j-chatbot .
docker run --rm -p 8080:8080 -e GEMINI_API_KEY="your-gemini-api-key" langchain4j-chatbot
```

Health check:

```bash
curl http://localhost:8080/api/health
```

Open the chatbot UI:

```text
http://localhost:8080
```

## Sample Requests

Multi-turn conversation:

```bash
curl -s http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"conversationId":"demo","message":"Hi, my name is Ankur. What can you help me with?","temperature":0.2,"maxTokens":250}'

curl -s http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"conversationId":"demo","message":"What is my name?","temperature":0.2,"maxTokens":250}'
```

Tool/function execution:

```bash
curl -s http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"conversationId":"tools","message":"What is the price and stock for SKU BOT-500? Then calculate the total for 2 units with 10% discount and 18% tax.","temperature":0.2,"maxTokens":500}'
```

Model setting comparison:

```bash
curl -s http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"conversationId":"settings","message":"Give me 3 tagline ideas for an AI chatbot.","temperature":0.1,"maxTokens":120}'

curl -s http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"conversationId":"settings","message":"Give me 3 tagline ideas for an AI chatbot.","temperature":1.2,"maxTokens":120}'
```

Invalid input:

```bash
curl -i http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"   "}'
```

Simulated AI failure:

```bash
curl -s http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"conversationId":"failure-demo","message":"Explain agentic AI in one paragraph.","simulateFailure":true}'
```

## Visual Proof

After running the app, capture these screenshots from `http://localhost:8080` and save them in `docs/screenshots`:

1. Chatbot Conversation

![Chatbot Conversation](docs/screenshots/Screenshot%202026-06-03%20112320.png)

2. Tool / Function Execution

![Tool Function Execution](docs/screenshots/Screenshot%202026-06-03%20112437.png)

3. Error Handling / Fallback

![Error Handling Fallback](docs/screenshots/Screenshot%202026-06-03%20112533.png)