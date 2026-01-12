package controller

import javafx.fxml.FXML
import javafx.scene.control.{TextField, Label}
import model.{NormalUser, NutritionGoal}
import dao.UserRepository
import scala.compiletime.uninitialized

/**
 * Controller for the Nutrition Goals page.
 * Allows users to view, update, and reset daily nutrition targets (calories, protein, carbs, fat).
 * Interacts with UserRepository for saving goals and updates DashboardController after changes.
 */
class GoalController {

  // ================== FXML Labels - Current Saved Goals ==================
  @FXML private var currentCaloriesLabel: Label = uninitialized
  @FXML private var currentProteinLabel: Label = uninitialized
  @FXML private var currentCarbsLabel: Label = uninitialized
  @FXML private var currentFatLabel: Label = uninitialized

  // ================== FXML Input Fields ==================
  @FXML private var caloriesField: TextField = uninitialized
  @FXML private var proteinField: TextField = uninitialized
  @FXML private var carbsField: TextField = uninitialized
  @FXML private var fatField: TextField = uninitialized

  // ================== FXML Feedback Label ==================
  @FXML private var messageLabel: Label = uninitialized

  // ================== Internal State ==================
  private var currentUser: Option[NormalUser] = None
  private var dashboardController: Option[DashboardController] = None

  /**
   * Called automatically after FXML is loaded.
   */
  @FXML
  def initialize(): Unit = {
    println("GoalController initialized")
  }

  /**
   * Set the currently logged-in user and load their saved nutrition goals.
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)
    println(s"GoalController: User set to ${user.username}")
    loadCurrentGoals()
  }

  /**
   * Set the DashboardController for updating dashboard after goal changes.
   */
  def setDashboardController(controller: DashboardController): Unit = {
    dashboardController = Some(controller)
  }

  /**
   * Load the user's current nutrition goals into labels and input fields.
   * If no goals are saved, set standard default goals.
   */
  def loadCurrentGoals(): Unit = {
    currentUser.foreach { user =>
      user.nutritionGoal match {
        case Some(goal) =>
          // Update labels
          if (currentCaloriesLabel != null) currentCaloriesLabel.setText(f"${goal.targetCalories}%.0f kcal")
          if (currentProteinLabel != null) currentProteinLabel.setText(f"${goal.targetProtein}%.0fg")
          if (currentCarbsLabel != null) currentCarbsLabel.setText(f"${goal.targetCarbs}%.0fg")
          if (currentFatLabel != null) currentFatLabel.setText(f"${goal.targetFat}%.0fg")

          // Update input fields
          if (caloriesField != null) caloriesField.setText(goal.targetCalories.toString)
          if (proteinField != null) proteinField.setText(goal.targetProtein.toString)
          if (carbsField != null) carbsField.setText(goal.targetCarbs.toString)
          if (fatField != null) fatField.setText(goal.targetFat.toString)
        case None =>
          setStandardGoal()
      }
    }
  }

  // ================== FXML Event Handlers ==================

  /**
   * Handle saving new nutrition goals.
   * Validates inputs and persists them using UserRepository.
   */
  @FXML
  def handleSaveGoal(): Unit = {
    try {
      val calories = if (caloriesField != null) caloriesField.getText.toDouble else 2000.0
      val protein = if (proteinField != null) proteinField.getText.toDouble else 150.0
      val carbs = if (carbsField != null) carbsField.getText.toDouble else 225.0
      val fat = if (fatField != null) fatField.getText.toDouble else 67.0

      // Input validation
      if (calories <= 0 || protein <= 0 || carbs <= 0 || fat <= 0) {
        showMessage("All values must be positive", isError = true)
        return
      }

      val goal = NutritionGoal(calories, protein, carbs, fat)
      setGoal(goal)
    } catch {
      case _: NumberFormatException =>
        showMessage("Please enter valid numbers", isError = true)
    }
  }

  /**
   * Reset input fields to currently saved goals.
   */
  @FXML
  def handleReset(): Unit = {
    loadCurrentGoals()
    showMessage("Form reset to your saved goals", isError = false)
  }

  // ================== Internal Methods ==================

  /**
   * Persist the given NutritionGoal for the current user.
   * Updates labels, input fields, and the dashboard if save succeeds.
   */
  private def setGoal(goal: NutritionGoal): Unit = {
    currentUser.foreach { user =>
      if (UserRepository.saveNutritionGoal(user.id, goal)) {
        user.setNutritionGoal(goal)
        loadCurrentGoals()
        showMessage("Goals updated successfully!", isError = false)
        dashboardController.foreach(_.updateDashboard())
      } else {
        showMessage("Failed to save goals", isError = true)
      }
    }
  }

  /**
   * Set standard/default nutrition goals if user has no saved goals.
   */
  private def setStandardGoal(): Unit = {
    setGoal(NutritionGoal.standard)
  }

  /**
   * Display a message in the UI with color indicating success or error.
   * @param message Text to display
   * @param isError True = red text, False = green text
   */
  private def showMessage(message: String, isError: Boolean): Unit = {
    if (messageLabel != null) {
      messageLabel.setText(message)
      messageLabel.setStyle(if (isError) "-fx-text-fill: red;" else "-fx-text-fill: green;")
    }
  }
}
