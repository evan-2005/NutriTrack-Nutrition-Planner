package controller

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.stage.Stage
import model.NormalUser
import dao.FoodRepository
import scala.compiletime.uninitialized

/**
 * Controller for the "Add Custom Food" dialog.
 * Handles input fields, validation, and saving new foods to the database.
 */
class AddFoodController {

  // ================== FXML Fields ==================
  @FXML private var nameField: TextField = uninitialized        // Input for food name
  @FXML private var caloriesField: TextField = uninitialized    // Input for calories
  @FXML private var proteinField: TextField = uninitialized     // Input for protein
  @FXML private var carbsField: TextField = uninitialized       // Input for carbs
  @FXML private var fatField: TextField = uninitialized         // Input for fat
  @FXML private var categoryComboBox: ComboBox[String] = uninitialized // ComboBox for food category
  @FXML private var fiberField: TextField = uninitialized       // Optional input for fiber
  @FXML private var saturatedFatField: TextField = uninitialized // Optional input for saturated fat
  @FXML private var errorLabel: Label = uninitialized           // Label to show validation or error messages

  // Currently logged-in user (optional)
  private var currentUser: Option[NormalUser] = None

  // Optional callback to notify when a new food is added
  private var onFoodAdded: Option[() => Unit] = None

  /**
   * Called automatically after FXML is loaded.
   * Initializes category ComboBox and default values for optional fields.
   */
  @FXML
  def initialize(): Unit = {
    if (categoryComboBox != null) {
      import javafx.collections.FXCollections
      categoryComboBox.setItems(FXCollections.observableArrayList(
        "Protein", "Carbohydrate", "Fat", "Fruit/Veg", "Dairy", "Other"
      ))
      categoryComboBox.setValue("Protein") // Default selection
    }

    // Set default values for optional numeric fields
    if (fiberField != null) fiberField.setText("0.0")
    if (saturatedFatField != null) saturatedFatField.setText("0.0")
  }

  /**
   * Set the current user for this controller.
   * @param user NormalUser instance representing the logged-in user
   */
  def setUser(user: NormalUser): Unit = { currentUser = Some(user) }

  /**
   * Set a callback function to execute when a new food is successfully added.
   * @param callback Function to call
   */
  def setOnFoodAdded(callback: () => Unit): Unit = { onFoodAdded = Some(callback) }

  /**
   * Handle the Save button click.
   * Validates input, saves new food to the database, and triggers the callback.
   */
  @FXML
  def handleSave(): Unit = {
    try {
      // Read and parse input fields
      val name = nameField.getText.trim
      val cals = caloriesField.getText.toDouble
      val prot = proteinField.getText.toDouble
      val carb = carbsField.getText.toDouble
      val fatVal = fatField.getText.toDouble
      val cat = categoryComboBox.getValue
      val fib = if (fiberField.getText.nonEmpty) fiberField.getText.toDouble else 0.0
      val sFat = if (saturatedFatField.getText.nonEmpty) saturatedFatField.getText.toDouble else 0.0

      // Validate required fields
      if (name.isEmpty) {
        showError("Name cannot be empty")
        return
      }

      // Save food for the current user
      currentUser.foreach { user =>
        FoodRepository.addFood(name, cals, prot, carb, fatVal, cat, fib, sFat, Some(user.id)) match {
          case Some(_) =>
            onFoodAdded.foreach(_.apply()) // Trigger callback if food added successfully
            handleCancel()                 // Close dialog
          case None => showError("Database error") // Handle failure
        }
      }
    } catch {
      case _: NumberFormatException => showError("Please enter valid numeric values") // Invalid number input
    }
  }

  /**
   * Handle the Cancel button click.
   * Closes the dialog window.
   */
  @FXML
  def handleCancel(): Unit = {
    val stage = nameField.getScene.getWindow.asInstanceOf[Stage]
    stage.close()
  }

  /**
   * Display an error message in the UI.
   * @param msg Message to show
   */
  private def showError(msg: String): Unit = {
    errorLabel.setText(msg)
    errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;")
  }
}
