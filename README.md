# 🍳 Recipe API

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen?style=for-the-badge&logo=spring)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue?style=for-the-badge&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Build-red?style=for-the-badge&logo=apache-maven)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

**A powerful and feature-rich RESTful API for managing and searching recipes with advanced filtering, pagination, and nutritional information.**

[Features](#-features) • [Quick Start](#-quick-start) • [API Documentation](#-api-documentation) • [Tech Stack](#-tech-stack) • [Configuration](#-configuration)

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Prerequisites](#-prerequisites)
- [Quick Start](#-quick-start)
- [API Documentation](#-api-documentation)
- [Database Schema](#-database-schema)
- [Configuration](#-configuration)
- [Project Structure](#-project-structure)
- [Testing](#-testing)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🌟 Overview

The **Recipe API** is a production-ready Spring Boot application designed to manage and search through a comprehensive collection of recipes. Built with modern Java technologies, it provides a robust backend solution for recipe management applications, food blogs, or culinary platforms.

### Why Recipe API?

- ✅ **Advanced Search**: Multi-criteria search with support for title, cuisine, rating, time, and calories
- ✅ **Smart Filtering**: Range-based filtering with operators (`>`, `<`, `>=`, `<=`, `=`)
- ✅ **Pagination Support**: Efficient data retrieval with customizable page sizes
- ✅ **Nutritional Data**: JSONB storage for flexible nutritional information
- ✅ **Auto-Loading**: Automatic database initialization from JSON files
- ✅ **API Documentation**: Interactive Swagger UI for easy testing
- ✅ **CORS Enabled**: Ready for frontend integration
- ✅ **Production Ready**: Comprehensive logging, error handling, and optimizations

---

## ✨ Features

### 🔍 Advanced Search & Filtering

- **Multi-criteria Search**: Search by title, cuisine, rating, cooking time, and calories
- **Range Queries**: Support for operators like `>100`, `<500`, `>=4.5`, `<=30`
- **Case-Insensitive**: All text searches are case-insensitive
- **Flexible Filtering**: Combine multiple filters for precise results

### 📊 Pagination & Sorting

- **Customizable Pagination**: Control page size (max 100 items per page)
- **Smart Sorting**: Results sorted by rating in descending order
- **Metadata Included**: Total items, total pages, current page info

### 🗄️ Database Features

- **PostgreSQL Integration**: Robust relational database with JSONB support
- **Optimized Indexes**: Database indexes on cuisine, rating, and total_time
- **Batch Processing**: Efficient bulk inserts with Hibernate batching
- **Auto-initialization**: Loads recipes from JSON on startup

### 📱 API Features

- **RESTful Design**: Clean and intuitive API endpoints
- **Swagger Documentation**: Interactive API documentation at `/swagger-ui.html`
- **CORS Support**: Configurable cross-origin resource sharing
- **Health Check**: Endpoint to verify API status
- **Comprehensive Logging**: Detailed request/response logging

---

## 🛠️ Tech Stack

### Core Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 17 | Programming Language |
| **Spring Boot** | 3.2.0 | Application Framework |
| **Spring Data JPA** | 3.2.0 | Data Access Layer |
| **PostgreSQL** | Latest | Primary Database |
| **H2 Database** | Latest | Testing Database |
| **Maven** | 3.9.11 | Build Tool |

### Key Dependencies

- **Lombok**: Reduces boilerplate code
- **Jackson**: JSON processing
- **Hypersistence Utils**: JSONB support for PostgreSQL
- **SpringDoc OpenAPI**: Swagger documentation (v2.3.0)
- **Spring Validation**: Input validation
- **SLF4J**: Logging framework

---

## 📦 Prerequisites

Before running the Recipe API, ensure you have:

- ☕ **Java 17** or higher ([Download](https://adoptium.net/))
- 🐘 **PostgreSQL 12+** ([Download](https://www.postgresql.org/download/))
- 🔧 **Maven 3.6+** (or use included wrapper)
- 📝 **Git** (optional, for cloning)

---

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/recipe-api.git
cd recipe-api
```

### 2. Setup PostgreSQL Database

```sql
-- Create database
CREATE DATABASE recipe_db;

-- Create user (optional)
CREATE USER recipe_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE recipe_db TO recipe_user;
```

### 3. Configure Application

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/recipe_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 4. Build the Project

```bash
# Using Maven wrapper (recommended)
./mvnw clean install

# Or using system Maven
mvn clean install
```

### 5. Run the Application

```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or using system Maven
mvn spring-boot:run

# Or run the JAR directly
java -jar target/recipe-api-1.0.0.jar
```

### 6. Verify Installation

Open your browser and navigate to:

- **API Health Check**: http://localhost:8080/api/recipes/health
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

---

## 📚 API Documentation

### Base URL

```
http://localhost:8080/api/recipes
```

### Endpoints Overview

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/recipes` | Get all recipes with pagination |
| `GET` | `/api/recipes/search` | Search recipes with filters |
| `GET` | `/api/recipes/{id}` | Get recipe by ID |
| `GET` | `/api/recipes/health` | Health check endpoint |

---

### 1️⃣ Get All Recipes

Retrieve all recipes with pagination and sorting.

**Endpoint:** `GET /api/recipes`

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `page` | integer | 1 | Page number (starts from 1) |
| `limit` | integer | 10 | Items per page (max: 100) |

**Example Request:**

```bash
curl -X GET "http://localhost:8080/api/recipes?page=1&limit=10"
```

**Example Response:**

```json
{
  "data": [
    {
      "id": 1,
      "title": "Classic Margherita Pizza",
      "cuisine": "Italian",
      "rating": 4.8,
      "prep_time": 20,
      "cook_time": 15,
      "total_time": 35,
      "description": "Traditional Italian pizza with fresh mozzarella and basil",
      "nutrients": {
        "calories": "250 kcal",
        "protein": "12g",
        "carbs": "30g",
        "fat": "10g"
      },
      "serves": "4 people"
    }
  ],
  "count": 10,
  "currentPage": 1,
  "pageSize": 10,
  "totalItems": 150,
  "totalPages": 15
}
```

---

### 2️⃣ Search Recipes

Advanced search with multiple filter criteria.

**Endpoint:** `GET /api/recipes/search`

**Query Parameters:**

| Parameter | Type | Required | Description | Example |
|-----------|------|----------|-------------|---------|
| `title` | string | No | Search by recipe title | `pizza` |
| `cuisine` | string | No | Filter by cuisine type | `Italian` |
| `rating` | string | No | Filter by rating (supports operators) | `>=4.5` |
| `total_time` | string | No | Filter by total time in minutes | `<60` |
| `calories` | string | No | Filter by calories | `<=500` |

**Supported Operators:**

- `>` - Greater than
- `<` - Less than
- `>=` - Greater than or equal to
- `<=` - Less than or equal to
- `=` - Equal to (or just the number)

**Example Requests:**

```bash
# Search for Italian recipes
curl -X GET "http://localhost:8080/api/recipes/search?cuisine=Italian"

# Search for quick recipes (under 30 minutes) with high rating
curl -X GET "http://localhost:8080/api/recipes/search?total_time=<30&rating=>=4.5"

# Search for low-calorie pasta dishes
curl -X GET "http://localhost:8080/api/recipes/search?title=pasta&calories=<500"

# Complex search: Italian pizza under 45 minutes, rating above 4.0
curl -X GET "http://localhost:8080/api/recipes/search?title=pizza&cuisine=Italian&total_time=<=45&rating=>4.0"
```

**Example Response:**

```json
{
  "data": [
    {
      "id": 5,
      "title": "Quick Pasta Carbonara",
      "cuisine": "Italian",
      "rating": 4.7,
      "prep_time": 10,
      "cook_time": 15,
      "total_time": 25,
      "description": "Creamy pasta with bacon and parmesan",
      "nutrients": {
        "calories": "450 kcal",
        "protein": "18g",
        "carbs": "45g",
        "fat": "22g"
      },
      "serves": "2 people"
    }
  ],
  "count": 1
}
```

---

### 3️⃣ Get Recipe by ID

Retrieve detailed information about a specific recipe.

**Endpoint:** `GET /api/recipes/{id}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `id` | integer | Yes | Recipe ID |

**Example Request:**

```bash
curl -X GET "http://localhost:8080/api/recipes/1"
```

**Example Response:**

```json
{
  "id": 1,
  "title": "Classic Margherita Pizza",
  "cuisine": "Italian",
  "rating": 4.8,
  "prep_time": 20,
  "cook_time": 15,
  "total_time": 35,
  "description": "Traditional Italian pizza with fresh mozzarella and basil",
  "nutrients": {
    "calories": "250 kcal",
    "protein": "12g",
    "carbs": "30g",
    "fat": "10g",
    "fiber": "2g",
    "sugar": "3g"
  },
  "serves": "4 people"
}
```

---

### 4️⃣ Health Check

Check if the API is running.

**Endpoint:** `GET /api/recipes/health`

**Example Request:**

```bash
curl -X GET "http://localhost:8080/api/recipes/health"
```

**Example Response:**

```
Recipe API is running!
```

---

## 🗃️ Database Schema

### Recipe Table

```sql
CREATE TABLE recipes (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    cuisine VARCHAR(100),
    rating DOUBLE PRECISION,
    prep_time INTEGER,
    cook_time INTEGER,
    total_time INTEGER,
    description TEXT,
    nutrients JSONB,
    serves VARCHAR(100),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- Indexes for optimized queries
CREATE INDEX idx_recipes_cuisine ON recipes(cuisine);
CREATE INDEX idx_recipes_rating ON recipes(rating);
CREATE INDEX idx_recipes_total_time ON recipes(total_time);
```

### Sample Recipe Data

The application automatically loads recipes from `src/main/resources/recipes.json` on startup if the database is empty.

---

## ⚙️ Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/recipe_db
spring.datasource.username=postgres
spring.datasource.password=your_password

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# CORS Configuration
app.cors.allowed-origins=http://localhost:3000,http://localhost:4200

# Recipe Data Loading
app.recipe.json-file-path=classpath:recipes.json
app.recipe.load-on-startup=true

# Pagination
app.pagination.default-page-size=10
app.pagination.max-page-size=100

# Logging
logging.level.com.recipe.api=DEBUG
```

### Environment Variables

You can override properties using environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/recipe_db
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
export SERVER_PORT=8080
```

---

## 📁 Project Structure

```
recipe-api/
├── src/
│   ├── main/
│   │   ├── java/com/recipe/api/
│   │   │   ├── ApiApplication.java          # Main application class
│   │   │   ├── config/
│   │   │   │   └── CorsConfig.java          # CORS configuration
│   │   │   ├── controller/
│   │   │   │   └── RecipeController.java    # REST endpoints
│   │   │   ├── dto/
│   │   │   │   ├── RecipeDTO.java           # Recipe data transfer object
│   │   │   │   ├── PaginatedResponse.java   # Pagination wrapper
│   │   │   │   └── SearchResponse.java      # Search response wrapper
│   │   │   ├── Model/
│   │   │   │   └── Recipe.java              # Recipe entity
│   │   │   ├── repository/
│   │   │   │   └── RecipeRepository.java    # Data access layer
│   │   │   └── service/
│   │   │       ├── RecipeService.java       # Business logic
│   │   │       ├── RecipeSpecification.java # Query specifications
│   │   │       └── DataLoaderService.java   # JSON data loader
│   │   └── resources/
│   │       ├── application.properties       # Configuration
│   │       └── recipes.json                 # Sample recipe data
│   └── test/
│       ├── java/                            # Test classes
│       └── resources/
│           └── application-test.properties  # Test configuration
├── target/                                  # Build output
├── pom.xml                                  # Maven dependencies
├── mvnw                                     # Maven wrapper (Unix)
├── mvnw.cmd                                 # Maven wrapper (Windows)
└── README.md                                # This file
```

---

## 🧪 Testing

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=RecipeServiceTest
```

### Test Coverage

The project includes:
- Unit tests for service layer
- Integration tests for repository layer
- Controller tests with MockMvc

---

## 🔧 Development

### Running in Development Mode

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Building for Production

```bash
./mvnw clean package -DskipTests
java -jar target/recipe-api-1.0.0.jar
```

### Docker Support (Optional)

Create a `Dockerfile`:

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp
COPY target/recipe-api-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:

```bash
docker build -t recipe-api .
docker run -p 8080:8080 recipe-api
```

---

## 🎯 Use Cases

This API is perfect for:

- 🍽️ **Recipe Management Apps**: Mobile or web applications for managing recipes
- 📱 **Food Blogs**: Backend for culinary websites and blogs
- 🥗 **Meal Planning**: Applications that help users plan meals
- 🏋️ **Fitness Apps**: Integration with nutrition tracking applications
- 👨‍🍳 **Cooking Platforms**: Educational cooking platforms
- 🍴 **Restaurant Systems**: Menu management systems

---

## 🚀 Performance Optimizations

- **Database Indexing**: Optimized indexes on frequently queried columns
- **Batch Processing**: Hibernate batch inserts for bulk operations
- **Connection Pooling**: HikariCP for efficient database connections
- **Lazy Loading**: JPA lazy loading for related entities
- **Query Optimization**: Specification pattern for dynamic queries
- **Caching Ready**: Structure supports Spring Cache integration

---

## 🔐 Security Considerations

For production deployment, consider:

- ✅ Add Spring Security for authentication/authorization
- ✅ Implement rate limiting
- ✅ Use HTTPS/TLS encryption
- ✅ Sanitize user inputs
- ✅ Implement API key authentication
- ✅ Add request validation
- ✅ Configure proper CORS policies
- ✅ Use environment variables for sensitive data

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Your Name**

- GitHub: [@yourusername](https://github.com/yourusername)
- LinkedIn: [Your LinkedIn](https://linkedin.com/in/yourprofile)
- Email: your.email@example.com

---

## 🙏 Acknowledgments

- Spring Boot team for the amazing framework
- PostgreSQL community for the robust database
- All contributors and users of this API

---

## 📞 Support

If you have any questions or need help, please:

- 📧 Open an issue on GitHub
- 💬 Start a discussion in the Discussions tab
- 📖 Check the [Wiki](https://github.com/yourusername/recipe-api/wiki) for detailed guides

---

<div align="center">

**⭐ If you find this project useful, please consider giving it a star! ⭐**

Made with ❤️ and ☕

</div>

