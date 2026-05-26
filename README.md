# Data Replication Search Lab

A Java-based training project that simulates a data replication, processing, and indexing pipeline for near-real-time querying.

## Planned Stack

- Java 17
- Spring Boot
- Apache Camel
- Hadoop HDFS
- Apache Hive
- Apache Spark 3+
- Apache HBase
- Apache Solr
- Apache ZooKeeper
- Apache Oozie

## Goal

The goal of this project is to practice how backend services integrate with the Hadoop ecosystem for data ingestion, storage, processing, indexing, and querying.

## Current Phase

Project initialization and ingestion-service setup.

## Current Ingestion Flow

The current implementation contains a Spring Boot ingestion service using Apache Camel.

The ingestion route:

1. Reads incoming product JSON files from a configured input folder.
2. Converts the file body to a string.
3. Validates the JSON structure and required product fields.
4. Stores valid files in a date-partitioned raw storage folder.
5. Moves invalid files to a date-partitioned error folder.

Current local flow:

```text
data-samples/input/products
        |
        v
Spring Boot + Apache Camel
        |
        v
Business validation
        |
        +--> data/raw/products/date=YYYY-MM-DD
        |
        +--> data/error/products/date=YYYY-MM-DD
``` 