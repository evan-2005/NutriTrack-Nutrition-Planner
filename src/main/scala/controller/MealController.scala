package controller

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.{Parent, Scene}
import javafx.scene.control._
import javafx.scene.control.cell.PropertyValueFactory
import javafx.collections.FXCollections
import javafx.stage.{Stage, Modality}
import model.{NormalUser, FoodItem}
import dao.MealRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import scala.compiletime.uninitialized

/**
 * Controller for the Meal Management page.
 * Handles displaying, creating, filtering, viewing, and deleting meals.
 */
class MealController {

  // ================== FXML Fields ==================
  @FXML private var mealsTable: TableView[MealRow] = uninitialized     // TableView to display meals
  @FXML private var dateColumn: TableColumn[MealRow, String] = uninitialized
  @FXML private var nameColumn: TableColumn[MealRow, String] = uninitialized
  @FXML private var itemsColumn: TableColumn[MealRow, Int] = uninitialized
  @FXML private var caloriesColumn: TableColumn[MealRow, String] = uninitialized
  @FXML private var proteinColumn: TableColumn[MealRow, String] = uninitialized
  @FXML private var carbsColumn: TableColumn[MealRow, String] = uninitialized
  @FXML private var fatColumn: TableColumn[MealRow, String] = uninitialized

  @FXML private var filterDatePicker: DatePicker = uninitialized       // DatePicker for filtering meals
  @FXML private var mealCountLabel: Label = uninitialized             // Label to show total meals count

  // ================== Internal State ==================
  private var currentUser: Option[NormalUser] = None                  // Current logged-in user
  private var dashboardController: Option[DashboardController] = None // Optional reference to DashboardController
  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd") // Standard date format

  /**
   * Initializes TableView columns and links them to MealRow properties.
   */
  @FXML
  def initialize(): Unit = {
    dateColumn.setCellValueFactory(new PropertyValueFactory("date"))
    nameColumn.setCellValueFactory(new PropertyValueFactory("name"))
    itemsColumn.setCellValueFactory(new PropertyValueFactory("itemCount"))
    caloriesColumn.setCellValueFactory(new PropertyValueFactory("calories"))
    proteinColumn.setCellValueFactory(new PropertyValueFactory("protein"))
    carbsColumn.setCellValueFactory(new PropertyValueFactory("carbs"))
    fatColumn.setCellValueFactory(new PropertyValueFactory("fat"))
  }

  /**
   * Sets the currently logged-in user and loads their meals.
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)
    loadAllMeals()
  }

  /**
   * Optionally set a reference to the dashboard controller.
   */
  def setDashboardController(controller: DashboardController): Unit = {
    dashboardController = Some(controller)
  }

  /**
   * Filters meals by the selected date.
   */
  @FXML
  def handleFilterByDate(): Unit = {
    Option(filterDatePicker.getValue) match {
      case Some(date) => loadMealsForDate(date.format(dateFormatter))
      case None => loadAllMeals()
    }
  }

  /**
   * Resets the filter to show all meals.
   */
  @FXML
  def handleShowAllMeals(): Unit = {
    filterDatePicker.setValue(null)
    loadAllMeals()
  }

  /**
   * Opens a dialog to create a new meal.
   */
  @FXML
  def handleCreateMeal(): Unit = {
    currentUser.foreach { user =>
      try {
        val loader = new FXMLLoader(getClass.getResource("/addMeal.fxml"))
        val root: Parent = loader.load()
        val controller = loader.getController[AddMealController]
        controller.setUser(user)
        controller.setDate(LocalDate.now().format(dateFormatter))
        controller.setOnMealSaved(() => loadAllMeals()) // Refresh after saving

        val stage = new Stage()
        stage.initModality(Modality.APPLICATION_MODAL)   // Modal window
        stage.setTitle("Create New Meal")
        stage.setScene(new Scene(root, 700, 600))
        stage.showAndWait()
      } catch {
        case e: Exception => showError(s"Error opening meal dialog: ${e.getMessage}")
      }
    }
  }

  /**
   * Shows detailed nutritional info for the selected meal.
   */
  @FXML
  def handleViewDetails(): Unit = {
    val selected = mealsTable.getSelectionModel.getSelectedItem
    if (selected != null) {
      val alert = new Alert(Alert.AlertType.INFORMATION)
      alert.setTitle("Meal Details")
      alert.setHeaderText(s"Nutritional Summary: ${selected.getName}")

      val content = s"""
                       |Date logged: ${selected.getDate}
                       |Total Items: ${selected.getItemCount}
                       |
                       |Macros:
                       |--------------------------
                       |Calories: ${selected.getCalories} kcal
                       |Protein:  ${selected.getProtein}g
                       |Carbs:    ${selected.getCarbs}g
                       |Fat:      ${selected.getFat}g
        """.stripMargin

      alert.setContentText(content)
      alert.showAndWait()
    } else {
      showWarning("Please select a meal from the table first.")
    }
  }

  /**
   * Deletes the selected meal (placeholder logic for now).
   */
  @FXML
  def handleDeleteMeal(): Unit = {
    val selected = mealsTable.getSelectionModel.getSelectedItem
    if (selected != null) {
      println(s"Delete requested for: ${selected.getName}") // Placeholder for DB deletion
    } else {
      showWarning("Select a meal to delete.")
    }
  }

  /**
   * Loads all meals for the current user.
   */
  private def loadAllMeals(): Unit = {
    currentUser.foreach { user =>
      val meals = MealRepository.getAllMealsForUser(user.id)
      displayMeals(meals)
    }
  }

  /**
   * Loads meals for the current user filtered by a specific date.
   */
  private def loadMealsForDate(date: String): Unit = {
    currentUser.foreach { user =>
      val meals = MealRepository.getMealsForDate(user.id, date)
      displayMeals(meals)
    }
  }

  /**
   * Converts a list of Meal objects to MealRow and displays in the TableView.
   */
  private def displayMeals(meals: List[model.Meal[FoodItem]]): Unit = {
    val rows = FXCollections.observableArrayList[MealRow]()
    meals.foreach { m =>
      rows.add(MealRow(
        m.date, m.name, m.items.size,
        f"${m.totalCalories}%.0f", f"${m.totalProtein}%.1f",
        f"${m.totalCarbs}%.1f", f"${m.totalFat}%.1f"
      ))
    }
    mealsTable.setItems(rows)
    mealCountLabel.setText(s"Total Meals: ${meals.size}")
  }

  /**
   * Shows an error alert dialog.
   */
  private def showError(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.ERROR)
    alert.setContentText(message)
    alert.showAndWait()
  }

  /**
   * Shows a warning alert dialog.
   */
  private def showWarning(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.WARNING)
    alert.setContentText(message)
    alert.showAndWait()
  }
}

/**
 * Row data model for TableView. JavaFX requires getter methods for properties.
 */
case class MealRow(date: String, name: String, itemCount: Int, calories: String,
                   protein: String, carbs: String, fat: String) {
  def getDate: String = date
  def getName: String = name
  def getItemCount: Int = itemCount
  def getCalories: String = calories
  def getProtein: String = protein
  def getCarbs: String = carbs
  def getFat: String = fat
}
