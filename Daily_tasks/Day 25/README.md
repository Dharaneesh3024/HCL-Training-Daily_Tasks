# Day 25 - Spring Core Concepts

Notification Lab, a Spring Core project showing the IoC container, constructor injection, bean scopes and lifecycle, plus a Spring bean plan for the car rental project.

## Contents

```
notification-lab/        Spring Core project
car-rental-plan/         Bean plan for the car rental project
```

## Notification Lab

A Maven project on Spring Framework 6.1 and Java 17. It uses a plain annotation-based ApplicationContext, with no Spring Boot.

```
src/main/java/com/dharan/notificationlab/
  NotificationLabApplication.java
  config/         AppConfig with @Configuration, @ComponentScan and a @Bean method
  notification/   NotificationSender, EmailSender, SmsSender, DeliveryPolicy
  repository/     NotificationLog
  service/        NotificationService, AlertService
  template/       MessageTemplate
  demo/           InjectionDemo, ScopeDemo
  util/           LabLog
```

| Concept | Where |
|---------|-------|
| IoC container | AnnotationConfigApplicationContext created from AppConfig |
| Constructor injection | Every bean takes its dependencies through its constructor, with final fields |
| Stereotypes | @Component on the senders, @Service on the services, @Repository on NotificationLog |
| @Bean in @Configuration | DeliveryPolicy, with initMethod and destroyMethod |
| @Primary | EmailSender is the default NotificationSender |
| @Qualifier | AlertService asks for smsSender by name |
| Singleton scope | NotificationLog is the same instance everywhere, shown with identity hash codes |
| Prototype scope | MessageTemplate gives a new instance each time, shown with numbers and hash codes |
| Prototype inside a singleton | NotificationService uses ObjectProvider to get a fresh template per message |
| Lifecycle | Constructor, @PostConstruct and @PreDestroy are logged for each bean |

Lifecycle notes shown by the output:
- Singleton beans are created when the container starts and destroyed when it closes.
- Prototype beans are created on demand and Spring does not call @PreDestroy for them.
- DeliveryPolicy shows the third callback style, the init and destroy methods named in @Bean.

Why constructor injection: dependencies are final and cannot be left unset, the bean cannot be created in a half-built state, and it can be tested without Spring.

## Car Rental Bean Plan

car-rental-plan/BEAN-PLAN.md lists the repositories, services, strategy beans, notification beans, configuration beans and the prototype bean for the project, with how each one is injected, and the dependency flow between them.

## Commit

```
day-25: spring-core-concepts
```
