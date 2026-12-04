# Assignment 4 — Maven, IDE, and Debugging



## 1\. Problem Statement



A Maven-based Java project was created using the standard directory structure. An external dependency was added, and Maven compile, test, and package phases were executed.



**Project:** Car Rental Backend



**Technologies:** Java 21, Spring Boot 3.5.6, Maven.



## 2\. Approach



1. A Maven project was created using IntelliJ IDEA.
2. Java 21 was configured in `pom.xml`.
3. Spring Data JPA was added as an external dependency.
4. Maven compile, test, and package commands were executed.



## 3\. External Dependency



**Spring Data JPA**



```xml

<dependency>

   <groupId>org.springframework.boot</groupId>

   <artifactId>spring-boot-starter-data-jpa</artifactId>

</dependency>

```



**Why was it required?**



Spring Data JPA was added to simplify database operations such as saving, retrieving, updating, and deleting customer details, car information, and booking records.



It reduced manual SQL coding and simplified database management.



**Other dependency:**



`spring-boot-starter-web` was used to create REST APIs and handle HTTP requests between the frontend and backend.



## 4\. Conclusion



A Maven-based Car Rental Backend project was successfully created. An external dependency was added, and the Maven build process was understood and executed.

