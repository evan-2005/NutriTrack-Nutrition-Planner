package controller

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.collections.FXCollections
import javafx.stage.Stage
import model.{NormalUser, FoodItem}
import dao.{FoodRepository, MealRepository}
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import scala.collection.mutable.ArrayBuffer
import scala.compiletime.uninitialized

/**
 * Controller for the "Add Meal" dialog.
 * Handles meal creation, food selection, filtering, and nutrition summary.
 */
class AddMealController {

  // ================== FXML Fields ==================
  @FXML private var mealNameField: TextField = uninitialized       // Input for meal name
  @FXML private var mealDatePicker: DatePicker = uninitialized    // DatePicker for meal date
  @FXML private var foodSearchField: TextField = uninitialized    // TextField to search foods
  @FXML private var foodCategoryFilter: ComboBox[String] = uninitialized // ComboBox to filter foods by category
  @FXML private var availableFoodsList: ListView[String] = uninitialized // ListView of available foods
  @FXML private var selectedFoodsList: ListView[String] = uninitialized  // ListView of selected foods
  @FXML private var totalCaloriesLabel: Label = uninitialized    // Label showing total calories of selected foods
  @FXML private var totalProteinLabel: Label = uninitialized     // Label showing total protein
  @FXML private var totalCarbsLabel: Label = uninitialized       // Label showing total carbs
  @FXML private var totalFatLabel: Label = uninitialized         // Label showing total fat
  @FXML private var errorLabel: Label = uninitialized            // Label for validation or error messages

  // ================== Internal State ==================
  private var currentUser: Option[NormalUser] = None             // Currently logged-in user
  private var allFoods: List[FoodItem] = List()                  // List of all available foods (after filtering)
  private val selectedFoods = ArrayBuffer[FoodItem]()            // Currently selected foods for the meal
  private var onMealSaved: Option[() => Unit] = None             // Optional callback when meal is saved
  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd") // Formatter for dates

  /**
   * Called automatically after FXML is loaded.
   * Initializes date picker, category filter, and loads foods.
   */
  @FXML
  def initialize(): Unit = {
    println("AddMealController initialized")
    if (mealDatePicker != null) mealDatePicker.setValue(LocalDate.now()) // Default date = today
    if (foodCategoryFilter != null) {
      foodCategoryFilter.setItems(FXCollections.observableArrayList("All", "Protein", "Carbohydrate", "Fat"))
      foodCategoryFilter.setValue("All") // Default filter = All
    }
    loadFoods() // Load food list
  }

  /**
   * Set the current user for this controller.
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)
    println(s"User set in AddMealController: ${user.username}")
  }

  /**
   * Set the default date for the meal.
   * Parses input string or defaults to today if invalid.
   */
  def setDate(date: String): Unit = {
    if (mealDatePicker != null) {
      try {
        mealDatePicker.setValue(LocalDate.parse(date, dateFormatter))
      } catch {
        case _: Exception => mealDatePicker.setValue(LocalDate.now())
      }
    }
  }

  /**
   * Set a callback function to execute when a meal is successfully saved.
   */
  def setOnMealSaved(callback: () => Unit): Unit = {
    onMealSaved = Some(callback)
  }

  /**
   * Triggered when the user types in the search field.
   * Reloads the available food list based on search text.
   */
  @FXML
  def handleFoodSearch(): Unit = {
    loadFoods()
  }

  /**
   * Triggered when the user changes the category filter.
   * Reloads the available food list based on selected category.
   */
  @FXML
  def filterFoods(): Unit = {
    loadFoods()
  }

  /**
   * Add a food item from the available list to the selected foods.
   */
  @FXML
  def addSelectedFood(): Unit = {
    if (availableFoodsList == null) return

    val selectedIndex = availableFoodsList.getSelectionModel.getSelectedIndex
    if (selectedIndex >= 0 && selectedIndex < allFoods.size) {
      val food = allFoods(selectedIndex)
      if (!selectedFoods.contains(food)) {
        selectedFoods += food
        updateSelectedFoodsList()
        updateNutritionSummary()
        println(s"Added food: ${food.name}")
      }
    }
  }

  /**
   * Remove a food item from the selected foods list.
   */
  @FXML
  def removeSelectedFood(): Unit = {
    if (selectedFoodsList == null) return

    val selectedText = selectedFoodsList.getSelectionModel.getSelectedItem
    if (selectedText != null) {
      val foodName = selectedText.split(" \\(")(0)
      selectedFoods.find(_.name == foodName).foreach { food =>
        selectedFoods -= food
        updateSelectedFoodsList()
        updateNutritionSummary()
        println(s"Removed food: ${food.name}")
      }
    }
  }

  /**
   * Save the meal to the database.
   * Validates meal name and selected foods before saving.
   */
  @FXML
  def handleSaveMeal(): Unit = {
    val mealName = if (mealNameField != null) mealNameField.getText.trim else ""
    val mealDate = if (mealDatePicker != null) mealDatePicker.getValue.format(dateFormatter) else ""

    if (mealName.isEmpty) {
      showError("Please enter a meal name")
      return
    }

    if (selectedFoods.isEmpty) {
      showError("Please add at least one food item")
      return
    }

    currentUser.foreach { user =>
      println(s"Saving meal: $mealName on $mealDate with ${selectedFoods.size} foods")
      MealRepository.saveMeal(user.id, mealName, mealDate, selectedFoods.toList) match {
        case Some(mealId) =>
          println(s"Meal saved successfully with ID: $mealId")
          onMealSaved.foreach { callback =>
            callback()
            println("Callback executed")
          }
          handleCancel()
        case None =>
          showError("Failed to save meal to database")
      }
    }
  }

  /**
   * Close the Add Meal dialog.
   */
  @FXML
  def handleCancel(): Unit = {
    if (mealNameField != null) {
      val stage = mealNameField.getScene.getWindow.asInstanceOf[Stage]
      stage.close()
    }
  }

  /**
   * Load available foods from repository, apply search and category filters,
   * and update the available foods list.
   */
  private def loadFoods(): Unit = {
    try {
      val searchTerm = if (foodSearchField != null) foodSearchField.getText.trim.toLowerCase else ""
      val category = if (foodCategoryFilter != null) foodCategoryFilter.getValue else "All"

      // Get all foods or filter by category
      allFoods = if (category == "All") FoodRepository.getAllFoods
      else FoodRepository.getFoodsByCategory(category)

      // Filter by search term if not empty
      allFoods = if (searchTerm.isEmpty) allFoods
      else allFoods.filter(_.name.toLowerCase.contains(searchTerm))

      // Update ListView
      if (availableFoodsList != null) {
        val items = FXCollections.observableArrayList[String]()
        allFoods.foreach(f => items.add(f"${f.name} (${f.calories}%.0f kcal)"))
        availableFoodsList.setItems(items)
      }

      println(s"Loaded ${allFoods.size} foods")
    } catch {
      case e: Exception =>
        e.printStackTrace()
        println(s"Error loading foods: ${e.getMessage}")
    }
  }

  /**
   * Update the selected foods ListView to reflect the current selection.
   */
  private def updateSelectedFoodsList(): Unit = {
    if (selectedFoodsList != null) {
      val items = FXCollections.observableArrayList[String]()
      selectedFoods.foreach(f => items.add(f"${f.name} (${f.calories}%.0f kcal)"))
      selectedFoodsList.setItems(items)
    }
  }

  /**
   * Update the nutrition summary labels based on currently selected foods.
   */
  private def updateNutritionSummary(): Unit = {
    val totalCals = selectedFoods.map(_.calories).sum
    val totalProt = selectedFoods.map(_.protein).sum
    val totalCarbs = selectedFoods.map(_.carbs).sum
    val totalFat = selectedFoods.map(_.fat).sum

    if (totalCaloriesLabel != null) totalCaloriesLabel.setText(f"$totalCals%.0f kcal")
    if (totalProteinLabel != null) totalProteinLabel.setText(f"${totalProt}%.1fg")
    if (totalCarbsLabel != null) totalCarbsLabel.setText(f"$totalCarbs%.1fg")
    if (totalFatLabel != null) totalFatLabel.setText(f"$totalFat%.1fg")
  }

  /**
   * Display an error message in the UI and console.
   */
  private def showError(message: String): Unit = {
    if (errorLabel != null) {
      errorLabel.setText(message)
      errorLabel.setStyle("-fx-text-fill: red;")
    }
    println(s"Error: $message")
  }
}
