package util

import java.sql.{Connection, DriverManager, Statement}

/**
 * Singleton object for managing database connections.
 * Provides connection pooling and initialization methods.
 */
object DatabaseConnection {

  private val url = "jdbc:sqlite:nutritrack.db"

  /**
   * Open a new connection to the database.
   */
  def getConnection: Connection = {
    DriverManager.getConnection(url)
  }

  /**
   * Initialize the database schema.
   * Creates all necessary tables if they don't exist.
   */
  def initializeDatabase(): Unit = {
    val conn = getConnection
    val stmt = conn.createStatement()

    try {
      // Create users table
      stmt.execute("""
        CREATE TABLE IF NOT EXISTS users (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          username TEXT UNIQUE NOT NULL,
          email TEXT UNIQUE NOT NULL,
          password TEXT NOT NULL,
          created_at TEXT DEFAULT CURRENT_TIMESTAMP
        )
      """)

      // Create nutrition_goals table
      stmt.execute("""
        CREATE TABLE IF NOT EXISTS nutrition_goals (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          user_id INTEGER NOT NULL,
          target_calories REAL NOT NULL,
          target_protein REAL NOT NULL,
          target_carbs REAL NOT NULL,
          target_fat REAL NOT NULL,
          created_at TEXT DEFAULT CURRENT_TIMESTAMP,
          FOREIGN KEY (user_id) REFERENCES users(id)
        )
      """)

      // Create food_items table
      stmt.execute("""
        CREATE TABLE IF NOT EXISTS food_items (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          name TEXT NOT NULL,
          calories REAL NOT NULL,
          protein REAL NOT NULL,
          carbs REAL NOT NULL,
          fat REAL NOT NULL,
          category TEXT NOT NULL,
          fiber REAL DEFAULT 0,
          saturated_fat REAL DEFAULT 0,
          user_id INTEGER,
          created_at TEXT DEFAULT CURRENT_TIMESTAMP,
          FOREIGN KEY (user_id) REFERENCES users(id)
        )
      """)

      // Create meals table
      stmt.execute("""
        CREATE TABLE IF NOT EXISTS meals (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          user_id INTEGER NOT NULL,
          name TEXT NOT NULL,
          date TEXT NOT NULL,
          created_at TEXT DEFAULT CURRENT_TIMESTAMP,
          FOREIGN KEY (user_id) REFERENCES users(id)
        )
      """)

      // Create meal_items junction table
      stmt.execute("""
        CREATE TABLE IF NOT EXISTS meal_items (
          meal_id INTEGER NOT NULL,
          food_id INTEGER NOT NULL,
          quantity REAL DEFAULT 1.0,
          PRIMARY KEY (meal_id, food_id),
          FOREIGN KEY (meal_id) REFERENCES meals(id),
          FOREIGN KEY (food_id) REFERENCES food_items(id)
        )
      """)

      // Insert default food items if table is empty
      val rs = stmt.executeQuery("SELECT COUNT(*) as count FROM food_items")
      if (rs.next() && rs.getInt("count") == 0) {
        insertDefaultFoods(stmt)
      }

      println("Database initialized successfully!")

    } finally {
      stmt.close()
      conn.close()
    }
  }

  /**
   * Insert default food items into the database.
   */
  private def insertDefaultFoods(stmt: Statement): Unit = {
    val defaultFoods = List(
      // Protein foods
      ("Chicken Breast", 165, 31, 0, 3.6, "Protein", 0, 1.0),
      ("Salmon", 206, 22, 0, 12, "Protein", 0, 2.5),
      ("Greek Yogurt", 100, 10, 3.6, 4.0, "Protein", 0, 2.5),
      ("Eggs", 155, 13, 1.1, 11, "Protein", 0, 3.3),
      ("Tofu", 76, 8, 1.9, 4.8, "Protein", 0, 0.7),
      ("Turkey Breast", 135, 29, 0, 1.0, "Protein", 0, 0.3),
      ("Cottage Cheese", 98, 11, 3.4, 4.3, "Protein", 0, 2.7),
      ("Tuna", 132, 28, 0, 1.0, "Protein", 0, 0.2),

      // Carbohydrate foods
      ("Brown Rice", 112, 2.6, 24, 0.9, "Carbohydrate", 1.8, 0.2),
      ("Oatmeal", 389, 17, 66, 7, "Carbohydrate", 10.6, 1.2),
      ("Sweet Potato", 86, 1.6, 20, 0.1, "Carbohydrate", 3.0, 0.0),
      ("Quinoa", 120, 4.4, 21, 1.9, "Carbohydrate", 2.8, 0.2),
      ("Whole Wheat Bread", 247, 13, 41, 3.4, "Carbohydrate", 6.0, 0.6),
      ("Banana", 89, 1.1, 23, 0.3, "Carbohydrate", 2.6, 0.0),
      ("Apple", 52, 0.3, 14, 0.2, "Carbohydrate", 2.4, 0.0),
      ("Lentils", 116, 9, 20, 0.4, "Carbohydrate", 7.9, 0.0),
      ("Chickpeas", 164, 9, 27, 2.6, "Carbohydrate", 7.6, 0.3),
      ("Whole Grain Pasta", 131, 5, 25, 1.1, "Carbohydrate", 3.0, 0.3),

      // Fat foods
      ("Avocado", 160, 2, 8.5, 15, "Fat", 6.7, 2.1),
      ("Almonds", 579, 21, 22, 50, "Fat", 12.5, 3.8),
      ("Olive Oil", 884, 0, 0, 100, "Fat", 0, 13.8),
      ("Peanut Butter", 588, 25, 20, 50, "Fat", 6.0, 10.0),
      ("Chia Seeds", 486, 17, 42, 31, "Fat", 34.4, 3.3),
      ("Walnuts", 654, 15, 14, 65, "Fat", 6.7, 6.1),
      ("Coconut Oil", 862, 0, 0, 100, "Fat", 0, 87),
      ("Flax Seeds", 534, 18, 29, 42, "Fat", 27.3, 3.7),
      ("Dark Chocolate (70%)", 598, 7.8, 46, 43, "Fat", 11, 24),
      ("Peanuts", 567, 26, 16, 49, "Fat", 8.5, 7.0)
    )

    defaultFoods.foreach { case (name, cal, prot, carb, fat, cat, fiber, satFat) =>
      stmt.execute(s"""
        INSERT INTO food_items (name, calories, protein, carbs, fat, category, fiber, saturated_fat)
        VALUES ('$name', $cal, $prot, $carb, $fat, '$cat', $fiber, $satFat)
      """)
    }

    println("Extended default food items inserted!")
  }

  /**
   * Test database connection.
   */
  def testConnection(): Boolean = {
    try {
      val conn = getConnection
      conn.close()
      true
    } catch {
      case e: Exception =>
        println(s"Database connection failed: ${e.getMessage}")
        false
    }
  }
}
