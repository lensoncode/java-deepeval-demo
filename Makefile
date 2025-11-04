.PHONY: help run clean test docker up down logs ask capture

# Default target
help:
	@echo "Available targets:"
	@echo "  make run         - Run the application locally with Maven"
	@echo "  make clean       - Clean Maven build artifacts"
	@echo "  make test        - Run tests"
	@echo "  make docker      - Build Docker image"
	@echo "  make up          - Start application with docker-compose"
	@echo "  make down        - Stop docker-compose services"
	@echo "  make logs        - View docker-compose logs"
	@echo "  make ask         - Send a sample question to /ask endpoint"
	@echo "  make capture     - Send sample evaluation data to /eval-capture"

# Run application locally
run:
	mvn spring-boot:run

# Clean build artifacts
clean:
	mvn clean

# Run tests
test:
	mvn test

# Build Docker image
docker:
	docker build -t bedrock-deepeval-demo:latest .

# Start with docker-compose
up:
	docker-compose up -d
	@echo "Application starting... Check logs with 'make logs'"
	@echo "Wait 30-40 seconds for startup, then try 'make ask'"

# Stop docker-compose
down:
	docker-compose down

# View logs
logs:
	docker-compose logs -f bedrock-demo

# Sample curl to /ask endpoint
ask:
	@echo "Sending question: 'Who is the CEO?'"
	@curl -s http://localhost:8080/ask \
		-H "Content-Type: application/json" \
		-d '{"question":"Who is the CEO?"}' | jq
	@echo ""

# Sample curl to /eval-capture endpoint
capture:
	@echo "Capturing evaluation data..."
	@curl -s http://localhost:8080/eval-capture \
		-H "Content-Type: application/json" \
		-d '{"question":"Who is the CEO?","answer":"Alice Smith is the CEO of TechCorp Solutions.","contexts":["Company Overview\nOur company, TechCorp Solutions, was founded in 2015 and specializes in cloud-native enterprise software.\nThe CEO is Alice Smith, who joined the company in 2018."],"expected":"Alice Smith"}' | jq
	@echo ""
	@echo "Check evaluation/eval_dataset.json for captured data"

# Additional sample questions
ask-pricing:
	@echo "Sending question: 'What are the pricing tiers?'"
	@curl -s http://localhost:8080/ask \
		-H "Content-Type: application/json" \
		-d '{"question":"What are the pricing tiers?"}' | jq
	@echo ""

ask-support:
	@echo "Sending question: 'How do I contact support?'"
	@curl -s http://localhost:8080/ask \
		-H "Content-Type: application/json" \
		-d '{"question":"How do I contact support?"}' | jq
	@echo ""
