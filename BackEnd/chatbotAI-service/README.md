# chatbotAI-service

Simple Gemini chat service for VanThanhShop. It is registered in Eureka and accessed through the API Gateway. Chat requests go directly to Gemini; this service does not query MySQL or `product-service`.

## Configuration

Set these values in the repository root `.env` file:

```dotenv
GEMINI_API_KEY=your_google_ai_studio_key
GEMINI_MODEL=gemini-3.8-flash
```

Keep the API key on the backend. Do not put it in frontend files or commit it.

## API

`POST /api/chatbot/message` through the API Gateway:

```json
{
  "message": "Help me choose a phone for school",
  "history": []
}
```

The response contains `reply` and an empty `products` array for compatibility with the current frontend.

## Run with Docker Compose

From the repository root, rebuild and start the chatbot and gateway:

```powershell
docker compose up -d --build chatbotai-service api-gateway frontend
```

Open the customer frontend at `http://localhost:5174`.
