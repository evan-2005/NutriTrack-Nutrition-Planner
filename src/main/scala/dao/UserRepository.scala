package dao

import util.DatabaseConnection
import model.{NormalUser, NutritionGoal}
import java.sql.ResultSet

/**
 * Data Access Object for User operations.
 * Handles all database interactions related to users.
 */
object UserRepository {

  /**
   * Authenticate user with username and password.
   * Returns Some(NormalUser) if successful, None otherwise.
   * @param username User's username
   * @param password User's password
   * @return Option[NormalUser]
   */
  def authenticate(username: String, password: String): Option[NormalUser] = {
    val conn = DatabaseConnection.getConnection
    try {
      val stmt = conn.prepareStatement(
        "SELECT * FROM users WHERE username = ? AND password = ?"
      )
      stmt.setString(1, username)
      stmt.setString(2, password)

      val rs = stmt.executeQuery()
      if (rs.next()) {
        val user = NormalUser(
          rs.getInt("id"),
          rs.getString("username"),
          rs.getString("email"),
          rs.getString("password")
        )

        // Load user's nutrition goal if exists
        loadNutritionGoal(user.id).foreach(user.setNutritionGoal)

        Some(user)
      } else {
        None
      }
    } finally {
      conn.close()
    }
  }

  /**
   * Register a new user.
   * Returns Some(NormalUser) if successful, None if username/email already exists.
   * @param username Desired username
   * @param email User email
   * @param password User password
   * @return Option[NormalUser]
   */
  def register(username: String, email: String, password: String): Option[NormalUser] = {
    val conn = DatabaseConnection.getConnection
    try {
      // Check if username or email already exists
      val checkStmt = conn.prepareStatement(
        "SELECT id FROM users WHERE username = ? OR email = ?"
      )
      checkStmt.setString(1, username)
      checkStmt.setString(2, email)

      val checkRs = checkStmt.executeQuery()
      if (checkRs.next()) {
        return None  // User already exists
      }

      // Insert new user into users table
      val insertStmt = conn.prepareStatement(
        "INSERT INTO users (username, email, password) VALUES (?, ?, ?)"
      )
      insertStmt.setString(1, username)
      insertStmt.setString(2, email)
      insertStmt.setString(3, password)

      insertStmt.executeUpdate()

      // Retrieve the newly created user
      authenticate(username, password)

    } finally {
      conn.close()
    }
  }

  /**
   * Load nutrition goal for a user.
   * @param userId ID of the user
   * @return Option[NutritionGoal] if exists
   */
  def loadNutritionGoal(userId: Int): Option[NutritionGoal] = {
    val conn = DatabaseConnection.getConnection
    try {
      val stmt = conn.prepareStatement(
        """SELECT target_calories, target_protein, target_carbs, target_fat
           FROM nutrition_goals WHERE user_id = ?
           ORDER BY created_at DESC LIMIT 1"""
      )
      stmt.setInt(1, userId)

      val rs = stmt.executeQuery()
      if (rs.next()) {
        Some(NutritionGoal(
          rs.getDouble("target_calories"),
          rs.getDouble("target_protein"),
          rs.getDouble("target_carbs"),
          rs.getDouble("target_fat")
        ))
      } else {
        None
      }
    } finally {
      conn.close()
    }
  }

  /**
   * Save or update nutrition goal for a user.
   * @param userId ID of the user
   * @param goal NutritionGoal object
   * @return true if insertion succeeded
   */
  def saveNutritionGoal(userId: Int, goal: NutritionGoal): Boolean = {
    val conn = DatabaseConnection.getConnection
    try {
      val stmt = conn.prepareStatement(
        """INSERT INTO nutrition_goals (user_id, target_calories, target_protein, target_carbs, target_fat)
           VALUES (?, ?, ?, ?, ?)"""
      )
      stmt.setInt(1, userId)
      stmt.setDouble(2, goal.targetCalories)
      stmt.setDouble(3, goal.targetProtein)
      stmt.setDouble(4, goal.targetCarbs)
      stmt.setDouble(5, goal.targetFat)

      stmt.executeUpdate() > 0
    } finally {
      conn.close()
    }
  }

  /**
   * Get user by ID.
   * @param userId ID of the user
   * @return Option[NormalUser] if found
   */
  def getUserById(userId: Int): Option[NormalUser] = {
    val conn = DatabaseConnection.getConnection
    try {
      val stmt = conn.prepareStatement("SELECT * FROM users WHERE id = ?")
      stmt.setInt(1, userId)

      val rs = stmt.executeQuery()
      if (rs.next()) {
        val user = NormalUser(
          rs.getInt("id"),
          rs.getString("username"),
          rs.getString("email"),
          rs.getString("password")
        )
        // Load nutrition goal if exists
        loadNutritionGoal(user.id).foreach(user.setNutritionGoal)
        Some(user)
      } else {
        None
      }
    } finally {
      conn.close()
    }
  }

  /**
   * Update user password in the database.
   * ADDED: New method to persist password changes.
   * @param userId ID of the user
   * @param newPass New password
   * @return true if update succeeded
   */
  def updatePassword(userId: Int, newPass: String): Boolean = {
    val conn = DatabaseConnection.getConnection
    try {
      val stmt = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?")
      stmt.setString(1, newPass)
      stmt.setInt(2, userId)
      stmt.executeUpdate() > 0
    } finally {
      conn.close()
    }
  }
}
