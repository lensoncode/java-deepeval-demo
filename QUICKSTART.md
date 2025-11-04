# Quick Start Guide

Get up and running with AWS Bedrock + Spring AI + Deepeval in under 5 minutes.

## Prerequisites Checklist

- [ ] Java 21 installed: `java -version`
- [ ] Maven 3.9+ installed: `mvn -version`
- [ ] AWS account with Bedrock access enabled
- [ ] AWS credentials configured
- [ ] curl and jq installed (for testing)

## Step 1: Configure AWS Credentials

Choose ONE method:

### Option A: Environment Variables (Quick)
```bash
export AWS_ACCESS_KEY_ID=your_access_key_here
export AWS_SECRET_ACCESS_KEY=your_secret_key_here
export AWS_REGION=eu-central-1
```

### Option B: AWS Profile (Recommended)
```bash
aws configure
# Enter your credentials when prompted
export AWS_PROFILE=default
export AWS_REGION=eu-central-1
```

### Verify Credentials
```bash
aws sts get-caller-identity
# Should return your AWS account info
```

## Step 2: Enable Bedrock Model Access

1. Go to [AWS Bedrock Console](https://console.aws.amazon.com/bedrock)
2. Navigate to "Model access" in the left sidebar
3. Click "Edit" and enable "Anthropic Claude 3.5 Sonnet"
4. Click "Save changes" (approval is usually instant)

## Step 3: Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

Wait for the log message:
```
Started App in X.XXX seconds
```

## Step 4: Test the API

Open a new terminal and run:

```bash
# Test the /ask endpoint
curl -s http://localhost:8080/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"Who is the CEO?"}' | jq

# Expected output:
# {
#   "answer": "Alice Smith is the CEO of TechCorp Solutions...",
#   "contexts": ["Company Overview..."]
# }
```

## Step 5: Capture Evaluation Data

```bash
# Capture an evaluation record
curl -s http://localhost:8080/eval-capture \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Who is the CEO?",
    "answer": "Alice Smith is the CEO of TechCorp Solutions.",
    "contexts": ["Company Overview\nThe CEO is Alice Smith..."],
    "expected": "Alice Smith"
  }' | jq

# Expected output:
# {
#   "ok": true,
#   "count": 1
# }

# Verify the data was captured
cat evaluation/eval_dataset.json
```

## Step 6: Try More Questions

```bash
# Ask about pricing
curl -s http://localhost:8080/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"What are the pricing tiers?"}' | jq

# Ask about support
curl -s http://localhost:8080/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"How do I contact support?"}' | jq

# Ask about security
curl -s http://localhost:8080/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"What security certifications do you have?"}' | jq
```

## Using the Makefile (Easier)

Instead of typing long curl commands, use the Makefile:

```bash
# Run the app
make run

# (In another terminal) Test endpoints
make ask              # Ask who the CEO is
make ask-pricing      # Ask about pricing
make ask-support      # Ask about support
make capture          # Capture evaluation data

# View the dataset
cat evaluation/eval_dataset.json | jq
```

## Docker Quick Start

If you prefer Docker:

```bash
# Build and start
make docker && make up

# Wait 30-40 seconds for startup, then test
make ask
make capture

# View logs
make logs

# Stop
make down
```

## Troubleshooting

### "No credentials found"
```bash
# Verify credentials
aws sts get-caller-identity

# If that fails, reconfigure:
aws configure
```

### "Access denied to model"
- Go to AWS Bedrock Console → Model access
- Enable "Anthropic Claude 3.5 Sonnet"
- Wait a few minutes and try again

### "Connection timeout"
- Check your AWS region: `echo $AWS_REGION`
- Verify Bedrock is available in your region
- Try a different region: `export AWS_REGION=us-east-1`

### Port 8080 already in use
```bash
# Find what's using port 8080
lsof -i :8080

# Kill it or change the port:
export SERVER_PORT=8081
mvn spring-boot:run
```

## Next Steps

1. **Explore the code**:
   - `src/main/java/com/example/deepevaldemo/web/AskController.java` - REST endpoints
   - `src/main/java/com/example/deepevaldemo/service/ChatService.java` - Chat logic
   - `src/main/java/com/example/deepevaldemo/rag/ContextRetriever.java` - Retrieval

2. **Customize the handbook**:
   - Edit `src/main/resources/handbook.txt`
   - Restart the app to load new content

3. **Try different models**:
   ```bash
   export BEDROCK_MODEL_ID=amazon.titan-text-express-v1
   mvn spring-boot:run
   ```

4. **Set up Deepeval** (Python):
   ```bash
   pip install deepeval
   # See evaluation/README.md for full script
   ```

5. **Read the full docs**:
   - [`README.md`](README.md) - Comprehensive documentation
   - [`evaluation/README.md`](evaluation/README.md) - Deepeval integration

## Environment Variables Reference

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `AWS_REGION` | Yes | `eu-central-1` | AWS region |
| `AWS_PROFILE` | No | `default` | AWS credentials profile |
| `AWS_ACCESS_KEY_ID` | No* | - | AWS access key |
| `AWS_SECRET_ACCESS_KEY` | No* | - | AWS secret key |
| `BEDROCK_MODEL_ID` | No | `anthropic.claude-3-5-sonnet-20240620-v1:0` | Model ID |

\* Required if not using AWS_PROFILE

## Success Checklist

- [ ] Application starts without errors
- [ ] `/ask` endpoint returns valid answers
- [ ] `/eval-capture` endpoint creates `evaluation/eval_dataset.json`
- [ ] Dataset file contains valid JSON records
- [ ] Answers are relevant to the handbook content

## Getting Help

- Check the [README.md](README.md) for detailed documentation
- Review [AWS Bedrock Docs](https://docs.aws.amazon.com/bedrock/)
- Read [Spring AI Reference](https://docs.spring.io/spring-ai/reference/)
- Open an issue on GitHub

---

Happy building! 🚀
