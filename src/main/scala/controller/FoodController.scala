package controller

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.{Parent, Scene}
import javafx.scene.control._
import javafx.scene.control.cell.PropertyValueFactory
import javafx.collections.FXCollections
import javafx.scene.layout.VBox
import javafx.stage.{Stage, Modality}
import model.{NormalUser, FoodItem}
import dao.FoodRepository
import scala.compiletime.uninitialized

class FoodController {
  @FXML private var foodsTable: TableView[FoodRow] = uninitialized
  @FXML private var foodNameColumn: TableColumn[FoodRow, String] = uninitialized
  @FXML private var foodCategoryColumn: TableColumn[FoodRow, String] = uninitialized
  @FXML private var foodCaloriesColumn: TableColumn[FoodRow, String] = uninitialized
  @FXML private var foodProteinColumn: TableColumn[FoodRow, String] = uninitialized
  @FXML private var foodCarbsColumn: TableColumn[FoodRow, String] = uninitialized
  @FXML private var foodFatColumn: TableColumn[FoodRow, String] = uninitialized
  @FXML private var searchField: TextField = uninitialized
  @FXML private var categoryComboBox: ComboBox[String] = uninitialized
  @FXML private var foodCountLabel: Label = uninitialized

  private var currentUser: Option[NormalUser] = None
  private var allFoods: List[FoodItem] = List()
  private var selectedFoodId: Option[Int] = None

  @FXML
  def initialize(): Unit = {
    println("FoodController initialized")

    if (foodNameColumn != null) foodNameColumn.setCellValueFactory(new PropertyValueFactory[FoodRow, String]("name"))
    if (foodCategoryColumn != null) foodCategoryColumn.setCellValueFactory(new PropertyValueFactory[FoodRow, String]("category"))
    if (foodCaloriesColumn != null) foodCaloriesColumn.setCellValueFactory(new PropertyValueFactory[FoodRow, String]("calories"))
    if (foodProteinColumn != null) foodProteinColumn.setCellValueFactory(new PropertyValueFactory[FoodRow, String]("protein"))
    if (foodCarbsColumn != null) foodCarbsColumn.setCellValueFactory(new PropertyValueFactory[FoodRow, String]("carbs"))
    if (foodFatColumn != null) foodFatColumn.setCellValueFactory(new PropertyValueFactory[FoodRow, String]("fat"))

    if (categoryComboBox != null) {
      categoryComboBox.setItems(FXCollections.observableArrayList(
        "All", "Protein", "Carbohydrate", "Fat"
      ))
      categoryComboBox.setValue("All")
    }

    // Add selection listener
    if (foodsTable != null) {
      foodsTable.getSelectionModel.selectedItemProperty().addListener((_, _, newSelection) => {
        if (newSelection != null) {
          // Find the food ID from name
          allFoods.find(_.name == newSelection.getName).foreach { food =>
            selectedFoodId = Some(food.id)
          }
        }
      })
    }
  }

  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)
    println(s"FoodController: User set to ${user.username}")
    loadAllFoods()
  }

  @FXML
  def handleAddFood(): Unit = {
    println("Add food button clicked in FoodController")
    currentUser.foreach { user =>
      try {
        val loader = new FXMLLoader(getClass.getResource("/addFood.fxml"))
        val root: Parent = loader.load()

        val controller = loader.getController[AddFoodController]
        controller.setUser(user)
        controller.setOnFoodAdded(() => {
          loadAllFoods()
          println("Food added, reloading food list")
        })

        val stage = new Stage()
        stage.initModality(Modality.APPLICATION_MODAL)
        stage.setTitle("Add Custom Food")
        stage.setScene(new Scene(root, 500, 550))
        stage.showAndWait()
      } catch {
        case e: Exception =>
          e.printStackTrace()
          showError(s"Error opening add food dialog: ${e.getMessage}")
      }
    }
  }

  @FXML
  def handleEditFood(): Unit = {
    val selectedRow = foodsTable.getSelectionModel.getSelectedItem
    if (selectedRow == null) {
      showError("Please select a food to edit")
      return
    }

    selectedFoodId.foreach { foodId =>
      FoodRepository.getFoodById(foodId).foreach { food =>
        try {
          val loader = new FXMLLoader(getClass.getResource("/editFood.fxml"))
          val root: Parent = loader.load()

          val controller = loader.getController[EditFoodController]
          controller.setFood(food)
          controller.setOnFoodUpdated(() => {
            loadAllFoods()
            println("Food updated, reloading food list")
          })

          val stage = new Stage()
          stage.initModality(Modality.APPLICATION_MODAL)
          stage.setTitle("Edit Food")
          stage.setScene(new Scene(root, 500, 550))
          stage.showAndWait()
        } catch {
          case e: Exception =>
            e.printStackTrace()
            showError(s"Error opening edit food dialog: ${e.getMessage}")
        }
      }
    }
  }

  @FXML
  def handleDeleteFood(): Unit = {
    val selectedRow = foodsTable.getSelectionModel.getSelectedItem
    if (selectedRow == null) {
      showError("Please select a food to delete")
      return
    }

    selectedFoodId.foreach { foodId =>
      FoodRepository.getFoodById(foodId).foreach { food =>
        val confirm = new Alert(Alert.AlertType.CONFIRMATION)
        confirm.setTitle("Delete Food")
        confirm.setHeaderText(s"Delete ${food.name}?")
        confirm.setContentText("This action cannot be undone. Food will only be deleted if not used in any meals.")

        val result = confirm.showAndWait()
        if (result.isPresent && result.get() == ButtonType.OK) {
          if (FoodRepository.deleteFood(foodId)) {
            loadAllFoods()
            showInfo("Food deleted successfully")
          } else {
            showError("Cannot delete food - it's used in existing meals")
          }
        }
      }
    }
  }

  @FXML
  def handleSearch(): Unit = {
    val searchTerm = if (searchField != null) searchField.getText.trim.toLowerCase else ""
    val filtered = if (searchTerm.isEmpty) allFoods
    else allFoods.filter(_.name.toLowerCase.contains(searchTerm))
    displayFoods(filtered)
  }

  @FXML
  def handleCategoryFilter(): Unit = {
    val category = if (categoryComboBox != null) categoryComboBox.getValue else "All"
    val filtered = if (category == "All") allFoods
    else allFoods.filter(_.category == category)
    displayFoods(filtered)
  }

  @FXML
  def clearFilters(): Unit = {
    if (searchField != null) searchField.clear()
    if (categoryComboBox != null) categoryComboBox.setValue("All")
    loadAllFoods()
  }

  private def loadAllFoods(): Unit = {
    try {
      allFoods = FoodRepository.getAllFoods
      displayFoods(allFoods)
      println(s"Loaded ${allFoods.size} foods from database")
    } catch {
      case e: Exception =>
        e.printStackTrace()
        println(s"Error loading foods: ${e.getMessage}")
    }
  }

  private def displayFoods(foods: List[FoodItem]): Unit = {
    if (foodsTable != null) {
      val rows = FXCollections.observableArrayList[FoodRow]()
      foods.foreach { food =>
        rows.add(FoodRow(
          food.name,
          food.category,
          f"${food.calories}%.0f",
          f"${food.protein}%.1f",
          f"${food.carbs}%.1f",
          f"${food.fat}%.1f"
        ))
      }
      foodsTable.setItems(rows)
    }

    if (foodCountLabel != null) {
      foodCountLabel.setText(foods.size.toString)
    }
  }

  private def showError(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.ERROR)
    alert.setTitle("Error")
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }

  private def showInfo(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.INFORMATION)
    alert.setTitle("Success")
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }
}

case class FoodRow(name: String, category: String, calories: String,
                   protein: String, carbs: String, fat: String) {
  def getName: String = name
  def getCategory: String = category
  def getCalories: String = calories
  def getProtein: String = protein
  def getCarbs: String = carbs
  def getFat: String = fat
}