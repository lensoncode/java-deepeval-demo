# AWS Credentials Configuration Guide

This guide explains all the ways you can configure AWS credentials for the Bedrock demo application.

## Method 1: Application.yml (Recommended for Development)

You can set AWS credentials directly in `src/main/resources/application.yml`:

```yaml
spring:
  ai:
    bedrock:
      aws:
        region: eu-central-1
        access-key: AKIAIOSFODNN7EXAMPLE
        secret-key: wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY
```

**Pros:**
- Simple and explicit
- Good for local development
- Easy to override per environment

**Cons:**
- Credentials in plain text (never commit to git!)
- Less secure than other methods

**Security Note:** Add `application-*.yml` to `.gitignore` if using this method, or use environment variable placeholders:

```yaml
spring:
  ai:
    bedrock:
      aws:
        region: ${AWS_REGION:eu-central-1}
        access-key: ${AWS_ACCESS_KEY_ID:}
        secret-key: ${AWS_SECRET_ACCESS_KEY:}
```

## Method 2: Environment Variables (Recommended for Production)

Set environment variables before running the application:

```bash
export AWS_REGION=eu-central-1
export AWS_ACCESS_KEY_ID=AKIAIOSFODNN7EXAMPLE
export AWS_SECRET_ACCESS_KEY=wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY

mvn spring-boot:run
```

**Pros:**
- No credentials in config files
- Standard AWS approach
- Works with all AWS SDKs

**Cons:**
- Need to set in every session
- Can be forgotten

## Method 3: AWS Profile (Recommended for Local Development)

Configure AWS CLI and use profiles:

```bash
# Configure default profile
aws configure

# Or use a named profile
aws configure --profile bedrock-demo

# Set the profile to use
export AWS_PROFILE=bedrock-demo
export AWS_REGION=eu-central-1

mvn spring-boot:run
```

**Pros:**
- No credentials in code
- Managed by AWS CLI
- Supports multiple profiles
- Most secure for local development

**Cons:**
- Requires AWS CLI setup
- Profile must exist on the machine

## Method 4: IAM Role (Recommended for AWS Deployments)

When running on AWS (EC2, ECS, Lambda), use IAM roles:

1. Create an IAM role with Bedrock permissions
2. Attach role to your EC2 instance / ECS task / Lambda function
3. No configuration needed - the SDK auto-discovers credentials

```yaml
# application.yml - only region needed
spring:
  ai:
    bedrock:
      aws:
        region: eu-central-1
```

**Pros:**
- Most secure method
- No credentials to manage
- Automatic rotation
- AWS best practice

**Cons:**
- Only works on AWS infrastructure
- Requires IAM setup

## Method 5: Docker with Mounted Credentials

When using Docker, mount your AWS credentials:

```yaml
# docker-compose.yml
services:
  bedrock-demo:
    volumes:
      - ~/.aws:/root/.aws:ro  # Mount AWS config read-only
    environment:
      AWS_PROFILE: default
      AWS_REGION: eu-central-1
```

**Pros:**
- Uses local AWS CLI config
- No credentials in container

**Cons:**
- Requires local AWS config
- Profile must exist

## Credential Resolution Order

The application checks for credentials in this order:

1. **application.yml** - Explicit `access-key` and `secret-key` if set
2. **Environment Variables** - `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`
3. **Java System Properties** - `aws.accessKeyId` and `aws.secretAccessKey`
4. **AWS Credentials File** - `~/.aws/credentials` (uses `AWS_PROFILE` or `default`)
5. **IAM Role** - Instance metadata service (EC2, ECS, Lambda)

The first source that provides valid credentials is used.

## Configuration Examples

### Example 1: Local Development with AWS Profile

```bash
# Setup (one time)
aws configure
# Enter your credentials when prompted

# Run application
export AWS_REGION=eu-central-1
mvn spring-boot:run
```

### Example 2: Docker with Environment Variables

```bash
# Run with explicit credentials
docker run \
  -e AWS_REGION=eu-central-1 \
  -e AWS_ACCESS_KEY_ID=AKIA... \
  -e AWS_SECRET_ACCESS_KEY=wJal... \
  -p 8080:8080 \
  bedrock-deepeval-demo:latest
```

### Example 3: Multiple Environments

```yaml
# application-dev.yml (local development)
spring:
  ai:
    bedrock:
      aws:
        region: eu-central-1
        # Uses default credentials provider (AWS CLI profile)

# application-prod.yml (production on AWS)
spring:
  ai:
    bedrock:
      aws:
        region: eu-west-1
        # Uses IAM role credentials (no keys needed)
```

Run with profile:
```bash
# Development
mvn spring-boot:run -Dspring.profiles.active=dev

# Production (on EC2 with IAM role)
java -jar app.jar --spring.profiles.active=prod
```

## Testing Your Credentials

Verify your credentials are working:

```bash
# Using AWS CLI
aws sts get-caller-identity --region eu-central-1

# Should return:
# {
#   "UserId": "AIDAI...",
#   "Account": "123456789012",
#   "Arn": "arn:aws:iam::123456789012:user/yourname"
# }
```

## Troubleshooting

### "Unable to load credentials"

Check in this order:

1. **Verify credentials are set**:
   ```bash
   echo $AWS_ACCESS_KEY_ID
   echo $AWS_REGION
   ```

2. **Check AWS config file**:
   ```bash
   cat ~/.aws/credentials
   cat ~/.aws/config
   ```

3. **Test with AWS CLI**:
   ```bash
   aws sts get-caller-identity
   ```

4. **Check application logs** for which method is being used:
   ```
   INFO BedrockConfig - Using AWS Default Credentials Provider Chain
   ```

### "Access Denied" Errors

Your credentials work, but lack permissions:

1. **Check IAM permissions**:
   ```bash
   aws iam get-user
   aws iam list-attached-user-policies --user-name YOUR_USERNAME
   ```

2. **Verify Bedrock access**:
   ```bash
   aws bedrock list-foundation-models --region eu-central-1
   ```

3. **Required permissions**:
   ```json
   {
     "Version": "2012-10-17",
     "Statement": [
       {
         "Effect": "Allow",
         "Action": [
           "bedrock:InvokeModel",
           "bedrock:InvokeModelWithResponseStream"
         ],
         "Resource": "*"
       }
     ]
   }
   ```

### "Model not found"

1. **Check model access in AWS Console**:
   - Go to AWS Bedrock → Model access
   - Ensure "Anthropic Claude 3.5 Sonnet" is enabled

2. **Verify region**:
   - Claude 3.5 Sonnet is not available in all regions
   - Try: us-east-1, us-west-2, eu-central-1, ap-southeast-1

3. **Check model ID format**:
   ```yaml
   model: anthropic.claude-3-5-sonnet-20240620-v1:0
   ```

## Security Best Practices

1. **Never commit credentials to git**
   - Add `application-*.yml` to `.gitignore`
   - Use environment variables or AWS profiles

2. **Use IAM roles when possible**
   - Preferred method for production
   - No credentials to rotate or leak

3. **Rotate credentials regularly**
   ```bash
   aws iam create-access-key --user-name YOUR_USERNAME
   aws iam delete-access-key --access-key-id OLD_KEY --user-name YOUR_USERNAME
   ```

4. **Use least privilege**
   - Only grant `bedrock:InvokeModel` permission
   - Restrict to specific model ARNs if possible

5. **Enable MFA for IAM users**
   ```bash
   aws iam enable-mfa-device --user-name YOUR_USERNAME --serial-number DEVICE_ARN
   ```

## Resources

- [AWS Credentials Best Practices](https://docs.aws.amazon.com/general/latest/gr/aws-access-keys-best-practices.html)
- [AWS SDK Credential Provider Chain](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/credentials.html)
- [AWS Bedrock IAM Permissions](https://docs.aws.amazon.com/bedrock/latest/userguide/security-iam.html)

---

**Quick Reference:**

| Method | Security | Ease | Best For |
|--------|----------|------|----------|
| application.yml | ⭐ | ⭐⭐⭐⭐⭐ | Quick testing (local only) |
| Environment Variables | ⭐⭐⭐ | ⭐⭐⭐⭐ | CI/CD, containers |
| AWS Profile | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | Local development |
| IAM Role | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | Production (AWS) |
