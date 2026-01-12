package dao

import util.DatabaseConnection
import model.{Meal, FoodItem}
import scala.collection.mutable.ArrayBuffer

/**
 * Data Access Object for Meal operations.
 * Handles all database interactions related to meals.
 */
object MealRepository {

  /**
   * Save a meal to database.
   * Returns the meal ID if successful.
   * @param userId ID of the user
   * @param mealName Name of the meal
   * @param date Date of the meal
   * @param foodItems List of FoodItem to include in the meal
   * @return Option[Int] containing the generated meal ID
   */
  def saveMeal(userId: Int, mealName: String, date: String, foodItems: List[FoodItem]): Option[Int] = {
    val conn = DatabaseConnection.getConnection
    conn.setAutoCommit(false)

    try {
      // Insert meal into meals table
      val mealStmt = conn.prepareStatement(
        "INSERT INTO meals (user_id, name, date) VALUES (?, ?, ?)",
        java.sql.Statement.RETURN_GENERATED_KEYS
      )
      mealStmt.setInt(1, userId)
      mealStmt.setString(2, mealName)
      mealStmt.setString(3, date)
      mealStmt.executeUpdate()

      // Get generated meal ID
      val generatedKeys = mealStmt.getGeneratedKeys
      if (generatedKeys.next()) {
        val mealId = generatedKeys.getInt(1)

        // Insert associated meal items
        val itemStmt = conn.prepareStatement(
          "INSERT INTO meal_items (meal_id, food_id, quantity) VALUES (?, ?, 1.0)"
        )

        foodItems.foreach { food =>
          itemStmt.setInt(1, mealId)
          itemStmt.setInt(2, food.id)
          itemStmt.addBatch()
        }

        itemStmt.executeBatch()
        conn.commit()

        Some(mealId)
      } else {
        conn.rollback()
        None
      }
    } catch {
      case e: Exception =>
        conn.rollback()
        println(s"Error saving meal: ${e.getMessage}")
        None
    } finally {
      conn.setAutoCommit(true)
      conn.close()
    }
  }

  /**
   * Get all meals for a user on a specific date.
   * @param userId ID of the user
   * @param date Date to filter meals
   * @return List of Meal[FoodItem] for that date
   */
  def getMealsForDate(userId: Int, date: String): List[Meal[FoodItem]] = {
    val conn = DatabaseConnection.getConnection
    val meals = ArrayBuffer[Meal[FoodItem]]()

    try {
      val stmt = conn.prepareStatement(
        "SELECT id, name, date FROM meals WHERE user_id = ? AND date = ? ORDER BY created_at"
      )
      stmt.setInt(1, userId)
      stmt.setString(2, date)

      val rs = stmt.executeQuery()

      while (rs.next()) {
        val mealId = rs.getInt("id")
        val mealName = rs.getString("name")
        val mealDate = rs.getString("date")

        val meal = new Meal[FoodItem](mealId, mealName, mealDate)

        // Load food items for this meal
        val foodItems = loadFoodItemsForMeal(mealId)
        foodItems.foreach(meal.addItem)

        meals += meal
      }

      meals.toList
    } finally {
      conn.close()
    }
  }

  /**
   * Get all meals for a user.
   * @param userId ID of the user
   * @return List of Meal[FoodItem] for the user
   */
  def getAllMealsForUser(userId: Int): List[Meal[FoodItem]] = {
    val conn = DatabaseConnection.getConnection
    val meals = ArrayBuffer[Meal[FoodItem]]()

    try {
      val stmt = conn.prepareStatement(
        "SELECT id, name, date FROM meals WHERE user_id = ? ORDER BY date DESC, created_at DESC"
      )
      stmt.setInt(1, userId)

      val rs = stmt.executeQuery()

      while (rs.next()) {
        val mealId = rs.getInt("id")
        val mealName = rs.getString("name")
        val mealDate = rs.getString("date")

        val meal = new Meal[FoodItem](mealId, mealName, mealDate)

        // Load food items for this meal
        val foodItems = loadFoodItemsForMeal(mealId)
        foodItems.foreach(meal.addItem)

        meals += meal
      }

      meals.toList
    } finally {
      conn.close()
    }
  }

  /**
   * Load all food items associated with a meal.
   * @param mealId ID of the meal
   * @return List of FoodItem for the meal
   */
  private def loadFoodItemsForMeal(mealId: Int): List[FoodItem] = {
    val conn = DatabaseConnection.getConnection
    val foods = ArrayBuffer[FoodItem]()

    try {
      val stmt = conn.prepareStatement(
        """SELECT f.* FROM food_items f
           INNER JOIN meal_items mi ON f.id = mi.food_id
           WHERE mi.meal_id = ?"""
      )
      stmt.setInt(1, mealId)

      val rs = stmt.executeQuery()

      while (rs.next()) {
        val food = FoodRepository.getFoodById(rs.getInt("id"))
        food.foreach(foods += _)
      }

      foods.toList
    } finally {
      conn.close()
    }
  }

  /**
   * Delete a meal from the database.
   * @param mealId ID of the meal to delete
   * @return true if deletion succeeded
   */
  def deleteMeal(mealId: Int): Boolean = {
    val conn = DatabaseConnection.getConnection
    conn.setAutoCommit(false)

    try {
      // Delete associated meal items first
      val itemStmt = conn.prepareStatement("DELETE FROM meal_items WHERE meal_id = ?")
      itemStmt.setInt(1, mealId)
      itemStmt.executeUpdate()

      // Delete the meal itself
      val mealStmt = conn.prepareStatement("DELETE FROM meals WHERE id = ?")
      mealStmt.setInt(1, mealId)
      val result = mealStmt.executeUpdate() > 0

      conn.commit()
      result
    } catch {
      case e: Exception =>
        conn.rollback()
        println(s"Error deleting meal: ${e.getMessage}")
        false
    } finally {
      conn.setAutoCommit(true)
      conn.close()
    }
  }

  /**
   * Get all distinct dates that have meals for a user.
   * @param userId ID of the user
   * @return List of date strings
   */
  def getDatesWithMeals(userId: Int): List[String] = {
    val conn = DatabaseConnection.getConnection
    val dates = ArrayBuffer[String]()

    try {
      val stmt = conn.prepareStatement(
        "SELECT DISTINCT date FROM meals WHERE user_id = ? ORDER BY date DESC"
      )
      stmt.setInt(1, userId)

      val rs = stmt.executeQuery()

      while (rs.next()) {
        dates += rs.getString("date")
      }

      dates.toList
    } finally {
      conn.close()
    }
  }
}
