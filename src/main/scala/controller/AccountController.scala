package controller

import javafx.fxml.FXML
import javafx.scene.control._
import model.{NormalUser, FoodItem}
import dao.{MealRepository, FoodRepository}
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import scala.compiletime.uninitialized

/**
 * Controller for the Account page.
 * Displays user account information, nutrition goals, and activity statistics.
 */
class AccountController {

  // ================== FXML Labels ==================
  @FXML private var usernameLabel: Label = uninitialized  // Label to display username
  @FXML private var emailLabel: Label = uninitialized     // Label to display email
  @FXML private var accountTypeLabel: Label = uninitialized // Label for account type
  @FXML private var memberSinceLabel: Label = uninitialized // Label for membership date

  // Labels to display nutrition goals
  @FXML private var calorieGoalLabel: Label = uninitialized
  @FXML private var proteinGoalLabel: Label = uninitialized
  @FXML private var carbsGoalLabel: Label = uninitialized
  @FXML private var fatGoalLabel: Label = uninitialized

  // Labels to display user statistics
  @FXML private var totalMealsLabel: Label = uninitialized
  @FXML private var customFoodsLabel: Label = uninitialized
  @FXML private var daysActiveLabel: Label = uninitialized
  @FXML private var avgCaloriesLabel: Label = uninitialized

  // Optional variable to store the currently logged-in user
  private var currentUser: Option[NormalUser] = None

  // Formatter for displaying dates in yyyy-MM-dd format
  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

  /**
   * Called automatically after FXML is loaded.
   * Can be used to initialize UI components or debug controller initialization.
   */
  @FXML
  def initialize(): Unit = {
    println("AccountController initialized") // Debug statement
  }

  /**
   * Set the current user for this controller and load their account info.
   * @param user The NormalUser instance representing the logged-in user.
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user) // Store user
    println(s"AccountController: User set to ${user.username}") // Debug statement
    loadAccountInfo() // Populate UI with account info
  }

  /**
   * Load the account information and nutrition goals into the UI.
   */
  private def loadAccountInfo(): Unit = {
    currentUser.foreach { user =>
      try {
        // Set basic account info
        if (usernameLabel != null) usernameLabel.setText(user.username)
        if (emailLabel != null) emailLabel.setText(user.email)
        if (accountTypeLabel != null) accountTypeLabel.setText("Normal User")
        if (memberSinceLabel != null) memberSinceLabel.setText("January 2026") // Placeholder

        // Set nutrition goals if available
        user.nutritionGoal match {
          case Some(goal) =>
            if (calorieGoalLabel != null) calorieGoalLabel.setText(f"${goal.targetCalories}%.0f kcal")
            if (proteinGoalLabel != null) proteinGoalLabel.setText(f"${goal.targetProtein}%.1fg")
            if (carbsGoalLabel != null) carbsGoalLabel.setText(f"${goal.targetCarbs}%.1fg")
            if (fatGoalLabel != null) fatGoalLabel.setText(f"${goal.targetFat}%.1fg")
          case None =>
            if (calorieGoalLabel != null) calorieGoalLabel.setText("Not set")
            if (proteinGoalLabel != null) proteinGoalLabel.setText("Not set")
            if (carbsGoalLabel != null) carbsGoalLabel.setText("Not set")
            if (fatGoalLabel != null) fatGoalLabel.setText("Not set")
        }

        loadUserStatistics(user.id) // Load activity statistics
        println("Account information loaded successfully")
      } catch {
        case e: Exception =>
          e.printStackTrace()
          println(s"Error loading account info: ${e.getMessage}") // Error handling
      }
    }
  }

  /**
   * Load user statistics such as total meals, custom foods, active days, and average calories.
   * @param userId The ID of the user whose statistics are being loaded.
   */
  private def loadUserStatistics(userId: Int): Unit = {
    try {
      // Fetch all meals for the user
      val allMeals = MealRepository.getAllMealsForUser(userId)
      if (totalMealsLabel != null) totalMealsLabel.setText(allMeals.size.toString)

      // Fetch all custom foods
      val allFoods = FoodRepository.getAllFoods
      if (customFoodsLabel != null) customFoodsLabel.setText(allFoods.size.toString)

      // Calculate number of active days
      val uniqueDates = allMeals.map(_.date).distinct
      if (daysActiveLabel != null) daysActiveLabel.setText(uniqueDates.size.toString)

      // Calculate average calories over the past 30 days
      val endDate = LocalDate.now()
      val dates = (0 until 30).map(i => endDate.minusDays(i).format(dateFormatter)).toList
      val dailyIntakes = dates.map { date =>
        val meals: List[model.Meal[FoodItem]] = MealRepository.getMealsForDate(userId, date)
        meals.map(_.totalCalories.toDouble).sum
      }
      val daysWithData = dailyIntakes.count(_ > 0)
      val avgCalories = if (daysWithData > 0) dailyIntakes.sum / daysWithData else 0.0

      if (avgCaloriesLabel != null) avgCaloriesLabel.setText(f"$avgCalories%.0f kcal")

      println(s"Statistics loaded: ${allMeals.size} meals, ${uniqueDates.size} active days")
    } catch {
      case e: Exception =>
        e.printStackTrace()
        println(s"Error loading statistics: ${e.getMessage}") // Error handling
    }
  }

  /**
   * Handle the Update Goals button click.
   * Displays an information alert directing user to the Goals tab.
   */
  @FXML
  def handleUpdateGoals(): Unit = {
    showInfo("Please use the 'Goals' tab to update your nutrition goals.")
  }

  /**
   * Display an information alert with the given message.
   * @param message Message to show in the alert.
   */
  private def showInfo(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.INFORMATION)
    alert.setTitle("Information")
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }
}
