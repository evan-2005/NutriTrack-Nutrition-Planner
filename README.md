# NutriTrack - Nutrition Tracking Application

A comprehensive JavaFX-based nutrition tracking application built with Scala 3, designed to help users monitor their daily food intake, set nutrition goals, and visualize their dietary patterns.

<img src="src/main/resources/NutriTrack.png" alt="NutriTrack Logo" width="200"/>

##  Features

### Core Functionality
- **User Authentication** - Secure login and registration system
- **Dashboard** - Real-time nutrition overview with progress tracking
- **Meal Tracking** - Log daily meals with multiple food items
- **Food Database** - Comprehensive database with 16 default foods + custom food creation
- **Nutrition Goals** - Set and track daily calorie, protein, carbs, and fat targets
- **Statistics & Analytics** - Visual charts showing 7-day and 30-day nutrition trends
- **Weight Forecasting** - Calculate TDEE and predict future weight changes
- **Account Management** - View profile and activity statistics

### Advanced Features
- **Multi-Tab Navigation** - 9 intuitive tabs for easy access to all features
- **Date-Based Filtering** - View meals and statistics for any date
- **Moving Average Trends** - Smoothed calorie trend visualization
- **Macronutrient Distribution** - Color-coded charts (Green=Protein, Orange=Carbs, Red=Fat)
- **BMI Calculator** - Automatic BMI calculation with category classification
- **Activity Level Support** - Sedentary to Very Active levels for accurate TDEE

## 🛠️ Technology Stack

- **Language**: Scala 3.5.2
- **UI Framework**: ScalaFX 21 (implemented via JavaFX 22.0.2)
- **UI Components**: JavaFX Controls, Charts, FXML
- **Database**: SQLite 3.47.1.0 with JDBC
- **Build Tool**: SBT 1.10.2
- **Architecture**: Model-View-Controller (MVC)
- **Design Pattern**: FXML-based declarative UI

##  Prerequisites

- Java Development Kit (JDK) 17 or higher
- SBT (Scala Build Tool) 1.10.x
- Operating System: Windows, macOS, or Linux

##  Installation

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/nutritrack.git
cd nutritrack
```

### 2. Verify Prerequisites
```bash
java -version    # Should show JDK 17+
sbt --version    # Should show SBT 1.10.x
```

### 3. Compile the Project
```bash
sbt clean compile
```

### 4. Run the Application
```bash
sbt run
```
## UML Class Diagram

The following diagram illustrates the architecture of NutriTrack, including models, controllers, DAOs, and utilities.

![UML Diagram](src/main/resources/OOP%20UML.jpeg)
##  Project Structure
```
nutritrack/
├── src/
│   ├── main/
│   │   ├── scala/
│   │   │   ├── MainApp.scala           # Application entry point
│   │   │   ├── controller/             # UI Controllers
│   │   │   │   ├── LoginController.scala
│   │   │   │   ├── DashboardController.scala
│   │   │   │   ├── MealController.scala
│   │   │   │   ├── FoodController.scala
│   │   │   │   ├── GoalController.scala
│   │   │   │   ├── StatisticsController.scala
│   │   │   │   ├── ForecastingController.scala
│   │   │   │   └── AccountController.scala
│   │   │   ├── model/                  # Data Models
│   │   │   │   ├── User.scala
│   │   │   │   ├── FoodItem.scala
│   │   │   │   ├── Meal.scala
│   │   │   │   └── NutritionGoal.scala
│   │   │   ├── dao/                    # Data Access Objects
│   │   │   │   ├── UserRepository.scala
│   │   │   │   ├── FoodRepository.scala
│   │   │   │   └── MealRepository.scala
│   │   │   └── util/                   # Utilities
│   │   │       └── DatabaseConnection.scala
│   │   └── resources/                  # FXML & Assets
│   │       ├── *.fxml                  # UI Layouts
│   │       ├── styles.css              # Application Styling
│   │       └── *.png                   # Images/Icons
│   └── test/
│       └── scala/                      # Unit Tests
├── build.sbt                           # Build Configuration
├── README.md                           # This File
└── nutritrack.db                       # SQLite Database (auto-generated)
```

##  Database Schema

### Users Table
```sql
CREATE TABLE users (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  username TEXT UNIQUE NOT NULL,
  email TEXT UNIQUE NOT NULL,
  password TEXT NOT NULL,
  created_at TEXT DEFAULT CURRENT_TIMESTAMP
)
```

### Food Items Table
```sql
CREATE TABLE food_items (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  calories REAL NOT NULL,
  protein REAL NOT NULL,
  carbs REAL NOT NULL,
  fat REAL NOT NULL,
  category TEXT NOT NULL,
  fiber REAL DEFAULT 0,
  saturated_fat REAL DEFAULT 0
)
```

### Meals Table
```sql
CREATE TABLE meals (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL,
  name TEXT NOT NULL,
  date TEXT NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
)
```

### Nutrition Goals Table
```sql
CREATE TABLE nutrition_goals (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL,
  target_calories REAL NOT NULL,
  target_protein REAL NOT NULL,
  target_carbs REAL NOT NULL,
  target_fat REAL NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
)
```

##  Usage Guide

### Getting Started
1. **Register**: Create a new account with username, email, and password
2. **Login**: Sign in with your credentials
3. **Set Goals**: Navigate to the Goals tab to set your nutrition targets
4. **Add Foods**: Use the Foods tab to add custom foods to the database
5. **Log Meals**: Track your daily meals from the Dashboard or Meals tab
6. **View Stats**: Check Statistics tab for visual insights into your nutrition

### Key Features

#### Dashboard
- View today's nutrition summary
- Track progress toward daily goals with visual progress bars
- Quick access to add meals
- See all meals logged for the selected date

#### Meals Tab
- View complete meal history
- Filter meals by date
- Create new meals with multiple food items
- Edit or delete existing meals
- See total calories and macros for each meal

#### Foods Tab
- Browse 16 pre-loaded common foods
- Search foods by name
- Filter by category (Protein, Carbohydrate, Fat)
- Add custom foods with complete nutrition info
- Edit or delete custom foods

#### Statistics Tab
- View 7-day, 30-day or 90-day nutrition trends
- Daily Calories bar chart
- Macronutrients distribution (Protein/Carbs/Fat)
- Calorie trends with moving average
- Summary statistics cards

#### Forecasting Tab
- Calculate Total Daily Energy Expenditure (TDEE)
- Get weight predictions for 1 and 3 months
- See time required to reach goal weight
- Receive personalized recommendations
- Based on Harris-Benedict formula

##  Scientific Calculations

### BMI (Body Mass Index)
```
BMI = weight (kg) / (height (m))²
```

### TDEE (Total Daily Energy Expenditure)
```
Basal Metabolic Rate (BMR):
  Men: 88.362 + (13.397 × weight) + (4.799 × height) − (5.677 × age)
  Women: 447.593 + (9.247 × weight) + (3.098 × height) − (4.330 × age)

TDEE = BMR × Activity Multiplier
  Sedentary: 1.2
  Lightly Active: 1.375
  Moderately Active: 1.55
  Very Active: 1.725
  Extra Active: 1.9
```

### Weight Change Prediction
```
Daily Deficit/Surplus = TDEE - Average Daily Intake
Weekly Weight Change = (Daily Deficit × 7) / 7700 kcal per kg
```

##  Color Scheme

- **Primary Blue**: `#3498db` - Action buttons, active states
- **Dark Gray**: `#2c3e50` - Navigation bar, headers
- **Green**: `#2ecc71` - Protein indicator, success messages
- **Orange**: `#f39c12` - Carbs indicator
- **Red**: `#e74c3c` - Fat indicator, danger actions
- **Light Gray**: `#f5f5f5` - Background

##  Troubleshooting

### Application Won't Start
- Ensure JDK 17+ is installed: `java -version`
- Clean and recompile: `sbt clean compile`
- Check for port conflicts if database is locked

### Database Errors
- Delete `nutritrack.db` file and restart (will create fresh database)
- Ensure write permissions in application directory

### UI Not Loading
- Verify all FXML files are in `src/main/resources/`
- Check console for specific error messages
- Ensure JavaFX dependencies are correctly loaded

##  Default Credentials

For testing purposes, you can create a new account or use:
- **Username**: (create your own)
- **Password**: (create your own)

##  Author

**Evan Lo 23026842**  
Sunway University   
Object-Oriented Programming Final Project  

##  Support

For issues or questions regarding this project:
- Contact: 23026842@imail.sunway.edu.my

---

**NutriTrack** - Track Your Nutrition, Transform Your Health 
