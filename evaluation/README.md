# Evaluation Dataset

This directory contains evaluation data captured from the `/eval-capture` endpoint for use with [Deepeval](https://docs.confident-ai.com/), a Python library for LLM evaluation.

## Dataset Format

The `eval_dataset.json` file uses newline-delimited JSON (NDJSON) format. Each line is a complete JSON object representing one evaluation record:

```json
{"question":"Who is the CEO?","answer":"Alice Smith is the CEO of TechCorp Solutions.","contexts":["Company Overview..."],"expected":"Alice Smith","timestamp":"2024-01-15T10:30:00Z"}
{"question":"What are the pricing tiers?","answer":"We offer three tiers: Starter, Professional, and Enterprise.","contexts":["Pricing and Plans..."],"expected":"Starter, Professional, and Enterprise","timestamp":"2024-01-15T10:35:00Z"}
```

### Record Fields

- `question`: The user's original question
- `answer`: The AI-generated answer from AWS Bedrock
- `contexts`: Array of retrieved context chunks from the handbook
- `expected`: The expected/ground-truth answer for evaluation
- `timestamp`: ISO 8601 timestamp when the record was captured

## Using with Deepeval

The full Deepeval integration script will be provided in the Medium article. Here's a preview of how it works:

### 1. Install Deepeval

```bash
pip install deepeval
```

### 2. Basic Evaluation Script (Preview)

```python
# deepeval_runner.py - Full version in the article
import json
from deepeval import evaluate
from deepeval.metrics import AnswerRelevancyMetric, FaithfulnessMetric, ContextualPrecisionMetric
from deepeval.test_case import LLMTestCase

# Load evaluation dataset
test_cases = []
with open('evaluation/eval_dataset.json', 'r') as f:
    for line in f:
        record = json.loads(line)
        test_cases.append(LLMTestCase(
            input=record['question'],
            actual_output=record['answer'],
            expected_output=record['expected'],
            retrieval_context=record['contexts']
        ))

# Define metrics
metrics = [
    AnswerRelevancyMetric(threshold=0.7),
    FaithfulnessMetric(threshold=0.8),
    ContextualPrecisionMetric(threshold=0.7)
]

# Run evaluation
results = evaluate(test_cases, metrics)
print(results)
```

### 3. Metrics Explained

- **Answer Relevancy**: Measures if the answer addresses the question
- **Faithfulness**: Detects hallucinations (answer must be grounded in context)
- **Contextual Precision**: Evaluates if retrieved contexts are relevant
- **Contextual Recall**: Checks if all necessary context was retrieved

## Workflow

1. Run your Java application: `make run` or `make up`
2. Test questions via `/ask` endpoint: `make ask`
3. Capture evaluation data via `/eval-capture`: `make capture`
4. Run Deepeval evaluation script (shown in article): `python deepeval_runner.py`
5. Iterate on prompt engineering, context retrieval, or model selection
6. Re-evaluate to measure improvements

## Example Curl Commands

**Capture evaluation data:**
```bash
curl -X POST http://localhost:8080/eval-capture \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Who is the CEO?",
    "answer": "Alice Smith is the CEO of TechCorp Solutions.",
    "contexts": ["Company Overview\nThe CEO is Alice Smith..."],
    "expected": "Alice Smith"
  }'
```

**Response:**
```json
{"ok":true,"count":1}
```

## Tips

- Capture diverse question types (factual, comparison, summary)
- Include both correct and incorrect answers for balanced evaluation
- Update `expected` answers based on your handbook content
- Run evaluations regularly as you tune your RAG system
- Use Deepeval's dashboard for trend analysis over time

## Resources

- [Deepeval Documentation](https://docs.confident-ai.com/)
- [Spring AI Bedrock Guide](https://docs.spring.io/spring-ai/reference/api/bedrock.html)
- Medium Article: _"Evaluating AWS Bedrock Responses with Deepeval"_ (link TBD)
