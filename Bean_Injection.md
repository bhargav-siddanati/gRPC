# Creating Multiple Beans of the Same Class in Spring

Yes, it is absolutely possible and common to create multiple beans of the same class in Spring. This is essential for scenarios where you need different instances or configurations of the same type.

## Why Multiple Beans?

Spring allows multiple beans of the same class because:
- **Different Configurations**: Same class, different settings (e.g., database connections with different URLs)
- **Service Variants**: Primary and backup implementations
- **Scope Management**: Different lifecycle requirements
- **Testing**: Mock vs real implementations

## Methods to Create Multiple Beans

### 1. Using @Bean with Different Names (Java Config)

```java
@Configuration
public class GrpcClientConfig {

    @Bean
    public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub primaryStub(
            @Qualifier("primaryChannel") ManagedChannel channel) {
        return StockTreadingServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub backupStub(
            @Qualifier("backupChannel") ManagedChannel channel) {
        return StockTreadingServiceGrpc.newBlockingStub(channel);
    }
}
```

### 2. Using @Component with @Qualifier

```java
@Component
@Qualifier("primaryService")
public class StockClientService {
    // Primary implementation
}

@Component
@Qualifier("backupService")
public class StockClientService {
    // Backup implementation
}
```

### 3. Using @Bean with @Qualifier

```java
@Configuration
public class ServiceConfig {

    @Bean
    @Qualifier("blockingClient")
    public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub blockingStub(Channel channel) {
        return StockTreadingServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    @Qualifier("asyncClient")
    public StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub(Channel channel) {
        return StockTreadingServiceGrpc.newStub(channel);
    }
}
```

## Injecting Multiple Beans

### Using @Qualifier

```java
@Service
public class StockClientService {

    private final StockTreadingServiceGrpc.StockTreadingServiceBlockingStub primaryStub;
    private final StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub;

    @Autowired
    public StockClientService(
        @Qualifier("blockingClient") StockTreadingServiceGrpc.StockTreadingServiceBlockingStub primaryStub,
        @Qualifier("asyncClient") StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub) {
        this.primaryStub = primaryStub;
        this.asyncStub = asyncStub;
    }

    public StockResponse getStockPrice(String symbol) {
        StockRequest request = StockRequest.newBuilder().setStockSymbol(symbol).build();
        return primaryStub.getStockPrice(request);
    }
}
```

### Using Field Injection with @Qualifier

```java
@Service
public class StockClientService {

    @Autowired
    @Qualifier("blockingClient")
    private StockTreadingServiceGrpc.StockTreadingServiceBlockingStub blockingStub;

    @Autowired
    @Qualifier("asyncClient")
    private StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub;
}
```

### Using @Resource (JSR-250)

```java
@Service
public class StockClientService {

    @Resource(name = "blockingClient")
    private StockTreadingServiceGrpc.StockTreadingServiceBlockingStub blockingStub;

    @Resource(name = "asyncClient")
    private StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub;
}
```

## Real-World Example for Your gRPC Project

Based on your `StockClientService.java`, here's how you could create multiple gRPC stubs:

```java
@Configuration
public class GrpcClientConfiguration {

    @Bean
    @Qualifier("primaryChannel")
    public ManagedChannel primaryChannel() {
        return ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext()
                .build();
    }

    @Bean
    @Qualifier("backupChannel")
    public ManagedChannel backupChannel() {
        return ManagedChannelBuilder.forAddress("localhost", 9091)
                .usePlaintext()
                .build();
    }

    @Bean
    @Qualifier("blockingStub")
    public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub blockingStub(
            @Qualifier("primaryChannel") ManagedChannel channel) {
        return StockTreadingServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    @Qualifier("asyncStub")
    public StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub(
            @Qualifier("primaryChannel") ManagedChannel channel) {
        return StockTreadingServiceGrpc.newStub(channel);
    }
}
```

Then update your service:

```java
@Service
public class StockClientService {

    @Autowired
    @Qualifier("blockingStub")
    private StockTreadingServiceGrpc.StockTreadingServiceBlockingStub blockingStub;

    @Autowired
    @Qualifier("asyncStub")
    private StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub;

    // Your existing method
    public StockResponse getStockPriceDetails(String stockSymbol) {
        StockRequest request = StockRequest.newBuilder().setStockSymbol(stockSymbol).build();
        return blockingStub.getStockPrice(request);
    }

    // New method using async stub
    public void subscribeToStockPrices(String stockSymbol, StreamObserver<StockResponse> observer) {
        StockRequest request = StockRequest.newBuilder().setStockSymbol(stockSymbol).build();
        asyncStub.subscribeStockPrice(request, observer);
    }
}
```

## Important Concepts

### @Primary Annotation
When multiple beans exist, use `@Primary` to specify the default:

```java
@Bean
@Primary
@Qualifier("blockingStub")
public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub primaryBlockingStub(...) {
    // This will be injected if no qualifier is specified
}
```

### Bean Scopes
Beans can have different scopes:
- **Singleton** (default): One instance per container
- **Prototype**: New instance each time
- **Request/Session**: Web-specific scopes

### Profiles
Use profiles for environment-specific beans:

```java
@Bean
@Profile("production")
@Qualifier("prodStub")
public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub prodStub() {
    return StockTreadingServiceGrpc.newBlockingStub(prodChannel());
}

@Bean
@Profile("development")
@Qualifier("devStub")
public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub devStub() {
    return StockTreadingServiceGrpc.newBlockingStub(devChannel());
}
```

## References

### Spring Framework Documentation
- [Defining Beans](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#beans-definition)
- [Bean Scopes](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#beans-factory-scopes)
- [Using @Qualifier](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#beans-autowired-annotation-qualifiers)
- [Java-based Container Configuration](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#beans-java)

### Spring Boot Documentation
- [Configuration Classes](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Bean Definition DSL](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.spring-application.bean-definition-dsl)

### External Resources
- [Baeldung: Spring @Qualifier Annotation](https://www.baeldung.com/spring-qualifier-annotation)
- [Baeldung: Multiple Beans of Same Type](https://www.baeldung.com/spring-boot-multiple-beans-same-class)
- [Spring Multiple DataSources](https://www.baeldung.com/spring-boot-configure-multiple-datasources)
- [DZone: Spring Bean Configuration](https://dzone.com/articles/spring-bean-configuration)

### Stack Overflow
- [How to create multiple beans of same class](https://stackoverflow.com/questions/35572852/how-to-create-multiple-beans-of-same-class)
- [Spring multiple beans of same type](https://stackoverflow.com/questions/19414734/spring-multiple-beans-of-same-type)
- [Injecting multiple beans of same type](https://stackoverflow.com/questions/40620000/spring-autowire-multiple-beans-of-same-type)

### Code Examples
- [Spring Boot Multiple Beans GitHub](https://github.com/eugenp/tutorials/tree/master/spring-boot-modules/spring-boot-testing/src/test/java/com/baeldung/boot/testing)</content>
<parameter name="name">Multiple Beans Detailed Explanation