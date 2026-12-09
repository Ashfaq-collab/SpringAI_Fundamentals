# Spring AI – Complete Learning Notes

## Project Information

| Detail | Value |
|---|---|
| Project Name | `spring-ai-learning` |
| Java | 17 |
| Spring Boot | 4.2.0 |
| Spring AI | 2.1.0 |
| Build Tool | Maven |
| Packaging | Jar |
| AI Provider | Google Gemini |
| IDE | IntelliJ IDEA |
| Backend | Spring Boot |
| Package | `com.example.spring_ai_learning` |

---

# Lesson 1 – Introduction to Spring AI

## 1. What is Spring AI?

Spring AI is a framework that helps Java developers integrate AI models into Spring Boot applications.

It provides a common programming interface for communicating with different AI providers.

For example:
- Google Gemini
- OpenAI
- Anthropic
- Ollama

Instead of manually writing HTTP requests for every AI provider, Spring AI provides reusable abstractions.

### Without Spring AI

We manually handle:
- HTTP requests
- API authentication
- Request JSON
- Response JSON
- Error handling
- Provider-specific API formats

### With Spring AI

We can communicate with an AI model using a simpler API:

```java
String response = chatClient.prompt()
        .user("Explain Java OOP")
        .call()
        .content();
```

## 2. Important Spring AI Concepts

| Concept | Purpose |
|---|---|
| ChatClient | High-level API for interacting with chat models |
| ChatModel | Interface for communicating with an AI chat model |
| ChatResponse | Represents the model's response |
| Prompt | Input instructions sent to an AI model |
| UserMessage | Message from the user |
| SystemMessage | Instructions defining the AI's behavior |
| EmbeddingModel | Converts text into numerical vectors |
| VectorStore | Stores and searches vector embeddings |
| Advisor | Adds reusable behavior to ChatClient calls |

## 3. Spring AI vs RestClient

| Spring RestClient | Spring AI |
|---|---|
| General HTTP client | AI integration framework |
| We construct provider-specific requests | Provides AI abstractions |
| We parse provider-specific responses | Provides convenient response handling |
| More manual implementation | Less provider-specific code |

**Important:** Spring AI uses HTTP communication internally. It does not eliminate HTTP; it simplifies AI integration.

---

# Lesson 2 – Creating the Spring Boot Project

We created a new project named:

```text
spring-ai-learning
```

### Project structure

```text
spring-ai-learning
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.example.spring_ai_learning
│   │   │       ├── config
│   │   │       ├── controller
│   │   │       ├── service
│   │   │       ├── prompt
│   │   │       ├── dto
│   │   │       └── SpringAiLearningApplication.java
│   │   │
│   │   └── resources
│   │       └── application.properties
│   │
│   └── test
│
└── pom.xml
```

### Why do we separate packages?

| Package | Responsibility |
|---|---|
| config | Application and Spring AI configuration |
| controller | Handles HTTP requests |
| service | Contains business logic |
| prompt | Contains reusable AI prompt templates |
| dto | Contains request and response data objects |

This structure follows separation of concerns.

---

# Lesson 3 – Adding Spring AI Dependencies

Spring AI dependencies are managed using the Spring AI BOM.

BOM stands for **Bill of Materials**.

It manages compatible versions of Spring AI dependencies.

### 1. Spring AI BOM

Add this to `pom.xml`:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 2. Google Gemini Starter

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai</artifactId>
</dependency>
```

### Why do we need the Gemini starter?

It provides the integration required for Spring AI to communicate with Google's Gemini models.

Without the appropriate provider integration, Spring AI cannot automatically configure the Gemini chat model.

After adding dependencies, reload Maven in IntelliJ IDEA.

---

# Lesson 4 – Spring AI Auto-Configuration

## 1. What is Auto-Configuration?

Spring Boot automatically configures application components based on:

- Dependencies available in the project.
- Configuration properties.
- Existing Spring beans.

For example, when we add the Google GenAI starter and configure the API key, Spring AI can automatically configure the required model components.

## 2. How does it work?

```text
Spring Boot Application
        |
        v
Spring AI Starter Dependency
        |
        v
Spring Boot Auto-Configuration
        |
        v
Google Gemini ChatModel Bean
        |
        v
ChatClient Builder
        |
        v
Our Application
```

We do not need to manually create every AI-related object.

**Important:** Auto-configuration creates suitable beans based on the dependencies and properties. We can customize or replace them when necessary.

---

# Lesson 5 – Configuring Google Gemini

We selected Google Gemini as our AI provider.

## 1. API Key

An API key is a credential used to authenticate our application with an AI provider.

Never expose an API key in:
- React frontend code.
- GitHub repositories.
- Public source code.
- Screenshots or public documentation.

## 2. application.properties

```properties
spring.ai.google.genai.api-key=${GOOGLE_API_KEY}

spring.ai.google.genai.chat.model=gemini-2.5-flash

spring.ai.google.genai.chat.temperature=0.7
```

### Explanation

| Property | Purpose |
|---|---|
| `api-key` | Gemini authentication key |
| `chat.model` | Selects the Gemini model |
| `temperature` | Controls response randomness |

## 3. Environment Variables

Instead of writing the API key directly in the properties file, we use:

```properties
${GOOGLE_API_KEY}
```

In IntelliJ IDEA:

1. Open Run Configuration.
2. Find Environment Variables.
3. Add:

```text
GOOGLE_API_KEY=your_actual_api_key
```

The actual key stays outside the source code.

**Remember:** Starting the application successfully does not necessarily prove that the Gemini API works. We must make an actual AI request to verify the connection.

---

# Lesson 6 – ChatModel vs ChatClient

## 1. ChatModel

`ChatModel` is an abstraction that represents an AI chat model.

It is responsible for communicating with the configured AI provider.

## 2. ChatClient

`ChatClient` is a higher-level API that makes it easier to send prompts and receive responses.

Example:

```java
String response = chatClient.prompt()
        .user("Explain Java Collections")
        .call()
        .content();
```

## 3. Configure ChatClient

Create:

`config/ChatClientConfig.java`

```java
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder) {

        return builder.build();
    }
}
```

Spring AI provides the builder through auto-configuration.

## 4. Create AIService

`service/AIService.java`

```java
@Service
public class AIService {

    private final ChatClient chatClient;

    public AIService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String askQuestion(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
```

### Understanding the code

| Method | Purpose |
|---|---|
| `prompt()` | Starts a prompt request |
| `user()` | Adds the user's message |
| `call()` | Executes the request synchronously |
| `content()` | Extracts the text response |

## 5. Create AIController

`controller/AIController.java`

```java
@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public String askQuestion(
            @RequestBody Map<String, String> request) {

        String question = request.get("question");

        return aiService.askQuestion(question);
    }
}
```

## 6. Test with Postman

Endpoint:

```http
POST http://localhost:8080/api/ai/ask
```

Request body:

```json
{
    "question": "Explain Java OOP"
}
```

Expected result: Gemini returns an explanation of Java OOP.

---

# Lesson 7 – Prompt Engineering

## 1. What is Prompt Engineering?

Prompt engineering is the process of designing instructions that help an AI model generate useful and relevant responses.

A prompt is the input we send to an AI model.

A good prompt should clearly explain:
- What the AI should do.
- What topic it should explain.
- What format it should follow.
- What restrictions it should respect.

## 2. System Message vs User Message

### System Message

Defines the AI's behavior and role.

Example:

```text
You are an experienced Java programming tutor.
Explain concepts using simple English.
Always include practical Java examples.
```

### User Message

Contains the actual user request.

Example:

```text
Explain Java inheritance.
```

### Difference

| System Message | User Message |
|---|---|
| Defines AI behavior | Contains user input |
| Provides general instructions | Provides a specific request |
| Controls response style | Specifies the topic or task |

## 3. Using System and User Messages in ChatClient

```java
public String askQuestion(String question) {

    return chatClient.prompt()
            .system("""
                You are an experienced Java tutor.
                Explain concepts in simple English.
                Include practical examples.
                """)
            .user(question)
            .call()
            .content();
}
```

### Why use both?

The system message defines how the AI should respond.

The user message defines what the AI should respond to.

For example:

```text
System: You are a Java tutor.

User: Explain polymorphism.
```

The AI understands both its role and the user's request.

---

# Lesson 8 – Prompt Templates

## 1. What is a Prompt Template?

A prompt template is a reusable prompt containing placeholders.

Instead of writing a new prompt every time, we create one template and insert dynamic values.

Example:

```text
Explain {concept} in {language}.
```

Here:
- `{concept}` is dynamic.
- `{language}` is dynamic.

## 2. Create JavaTutorPrompt

File:

`prompt/JavaTutorPrompt.java`

```java
@Component
public class JavaTutorPrompt {

    public PromptTemplate createTemplate() {

        String template = """
                You are an experienced programming tutor.

                Explain {concept} in {language}.

                Follow these rules:

                1. Use simple English.
                2. Explain step by step.
                3. Include a practical code example.
                4. Assume the learner is a beginner.
                """;

        return new PromptTemplate(template);
    }

    public String createPrompt(
            String language,
            String concept) {

        return createTemplate().render(Map.of(
                "language", language,
                "concept", concept
        ));
    }
}
```

## 3. Use the Template in AIService

```java
@Service
public class AIService {

    private final ChatClient chatClient;
    private final JavaTutorPrompt javaTutorPrompt;

    public AIService(
            ChatClient chatClient,
            JavaTutorPrompt javaTutorPrompt) {

        this.chatClient = chatClient;
        this.javaTutorPrompt = javaTutorPrompt;
    }

    public String explainConcept(
            String language,
            String concept) {

        String prompt = javaTutorPrompt.createPrompt(
                language,
                concept
        );

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
```

## 4. Example

Input:

```json
{
    "language": "Java",
    "concept": "Inheritance"
}
```

The template generates:

```text
You are an experienced programming tutor.

Explain Inheritance in Java.

Follow these rules:
1. Use simple English.
2. Explain step by step.
3. Include a practical code example.
4. Assume the learner is a beginner.
```

### Advantages of Prompt Templates

- Reusability.
- Maintainability.
- Dynamic values.
- Consistent AI responses.
- Easier prompt management.

---

# Lesson 9 – Chat Options and Model Parameters

Chat options control how an AI model generates its response.

## 1. Temperature

Temperature controls the randomness of the model's output.

| Temperature | Behavior |
|---|---|
| 0.0 | More predictable |
| 0.2 | Low randomness |
| 0.5 | Moderate randomness |
| 0.7 | More variation |
| 1.0 | Higher randomness |

For programming explanations, a lower temperature is often useful.

Example:

```properties
spring.ai.google.genai.chat.temperature=0.3
```

## 2. Maximum Output Tokens

Controls the maximum number of tokens generated in the response.

Example:

```properties
spring.ai.google.genai.chat.max-output-tokens=500
```

A token is a unit of text processed by the model. It is not exactly the same as a word or character.

## 3. Top-P

Top-P controls the range of token choices considered by the model through nucleus sampling.

Lower values generally make the selection more focused.

## 4. Top-K

Top-K limits token selection to the K most likely candidates.

For example, if K is 5, the model considers a smaller group of likely next tokens.

## 5. Request-Specific Options

We can also configure options for an individual request.

```java
return chatClient.prompt()
        .user("Explain Java inheritance")
        .options(ChatOptions.builder()
                .temperature(0.2)
                .maxTokens(300)
                .build())
        .call()
        .content();
```

### Global vs Request-Specific Options

| Global Configuration | Request-Specific Configuration |
|---|---|
| Configured in application.properties | Configured in a particular request |
| Used as the default | Can customize an individual request |
| Useful for general application behavior | Useful for different tasks |

**Important:** Model providers may support different parameters and ranges. Always check the selected model's supported options.

---

# Lesson 10 – Structured Output

## 1. What is Structured Output?

Normally, an AI model returns a text response.

Example:

```text
Inheritance is an OOP concept where one class
acquires properties and methods of another class.
```

But sometimes we need structured data instead of plain text.

For example:

```json
{
    "concept": "Inheritance",
    "definition": "A mechanism where one class inherits another class.",
    "keyPoints": [
        "Supports code reusability",
        "Uses extends keyword",
        "Supports method overriding"
    ],
    "javaExample": "class Dog extends Animal {}"
}
```

This is called structured output.

## 2. Create a DTO

File:

`dto/ConceptExplanation.java`

```java
public record ConceptExplanation(
        String concept,
        String definition,
        List<String> keyPoints,
        String javaExample
) {}
```

### Why use a Java Record?

A Java record is a concise way to create a data carrier class.

It automatically provides:
- Constructor.
- Accessor methods.
- `equals()`.
- `hashCode()`.
- `toString()`.

## 3. Convert AI Response into a Java Object

```java
public ConceptExplanation explainConceptStructured(
        String language,
        String concept) {

    return chatClient.prompt()
            .user("""
                Explain %s in %s.

                Include:
                - The concept name
                - A clear definition
                - Three important key points
                - A practical code example
                """.formatted(concept, language))
            .call()
            .entity(ConceptExplanation.class);
}
```

### Understanding `.entity()`

```java
.entity(ConceptExplanation.class)
```

Spring AI attempts to convert the AI response into the requested Java type.

Instead of manually extracting JSON fields, we receive a Java object.

## 4. Controller Endpoint

```java
@PostMapping("/explain/structured")
public ConceptExplanation explainStructured(
        @RequestBody Map<String, String> request) {

    return aiService.explainConceptStructured(
            request.get("language"),
            request.get("concept")
    );
}
```

### Postman Request

```http
POST http://localhost:8080/api/ai/explain/structured
```

```json
{
    "language": "Java",
    "concept": "Polymorphism"
}
```

### Advantages

- Easier frontend integration.
- Predictable response structure.
- Strongly typed Java objects.
- Less manual JSON processing.

**Important:** Structured output is not automatically guaranteed to be correct. Validate important fields and handle conversion failures.

---

# Lesson 11 – Streaming AI Responses

## 1. What is Streaming?

Normally, an AI model generates a complete response before returning it.

Example:

```text
User sends question
       |
       v
AI generates complete answer
       |
       v
Application receives complete answer
```

With streaming, the response is delivered in smaller pieces as they become available.

```text
User sends question
       |
       v
AI starts generating
       |
       v
First part arrives
       |
       v
Next part arrives
       |
       v
More parts arrive
```

This makes the application feel more responsive.

## 2. What is Flux?

`Flux` is a Project Reactor type that represents a stream of zero or more elements.

Example:

```java
Flux<String>
```

It represents multiple String values arriving over time.

## 3. Streaming in AIService

```java
public Flux<String> explainConceptStream(
        String language,
        String concept) {

    String prompt = javaTutorPrompt.createPrompt(
            language,
            concept
    );

    return chatClient.prompt()
            .user(prompt)
            .stream()
            .content();
}
```

### Important Methods

| Method | Purpose |
|---|---|
| `stream()` | Starts streaming response generation |
| `content()` | Emits response text chunks |
| `Flux<String>` | Represents the stream of text chunks |

## 4. Controller Endpoint

```java
@PostMapping(
        value = "/explain/stream",
        produces = MediaType.TEXT_EVENT_STREAM_VALUE
)
public Flux<String> explainStream(
        @RequestBody Map<String, String> request) {

    return aiService.explainConceptStream(
            request.get("language"),
            request.get("concept")
    );
}
```

## 5. Test Using curl

```bash
curl.exe -N -X POST http://localhost:8080/api/ai/explain/stream -H "Content-Type: application/json" -H "Accept: text/event-stream" -d "{\"language\":\"Java\",\"concept\":\"Polymorphism\"}"
```

### Why use `-N`?

It disables curl's output buffering so streamed data can appear as it arrives.

### Why use `TEXT_EVENT_STREAM_VALUE`?

It tells the client that the response is delivered as Server-Sent Events (SSE).

### Streaming vs Normal Response

| Normal Response | Streaming Response |
|---|---|
| Waits for complete response | Receives chunks over time |
| Returns complete content | Returns partial content continuously |
| Simpler implementation | More responsive user experience |
| Uses `.call()` | Uses `.stream()` |

---

# Lesson 12 – Conversation Memory

## 1. What is Conversation Memory?

Without conversation memory, each AI request is generally treated as an independent interaction.

Example:

```text
User: My name is Ashfaq.

AI: Nice to meet you.

User: What is my name?

AI: I don't know.
```

With conversation memory:

```text
User: My name is Ashfaq.

AI: Nice to meet you.

User: What is my name?

AI: Your name is Ashfaq.
```

Conversation memory allows the application to maintain context across multiple messages.

## 2. What is a Conversation ID?

A conversation ID identifies a particular conversation.

Example:

```text
conversation-101
```

Messages sent with the same conversation ID can share conversation history.

Different conversation IDs represent separate conversations.

```text
conversation-101
    |
    |-- Message 1
    |-- Message 2
    |-- Message 3

conversation-202
    |
    |-- Message 1
    |-- Message 2
```

## 3. Session API

In our Spring AI 2.1.0 learning project, we used the Session API.

Important concepts:

| Component | Purpose |
|---|---|
| SessionService | Manages session-related operations |
| SessionRepository | Stores session information |
| SessionAdvisors | Connects session context to ChatClient |
| InMemorySessionRepository | Stores sessions temporarily in memory |

## 4. In-Memory Session Configuration

The lesson introduced this dependency:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-session-advisor</artifactId>
</dependency>
```

Configuration:

```java
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder) {

        return builder.build();
    }

    @Bean
    public SessionService sessionService() {

        return DefaultSessionService.builder()
                .sessionRepository(
                        InMemorySessionRepository.builder().build()
                )
                .build();
    }

    @Bean
    public ChatClient memoryChatClient(
            ChatClient.Builder builder,
            SessionService sessionService) {

        return builder.defaultAdvisors(
                SessionAdvisors.builder(sessionService).build()
        ).build();
    }
}
```

## 5. Use Memory in AIService

```java
@Service
public class AIService {

    private final ChatClient chatClient;

    private final ChatClient memoryChatClient;

    public AIService(
            ChatClient chatClient,
            @Qualifier("memoryChatClient")
            ChatClient memoryChatClient) {

        this.chatClient = chatClient;
        this.memoryChatClient = memoryChatClient;
    }

    public String chat(
            String conversationId,
            String question) {

        return memoryChatClient.prompt()
                .user(question)
                .advisors(
                        SessionAdvisors.session(conversationId)
                )
                .call()
                .content();
    }
}
```

### Understanding the code

```java
.advisors(SessionAdvisors.session(conversationId))
```

This associates the request with the specified conversation session.

The same conversation ID allows the application to retrieve the appropriate conversation context.

## 6. Testing Conversation Memory

First request:

```json
{
    "conversationId": "conversation-101",
    "question": "My name is Ashfaq."
}
```

Second request:

```json
{
    "conversationId": "conversation-101",
    "question": "What is my name?"
}
```

Expected result:

```text
Your name is Ashfaq.
```

Now use another ID:

```json
{
    "conversationId": "conversation-202",
    "question": "What is my name?"
}
```

This is a separate conversation and should not inherit the first conversation's context.

### Limitation of In-Memory Storage

In-memory session storage is temporary.

If the application restarts, stored session information is lost.

This is why we moved to persistent storage.

---

# Lesson 13 – Persistent Conversation Memory with MySQL

## 1. Why Persistent Memory?

In-memory storage:

- Stores data in application memory.
- Is temporary.
- Loses data when the application restarts.

Persistent storage:

- Stores data in a database.
- Retains information after application restarts.
- Is more suitable for real applications.

We chose MySQL for persistent session storage.

## 2. Add Dependencies

### Spring AI JDBC Session Starter

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-session-jdbc</artifactId>
</dependency>
```

### MySQL Connector/J

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

The JDBC session starter provides Spring AI's JDBC-based session integration.

MySQL Connector/J allows Spring Boot to connect to MySQL.

Remove the previous direct `spring-ai-session-advisor` dependency when using the starter that supplies the session integration.

## 3. Create MySQL Database

Open MySQL Workbench or your MySQL client.

Execute:

```sql
CREATE DATABASE spring_ai_learning;
```

## 4. Configure application.properties

```properties
# Gemini Configuration
spring.ai.google.genai.api-key=${GOOGLE_API_KEY}
spring.ai.google.genai.chat.model=gemini-2.5-flash

# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/spring_ai_learning
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Spring AI Session Configuration
spring.ai.session.repository.jdbc.initialize-schema=always
spring.ai.session.time-to-live=60d
```

### Important properties

| Property | Purpose |
|---|---|
| `spring.datasource.url` | MySQL database connection URL |
| `spring.datasource.username` | Database username |
| `spring.datasource.password` | Database password |
| `spring.datasource.driver-class-name` | MySQL JDBC driver |
| `initialize-schema` | Initializes the session database schema |
| `time-to-live` | Configures session lifetime |

## 5. Environment Variables

Configure these in IntelliJ IDEA:

```text
GOOGLE_API_KEY=your_gemini_api_key
DB_PASSWORD=your_mysql_password
```

Never commit actual credentials to GitHub.

## 6. Update ChatClientConfig

With the JDBC starter, we rely on Spring Boot auto-configuration for the session service and JDBC repository.

The configuration becomes:

```java
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder) {

        return builder.build();
    }

    @Bean
    public ChatClient memoryChatClient(
            ChatClient.Builder builder,
            SessionService sessionService) {

        return builder.defaultAdvisors(
                SessionAdvisors.builder(sessionService).build()
        ).build();
    }
}
```

We no longer manually create an `InMemorySessionRepository`.

## 7. Database Tables

The JDBC session integration initializes its required database schema.

The tables covered in our lesson were:

```text
AI_SESSION
AI_SESSION_INDEX
AI_SESSION_EVENT
```

These tables support session data and its associated events.

## 8. Test Persistent Memory

First request:

```json
{
    "conversationId": "conversation-101",
    "question": "My name is Ashfaq."
}
```

Second request:

```json
{
    "conversationId": "conversation-101",
    "question": "What is my name?"
}
```

Expected result:

```text
Your name is Ashfaq.
```

Now restart the Spring Boot application.

Send another request using the same conversation ID:

```json
{
    "conversationId": "conversation-101",
    "question": "What is my name?"
}
```

The application should still be able to retrieve the stored conversation context.

### In-Memory vs JDBC Session Storage

| In-Memory | JDBC / MySQL |
|---|---|
| Temporary storage | Persistent storage |
| Data lost after restart | Data retained after restart |
| No database required | Requires database |
| Useful for learning/testing | Better suited for persistent applications |

**Production consideration:** A session ID should be associated with the authenticated user. Do not allow users to access another user's conversation simply by guessing or supplying a conversation ID.

---

# Important Spring AI Methods – Quick Reference

| Method | Purpose |
|---|---|
| `chatClient.prompt()` | Starts a prompt |
| `.system()` | Adds system instructions |
| `.user()` | Adds user input |
| `.options()` | Configures model options |
| `.call()` | Executes a synchronous request |
| `.content()` | Extracts text content |
| `.entity()` | Converts output into a Java object |
| `.stream()` | Starts streaming output |
| `.advisors()` | Adds advisor behavior to a request |

---

# Important Java and Spring Concepts We Used

| Concept | Why it matters |
|---|---|
| `@Configuration` | Declares configuration classes |
| `@Bean` | Registers objects in the Spring container |
| `@Service` | Marks business logic components |
| `@RestController` | Defines REST API controllers |
| `@RequestBody` | Reads the HTTP request body |
| `@PostMapping` | Maps POST requests |
| Constructor Injection | Injects dependencies |
| `@Qualifier` | Selects a specific bean |
| Java Records | Create concise DTOs |
| `Map.of()` | Creates an immutable map |
| `List.of()` | Creates an immutable list |
| `String.formatted()` | Inserts values into formatted strings |
| `Flux<T>` | Represents a reactive stream |
| `@Component` | Registers a Spring-managed component |

---

# Overall Project Architecture

```text
                CLIENT
                  |
                  v
            AIController
                  |
                  v
              AIService
                  |
                  v
              ChatClient
                  |
                  v
             ChatModel
                  |
                  v
            Google Gemini
                  |
                  v
             AI Response
                  |
                  v
             AIService
                  |
                  v
            AIController
                  |
                  v
                CLIENT
```

For conversation memory:

```text
             AIService
                 |
                 v
            ChatClient
                 |
                 v
          SessionAdvisor
                 |
                 v
           SessionService
                 |
                 v
        JDBC Session Repository
                 |
                 v
               MySQL
```

---

# Interview Questions and Answers

## 1. What is Spring AI?

Spring AI is a framework that simplifies integrating AI models into Spring applications through common abstractions and provider integrations.

## 2. What is ChatClient?

ChatClient is a high-level Spring AI API used to construct prompts, send requests to AI models, and process responses.

## 3. What is ChatModel?

ChatModel is the abstraction responsible for communicating with an AI chat model.

## 4. What is the difference between ChatClient and ChatModel?

ChatClient provides a convenient high-level API. ChatModel represents the underlying model interaction.

## 5. What is prompt engineering?

Prompt engineering is designing effective instructions to guide an AI model toward useful and relevant responses.

## 6. What is the difference between SystemMessage and UserMessage?

SystemMessage defines the AI's behavior and instructions. UserMessage contains the user's actual request.

## 7. What is PromptTemplate?

PromptTemplate is a reusable prompt containing placeholders that can be replaced with dynamic values.

## 8. What is temperature?

Temperature controls the randomness of AI-generated responses.

## 9. What is structured output?

Structured output converts AI responses into a defined structure, such as a Java DTO or record.

## 10. What is streaming?

Streaming delivers an AI response in smaller pieces as the model generates it.

## 11. What is Flux?

Flux is a Project Reactor type that represents a stream of zero or more elements.

## 12. What is conversation memory?

Conversation memory allows an AI application to retain and use previous conversation context.

## 13. Why do we need a conversation ID?

A conversation ID identifies a particular conversation and allows the application to retrieve the correct session context.

## 14. What is the difference between InMemory and JDBC session storage?

InMemory stores session information temporarily in application memory. JDBC stores it in a database for persistence.

## 15. Why should API keys be stored in environment variables?

Environment variables keep credentials outside the source code and reduce the risk of accidentally exposing them in a public repository.

---

# Final Learning Summary

By completing these lessons, we learned how to:

- Create a Spring Boot project for AI integration.
- Add Spring AI dependencies.
- Configure Google Gemini.
- Understand Spring AI auto-configuration.
- Use ChatModel and ChatClient.
- Create REST endpoints for AI requests.
- Design effective prompts.
- Create reusable prompt templates.
- Configure temperature and model options.
- Convert AI responses into Java objects.
- Stream AI responses using Flux.
- Maintain conversation context using sessions.
- Store conversation sessions persistently using MySQL.

## Topics to Learn Next

These are the next topics in our Spring AI learning journey:

1. **Embeddings** – Convert text into numerical vectors.
2. **Vector Databases and Vector Stores** – Store and search embeddings.
3. **Similarity Search** – Find semantically similar content.
4. **RAG (Retrieval-Augmented Generation)** – Let AI answer using our own documents and data.
5. **Tools and Function Calling** – Allow AI models to interact with application functionality.
6. **Production Integration** – Security, validation, exception handling, monitoring, and deployment.

---

**End of Spring AI Notes – Lessons 1 to 13**

Project: `spring-ai-learning`  
Stack: Java 17 + Spring Boot 4.2.0 + Spring AI 2.1.0 + Google Gemini + MySQL
