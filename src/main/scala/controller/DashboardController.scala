package controller

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.{Parent, Scene}
import javafx.scene.control._
import javafx.scene.layout.VBox
import javafx.stage.{Stage, Modality}
import javafx.collections.FXCollections
import model.{NormalUser, FoodItem}
import dao.MealRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import scala.compiletime.uninitialized

/**
 * Controller for the main Dashboard.
 * Manages navigation tabs, user welcome, daily nutrition summary, and meal operations.
 */
class DashboardController {

  // ================== FXML Fields ==================
  @FXML private var welcomeLabel: Label = uninitialized       // Label greeting the user
  @FXML private var datePicker: DatePicker = uninitialized   // Date picker to select the dashboard date
  @FXML private var caloriesLabel: Label = uninitialized     // Total calories consumed for selected date
  @FXML private var proteinLabel: Label = uninitialized      // Total protein consumed
  @FXML private var carbsLabel: Label = uninitialized        // Total carbs consumed
  @FXML private var fatLabel: Label = uninitialized          // Total fat consumed

  @FXML private var caloriesGoalLabel: Label = uninitialized // Nutrition goal labels
  @FXML private var proteinGoalLabel: Label = uninitialized
  @FXML private var carbsGoalLabel: Label = uninitialized
  @FXML private var fatGoalLabel: Label = uninitialized

  @FXML private var caloriesProgress: ProgressBar = uninitialized // Progress bars showing % of goal achieved
  @FXML private var proteinProgress: ProgressBar = uninitialized
  @FXML private var carbsProgress: ProgressBar = uninitialized
  @FXML private var fatProgress: ProgressBar = uninitialized

  @FXML private var todayMealsList: ListView[String] = uninitialized // ListView displaying today's meals

  @FXML private var contentArea: VBox = uninitialized      // Container for loading subviews dynamically
  @FXML private var dashboardContent: ScrollPane = uninitialized // Scrollable dashboard view

  // Navigation tab buttons
  @FXML private var dashboardTab: Button = uninitialized
  @FXML private var mealsTab: Button = uninitialized
  @FXML private var foodsTab: Button = uninitialized
  @FXML private var goalsTab: Button = uninitialized
  @FXML private var statisticsTab: Button = uninitialized
  @FXML private var forecastingTab: Button = uninitialized
  @FXML private var accountTab: Button = uninitialized
  @FXML private var guideTab: Button = uninitialized
  @FXML private var aboutTab: Button = uninitialized

  // ================== Internal State ==================
  private var currentUser: Option[NormalUser] = None       // Currently logged-in user
  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd") // Date format

  /**
   * Called automatically after FXML is loaded.
   * Initializes date picker and sets default event handler.
   */
  @FXML
  def initialize(): Unit = {
    println("DashboardController initialized")

    if (datePicker != null) {
      datePicker.setValue(LocalDate.now())               // Default to today
      datePicker.setOnAction(_ => updateDashboard())    // Update dashboard on date change
    }
  }

  /**
   * Set the current user and update dashboard information.
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)

    if (welcomeLabel != null) {
      welcomeLabel.setText(s"Welcome, ${user.username}!")
    }

    updateDashboard()
  }

  /**
   * Set the dashboard date to today.
   */
  @FXML
  def selectToday(): Unit = {
    if (datePicker != null) {
      datePicker.setValue(LocalDate.now())
      updateDashboard()
    }
  }

  /**
   * Logout the current user and return to login screen.
   */
  @FXML
  def handleLogout(): Unit = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/login.fxml"))
      val root: Parent = loader.load()
      val stage = welcomeLabel.getScene.getWindow.asInstanceOf[Stage]
      stage.setScene(new Scene(root, 800, 600))
      stage.setTitle("NutriTrack - Login")
    } catch {
      case e: Exception =>
        e.printStackTrace()
        showError("Error returning to login")
    }
  }

  /**
   * Open the "Add Meal" dialog window.
   * Passes the current user and selected date to the dialog.
   */
  @FXML
  def handleAddMeal(): Unit = {
    currentUser.foreach { user =>
      try {
        println("Opening Add Meal dialog")

        val loader = new FXMLLoader(getClass.getResource("/addMeal.fxml"))
        val root: Parent = loader.load()

        val controller = loader.getController[AddMealController]
        controller.setUser(user)
        controller.setDate(datePicker.getValue.format(dateFormatter))
        controller.setOnMealSaved(() => {
          updateDashboard() // Refresh dashboard after saving
          println("Meal saved and dashboard updated")
        })

        val stage = new Stage()
        stage.initModality(Modality.APPLICATION_MODAL)
        stage.setTitle("Add New Meal")
        stage.setScene(new Scene(root, 700, 600))
        stage.showAndWait()

      } catch {
        case e: Exception =>
          e.printStackTrace()
          showError(s"Error opening Add Meal dialog: ${e.getMessage}")
      }
    }

    if (currentUser.isEmpty) {
      showError("User not found. Please log in again.")
    }
  }

  // ================== Navigation Methods ==================

  /** Show Dashboard tab */
  @FXML
  def showDashboard(): Unit = {
    println("Showing Dashboard")
    setActiveTab(dashboardTab)

    if (dashboardContent != null) {
      dashboardContent.setVisible(true)
      dashboardContent.setManaged(true)
    }

    clearContentArea()
    updateDashboard()
  }

  /** Show Meals tab */
  @FXML
  def showMeals(): Unit = {
    currentUser.foreach(user => loadGenericView("/meals.fxml", user, mealsTab))
  }

  /** Show Foods tab */
  @FXML
  def showFoods(): Unit = {
    currentUser.foreach(user => loadGenericView("/foods.fxml", user, foodsTab))
  }

  /** Show Goals tab */
  @FXML
  def showGoals(): Unit = {
    currentUser.foreach(user => loadGenericView("/goals.fxml", user, goalsTab))
  }

  /** Show Statistics tab */
  @FXML
  def showStatistics(): Unit = {
    currentUser.foreach(user => loadGenericView("/statistics.fxml", user, statisticsTab))
  }

  /** Show Forecasting tab */
  @FXML
  def showForecasting(): Unit = {
    currentUser.foreach(user => loadGenericView("/forecasting.fxml", user, forecastingTab))
  }

  /** Show Account tab */
  @FXML
  def showAccount(): Unit = {
    currentUser.foreach(user => loadGenericView("/account.fxml", user, accountTab))
  }

  /** Show User Guide tab */
  @FXML
  def showGuide(): Unit = {
    currentUser.foreach(user => loadGenericView("/userguide.fxml", user, guideTab))
  }

  /** Show About tab */
  @FXML
  def showAbout(): Unit = {
    currentUser.foreach(user => loadGenericView("/about.fxml", user, aboutTab))
  }

  // ================== Tab Management ==================

  /** Highlight the active tab button */
  private def setActiveTab(activeButton: Button): Unit = {
    val tabs = List(
      dashboardTab, mealsTab, foodsTab, goalsTab,
      statisticsTab, forecastingTab, accountTab,
      guideTab, aboutTab
    )

    tabs.foreach { btn =>
      if (btn != null) btn.getStyleClass.remove("active-tab")
    }

    if (activeButton != null) activeButton.getStyleClass.add("active-tab")
  }

  /** Clear dynamic content area while keeping the first child (usually the dashboard) */
  private def clearContentArea(): Unit = {
    if (contentArea != null) {
      val children = contentArea.getChildren
      while (children.size() > 1) {
        children.remove(1)
      }
    }
  }

  /**
   * Load any generic FXML view into the content area and set up its controller.
   * Handles passing the current user and setting active tab.
   */
  private def loadGenericView(fxmlPath: String, user: NormalUser, activeButton: Button): Unit = {
    println(s"Loading view: $fxmlPath")
    setActiveTab(activeButton)

    try {
      if (dashboardContent != null) {
        dashboardContent.setVisible(false)
        dashboardContent.setManaged(false)
      }

      val loader = new FXMLLoader(getClass.getResource(fxmlPath))
      val content: Parent = loader.load()
      val controller = loader.getController[AnyRef]

      // Assign user and additional references depending on controller type
      controller match {
        case c: MealController =>
          c.setUser(user)
          c.setDashboardController(this)
          println("MealController loaded and user set")

        case c: FoodController =>
          c.setUser(user)
          println("FoodController loaded and user set")

        case c: GoalController =>
          c.setUser(user)
          c.setDashboardController(this)
          c.loadCurrentGoals()
          println("GoalController loaded and user set")

        case c: StatisticsController =>
          c.setUser(user)
          println("StatisticsController loaded and user set")

        case c: ForecastingController =>
          c.setUser(user)
          println("ForecastingController loaded and user set")

        case c: AccountController =>
          c.setUser(user)
          println("AccountController loaded and user set")

        case c: UserGuideController =>
          c.setUser(user)
          println("UserGuideController loaded and user set")

        case c: AboutController =>
          c.setUser(user)
          println("AboutController loaded and user set")

        case _ =>
          println(s"Unknown controller type: ${controller.getClass.getName}")
      }

      // Add loaded content to the main content area
      if (contentArea != null) {
        clearContentArea()
        contentArea.getChildren.add(content)
      }

    } catch {
      case e: Exception =>
        e.printStackTrace()
        showError(s"Error loading content: ${e.getMessage}")
    }
  }

  /**
   * Update dashboard values (nutrition summary, progress bars, meal list)
   * based on currently selected date and current user.
   */
  def updateDashboard(): Unit = {
    currentUser.foreach { user =>
      try {
        val selectedDate = datePicker.getValue.format(dateFormatter)
        val meals: List[model.Meal[FoodItem]] = MealRepository.getMealsForDate(user.id, selectedDate)

        // Sum totals for each nutrient
        val totalCals: Double = meals.map(_.totalCalories.toDouble).sum
        val totalProt: Double = meals.map(_.totalProtein.toDouble).sum
        val totalCarbs: Double = meals.map(_.totalCarbs.toDouble).sum
        val totalFat: Double = meals.map(_.totalFat.toDouble).sum

        // Update nutrient labels
        if (caloriesLabel != null) caloriesLabel.setText(f"$totalCals%.0f")
        if (proteinLabel != null) proteinLabel.setText(f"$totalProt%.1fg")
        if (carbsLabel != null) carbsLabel.setText(f"$totalCarbs%.1fg")
        if (fatLabel != null) fatLabel.setText(f"$totalFat%.1fg")

        // Update goal labels and progress bars
        user.nutritionGoal match {
          case Some(goal) =>
            if (caloriesGoalLabel != null) caloriesGoalLabel.setText(f"/ ${goal.targetCalories}%.0f kcal")
            if (proteinGoalLabel != null) proteinGoalLabel.setText(f"/ ${goal.targetProtein}%.1fg")
            if (carbsGoalLabel != null) carbsGoalLabel.setText(f"/ ${goal.targetCarbs}%.1fg")
            if (fatGoalLabel != null) fatGoalLabel.setText(f"/ ${goal.targetFat}%.1fg")

            if (caloriesProgress != null) caloriesProgress.setProgress(math.min(1.0, totalCals / goal.targetCalories))
            if (proteinProgress != null) proteinProgress.setProgress(math.min(1.0, totalProt / goal.targetProtein))
            if (carbsProgress != null) carbsProgress.setProgress(math.min(1.0, totalCarbs / goal.targetCarbs))
            if (fatProgress != null) fatProgress.setProgress(math.min(1.0, totalFat / goal.targetFat))

          case None =>
            if (caloriesGoalLabel != null) caloriesGoalLabel.setText("/ No goal set")
            if (proteinGoalLabel != null) proteinGoalLabel.setText("/ No goal set")
            if (carbsGoalLabel != null) carbsGoalLabel.setText("/ No goal set")
            if (fatGoalLabel != null) fatGoalLabel.setText("/ No goal set")
        }

        // Populate today's meals list
        if (todayMealsList != null) {
          val mealItems = FXCollections.observableArrayList[String]()
          meals.foreach { meal =>
            mealItems.add(f"${meal.name}: ${meal.totalCalories}%.0f kcal (${meal.items.size} items)")
          }
          todayMealsList.setItems(mealItems)
        }

      } catch {
        case e: Exception =>
          e.printStackTrace()
          println(s"Error updating dashboard: ${e.getMessage}")
      }
    }
  }

  /** Display an error alert with a given message */
  private def showError(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.ERROR)
    alert.setTitle("Error")
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }
}
