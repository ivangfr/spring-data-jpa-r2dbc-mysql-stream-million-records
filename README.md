# spring-data-jpa-r2dbc-mysql-stream-million-records

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-ivan.franchin-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/ivan.franchin)

In this project, we will implement two [`Spring Boot`](https://docs.spring.io/spring-boot/index.html) Java Web applications called `streamer-data-jpa` and `streamer-data-r2dbc`. They will both fetch 1 million customer records from [`MySQL`](https://www.mysql.com/) and stream them to [`Kafka`](https://kafka.apache.org/). The main goal is to compare the applications' performance and resource utilization. 

## Proof-of-Concepts & Articles

On [ivangfr.github.io](https://ivangfr.github.io), I have compiled my Proof-of-Concepts (PoCs) and articles. You can easily search for the technology you are interested in by using the filter. Who knows, perhaps I have already implemented a PoC or written an article about what you are looking for.

## Project Overview

```mermaid
flowchart LR
    subgraph users ["Users"]
        HTTP["REST Clients"]
    end

    subgraph jpa ["streamer-data-jpa:9080\n(Spring Data JPA)"]
        JpaCtrl["CustomerController\n/api/customers"]
    end

    subgraph r2dbc ["streamer-data-r2dbc:9081\n(Spring Data R2DBC)"]
        R2dbcCtrl["CustomerController\n/api/customers"]
    end

    subgraph mysql ["MySQL"]
        db[("customerdb\n(1M customers)")]
    end

    subgraph kafka ["Kafka"]
        KafkaTopic[("customer-topics")]
    end

    HTTP -->|"PATCH /api/customers/stream-naive, stream, load"| JpaCtrl
    HTTP -->|"PATCH /api/customers/stream, load"| R2dbcCtrl
    JpaCtrl -->|"reads records"| db
    R2dbcCtrl -->|"reads records"| db
    JpaCtrl -->|"streams records"| KafkaTopic
    R2dbcCtrl -->|"streams records"| KafkaTopic
```

## Applications

- ### streamer-data-jpa

  `Spring Boot` Web Java application that connects to `MySQL` using [`Spring Data JPA`](https://docs.spring.io/spring-data/jpa/reference/) and to `Kafka`.

  It provides some endpoints such as:
  - `PATCH api/customers/stream-naive[?limit=x]`: to stream customer records using a naive implementation with `Spring Data JPA`.
  - `PATCH api/customers/stream[?limit=x]`: to stream customer records using an improved implementation with `Java 8 Streams` and `Spring Data JPA` as explained in this [article](https://knes1.github.io/blog/2015/2015-10-19-streaming-mysql-results-using-java8-streams-and-spring-data.html).
  - `PATCH api/customers/load?amount=x`: to create a specific number of random customer records.

- ### streamer-data-r2dbc

  `Spring Boot` Web Java application that connects to `MySQL` using [`Spring Data R2DBC`](https://docs.spring.io/spring-data/relational/reference/) and to `Kafka`.

  It provides some endpoints such as:
  - `PATCH api/customers/stream[?limit=x]`: to stream customer records.
  - `PATCH api/customers/load?amount=x`: to create a specific number of random customer records.

## Prerequisites

- [`Java 25`](https://www.oracle.com/java/technologies/downloads/#java25) or higher.
- A containerization tool (e.g., [`Docker`](https://www.docker.com), [`Podman`](https://podman.io), etc.)

## Start Environment

- Open a terminal and inside the `spring-data-jpa-r2dbc-mysql-stream-million-records` root folder run:
  ```bash
  docker compose up -d
  ```

- Wait for Docker containers to be up and running. To check it, run:
  ```bash
  docker ps -a
  ```

- Once `MySQL`, `Kafka`, and `Zookeeper` are up and running, run the following scripts:

  - To create two `Kafka` topics:
    ```bash
    ./create-kafka-topics.sh
    ```

  - To initialize the `MySQL` database:
    ```bash
    ./init-mysql-db.sh 1M
    ```
    > **Note**: You can provide the following load amounts: 0, 100k, 200k, 500k, or 1M.

## Run applications with Maven

Inside the `spring-data-jpa-r2dbc-mysql-stream-million-records` root folder, run the following Maven commands in different terminals:

- **streamer-data-jpa**
  ```bash
  ./mvnw clean spring-boot:run --projects streamer-data-jpa
  ```

- **streamer-data-r2dbc**
  ```bash
  ./mvnw clean spring-boot:run --projects streamer-data-r2dbc
  ```

## Run applications as Docker containers

- ### Build Docker Images

  - In a terminal, make sure you are in the `spring-data-jpa-r2dbc-mysql-stream-million-records` root folder.
  - Run the following script to build the Docker images:
    ```bash
    ./build-docker-images.sh
    ```

- ### Environment Variables

  - **streamer-data-jpa**

    | Environment Variable | Description                                                             |
    |----------------------|-------------------------------------------------------------------------|
    | `MYSQL_HOST`         | Specify host of the `MySQL` database to use (default `localhost`)       |
    | `MYSQL_PORT`         | Specify port of the `MySQL` database to use (default `3306`)            |
    | `KAFKA_HOST`         | Specify host of the `Kafka` message broker to use (default `localhost`) |
    | `KAFKA_PORT`         | Specify port of the `Kafka` message broker to use (default `29092`)     |

  - **streamer-data-r2dbc**

    | Environment Variable | Description                                                             |
    |----------------------|-------------------------------------------------------------------------|
    | `MYSQL_HOST`         | Specify host of the `MySQL` database to use (default `localhost`)       |
    | `MYSQL_PORT`         | Specify port of the `MySQL` database to use (default `3306`)            |
    | `KAFKA_HOST`         | Specify host of the `Kafka` message broker to use (default `localhost`) |
    | `KAFKA_PORT`         | Specify port of the `Kafka` message broker to use (default `29092`)     |

- ### Start Docker Containers

  Run the following `docker run` commands in different terminals:

  - **streamer-data-jpa**
    ```bash
    docker run --rm --name streamer-data-jpa -p 9080:9080 \
      -e MYSQL_HOST=mysql -e KAFKA_HOST=kafka -e KAFKA_PORT=9092 \
      --network spring-data-jpa-r2dbc-mysql-stream-million-records_default \
      ivanfranchin/streamer-data-jpa:1.0.0
    ```

  - **streamer-data-r2dbc**
    ```bash
    docker run --rm --name streamer-data-r2dbc -p 9081:9081 \
      -e MYSQL_HOST=mysql -e KAFKA_HOST=kafka -e KAFKA_PORT=9092 \
      --network spring-data-jpa-r2dbc-mysql-stream-million-records_default \
      ivanfranchin/streamer-data-r2dbc:1.0.0
    ```

## Simulation with 1 million customer records

Previously, during the [Start Environment](#start-environment) step, we initialized MySQL with 1 million customer records.

### Resource Consumption Monitoring Tool

- **Running applications with Maven**

  We will use the [`JConsole`](https://openjdk.org/tools/svc/jconsole/) tool. To run it, open a new terminal and run:
  ```bash
  jconsole
  ```

- **Running applications as Docker containers**

  We will use the [`cAdvisor`](https://github.com/google/cadvisor) tool. In a browser, access:
  - To explore the running containers: http://localhost:8080/docker/
  - To go directly to a specific container:
    - **streamer-data-jpa**: http://localhost:8080/docker/streamer-data-jpa
    - **streamer-data-r2dbc**: http://localhost:8080/docker/streamer-data-r2dbc

### Streaming customer records

In another terminal, call the following `curl` commands to trigger the streaming of customer records from `MySQL` to `Kafka`. At the end of the response, the total time taken (in seconds) will be displayed.

We can monitor the number of messages and the messages themselves being streamed using [Kafdrop – Kafka Web UI](https://github.com/obsidiandynamics/kafdrop) at http://localhost:9001

- **streamer-data-jpa**

  _Naive implementation_
  ```bash
  curl -w "Response Time: %{time_total}s" -s -X PATCH localhost:9080/api/customers/stream-naive
  ```
  
  _Better implementation_
  ```bash
  curl -w "Response Time: %{time_total}s" -s -X PATCH localhost:9080/api/customers/stream
  ```

- **streamer-data-r2dbc**
  ```bash
  curl -w "Response Time: %{time_total}s" -s -X PATCH localhost:9081/api/customers/stream
  ```

### Sample 

Below is a sample simulation running the applications with Maven and using the `JConsole` tool:

- **streamer-data-jpa**

  _Naive implementation_
  ```text
  Response Time: 48.816559s
  ```
  ![jconsole-jpa-stream-naive](documentation/jconsole-jpa-stream-naive.png)

  _Better implementation_
  ```text
  Response Time: 64.304938s
  ```
  ![jconsole-jpa-stream](documentation/jconsole-jpa-stream.png)

- **streamer-data-r2dbc**
  ```text
  Response Time: 84.730880s
  ```
  ![jconsole-r2dbc-stream](documentation/jconsole-r2dbc-stream.png)

## Useful commands & links

- **Kafdrop**

  `Kafdrop` can be accessed at http://localhost:9001

- **MySQL monitor**

  To check data in the `customerdb` database:
  ```bash
  docker exec -it -e MYSQL_PWD=secret mysql mysql -uroot --database customerdb
  SELECT count(*) FROM customer;
  ```

  To create a dump from the `customer` table in the `customerdb` database, make sure you are in the `spring-data-jpa-r2dbc-mysql-stream-million-records` root folder and run:
  ```bash
  ./dump-mysql-db.sh
  ```

## Shutdown

- To stop `streamer-data-jpa` and `streamer-data-r2dbc`, go to the terminals where they are running and press `Ctrl+C`.
- To stop and remove Compose containers, network, and volumes, go to a terminal and, inside the `spring-data-jpa-r2dbc-mysql-stream-million-records` root folder, run the command below:
  ```bash
  docker compose down -v
  ```

## Running Tests

- In a terminal and inside the `spring-data-jpa-r2dbc-mysql-stream-million-records` root folder, run the commands below:

  - Both modules
    ```bash
    ./mvnw clean test
    ```

  - streamer-data-jpa
    ```bash
    ./mvnw clean test --projects streamer-data-jpa
    ```

  - streamer-data-r2dbc
    ```bash
    ./mvnw clean test --projects streamer-data-r2dbc
    ```

## Code Formatting

- To check that the source code follows the formatting rules, run:
  ```bash
  ./mvnw spotless:check
  ```

- To fix formatting violations, run:
  ```bash
  ./mvnw spotless:apply
  ```

## Cleanup

To remove all Docker images created by this project, go to a terminal and, inside the `spring-data-jpa-r2dbc-mysql-stream-million-records` root folder, run the following script:
```bash
./remove-docker-images.sh
```

## How to optimize PNG screenshots in documentation folder

\[**Medium**\]: [**How I Reduce GIF and Screenshot Sizes for My Technical Articles on macOS**](https://medium.com/itnext/how-i-reduce-gif-and-screenshot-sizes-for-my-technical-articles-on-macos-7fea331afc68)

## Support

If you find this useful, consider buying me a coffee:

<a href="https://buymeacoffee.com/ivan.franchin"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50"></a>

## License

This project is licensed under the [MIT License](./LICENSE).
