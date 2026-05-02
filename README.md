# ImageEX

A Java-based image processing system built with Spring Boot, MongoDB Atlas, Amazon S3, and JLine. The project supports image upload, filter processing, cloud storage, metadata persistence, and terminal-driven execution.

---

## Table of Contents

* Overview
* What this project does
* Core features
* Tech stack
* System architecture
* Processing modes
* Project structure
* Setup requirements
* Environment variables
* How to run
* API usage
* CLI usage
* Filter system
* S3 storage layout
* MongoDB data model
* Logging and tracing
* Security notes
* Future improvements
* Folder checklist

---

## Overview

ImageEX is a cloud-enabled image processing project developed in Java. It combines image manipulation, AWS S3 storage, MongoDB persistence, and a command-line interface powered by JLine. The goal of the project is not just to upload images, but to process them in a structured way and store both the original and generated outputs with proper metadata.

The project started from the image-processing chapter of a Java reference book and was expanded into a practical end-to-end system. It now behaves like a small image processing platform rather than a simple upload demo.

---

## What this project does

ImageEX allows a user to:

* Upload an image from the local file system
* Apply one or more filters to the image
* Choose whether filters should run individually or as a chain
* Store the original and processed images in AWS S3
* Save image metadata in MongoDB Atlas
* Manage uploaded images through a CLI
* List stored images
* Delete images from both MongoDB and S3

The system is designed so the original image and every generated stage can be preserved and tracked.

---

## Core features

### 1. Image upload

Images can be uploaded from the local machine using either the REST API or the CLI.

### 2. Image filtering

Supported filters include:

* grayscale
* invert
* blur
* sharpen

The filter system is designed to be extensible, so more filters can be added later without rewriting the core processing service.

### 3. Two processing modes

The system supports two modes:

* INDIVIDUAL: every filter is applied separately to the original image
* CHAIN: each filter is applied on the output of the previous filter

### 4. Multiple output storage

The original image and every generated processed image are stored separately in S3 under a common folder-like structure.

### 5. Metadata tracking

Every upload stores metadata such as:

* image name
* image width
* image height
* file size
* file format
* selected filters
* processing mode
* generated S3 URLs

### 6. CLI control

A terminal-based command interface lets the user trigger processing without needing a GUI.

### 7. Clean delete flow

Deleting an image removes the record from MongoDB and also removes the related S3 files.

---

## Tech stack

* Java
* Spring Boot
* Spring Web
* Spring Data MongoDB
* AWS SDK for Java v2
* Amazon S3
* MongoDB Atlas
* JLine
* BufferedImage / AWT image APIs
* Maven

---

## System architecture

ImageEX follows a layered architecture.

### Controller layer

Receives upload requests from the REST API.

### CLI layer

Accepts terminal commands and passes them into the service layer.

### Service layer

Contains the actual business logic:

* reading the image
* applying filters
* selecting processing mode
* uploading outputs to S3
* storing metadata in MongoDB
* deleting records and files

### Filter layer

Each filter is implemented as a separate class.

### S3 layer

Handles upload and delete operations for AWS S3.

### Repository layer

Handles MongoDB persistence.

---

## Processing modes

### INDIVIDUAL

In this mode, each filter starts from the original image.

Example:

* grayscale(original)
* invert(original)
* sharpen(original)

This mode is useful when you want to compare each filter result independently.

### CHAIN

In this mode, the output of one filter becomes the input of the next filter.

Example:

* grayscale(original)
* invert(grayscale output)
* sharpen(invert output)

This mode is useful for building a true filter pipeline.

---

## Project structure

A clean structure for the project looks like this:

```text
src/main/java/com/yourapp
├── controller
│   └── ImageController.java
├── cli
│   └── CommandLineRunnerImpl.java
├── service
│   ├── ImageService.java
│   ├── ImageProcessingService.java
│   └── S3Service.java
├── filter
│   ├── ImageFilter.java
│   ├── GrayscaleFilter.java
│   ├── InvertFilter.java
│   ├── BlurFilter.java
│   └── SharpenFilter.java
├── model
│   └── Image.java
├── repository
│   └── ImageRepository.java
├── dto
│   └── ImageResponse.java
├── enums
│   ├── FilterType.java
│   └── ProcessingMode.java
└── config
    └── AwsConfig.java
```

The exact package name can differ, but the separation should remain the same.

---

## Setup requirements

Before running the project, make sure you have:

* Java JDK installed
* Maven installed
* Spring Boot project generated and imported
* MongoDB Atlas cluster created
* AWS S3 bucket created
* AWS access key and secret key configured
* `.env` file created
* `.gitignore` set up properly

---

## Environment variables

The project uses environment variables instead of hardcoded credentials.

### Example `.env`

```env
MONGO_URI=mongodb+srv://username:password@cluster-url/database?retryWrites=true&w=majority
AWS_ACCESS_KEY=your_access_key
AWS_SECRET_KEY=your_secret_key
AWS_REGION=eu-north-1
AWS_BUCKET=moch-007-bucket
```

### application.properties

The properties file reads values from environment variables:

```properties
spring.data.mongodb.uri=${MONGO_URI}

aws.accessKey=${AWS_ACCESS_KEY}
aws.secretKey=${AWS_SECRET_KEY}
aws.region=${AWS_REGION}
aws.bucketName=${AWS_BUCKET}

server.port=8088
```

This keeps secrets out of the source code and out of Git history.

---

## How to run

### 1. Open the project

Make sure you are in the project root, the same folder that contains `pom.xml`.

### 2. Set environment variables

Before running the application, set the required environment variables in your terminal.

### 3. Start the app

Run:

```powershell
mvn spring-boot:run
```

### 4. Use the CLI

After startup, the terminal CLI should become active and wait for commands.

---

## API usage

The main REST endpoint uploads an image and processes it.

### Upload endpoint

```http
POST /images/upload
```

### Form-data fields

* `file` → image file
* `filter` → one or more filters separated by commas
* `mode` → `individual` or `chain`

### Example request

```text
file   = test.jpg
filter = grayscale,invert,sharpen
mode   = chain
```

### Example result

The API returns a response containing the generated S3 URLs and processing details.

---

## CLI usage

The CLI is one of the most important parts of the project because it makes the project stand out.

### Upload with filters

```text
upload test.jpg grayscale,invert,sharpen chain
```

### Upload in individual mode

```text
upload test.jpg grayscale,invert,sharpen individual
```

### List images

```text
list
```

### Delete image

```text
delete <imageId>
```

### Show filters

```text
filters
```

### Help

```text
help
```

The CLI is built so that it can evolve into a more advanced operator console later.

---

## Filter system

Each filter is implemented as a separate class. This is done intentionally so that every filter stays independent and easy to extend.

### Why separate filter classes are used

* Each filter remains isolated
* New filters can be added without rewriting existing ones
* The service layer stays clean
* The design follows the strategy pattern

### Common filter interface

Every filter follows the same contract:

* a name
* an `apply()` method

### Current filters

#### Grayscale

Converts the image into grayscale.

#### Invert

Inverts the RGB values of each pixel.

#### Blur

Applies a convolution kernel to soften the image.

#### Sharpen

Applies a convolution kernel to enhance edges.

---

## S3 storage layout

Each uploaded image gets its own folder-like prefix in the S3 bucket.

Example:

```text
image_001/
├── 0_original.jpg
├── 1_grayscale.jpg
├── 2_invert.jpg
├── 3_sharpen.jpg
```

This structure helps keep all related outputs together.

### Why this is useful

* easy to track all versions of one image
* easy to delete a full set later
* easy to understand in the AWS console
* makes the project look more organized and professional

---

## MongoDB data model

MongoDB stores metadata only, not the image file itself.

### Example image document

```json
{
  "id": "665a1bc123",
  "name": "test.jpg",
  "width": 1920,
  "height": 1080,
  "size": 231445,
  "format": "jpg",
  "filterType": "grayscale,invert,sharpen",
  "processingMode": "CHAIN",
  "allUrls": [
    "https://bucket.s3.amazonaws.com/image_001/0_original.jpg",
    "https://bucket.s3.amazonaws.com/image_001/1_grayscale.jpg",
    "https://bucket.s3.amazonaws.com/image_001/2_invert.jpg",
    "https://bucket.s3.amazonaws.com/image_001/3_sharpen.jpg"
  ]
}
```

### Why metadata is stored in MongoDB

MongoDB is used to store the searchable and logical data around the image, while S3 stores the actual image files.

---

## Logging and tracing

The project uses console logs to track the image pipeline step by step.

Logs are printed for:

* start of processing
* loaded image dimensions
* original image upload
* each filter stage
* S3 key used for each output
* processing time for each stage
* database save confirmation
* final completion summary

These logs make it much easier to debug the pipeline and verify that every stage is working correctly.

---

## Security notes

The project avoids hardcoding secrets directly into the codebase.

### Important security steps already used

* `.env` file created for environment variables
* `.gitignore` configured to exclude secrets
* secrets referenced through placeholders in `application.properties`

### Never commit

* AWS access keys
* AWS secret keys
* MongoDB passwords
* `.env` file contents
* real production credentials

---

## Future improvements

The project is already strong, but there are several logical upgrades that can push it further.

### Possible next features

* batch upload support
* drag and drop desktop UI
* preview mode
* pipeline replay
* image version comparison
* async job queue
* background processing
* authentication for API and CLI
* more filters like brightness, contrast, edge detection, sepia, emboss
* image tagging using AI services
* pagination in `list`
* soft delete instead of permanent delete

---

## Folder checklist

Before running the project, make sure the important files are in place:

* `pom.xml`
* `application.properties`
* `.env`
* `.gitignore`
* `ImageController.java`
* `CommandLineRunnerImpl.java`
* `ImageService.java`
* `ImageProcessingService.java`
* `S3Service.java`
* `Image.java`
* `ImageRepository.java`
* `ImageResponse.java`
* `FilterType.java`
* `ProcessingMode.java`
* filter classes

---

## Final note

ImageEX is not just an upload project. It is a Java-based image processing pipeline with cloud storage, metadata persistence, a terminal interface, and extensible filter architecture. The project shows backend structure, cloud integration, and processing logic in one system.

::-:: 
