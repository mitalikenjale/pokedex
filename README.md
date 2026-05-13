A simple full-stack Pokédex app built using Spring Boot for backend and HTML/CSS/JavaScript for frontend. It fetches Pokémon data from the public PokéAPI and displays it in a clean, interactive UI.

#Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Caching | Caffeine Cache |
| HTTP Client | Spring RestTemplate |
| Build Tool | Maven |
| Frontend | HTML5 · CSS3 · Vanilla JavaScript |
| Fonts | Google Fonts — Bebas Neue, DM Sans |

#Backend
REST API for Pokémon data
Fast caching using Caffeine
Clean error handling (JSON responses)
Input validation
Cache stats & management endpoints
Health check endpoint

#Frontend
Search Pokémon by name or ID
Autocomplete suggestions
Pokémon details (stats, types, abilities, sprites)
Shiny toggle switch
Dynamic UI styling based on Pokémon type
Quick popular Pokémon shortcuts

##Project Structure

src/
 ├── main/
 │   ├── java/com/pokedex/
 │   │   ├── controller
 │   │   ├── service
 │   │   ├── client
 │   │   ├── model
 │   │   ├── config
 │   │   └── exception
 │   └── resources/
 │       ├── static/   (frontend)
 │       └── application.properties
 └── test/

##API Endpoints
Pokémon APIs
  GET /api/v1/pokemon/{name|id} → Get Pokémon details
  GET /api/v1/pokemon/names → Get all Pokémon names (autocomplete)
  GET /api/v1/pokemon/health → Health check

Cache APIs
 GET /api/v1/cache/stats → Cache statistics
 DELETE /api/v1/cache/{name} → Clear specific cache
 DELETE /api/v1/cache → Clear all caches

##Run Project
 Requirements
  -Java 17+
  -Maven

  #Steps
   git clone https://github.com/your-actual-username/pokedex.git
   
  cd pokedex
  mvn spring-boot:run

  #Open
  http://localhost:8080
  