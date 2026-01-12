package model

/**
 * Case class representing a user's daily nutrition goals.
 * Uses case class for immutable value object with automatic equals/hashCode.
 *
 * @param targetCalories Daily calorie target
 * @param targetProtein Daily protein target in grams
 * @param targetCarbs Daily carbohydrate target in grams
 * @param targetFat Daily fat target in grams
 */
case class NutritionGoal(
                          targetCalories: Double,
                          targetProtein: Double,
                          targetCarbs: Double,
                          targetFat: Double
                        ) {

  /**
   * Check if actual intake meets the calorie goal (within 10% tolerance).
   */
  def calorieGoalMet(actualCalories: Double): Boolean = {
    val tolerance = targetCalories * 0.1
    actualCalories >= (targetCalories - tolerance) &&
      actualCalories <= (targetCalories + tolerance)
  }

  /**
   * Calculate progress towards protein goal as percentage.
   */
  def proteinProgress(actualProtein: Double): Double = {
    if (targetProtein > 0) (actualProtein / targetProtein) * 100 else 0.0
  }

  /**
   * Calculate progress towards carbs goal as percentage.
   */
  def carbsProgress(actualCarbs: Double): Double = {
    if (targetCarbs > 0) (actualCarbs / targetCarbs) * 100 else 0.0
  }

  /**
   * Calculate progress towards fat goal as percentage.
   */
  def fatProgress(actualFat: Double): Double = {
    if (targetFat > 0) (actualFat / targetFat) * 100 else 0.0
  }

  /**
   * Get overall progress score (average of all macros and calories).
   */
  def overallProgress(actualCalories: Double, actualProtein: Double,
                      actualCarbs: Double, actualFat: Double): Double = {
    val calProg = if (targetCalories > 0) (actualCalories / targetCalories) * 100 else 0
    val protProg = proteinProgress(actualProtein)
    val carbProg = carbsProgress(actualCarbs)
    val fatProg = fatProgress(actualFat)
    (calProg + protProg + carbProg + fatProg) / 4.0
  }
}

/**
 * Companion object providing preset goal configurations.
 */
object NutritionGoal {

  /**
   * Standard goal for moderate activity level (2000 cal diet).
   */
  def standard: NutritionGoal =
    NutritionGoal(2000, 150, 225, 67)

  /**
   * High protein goal for muscle building.
   */
  def highProtein: NutritionGoal =
    NutritionGoal(2200, 200, 200, 73)

  /**
   * Low carb goal for weight loss.
   */
  def lowCarb: NutritionGoal =
    NutritionGoal(1800, 135, 90, 100)
}
