package controller

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.scene.chart.{BarChart, LineChart, XYChart, NumberAxis, CategoryAxis}
import javafx.scene.chart.XYChart.Data
import javafx.collections.FXCollections
import javafx.application.Platform
import model.{NormalUser, FoodItem}
import dao.MealRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale
import scala.compiletime.uninitialized
import scala.jdk.CollectionConverters._

/**
 * Controller for the statistics page.
 * Displays average nutrition metrics and visualizes calorie/macronutrient trends
 * for a selected time period (daily or weekly grouping).
 */
class StatisticsController {

  // ================== FXML Labels ==================
  @FXML private var avgCaloriesLabel: Label = uninitialized  // Shows average calories
  @FXML private var avgProteinLabel: Label = uninitialized   // Shows average protein
  @FXML private var avgCarbsLabel: Label = uninitialized     // Shows average carbs
  @FXML private var avgFatLabel: Label = uninitialized       // Shows average fat

  // ================== FXML Charts ==================
  @FXML private var caloriesChart: BarChart[String, Number] = uninitialized  // Bar chart for calories
  @FXML private var macrosChart: BarChart[String, Number] = uninitialized    // Bar chart for protein/carbs/fat
  @FXML private var trendsChart: LineChart[String, Number] = uninitialized   // Line chart for trends

  // Toggle group for selecting period (7 days, 30 days, 90 days)
  @FXML private var periodToggleGroup: ToggleGroup = uninitialized

  // ================== Controller State ==================
  private var currentUser: Option[NormalUser] = None
  private var currentDays: Int = 7
  private var groupingMode: String = "Daily"

  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")   // For DB queries
  private val displayFormatter = DateTimeFormatter.ofPattern("MM/dd")     // For chart labels

  /**
   * Initialization logic after FXML load.
   * Sets up listener for period toggle group.
   */
  @FXML
  def initialize(): Unit = {
    if (periodToggleGroup != null) {
      periodToggleGroup.selectedToggleProperty().addListener((_, _, _) => handlePeriodChange())
    }
  }

  /**
   * Sets the current user for statistics calculations.
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)
    loadStatistics()
  }

  /**
   * Handles period selection changes (7, 30, 90 days).
   * Adjusts currentDays and groupingMode accordingly.
   */
  @FXML
  def handlePeriodChange(): Unit = {
    if (periodToggleGroup != null) {
      val selected = periodToggleGroup.getSelectedToggle
      if (selected != null) {
        val radioButton = selected.asInstanceOf[RadioButton]
        radioButton.getText match {
          case "Last 7 Days" =>
            currentDays = 7
            groupingMode = "Daily"
          case "Last 30 Days" =>
            currentDays = 30
            groupingMode = "Daily"
          case "Last 90 Days (Weekly)" =>
            currentDays = 90
            groupingMode = "Weekly"
          case _ =>
            currentDays = 7
            groupingMode = "Daily"
        }
        loadStatistics()
      }
    }
  }

  /**
   * Loads and processes statistics for the current user and selected period.
   * Calculates averages, aggregates weekly data if necessary, and updates charts.
   */
  @FXML
  def loadStatistics(): Unit = {
    currentUser.foreach { user =>
      try {
        val endDate = LocalDate.now()
        val startDate = endDate.minusDays(currentDays - 1)

        // Gather raw daily data
        val dates = (0 until currentDays).map(i => startDate.plusDays(i)).toList
        val dailyRawData = dates.map { date =>
          val meals = MealRepository.getMealsForDate(user.id, date.format(dateFormatter))
          (date,
            meals.map(_.totalCalories.toDouble).sum,
            meals.map(_.totalProtein.toDouble).sum,
            meals.map(_.totalCarbs.toDouble).sum,
            meals.map(_.totalFat.toDouble).sum)
        }

        // Aggregate weekly data if required
        val processedData: List[(String, Double, Double, Double, Double)] = groupingMode match {
          case "Weekly" =>
            val weekFields = WeekFields.of(Locale.getDefault())
            dailyRawData.groupBy { d =>
              val weekNum = d._1.get(weekFields.weekOfYear())
              val sortKey = d._1.getYear * 100 + weekNum
              val label = d._1.getMonth.toString.take(3).capitalize + " W" + weekNum
              (sortKey, label)
            }.toList.sortBy(_._1._1).map { case ((_, label), values) =>
              val count = values.size.toDouble
              (label, values.map(_._2).sum / count, values.map(_._3).sum / count, values.map(_._4).sum / count, values.map(_._5).sum / count)
            }
          case _ =>
            dailyRawData.map(d => (d._1.format(displayFormatter), d._2, d._3, d._4, d._5))
        }

        // Calculate averages
        val daysWithData = dailyRawData.count(_._2 > 0)
        val divisor = if (daysWithData > 0) daysWithData.toDouble else 1.0
        avgCaloriesLabel.setText(f"${dailyRawData.map(_._2).sum / divisor}%.0f kcal")
        avgProteinLabel.setText(f"${dailyRawData.map(_._3).sum / divisor}%.1fg")
        avgCarbsLabel.setText(f"${dailyRawData.map(_._4).sum / divisor}%.1fg")
        avgFatLabel.setText(f"${dailyRawData.map(_._5).sum / divisor}%.1fg")

        // Determine Y-axis max for charts
        val maxCals = if (processedData.nonEmpty) processedData.map(_._2).max else 0.0
        val yAxisMax = if (maxCals > 0) math.ceil(maxCals / 200) * 200 + 400 else 1000.0

        // Update charts on JavaFX thread
        Platform.runLater(() => {
          updateCaloriesChart(processedData, yAxisMax)
          updateMacrosChart(processedData)
          updateTrendsChart(processedData, yAxisMax)
        })

      } catch { case e: Exception => e.printStackTrace() }
    }
  }

  /**
   * Updates the calories bar chart with new data.
   */
  private def updateCaloriesChart(data: List[(String, Double, Double, Double, Double)], yMax: Double): Unit = {
    if (caloriesChart != null) {
      val xAxis = caloriesChart.getXAxis.asInstanceOf[CategoryAxis]

      caloriesChart.getData.clear()
      xAxis.getCategories.clear()

      val categoryList = FXCollections.observableArrayList(data.map(_._1).asJava)
      xAxis.setCategories(categoryList)
      xAxis.setTickLabelRotation(if (currentDays > 7) 45 else 0)

      val series = new XYChart.Series[String, Number]()
      series.setName("Calories")
      data.foreach { case (lbl, cals, _, _, _) => series.getData.add(new Data(lbl, cals)) }
      caloriesChart.getData.add(series)

      val yAxis = caloriesChart.getYAxis.asInstanceOf[NumberAxis]
      yAxis.setAutoRanging(false); yAxis.setLowerBound(0); yAxis.setUpperBound(yMax); yAxis.setTickUnit(200)
    }
  }

  /**
   * Updates the macronutrients bar chart with protein, carbs, and fat.
   */
  private def updateMacrosChart(data: List[(String, Double, Double, Double, Double)]): Unit = {
    if (macrosChart != null) {
      val xAxis = macrosChart.getXAxis.asInstanceOf[CategoryAxis]

      macrosChart.getData.clear()
      xAxis.getCategories.clear()

      val categoryList = FXCollections.observableArrayList(data.map(_._1).asJava)
      xAxis.setCategories(categoryList)
      xAxis.setTickLabelRotation(if (currentDays > 7) 45 else 0)

      val pS = new XYChart.Series[String, Number](); val cS = new XYChart.Series[String, Number](); val fS = new XYChart.Series[String, Number]()
      pS.setName("Protein"); cS.setName("Carbs"); fS.setName("Fat")

      data.foreach { d =>
        pS.getData.add(new Data(d._1, d._3)); cS.getData.add(new Data(d._1, d._4)); fS.getData.add(new Data(d._1, d._5))
      }
      macrosChart.getData.addAll(pS, cS, fS)

      macrosChart.applyCss()
      macrosChart.layout()

      // Apply colors to bars
      try {
        pS.getData.asScala.foreach(d => if(d.getNode != null) d.getNode.setStyle("-fx-bar-fill: #2ecc71;"))
        cS.getData.asScala.foreach(d => if(d.getNode != null) d.getNode.setStyle("-fx-bar-fill: #f39c12;"))
        fS.getData.asScala.foreach(d => if(d.getNode != null) d.getNode.setStyle("-fx-bar-fill: #e74c3c;"))
      } catch { case _: Exception => }
    }
  }

  /**
   * Updates the trends line chart with calorie trends.
   */
  private def updateTrendsChart(data: List[(String, Double, Double, Double, Double)], yMax: Double): Unit = {
    if (trendsChart != null) {
      val xAxis = trendsChart.getXAxis.asInstanceOf[CategoryAxis]

      trendsChart.getData.clear()
      xAxis.getCategories.clear()

      val categoryList = FXCollections.observableArrayList(data.map(_._1).asJava)
      xAxis.setCategories(categoryList)
      xAxis.setTickLabelRotation(if (currentDays > 7) 45 else 0)

      val series = new XYChart.Series[String, Number]()
      series.setName("Trend")
      data.foreach { case (lbl, cals, _, _, _) => series.getData.add(new Data(lbl, cals)) }
      trendsChart.getData.add(series)

      val yAxis = trendsChart.getYAxis.asInstanceOf[NumberAxis]
      yAxis.setAutoRanging(false); yAxis.setLowerBound(0); yAxis.setUpperBound(yMax); yAxis.setTickUnit(200)
    }
  }
}
