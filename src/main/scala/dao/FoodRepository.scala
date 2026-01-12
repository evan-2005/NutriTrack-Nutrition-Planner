package dao

import util.DatabaseConnection
import model.{FoodItem, ProteinFood, CarbohydrateFood, FatFood}
import scala.collection.mutable.ArrayBuffer

/**
 * Data Access Object for FoodItem operations.
 * Handles all database interactions related to food items.
 */
object FoodRepository {

  /**
   * Get all food items from database.
   * Returns list of FoodItem instances (polymorphic based on category).
   */
  def getAllFoods: List[FoodItem] = {
    val conn = DatabaseConnection.getConnection
    val foods = ArrayBuffer[FoodItem]()

    try {
      val stmt = conn.createStatement()
      val rs = stmt.executeQuery(
        "SELECT * FROM food_items ORDER BY name"
      )

      while (rs.next()) {
        val food = createFoodFromResultSet(rs)
        foods += food
      }

      foods.toList
    } finally {
      conn.close()
    }
  }

  /**
   * Get food items by category.
   * @param category The category to filter by
   * @return List of FoodItem matching the category
   */
  def getFoodsByCategory(category: String): List[FoodItem] = {
    val conn = DatabaseConnection.getConnection
    val foods = ArrayBuffer[FoodItem]()

    try {
      val stmt = conn.prepareStatement(
        "SELECT * FROM food_items WHERE category = ? ORDER BY name"
      )
      stmt.setString(1, category)
      val rs = stmt.executeQuery()

      while (rs.next()) {
        val food = createFoodFromResultSet(rs)
        foods += food
      }

      foods.toList
    } finally {
      conn.close()
    }
  }

  /**
   * Get a food item by its ID.
   * @param id The food ID
   * @return Option[FoodItem] if found
   */
  def getFoodById(id: Int): Option[FoodItem] = {
    val conn = DatabaseConnection.getConnection

    try {
      val stmt = conn.prepareStatement(
        "SELECT * FROM food_items WHERE id = ?"
      )
      stmt.setInt(1, id)
      val rs = stmt.executeQuery()

      if (rs.next()) {
        Some(createFoodFromResultSet(rs))
      } else {
        None
      }
    } finally {
      conn.close()
    }
  }

  /**
   * Search food items by name.
   * @param searchTerm Partial or full name
   * @return List of matching FoodItem
   */
  def searchFoodsByName(searchTerm: String): List[FoodItem] = {
    val conn = DatabaseConnection.getConnection
    val foods = ArrayBuffer[FoodItem]()

    try {
      val stmt = conn.prepareStatement(
        "SELECT * FROM food_items WHERE name LIKE ? ORDER BY name"
      )
      stmt.setString(1, s"%$searchTerm%")
      val rs = stmt.executeQuery()

      while (rs.next()) {
        val food = createFoodFromResultSet(rs)
        foods += food
      }

      foods.toList
    } finally {
      conn.close()
    }
  }

  /**
   * Add a new food item to database.
   * @param name Name of the food
   * @param calories Calories per serving
   * @param protein Protein grams
   * @param carbs Carbohydrates grams
   * @param fat Fat grams
   * @param category Food category
   * @param fiber Fiber grams (optional)
   * @param saturatedFat Saturated fat grams (optional)
   * @param userId Optional user ID if food is user-specific
   * @return Option[FoodItem] with generated ID
   */
  def addFood(name: String, calories: Double, protein: Double, carbs: Double,
              fat: Double, category: String, fiber: Double = 0.0,
              saturatedFat: Double = 0.0, userId: Option[Int] = None): Option[FoodItem] = {
    val conn = DatabaseConnection.getConnection

    try {
      val stmt = conn.prepareStatement(
        """INSERT INTO food_items (name, calories, protein, carbs, fat, category, fiber, saturated_fat, user_id)
           VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
        java.sql.Statement.RETURN_GENERATED_KEYS
      )
      stmt.setString(1, name)
      stmt.setDouble(2, calories)
      stmt.setDouble(3, protein)
      stmt.setDouble(4, carbs)
      stmt.setDouble(5, fat)
      stmt.setString(6, category)
      stmt.setDouble(7, fiber)
      stmt.setDouble(8, saturatedFat)
      userId match {
        case Some(id) => stmt.setInt(9, id)
        case None => stmt.setNull(9, java.sql.Types.INTEGER)
      }

      stmt.executeUpdate()

      // Retrieve generated ID for new food
      val generatedKeys = stmt.getGeneratedKeys
      if (generatedKeys.next()) {
        val id = generatedKeys.getInt(1)
        Some(createFood(id, name, calories, protein, carbs, fat, category, fiber, saturatedFat))
      } else {
        None
      }
    } finally {
      conn.close()
    }
  }

  /**
   * Update an existing food item in database.
   * @return true if update succeeded
   */
  def updateFood(id: Int, name: String, calories: Double, protein: Double,
                 carbs: Double, fat: Double, category: String,
                 fiber: Double = 0.0, saturatedFat: Double = 0.0): Boolean = {
    val conn = DatabaseConnection.getConnection

    try {
      val stmt = conn.prepareStatement(
        """UPDATE food_items
           SET name = ?, calories = ?, protein = ?, carbs = ?, fat = ?,
               category = ?, fiber = ?, saturated_fat = ?
           WHERE id = ?"""
      )
      stmt.setString(1, name)
      stmt.setDouble(2, calories)
      stmt.setDouble(3, protein)
      stmt.setDouble(4, carbs)
      stmt.setDouble(5, fat)
      stmt.setString(6, category)
      stmt.setDouble(7, fiber)
      stmt.setDouble(8, saturatedFat)
      stmt.setInt(9, id)

      val rows = stmt.executeUpdate()
      println(s"Updated $rows rows for food ID $id")
      rows > 0
    } catch {
      case e: Exception =>
        e.printStackTrace()
        println(s"Error updating food: ${e.getMessage}")
        false
    } finally {
      conn.close()
    }
  }

  /**
   * Delete a food item if not referenced in any meals.
   * @return true if deletion succeeded
   */
  def deleteFood(id: Int): Boolean = {
    val conn = DatabaseConnection.getConnection

    try {
      // Check if food is used in any meals
      val checkStmt = conn.prepareStatement(
        "SELECT COUNT(*) FROM meal_items WHERE food_id = ?"
      )
      checkStmt.setInt(1, id)
      val rs = checkStmt.executeQuery()
      rs.next()
      val usageCount = rs.getInt(1)

      if (usageCount > 0) {
        println(s"Cannot delete food ID $id - used in $usageCount meals")
        return false
      }

      // Delete the food item
      val stmt = conn.prepareStatement("DELETE FROM food_items WHERE id = ?")
      stmt.setInt(1, id)
      val rows = stmt.executeUpdate()
      println(s"Deleted $rows rows for food ID $id")
      rows > 0
    } catch {
      case e: Exception =>
        e.printStackTrace()
        println(s"Error deleting food: ${e.getMessage}")
        false
    } finally {
      conn.close()
    }
  }

  /**
   * Helper method to create FoodItem from ResultSet.
   */
  private def createFoodFromResultSet(rs: java.sql.ResultSet): FoodItem = {
    createFood(
      rs.getInt("id"),
      rs.getString("name"),
      rs.getDouble("calories"),
      rs.getDouble("protein"),
      rs.getDouble("carbs"),
      rs.getDouble("fat"),
      rs.getString("category"),
      rs.getDouble("fiber"),
      rs.getDouble("saturated_fat")
    )
  }

  /**
   * Factory method to create appropriate FoodItem subclass based on category.
   */
  private def createFood(id: Int, name: String, calories: Double, protein: Double,
                         carbs: Double, fat: Double, category: String,
                         fiber: Double, saturatedFat: Double): FoodItem = {
    category match {
      case "Protein" =>
        new ProteinFood(id, name, calories, protein, carbs, fat)
      case "Carbohydrate" =>
        new CarbohydrateFood(id, name, calories, protein, carbs, fat, fiber)
      case "Fat" =>
        new FatFood(id, name, calories, protein, carbs, fat, saturatedFat)
      case _ =>
        new ProteinFood(id, name, calories, protein, carbs, fat)  // Default
    }
  }
}
