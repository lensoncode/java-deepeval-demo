# Deployment Checklist

Complete checklist for running the AWS Bedrock + Spring AI demo project.

## ✅ Pre-Deployment Checklist

### Environment Setup

- [ ] **Java 21 installed**
  ```bash
  java -version
  # Should show: openjdk version "21.x.x"
  ```

- [ ] **Maven 3.9+ installed**
  ```bash
  mvn -version
  # Should show: Apache Maven 3.9.x or higher
  ```

- [ ] **AWS CLI installed** (optional but recommended)
  ```bash
  aws --version
  # Should show: aws-cli/2.x.x
  ```

- [ ] **curl and jq installed** (for testing)
  ```bash
  curl --version
  jq --version
  ```

### AWS Configuration

- [ ] **AWS Account created** with active subscription

- [ ] **Bedrock access enabled** in your region
  - Go to [AWS Bedrock Console](https://console.aws.amazon.com/bedrock)
  - Navigate to "Model access"
  - Enable "Anthropic Claude 3.5 Sonnet"
  - Confirm access granted

- [ ] **IAM permissions configured**
  - User/Role has `bedrock:InvokeModel` permission
  - User/Role has `bedrock:InvokeModelWithResponseStream` permission

- [ ] **AWS credentials set** (choose ONE method):

  **Method A: Environment Variables**
  ```bash
  export AWS_ACCESS_KEY_ID=your_key_here
  export AWS_SECRET_ACCESS_KEY=your_secret_here
  export AWS_REGION=eu-central-1
  ```

  **Method B: AWS Profile**
  ```bash
  aws configure
  export AWS_PROFILE=default
  export AWS_REGION=eu-central-1
  ```

- [ ] **Verify credentials work**
  ```bash
  aws sts get-caller-identity
  # Should return your account details
  ```

## 🚀 Deployment Steps

### Local Deployment (Maven)

- [ ] **Clone/download project**
  ```bash
  cd /path/to/java-deepeval-demo
  ```

- [ ] **Set environment variables**
  ```bash
  export AWS_REGION=eu-central-1
  export AWS_PROFILE=default
  # Optional: export BEDROCK_MODEL_ID=anthropic.claude-3-5-sonnet-20240620-v1:0
  ```

- [ ] **Build the project**
  ```bash
  mvn clean install
  # Should complete with BUILD SUCCESS
  ```

- [ ] **Run the application**
  ```bash
  mvn spring-boot:run
  # Wait for: "Started App in X.XXX seconds"
  ```

- [ ] **Verify startup**
  - No error messages in logs
  - Application listening on port 8080
  - Logs show "Loaded X chunks from handbook"

### Docker Deployment

- [ ] **Docker installed**
  ```bash
  docker --version
  docker-compose --version
  ```

- [ ] **Build Docker image**
  ```bash
  make docker
  # OR: docker build -t bedrock-deepeval-demo:latest .
  ```

- [ ] **Set environment variables**
  - Edit `.env` file or export variables
  ```bash
  export AWS_REGION=eu-central-1
  export AWS_PROFILE=default
  ```

- [ ] **Start with docker-compose**
  ```bash
  make up
  # OR: docker-compose up -d
  ```

- [ ] **Check container health**
  ```bash
  docker ps
  # Status should be "healthy" after ~40 seconds
  ```

- [ ] **View logs**
  ```bash
  make logs
  # OR: docker-compose logs -f
  ```

## 🧪 Testing Checklist

### Basic Functionality Tests

- [ ] **Test /ask endpoint**
  ```bash
  curl -s http://localhost:8080/ask \
    -H "Content-Type: application/json" \
    -d '{"question":"Who is the CEO?"}' | jq

  # Expected: JSON response with "answer" and "contexts" fields
  ```

- [ ] **Verify answer quality**
  - Answer mentions "Alice Smith"
  - Answer is coherent and relevant
  - Contexts array contains handbook snippets

- [ ] **Test multiple questions**
  ```bash
  make ask-pricing    # Pricing question
  make ask-support    # Support question
  ```

- [ ] **Test /eval-capture endpoint**
  ```bash
  make capture
  # OR: curl -s http://localhost:8080/eval-capture ...

  # Expected: {"ok":true,"count":1}
  ```

- [ ] **Verify dataset creation**
  ```bash
  cat evaluation/eval_dataset.json | jq
  # Should show JSON records with all fields
  ```

### Error Handling Tests

- [ ] **Test with empty question**
  ```bash
  curl -s http://localhost:8080/ask \
    -H "Content-Type: application/json" \
    -d '{"question":""}' | jq

  # Expected: Validation error
  ```

- [ ] **Test with missing fields**
  ```bash
  curl -s http://localhost:8080/eval-capture \
    -H "Content-Type: application/json" \
    -d '{"question":"test"}' | jq

  # Expected: Validation error for missing fields
  ```

## 📊 Validation Checklist

### Application Health

- [ ] **Application starts without errors**
- [ ] **No exceptions in logs**
- [ ] **Handbook loaded successfully** (check logs for "Loaded X chunks")
- [ ] **Bedrock connection established**

### API Functionality

- [ ] **/ask endpoint returns valid responses**
- [ ] **Answers are relevant to handbook content**
- [ ] **Contexts are being retrieved**
- [ ] **/eval-capture creates dataset file**
- [ ] **Dataset contains valid NDJSON**

### Data Quality

- [ ] **Answers are grounded in contexts**
- [ ] **No hallucinations detected**
- [ ] **Response times acceptable** (< 5 seconds)
- [ ] **Evaluation data is complete** (all required fields)

## 🔍 Troubleshooting Checklist

If something doesn't work:

- [ ] **Check AWS credentials**
  ```bash
  aws sts get-caller-identity
  echo $AWS_REGION
  echo $AWS_PROFILE
  ```

- [ ] **Verify Bedrock model access**
  ```bash
  aws bedrock list-foundation-models --region eu-central-1 | grep claude
  ```

- [ ] **Check application logs**
  ```bash
  # Local: check terminal output
  # Docker: make logs
  ```

- [ ] **Verify port availability**
  ```bash
  lsof -i :8080
  # Should show java process or be empty
  ```

- [ ] **Test basic connectivity**
  ```bash
  curl http://localhost:8080/actuator/health
  ```

- [ ] **Check IAM permissions**
  - Verify user/role has bedrock:InvokeModel
  - Check CloudTrail for access denied errors

- [ ] **Verify region availability**
  - Claude 3.5 Sonnet available in: us-east-1, us-west-2, eu-central-1, ap-southeast-1, etc.
  - Try switching regions if needed

## 📝 Post-Deployment Checklist

- [ ] **Document AWS region used**
- [ ] **Note model ID configured**
- [ ] **Save example requests/responses**
- [ ] **Set up monitoring** (optional: CloudWatch, Spring Actuator)
- [ ] **Configure logging levels** (application.yml)
- [ ] **Plan evaluation schedule** (when to run Deepeval)

## 🎯 Success Criteria

Your deployment is successful when:

- ✅ Application starts without errors
- ✅ `/ask` endpoint returns relevant answers based on handbook
- ✅ `/eval-capture` creates valid NDJSON dataset
- ✅ No AWS credential errors in logs
- ✅ Response times are acceptable (< 5 seconds)
- ✅ Answers don't hallucinate (grounded in contexts)

## 📚 Next Steps After Deployment

1. [ ] **Customize handbook.txt** with your domain knowledge
2. [ ] **Test with domain-specific questions**
3. [ ] **Capture evaluation dataset** (5-10+ examples)
4. [ ] **Set up Deepeval** (see evaluation/README.md)
5. [ ] **Run evaluation metrics**
6. [ ] **Iterate on prompts and retrieval**
7. [ ] **Monitor costs** in AWS Cost Explorer

## 🆘 Getting Help

- **AWS Issues**: Check [AWS Bedrock Documentation](https://docs.aws.amazon.com/bedrock/)
- **Spring AI Issues**: Check [Spring AI Reference](https://docs.spring.io/spring-ai/reference/)
- **Application Issues**: Review README.md and logs
- **Deepeval Issues**: Check [Deepeval Docs](https://docs.confident-ai.com/)

---

Last updated: 2024
