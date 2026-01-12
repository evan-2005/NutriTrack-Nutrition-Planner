package controller

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.stage.Stage
import model.FoodItem
import dao.FoodRepository
import scala.compiletime.uninitialized

/**
 * Controller for editing an existing food item.
 * Allows users to modify food properties and save changes to the database.
 */
class EditFoodController {

  // ================== FXML Fields ==================
  @FXML private var foodNameField: TextField = uninitialized      // TextField for food name
  @FXML private var caloriesField: TextField = uninitialized      // TextField for calories
  @FXML private var proteinField: TextField = uninitialized       // TextField for protein
  @FXML private var carbsField: TextField = uninitialized         // TextField for carbs
  @FXML private var fatField: TextField = uninitialized           // TextField for fat
  @FXML private var categoryComboBox: ComboBox[String] = uninitialized // Dropdown for category
  @FXML private var fiberField: TextField = uninitialized         // Optional: fiber for carb foods
  @FXML private var saturatedFatField: TextField = uninitialized  // Optional: saturated fat for fat foods
  @FXML private var errorLabel: Label = uninitialized             // Label to display error messages

  // ================== Internal State ==================
  private var currentFood: Option[FoodItem] = None               // Currently loaded food item
  private var onFoodUpdated: Option[() => Unit] = None           // Callback to execute after food is updated

  /**
   * Called automatically after FXML is loaded.
   * Initializes the category combo box.
   */
  @FXML
  def initialize(): Unit = {
    println("EditFoodController initialized")
    if (categoryComboBox != null) {
      import javafx.collections.FXCollections
      categoryComboBox.setItems(FXCollections.observableArrayList(
        "Protein", "Carbohydrate", "Fat"
      ))
    }
  }

  /**
   * Set the food item to edit and populate all fields with its current values.
   */
  def setFood(food: FoodItem): Unit = {
    currentFood = Some(food)

    // Populate form fields
    if (foodNameField != null) foodNameField.setText(food.name)
    if (caloriesField != null) caloriesField.setText(food.calories.toString)
    if (proteinField != null) proteinField.setText(food.protein.toString)
    if (carbsField != null) carbsField.setText(food.carbs.toString)
    if (fatField != null) fatField.setText(food.fat.toString)
    if (categoryComboBox != null) categoryComboBox.setValue(food.category)

    // Populate optional fields depending on food type
    food match {
      case carb: model.CarbohydrateFood =>
        if (fiberField != null) fiberField.setText(carb.fiber.toString)
      case fat: model.FatFood =>
        if (saturatedFatField != null) saturatedFatField.setText(fat.saturatedFat.toString)
      case _ =>
    }

    println(s"EditFoodController: Loaded food ${food.name}")
  }

  /**
   * Set a callback function to execute when food is successfully updated.
   */
  def setOnFoodUpdated(callback: () => Unit): Unit = {
    onFoodUpdated = Some(callback)
  }

  /**
   * Save changes to the current food item.
   * Validates input, updates the database, and triggers callback if successful.
   */
  @FXML
  def handleSaveFood(): Unit = {
    currentFood.foreach { food =>
      try {
        // Read and trim all input fields
        val name = if (foodNameField != null) foodNameField.getText.trim else ""
        val calories = if (caloriesField != null) caloriesField.getText.toDouble else 0.0
        val protein = if (proteinField != null) proteinField.getText.toDouble else 0.0
        val carbs = if (carbsField != null) carbsField.getText.toDouble else 0.0
        val fat = if (fatField != null) fatField.getText.toDouble else 0.0
        val category = if (categoryComboBox != null) categoryComboBox.getValue else food.category
        val fiber = if (fiberField != null && fiberField.getText.nonEmpty) fiberField.getText.toDouble else 0.0
        val saturatedFat = if (saturatedFatField != null && saturatedFatField.getText.nonEmpty) saturatedFatField.getText.toDouble else 0.0

        // Validate required fields
        if (name.isEmpty) {
          showError("Please enter a food name")
          return
        }

        if (calories <= 0 || protein < 0 || carbs < 0 || fat < 0) {
          showError("Please enter valid positive numbers")
          return
        }

        // Attempt database update
        if (FoodRepository.updateFood(food.id, name, calories, protein, carbs, fat, category, fiber, saturatedFat)) {
          println(s"Food updated: $name")
          onFoodUpdated.foreach(_.apply()) // Trigger callback
          handleCancel()                  // Close edit window
        } else {
          showError("Failed to update food in database")
        }

      } catch {
        case _: NumberFormatException =>
          showError("Please enter valid numbers for all fields")
        case e: Exception =>
          e.printStackTrace()
          showError(s"Error: ${e.getMessage}")
      }
    }
  }

  /**
   * Close the edit food window without saving changes.
   */
  @FXML
  def handleCancel(): Unit = {
    if (foodNameField != null) {
      val stage = foodNameField.getScene.getWindow.asInstanceOf[Stage]
      stage.close()
    }
  }

  /**
   * Display an error message in the error label and console.
   */
  private def showError(message: String): Unit = {
    if (errorLabel != null) {
      errorLabel.setText(message)
      errorLabel.setStyle("-fx-text-fill: red;")
    }
    println(s"Error: $message")
  }
}
