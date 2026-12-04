![Lexicon Logo](https://lexicongruppen.se/media/wi5hphtd/lexicon-logo.svg)

# 🌱 Spring Core: IoC & Dependency Injection

---

# 📑 Table of Contents

1. [What is Spring?](#1-what-is-spring)
2. [App Without Spring](#2-app-without-spring)
3. [The Problem: Tight Coupling](#3-the-problem-tight-coupling)
4. [Inversion of Control (IoC)](#4-inversion-of-control-ioc)
5. [Dependency Injection (DI)](#5-dependency-injection-di)
6. [The IoC Container (ApplicationContext)](#6-the-ioc-container-applicationcontext)
7. [Beans](#7-beans)
8. [Configuration Approaches](#8-configuration-approaches)
9. [Summary](#9-summary)

---

# Part 1 – Why Spring?

## 1. What is Spring?

The **Spring Framework** (usually just called **Spring**) is a free, open-source **application framework for Java**. It gives you a ready-made foundation for building Java applications of any size: console programs, web applications, REST APIs and large enterprise systems.

> **In one sentence:** Spring creates and connects the objects of your application, and gives you ready-made solutions for the technical work every application needs, so you can concentrate on the business logic.

### The problem Spring addresses

Every real application, whether it is an online shop, a bank or a booking system, has two kinds of code:

- **Business logic**: the rules that make *your* application unique. *"A wallet can't go below zero." "An order needs a successful payment."*
- **Technical "plumbing"**: the work *every* application needs, again and again. Creating objects and connecting them, handling web requests, talking to a database, checking who is logged in, reading settings.

Writing the plumbing by hand is slow, repetitive and easy to get wrong. **Spring provides the plumbing**, so most of the code you write is business logic.

![Without Spring, your code is a small block of business logic on top of a large stack of plumbing you write yourself: creating and wiring objects, handling web requests, database code, security checks and reading settings. With Spring, you write mostly business logic, and the plumbing is provided by Spring](images/business-vs-plumbing.svg)

### Key characteristics

- **Open source and free.** Developed by a large community and maintained by Broadcom (formerly VMware).
- **Works with plain Java classes (POJOs).** Your classes don't have to extend Spring classes. Your business logic stays normal Java: simple, reusable and easy to test.
- **Modular.** Spring is split into modules. You use only what you need, from a tiny console app to a large web system.
- **Consistent.** Every Spring project (web, data, security…) follows the same core ideas. Learn them once, use them everywhere.

### Where Spring comes from

Spring was first released in **2003**. At that time, enterprise Java (J2EE) was known for being heavy and complicated: lots of configuration and special classes just to get started.

Spring's idea was simple: **write plain Java classes, and let the framework do the heavy lifting**. That idea won. Today Spring is one of the most widely used Java frameworks, from small start-ups to banks, online shops and streaming services such as Netflix.

![The Spring platform: your application on top, the Spring ecosystem in the middle, Spring Core as the foundation, and the JVM at the bottom](images/spring-ecosystem.svg)

Think of Spring as a building with four floors:

1. **Java & the JVM: the ground.** Spring is just Java. It runs on the normal JVM, with no special server needed.
2. **Spring Core: the foundation.** It creates your objects, connects them and manages their lifecycle. It is built on four key ideas: **IoC, DI, Beans and the ApplicationContext**.
3. **Spring Ecosystem: ready-made projects.** Each green tile is a project built on top of Spring Core that solves one kind of problem: web, database, security and so on. You add only the projects you need.
4. **Your application: the top floor.** This is your business logic. It uses the projects below it and doesn't have to deal with the plumbing.

> 🔑 **Spring Core is the foundation of every Spring project.** Web, data, security and the rest all use the same IoC and DI underneath, so once IoC and DI make sense, the whole Spring ecosystem makes sense.

**But why would we want Spring to create and connect our objects?** Let's look at what happens when we do it ourselves.

---

## 2. App Without Spring

To see the problem Spring solves, let's look at an app that is already implemented **without Spring**, in plain Java.

### What the app does

Our example is the **Wallet App**, a small banking-style application that manages digital wallets. A user can open a wallet with a starting balance, put money in, take money out and look up the wallet at any time. Behind the scenes, the app checks the business rules (for example, you can't withdraw more than you have) and automatically records every deposit and withdrawal as a transaction. To keep things simple, all data is stored **in memory** instead of a real database.

What the app can do:

- 💼 **Create a wallet** with a starting balance
- 💵 **Deposit** money into a wallet
- 🧾 **Withdraw** money from a wallet
- 📜 **Record a transaction** automatically for every deposit and withdrawal
- 🔍 **Find a wallet** and see its current balance
- ✅ **Enforce the rules**: amounts must be positive, a deposit can't exceed the maximum limit, and you can't withdraw more than the balance

The app is split into three layers:

![The Wallet App layers from left to right: Main starts the app and uses the WalletService interface, implemented by WalletServiceImpl, which can create a wallet, deposit, withdraw and find a wallet. The service needs two DAOs: the WalletDao interface, implemented by InMemoryWalletDao, and the TransactionDao interface, implemented by InMemoryTransactionDao. Each DAO stores its data in an in-memory HashMap](images/wallet-app-layers.svg)

- **Main** starts the app and calls the service.
- **Service layer:** `WalletService` holds the business rules. It is an **interface**, implemented by `WalletServiceImpl`.
- **DAO layer:** `WalletDao` and `TransactionDao` save and find data. They are also interfaces, implemented by `InMemoryWalletDao` and `InMemoryTransactionDao`.
- **Storage:** the data lives in memory, in a `HashMap`.

`WalletServiceImpl` can't work alone. It **needs** a `WalletDao` and a `TransactionDao`. These are its **dependencies**.

> A **dependency** is simply another object that a class needs to do its job. For example, when `WalletServiceImpl` handles a deposit, it doesn't store anything itself: it asks `WalletDao` to find and update the wallet, and `TransactionDao` to record the transaction. Without these two objects, the service can't do its job.

### The plain Java version

Without Spring, `Main` must build every object and connect them by hand:

```java
public class Main {
    public static void main(String[] args) {

        // ⚠️ 1. Main creates every object itself, naming the concrete classes
        WalletDao walletDao = new InMemoryWalletDao();
        TransactionDao transactionDao = new InMemoryTransactionDao();

        // ⚠️ 2. Main wires them together and must know what each class needs
        WalletService walletService = new WalletServiceImpl(walletDao, transactionDao);

        // ⚠️ 3. Only now does the real business logic start
        Wallet wallet = walletService.create(new Wallet(new BigDecimal("500.00")));
        walletService.depositTransaction(wallet.getWalletId(), new BigDecimal("1000.00"));
    }
}
```

It runs, and for three objects it looks harmless. Now imagine the app growing.

### What goes wrong

| ⚠️ | Problem                     | What it means in the App                                                                                       |
|----|-----------------------------|-----------------------------------------------------------------------------------------------------------------------|
| 1  | **Locked to one class**     | Moving from `InMemoryWalletDao` to a real database DAO means finding and editing every `new InMemoryWalletDao()`.     |
| 2  | **Manual wiring**           | Add a `WalletLimitConfig` to the service's constructor, and every place that builds the service must change too.     |
| 2  | **Easy to get wrong**       | If two classes each call `new InMemoryWalletDao()`, they get **two separate storages**: a wallet saved in one can't be found in the other. |
| 3  | **Mixed responsibilities**  | `Main` both builds objects *and* runs business logic.                                                                 |
| –  | **Doesn't scale**           | 3 objects today. A real application has hundreds, and wiring them by hand becomes a job in itself.                    |

All of these problems come from the same place: the code that calls `new` is **tightly coupled** to the classes it creates.

---

## 3. The Problem: Tight Coupling

Look closely at the plain Java version. `WalletServiceImpl` is already well designed: it asks for **interfaces** in its constructor and doesn't care which implementation it gets.

But *someone* still has to call `new InMemoryWalletDao()`, and whoever does that is **locked to that exact class**. In plain Java, that someone is our own code (`Main`).


| Tight coupling                                    | Loose coupling                                              |
|---------------------------------------------------|-------------------------------------------------------------|
| A class **creates** its dependency with `new`     | A class **receives** its dependency from the outside        |
| Depends on a **concrete class**                   | Depends on an **interface**                                 |
| Changing the dependency means **editing the class**| Any implementation can be **plugged in**                   |

Think of it like electricity at home:

![Tight vs loose coupling as electricity at home. Tight: a lamp is screwed directly into the wall, so a fan can't be connected without opening the wall; the wall is your class, the lamp its dependency, and wiring it in is new InMemoryWalletDao(). Loose: the lamp plugs into a standard socket, and a fan or a phone charger with the same plug fits too; the socket is an interface like WalletDao, the devices are implementations, and Spring is the one who plugs them in](images/tight-coupling.svg)

**What if our code never had to call `new` for these objects at all?**
That is exactly what Spring does, using two ideas: **Inversion of Control** and **Dependency Injection**.

---

# Part 2 – How Spring Solves It

## 4. Inversion of Control (IoC)

### What is being "inverted"?

In section 2, `Main` was in charge of everything: it created the objects, connected them and only then ran the business logic.

**Inversion of Control** flips this around. The **control** over creating and connecting objects moves **from your code to Spring**. Your code no longer builds what it needs; it simply **asks for it**.

![Without IoC, Main creates InMemoryWalletDao, WalletServiceImpl and InMemoryTransactionDao with new. With IoC, Main asks the Spring IoC container for a service and gets it ready to use, while the container creates the objects and injects the DAOs into the service](images/ioc-diagram.svg)

> 🍽️ **Analogy: cooking at home vs. eating at a restaurant**
> - **At home** (without IoC), you buy the ingredients, cook them in the right order and serve the meal. You control every step.
> - **At a restaurant** (with IoC), you just order from the menu. The kitchen prepares the dish with all its ingredients and brings it to you.
>
> `Main` orders a `WalletService`. Spring's "kitchen" prepares it, with the DAOs it needs, and hands it over.

### Who does what?

| Task                                  | Without IoC      | With IoC                       |
|---------------------------------------|------------------|--------------------------------|
| Create the objects                    | Your code (`new`)| Spring                         |
| Connect them together                 | Your code        | Spring                         |
| Decide how long they live             | Your code        | Spring                         |
| Use them to run the business logic    | Your code        | Your code ✅                   |

Your code keeps **only the last row**: the business logic. That is exactly the "business logic, not plumbing" idea from section 1.

### In the App

```java
// Without IoC: Main builds and wires everything itself
WalletDao walletDao = new InMemoryWalletDao();
TransactionDao transactionDao = new InMemoryTransactionDao();
WalletService walletService = new WalletServiceImpl(walletDao, transactionDao);

// With IoC: Main just asks Spring for a ready-to-use service
WalletService walletService = context.getBean(WalletService.class);
```

Three lines of `new` become one request, and `Main` no longer names a single implementation class.

### How IoC fixes the problems from section 2

| Problem                    | With IoC                                                                       |
|----------------------------|--------------------------------------------------------------------------------|
| **Locked to one class**    | The implementation is chosen in **one place** (the configuration), not in your code |
| **Manual wiring**          | Spring wires the objects. Add a dependency, and Spring passes it in            |
| **Two separate storages**  | Spring creates **one** `InMemoryWalletDao` and shares it with everyone          |
| **Mixed responsibilities** | `Main` only runs business logic                                                |
| **Doesn't scale**          | Spring wires 3 objects or 300 objects the same way                             |

> 🎬 **The Hollywood Principle:** "Don't call us, we'll call you."
> Your classes don't go looking for their dependencies. Spring brings them.

**IoC is the principle** (Spring is in control). **Dependency Injection is the technique** Spring uses to put it into practice, and that is the next section.

---

## 5. Dependency Injection (DI)

IoC says *Spring is in control*. **Dependency Injection** is *how* Spring delivers what each object needs.

> **Dependency Injection** means an object **receives** its dependencies from the outside instead of creating them itself.

Remember the lamp from section 3: the service has a **socket** (an interface), and Spring **plugs in** the right lamp (an implementation). Plugging it in is the injection.

### Step 1: The class declares what it needs

The class doesn't create anything. It just lists its dependencies as **constructor parameters**, using **interfaces**:

```java
public class WalletServiceImpl implements WalletService {

    private final WalletDao walletDao;
    private final TransactionDao transactionDao;

    // "To work, I need a WalletDao and a TransactionDao."
    public WalletServiceImpl(WalletDao walletDao, TransactionDao transactionDao) {
        this.walletDao = walletDao;
        this.transactionDao = transactionDao;
    }
}
```

There is no `new` and no Spring code here: this is a plain Java class.

### Step 2: Spring injects the dependencies

When Spring creates the service, it looks at the constructor, finds a bean that matches each parameter's type, and passes it in:

![Dependency Injection: the Spring IoC container holds an InMemoryWalletDao bean (a WalletDao) and an InMemoryTransactionDao bean (a TransactionDao), and injects them into the matching parameters of the WalletServiceImpl constructor](images/di-diagram.svg)

Spring matches by **type**: the parameter asks for a `WalletDao`, and `InMemoryWalletDao` *is a* `WalletDao`, so that is the bean Spring injects.

### What you gain

**Easy to change:** swap `InMemoryWalletDao` for a database DAO in the configuration. `WalletServiceImpl` doesn't change at all.

**Easy to test:** in a unit test you don't need Spring. Just call the constructor yourself with fake DAOs:

```java
WalletService service = new WalletServiceImpl(new FakeWalletDao(), new FakeTransactionDao());
```

**Easy to read:** one look at the constructor tells you everything the class depends on.

### Three ways to inject

| Type                           | How Spring injects                        | Use it when                       |
|--------------------------------|-------------------------------------------|-----------------------------------|
| **Constructor** ✅ Recommended | Passes dependencies to the constructor    | Always, for required dependencies |
| **Setter**                     | Calls a setter method after creating the object | The dependency is optional  |
| **Field** ❌ Avoid             | Writes directly into a field marked `@Autowired` | Quick demos only           |

```java
// 1. Constructor injection: the object is complete and valid from the start
public WalletServiceImpl(WalletDao walletDao) {
    this.walletDao = walletDao;
}

// 2. Setter injection: the dependency is set after the object is created
@Autowired
public void setLimitConfig(WalletLimitConfig limitConfig) {
    this.limitConfig = limitConfig;
}

// 3. Field injection: short, but hides the dependency and is hard to test
@Autowired
private WalletDao walletDao;
```

**Why constructor injection wins:**
- The object can **never exist without its dependencies**, so it is always valid
- Fields can be **`final`**, so they can't be changed by mistake
- Tests just **call the constructor** with fakes, as shown above

> 💡 If a class has **only one constructor**, Spring uses it automatically. You don't need `@Autowired` on it.

---

## 6. The IoC Container (ApplicationContext)

In sections 4 and 5 we kept saying "Spring creates the objects" and "Spring injects them". The part of Spring that actually does this work is the **IoC Container**. In code, it is called **`ApplicationContext`**.

> 🏭 **Analogy: a factory**
> - The **configuration** is the **blueprint**: it lists which products to build and how the parts fit together.
> - The **container** is the **factory**: it reads the blueprint, builds the products and assembles them.
> - The **beans** are the **finished products**, ready on the shelf.
> - **Your code** is the **customer**: it just picks up a finished product and uses it.

![The IoC container as a factory: the configuration blueprint goes into the Spring IoC Container (ApplicationContext), which reads it, creates the beans, injects the DAOs into the service and hands the ready bean to Main when it calls getBean. A lifecycle strip below shows container start, beans created, dependencies injected, beans in use, and close where beans are destroyed](images/ioc-container.svg)

### What the container does

| Step | The container…                | In the App                                                                         |
|------|-------------------------------|------------------------------------------------------------------------------------|
| 1    | **Reads the configuration**   | Reads `ModernAppConfig` to learn which beans exist                                 |
| 2    | **Creates the beans**         | Creates `InMemoryWalletDao`, `InMemoryTransactionDao` and `WalletServiceImpl`      |
| 3    | **Injects dependencies**      | Passes the two DAOs into the `WalletServiceImpl` constructor                       |
| 4    | **Hands out beans**           | Returns the ready service when `Main` calls `getBean(WalletService.class)`         |
| 5    | **Manages the lifecycle**     | Keeps **one shared instance** of each bean and destroys them when it is closed     |

Steps 1–3 happen **once, at startup**. After that, every `getBean` call simply returns a bean that is already built.

### Using the container

This is the whole `Main` with Spring:

```java
public class Main {
    public static void main(String[] args) {

        // Start the container. It reads the configuration and builds every bean (steps 1–3)
        ApplicationContext context = new AnnotationConfigApplicationContext(ModernAppConfig.class);

        // Ask for a bean. It comes fully built, with its DAOs already injected (step 4)
        WalletService service = context.getBean(WalletService.class);

        // Use it. No `new` for services or DAOs, no manual wiring
        Wallet wallet = service.create(new Wallet(new BigDecimal("500.00")));
        service.depositTransaction(wallet.getWalletId(), new BigDecimal("1000.00"));
    }
}
```

Compare it with section 2: `Main` no longer names `InMemoryWalletDao`, `InMemoryTransactionDao` or `WalletServiceImpl`. It only knows the **`WalletService` interface**.

> 💡 **Ask by interface, not by class.** `getBean(WalletService.class)` asks for *any* bean that is a `WalletService`. If the implementation changes, `Main` stays the same.

> 💡 **In Spring Boot** you don't create the container yourself. `SpringApplication.run(...)` starts it for you, and beans are injected straight into your classes, so you rarely call `getBean` at all.

---

# Part 3 – Working with Spring

## 7. Beans

In section 6, the container filled its shelf with **beans**. So what exactly is a bean?

> A **bean** is an object that is **created and managed by the Spring container**.

There is nothing special about the class itself. `InMemoryWalletDao` is a plain Java class. It becomes a bean only because **Spring creates and manages it**, instead of you calling `new`.

### Bean or plain object?

Not every object in an application should be a bean:

![Beans vs plain objects: WalletServiceImpl, InMemoryWalletDao, InMemoryTransactionDao and WalletLimitConfig are beans managed by Spring, created once and shared; Wallet and Transaction are plain objects created with new, one for each action, with many instances](images/beans.svg)

| In the App               | Bean?  | Why                                                      |
|--------------------------|--------|----------------------------------------------------------|
| `WalletServiceImpl`      | ✅ Yes | Does work: business logic                                |
| `InMemoryWalletDao`      | ✅ Yes | Does work: stores and finds wallets                      |
| `InMemoryTransactionDao` | ✅ Yes | Does work: stores transactions                           |
| `WalletLimitConfig`      | ✅ Yes | Does work: provides settings to the service              |
| `Wallet`, `Transaction`  | ❌ No  | Hold data. You need a new one for every wallet and every deposit |

> 💡 **Rule of thumb:** classes that ***do work*** (services, DAOs, configuration) are beans. Classes that ***hold data*** (models, DTOs) are not.

### One shared instance: singleton

By default, every bean is a **singleton**: the container creates **one** instance and gives that same instance to everyone who asks.

```java
WalletDao first  = context.getBean(WalletDao.class);
WalletDao second = context.getBean(WalletDao.class);

System.out.println(first == second);   // true: it is the same object
```

This fixes the "two separate storages" bug from section 2: every part of the App now works with **the same** `InMemoryWalletDao`, so a saved wallet can always be found.

> 💡 If you ever need a **new instance every time**, mark the bean with `@Scope("prototype")`. For services and DAOs, the default singleton is almost always what you want.

### How does a class become a bean?

You tell the container about it in the **configuration**. That is the next and final topic.

---

## 8. Configuration Approaches

The configuration is the **blueprint** from section 6. It tells the container two things:

1. **Which beans exist**
2. **How they are wired together**

There are three ways to write this blueprint. They look different, but the container ends up with **the same beans**.

![Three configuration approaches, Java config with @Configuration and @Bean, annotations with @Service and @Repository, and legacy XML, all feed the same Spring IoC Container and produce the same beans and wiring](images/config-approaches.svg)

### 1. Java Configuration ★ Recommended

A class marked **`@Configuration`** contains one **`@Bean`** method per bean. You write the code that creates the object; Spring calls the method and manages what it returns.

This is `ModernAppConfig` in the App:

```java
@Configuration
public class ModernAppConfig {

    @Bean
    public WalletDao walletDao() {
        return new InMemoryWalletDao();       // the ONLY place that names the implementation
    }

    @Bean
    public TransactionDao transactionDao() {
        return new InMemoryTransactionDao();
    }

    @Bean
    public WalletService walletService() {
        return new WalletServiceImpl(walletDao(), transactionDao());   // wiring
    }
}
```

- ✅ **One place to change:** switching to a database DAO means editing one line here. No other class changes.
- ✅ **Full control:** you decide exactly how each object is built.
- ✅ **Works for any class**, even third-party library classes that you can't add annotations to.

> 💡 Calling `walletDao()` inside `walletService()` does **not** create a second DAO. Spring intercepts the call and returns the existing singleton bean.

### 2. Annotation-based Configuration (Component Scanning)

Instead of listing beans yourself, you put a **stereotype annotation** on each class, and Spring **scans** your packages to find them.

| Annotation    | Put it on…                 | In the App              |
|---------------|----------------------------|-------------------------|
| `@Service`    | Business logic             | `WalletServiceImpl`     |
| `@Repository` | Data access (DAO)          | `InMemoryWalletDao`     |
| `@Controller` | Web / presentation         | (none yet)              |
| `@Component`  | Any other Spring-managed class | `WalletLimitConfig` |

```java
@Repository
public class InMemoryWalletDao implements WalletDao { ... }

@Service
public class WalletServiceImpl implements WalletService {

    // One constructor: Spring injects the DAOs automatically
    public WalletServiceImpl(WalletDao walletDao, TransactionDao transactionDao) { ... }
}

@Configuration
@ComponentScan("se.lexicon")      // where Spring should look for annotated classes
public class AnnotationAppConfig { }
```

- ✅ **Very little code:** no `@Bean` methods to write
- ✅ **The most common choice**, especially in Spring Boot (`@SpringBootApplication` already includes `@ComponentScan`)
- ⚠️ Only works for **your own classes**, because you have to add the annotation to the class

### 3. XML Configuration (Legacy)

Beans are listed in an XML file such as `applicationContext.xml`:

```xml
<bean id="walletDao" class="se.lexicon.dao.impl.InMemoryWalletDao"/>

<bean id="walletService" class="se.lexicon.service.impl.WalletServiceImpl">
    <constructor-arg ref="walletDao"/>
    <constructor-arg ref="transactionDao"/>
</bean>
```

It is verbose, and a typo in a class name is only found when the application runs. You will only meet it in **older projects**.

### Switching approach in the App

`Main` decides which blueprint the container reads. Nothing else changes:

```java
// Java configuration
ApplicationContext context = new AnnotationConfigApplicationContext(ModernAppConfig.class);

// Annotation-based configuration
ApplicationContext context = new AnnotationConfigApplicationContext(AnnotationAppConfig.class);
```

### Which one should I use?

| Approach        | Where beans are defined          | Best for                                                     |
|-----------------|----------------------------------|--------------------------------------------------------------|
| **Annotations** | On the classes themselves        | Your own classes. Less code, the default in Spring Boot      |
| **Java config** | In `@Bean` methods               | Full control, complex creation logic, third-party classes    |
| **XML**         | In an XML file                   | Maintaining legacy projects only                             |

In real projects, **annotations and Java configuration are used together**: annotations for your own classes, `@Bean` methods for everything else.

---

## 9. Summary

The whole story in one picture:

![The Spring Core story in six steps: the problem (code calls new, causing tight coupling), IoC (Spring takes control), DI (dependencies are passed in), the container (ApplicationContext does the work), beans (objects managed by Spring) and configuration (the blueprint: Java, annotations or XML)](images/summary-flow.svg)

| Concept                  | In one sentence                                                                 |
|--------------------------|---------------------------------------------------------------------------------|
| **Tight coupling**       | Code that calls `new` is locked to the class it creates                         |
| **Inversion of Control** | Spring, not your code, is in control of creating and connecting objects         |
| **Dependency Injection** | Objects receive their dependencies, preferably through the constructor          |
| **IoC Container**        | `ApplicationContext`: reads the configuration, creates, injects and hands out beans |
| **Bean**                 | An object managed by the container, shared as a singleton by default            |
| **Configuration**        | The blueprint: Java config, annotations or XML                                  |

### Key takeaways

1. ✅ Depend on **interfaces**, not concrete classes
2. ✅ Let classes **declare** their dependencies in the **constructor**
3. ✅ Let **Spring create and wire** your services and DAOs
4. ✅ Your code focuses on **business logic**, and Spring provides the plumbing

📖 Read more in the [Spring Framework documentation](https://docs.spring.io/spring-framework/reference/overview.html).
