package controller

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.scene.layout.VBox
import javafx.collections.FXCollections
import model.NormalUser
import dao.MealRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import scala.compiletime.uninitialized

/**
 * Controller for the Weight Forecasting page.
 * Provides predictions for weight change based on user metrics, calorie intake, and activity levels.
 * Uses Mifflin-St Jeor equation for BMR and TDEE calculations.
 */
class ForecastingController {

  // ================== FXML Input Fields ==================
  @FXML private var currentWeightField: TextField = uninitialized // Current body weight (kg)
  @FXML private var goalWeightField: TextField = uninitialized    // Desired target weight (kg)
  @FXML private var heightField: TextField = uninitialized        // User height (cm)
  @FXML private var ageField: TextField = uninitialized           // Age in years
  @FXML private var activityLevelComboBox: ComboBox[String] = uninitialized // Physical activity level
  @FXML private var genderComboBox: ComboBox[String] = uninitialized        // Gender selection

  // ================== FXML Result Labels - Current Status ==================
  @FXML private var currentBMILabel: Label = uninitialized
  @FXML private var bmiCategoryLabel: Label = uninitialized
  @FXML private var dailyCalorieNeedLabel: Label = uninitialized
  @FXML private var calorieDetailLabel: Label = uninitialized
  @FXML private var avgIntakeLabel: Label = uninitialized
  @FXML private var intakeDetailLabel: Label = uninitialized
  @FXML private var surplusDeficitLabel: Label = uninitialized
  @FXML private var surplusDeficitDetailLabel: Label = uninitialized

  // ================== FXML Result Labels - Predictions ==================
  @FXML private var oneMonthLabel: Label = uninitialized
  @FXML private var threeMonthsLabel: Label = uninitialized
  @FXML private var goalWeightResultLabel: Label = uninitialized
  @FXML private var timeToGoalLabel: Label = uninitialized
  @FXML private var recommendationLabel: Label = uninitialized

  // ================== Error Handling and Results Section ==================
  @FXML private var errorLabel: Label = uninitialized
  @FXML private var resultsSection: VBox = uninitialized

  // ================== Internal State ==================
  private var currentUser: Option[NormalUser] = None
  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

  /**
   * Initialize ComboBoxes and default selections.
   * Called automatically after FXML is loaded.
   */
  @FXML
  def initialize(): Unit = {
    println("ForecastingController initialized")

    // Populate Activity Level ComboBox with common activity multipliers
    if (activityLevelComboBox != null) {
      val activityLevels = FXCollections.observableArrayList(
        "Sedentary (little or no exercise)",
        "Lightly Active (exercise 1-2 days/week)",
        "Moderately Active (exercise 3-5 days/week)",
        "Very Active (exercise 6-7 days/week)",
        "Extremely Active (intense exercise daily + physical job)"
      )
      activityLevelComboBox.setItems(activityLevels)
      activityLevelComboBox.setValue("Moderately Active (exercise 3-5 days/week)")
    }

    // Populate Gender ComboBox
    if (genderComboBox != null) {
      val genders = FXCollections.observableArrayList("Male", "Female", "Other")
      genderComboBox.setItems(genders)
      genderComboBox.setValue("Male")
    }
  }

  /**
   * Set the current logged-in user.
   * @param user NormalUser object
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)
    println(s"ForecastingController: User set to ${user.username}")
  }

  /**
   * Triggered when the user clicks the "Calculate Forecast" button.
   * Computes BMI, BMR, TDEE, daily surplus/deficit, and weight predictions.
   */
  @FXML
  def calculateForecast(): Unit = {
    try {
      clearError() // Clear previous error messages

      // ---------------- Parse and validate inputs ----------------
      val currentWeight = parseDouble(currentWeightField.getText, "Current Weight")
      val goalWeight = parseDouble(goalWeightField.getText, "Goal Weight")
      val height = parseDouble(heightField.getText, "Height")
      val age = parseInt(ageField.getText, "Age")

      // Basic sanity checks
      if (currentWeight <= 0 || goalWeight <= 0 || height <= 0 || age <= 0) {
        showError("All values must be positive numbers")
        return
      }
      if (currentWeight > 500 || goalWeight > 500) {
        showError("Weight must be less than 500 kg")
        return
      }
      if (height < 50 || height > 300) {
        showError("Height must be between 50 and 300 cm")
        return
      }
      if (age < 1 || age > 120) {
        showError("Age must be between 1 and 120 years")
        return
      }

      val gender = genderComboBox.getValue
      val activityLevel = activityLevelComboBox.getValue

      // ---------------- Calculate BMI ----------------
      val heightInMeters = height / 100.0
      val bmi = currentWeight / (heightInMeters * heightInMeters)
      val bmiCategory = getBMICategory(bmi)

      // ---------------- Calculate BMR (Mifflin-St Jeor) ----------------
      val bmr = gender match {
        case "Male" => 10 * currentWeight + 6.25 * height - 5 * age + 5
        case "Female" => 10 * currentWeight + 6.25 * height - 5 * age - 161
        case "Other" => 10 * currentWeight + 6.25 * height - 5 * age - 78
        case _ => 10 * currentWeight + 6.25 * height - 5 * age + 5
      }

      // ---------------- Calculate TDEE ----------------
      val activityMultiplier = getActivityMultiplier(activityLevel)
      val tdee = bmr * activityMultiplier

      // ---------------- Average intake over last 30 days ----------------
      val avgIntake = calculateAverageIntake()

      // ---------------- Daily caloric surplus or deficit ----------------
      val dailyDifference = avgIntake - tdee

      // ---------------- Weight predictions ----------------
      val caloriesPerKg = 7700.0
      val monthlyChange = (dailyDifference * 30) / caloriesPerKg
      val threeMonthChange = (dailyDifference * 90) / caloriesPerKg
      val oneMonthWeight = math.max(30.0, math.min(500.0, currentWeight + monthlyChange))
      val threeMonthsWeight = math.max(30.0, math.min(500.0, currentWeight + threeMonthChange))

      // ---------------- Time to goal calculation ----------------
      val weightDifference = currentWeight - goalWeight
      val daysToGoal = if (math.abs(dailyDifference) > 10) {
        math.abs(weightDifference * caloriesPerKg / dailyDifference)
      } else {
        -1.0 // Cannot calculate meaningful progress
      }

      // ---------------- Update UI ----------------
      updateResults(
        bmi, bmiCategory, tdee, avgIntake, dailyDifference,
        oneMonthWeight, threeMonthsWeight, goalWeight, daysToGoal, currentWeight
      )

      if (resultsSection != null) resultsSection.setVisible(true)

      println(s"Forecast calculated: BMR=$bmr, TDEE=$tdee, Avg Intake=$avgIntake")

    } catch {
      case e: NumberFormatException =>
        showError("Please enter valid numbers in all fields")
      case e: Exception =>
        e.printStackTrace()
        showError(s"Error calculating forecast: ${e.getMessage}")
    }
  }

  /**
   * Update all result labels with calculations and recommendations.
   */
  private def updateResults(bmi: Double, bmiCategory: String, tdee: Double,
                            avgIntake: Double, dailyDiff: Double,
                            oneMonth: Double, threeMonths: Double,
                            goal: Double, daysToGoal: Double, currentWeight: Double): Unit = {

    // ---------------- BMI ----------------
    if (currentBMILabel != null) currentBMILabel.setText(f"$bmi%.1f")
    if (bmiCategoryLabel != null) {
      bmiCategoryLabel.setText(bmiCategory)
      bmiCategoryLabel.setStyle(getBMIColor(bmi))
    }

    // ---------------- Daily Calorie Need ----------------
    if (dailyCalorieNeedLabel != null) dailyCalorieNeedLabel.setText(f"$tdee%.0f kcal")
    if (calorieDetailLabel != null) calorieDetailLabel.setText("To maintain current weight")

    // ---------------- Average Intake ----------------
    if (avgIntakeLabel != null) avgIntakeLabel.setText(f"$avgIntake%.0f kcal")
    if (intakeDetailLabel != null) intakeDetailLabel.setText("Based on last 30 days")

    // ---------------- Surplus/Deficit ----------------
    if (surplusDeficitLabel != null) {
      val sign = if (dailyDiff >= 0) "+" else ""
      surplusDeficitLabel.setText(f"$sign$dailyDiff%.0f kcal/day")
    }
    if (surplusDeficitDetailLabel != null) {
      val text = if (dailyDiff > 0) "Caloric surplus (gaining)" else "Caloric deficit (losing)"
      surplusDeficitDetailLabel.setText(text)
      surplusDeficitDetailLabel.setStyle(if (dailyDiff > 0) "-fx-text-fill: #e74c3c;" else "-fx-text-fill: #27ae60;")
    }

    // ---------------- Weight Predictions ----------------
    if (oneMonthLabel != null) oneMonthLabel.setText(f"$oneMonth%.1f kg")
    if (threeMonthsLabel != null) threeMonthsLabel.setText(f"$threeMonths%.1f kg")
    if (goalWeightResultLabel != null) goalWeightResultLabel.setText(f"$goal%.1f kg")

    // ---------------- Time to Goal ----------------
    if (timeToGoalLabel != null) {
      if (daysToGoal > 0 && daysToGoal < 3650) {
        val months = (daysToGoal / 30).toInt
        val days = (daysToGoal % 30).toInt
        timeToGoalLabel.setText(if (months > 0) s"~$months months, $days days" else s"~$days days")
      } else if (math.abs(dailyDiff) < 10) {
        timeToGoalLabel.setText("N/A (no deficit/surplus)")
      } else if ((dailyDiff > 0 && goal > currentWeight) || (dailyDiff < 0 && goal < currentWeight)) {
        timeToGoalLabel.setText("Already trending toward goal")
      } else {
        timeToGoalLabel.setText("> 10 years")
      }
    }

    // ---------------- Recommendations ----------------
    if (recommendationLabel != null) {
      recommendationLabel.setText(generateRecommendation(bmi, dailyDiff, currentWeight, goal, tdee))
    }
  }

  /**
   * Generates a personalized recommendation based on BMI, current intake, and goals.
   */
  private def generateRecommendation(bmi: Double, dailyDiff: Double,
                                     current: Double, goal: Double, tdee: Double): String = {
    val weightDiff = current - goal
    val recommendations = new StringBuilder()

    if (math.abs(weightDiff) < 2) {
      recommendations.append("✓ You're already close to your goal weight! Focus on maintaining your current habits.\n\n")
    } else if (weightDiff > 0) { // Weight loss recommendation
      val recommendedDeficit = 500
      val targetCalories = tdee - recommendedDeficit
      recommendations.append(f"To reach your goal of losing ${math.abs(weightDiff)}%.1f kg:\n\n")
      recommendations.append(f"• Target: $targetCalories%.0f calories per day (500 cal deficit)\n")
      recommendations.append("• Expected loss: ~0.5 kg per week (safe and sustainable)\n")
      if (dailyDiff > -400) {
        val neededChange = math.abs(-500 - dailyDiff)
        recommendations.append(f"• Increase deficit by $neededChange%.0f calories through diet or exercise\n")
      } else {
        recommendations.append("• You're already on track! Keep up the good work.\n")
      }
    } else { // Weight gain recommendation
      val recommendedSurplus = 300
      val targetCalories = tdee + recommendedSurplus
      recommendations.append(f"To reach your goal of gaining ${math.abs(weightDiff)}%.1f kg:\n\n")
      recommendations.append(f"• Target: $targetCalories%.0f calories per day (300 cal surplus)\n")
      recommendations.append("• Expected gain: ~0.3 kg per week\n")
      if (dailyDiff < 200) {
        val neededChange = 300 - dailyDiff
        recommendations.append(f"• Increase intake by $neededChange%.0f calories\n")
      } else {
        recommendations.append("• You're on the right track!\n")
      }
    }

    // BMI-specific advice
    if (bmi < 18.5) recommendations.append("⚠ Your BMI is in the underweight range. Please consult a healthcare provider.\n")
    else if (bmi >= 30) recommendations.append("⚠ Your BMI is in the obese range. Consult a healthcare provider for a safe weight loss plan.\n")
    else if (bmi >= 25) recommendations.append("ℹ Your BMI is in the overweight range. Consider gradual weight loss.\n")
    else recommendations.append("✓ Your BMI is in the healthy range.\n")

    // General tips
    recommendations.append("\n💡 Important Tips:\n")
    recommendations.append("• Sustainable weight change is gradual (0.5-1 kg per week)\n")
    recommendations.append("• Extreme deficits or surpluses are not recommended\n")
    recommendations.append("• Stay hydrated and maintain balanced nutrition\n")
    recommendations.append("• Combine diet with regular exercise for best results")

    recommendations.toString()
  }

  /**
   * Calculates average calorie intake for the past 30 days using MealRepository.
   */
  private def calculateAverageIntake(): Double = {
    currentUser match {
      case Some(user) =>
        val endDate = LocalDate.now()
        val dates = (0 until 30).map(i => endDate.minusDays(i).format(dateFormatter)).toList
        val dailyIntakes = dates.map { date =>
          val meals = MealRepository.getMealsForDate(user.id, date)
          meals.map(_.totalCalories.toDouble).sum
        }
        val daysWithData = dailyIntakes.count(_ > 0)
        if (daysWithData > 0) dailyIntakes.sum / daysWithData else 2000.0
      case None => 2000.0
    }
  }

  // ---------------- Utility Methods ----------------

  private def getBMICategory(bmi: Double): String =
    if (bmi < 18.5) "Underweight"
    else if (bmi < 25) "Normal weight"
    else if (bmi < 30) "Overweight"
    else "Obese"

  private def getBMIColor(bmi: Double): String =
    if (bmi < 18.5 || bmi >= 30) "-fx-text-fill: #e74c3c;"
    else if (bmi >= 25) "-fx-text-fill: #f39c12;"
    else "-fx-text-fill: #27ae60;"

  private def getActivityMultiplier(level: String): Double = level match {
    case "Sedentary (little or no exercise)" => 1.2
    case "Lightly Active (exercise 1-2 days/week)" => 1.375
    case "Moderately Active (exercise 3-5 days/week)" => 1.55
    case "Very Active (exercise 6-7 days/week)" => 1.725
    case "Extremely Active (intense exercise daily + physical job)" => 1.9
    case _ => 1.55
  }

  private def parseDouble(text: String, fieldName: String): Double = {
    if (text == null || text.trim.isEmpty) throw new NumberFormatException(s"$fieldName is required")
    text.trim.toDouble
  }

  private def parseInt(text: String, fieldName: String): Int = {
    if (text == null || text.trim.isEmpty) throw new NumberFormatException(s"$fieldName is required")
    text.trim.toInt
  }

  private def showError(message: String): Unit = {
    if (errorLabel != null) errorLabel.setText("❌ " + message)
  }

  private def clearError(): Unit = {
    if (errorLabel != null) errorLabel.setText("")
  }
}
