package model

/**
 * Case class representing daily nutrition tracking summary.
 * Immutable value object for aggregating daily nutrition data.
 *
 * @param date The date being tracked
 * @param meals List of meals consumed on this date
 * @param goal Optional nutrition goal for comparison
 */
case class DailyTracker(
                         date: String,
                         meals: List[Meal[FoodItem]],
                         goal: Option[NutritionGoal] = None
                       ) {

  /**
   * Calculate total calories for the day by summing all meals.
   */
  lazy val totalCalories: Double = meals.map(_.totalCalories).sum

  /**
   * Calculate total protein for the day by summing all meals.
   */
  lazy val totalProtein: Double = meals.map(_.totalProtein).sum

  /**
   * Calculate total carbs for the day by summing all meals.
   */
  lazy val totalCarbs: Double = meals.map(_.totalCarbs).sum

  /**
   * Calculate total fat for the day by summing all meals.
   */
  lazy val totalFat: Double = meals.map(_.totalFat).sum

  /**
   * Get calorie goal status as a descriptive string.
   * Returns "Goal Met", "Under Goal", "Over Goal", or "No Goal Set".
   */
  def calorieStatus: String = goal match {
    case Some(g) if g.calorieGoalMet(totalCalories) => "Goal Met"
    case Some(g) if totalCalories < g.targetCalories => "Under Goal"
    case Some(g) => "Over Goal"
    case None => "No Goal Set"
  }

  /**
   * Calculate remaining calories relative to goal.
   * Returns 0.0 if no goal is set.
   */
  def remainingCalories: Double = goal match {
    case Some(g) => g.targetCalories - totalCalories
    case None => 0.0
  }

  /**
   * Generate a formatted summary report for the day.
   * Includes total macros, number of meals, and goal progress if applicable.
   */
  def summary: String = {
    val sb = new StringBuilder()
    sb.append(f"Daily Summary for $date\n")
    sb.append(f"Total Calories: $totalCalories%.1f kcal\n")
    sb.append(f"Total Protein: $totalProtein%.1fg\n")
    sb.append(f"Total Carbs: $totalCarbs%.1fg\n")
    sb.append(f"Total Fat: $totalFat%.1fg\n")
    sb.append(f"Meals Logged: ${meals.size}\n")
    sb.append(f"Status: $calorieStatus")

    goal.foreach { g =>
      sb.append(f"\n\nGoal Progress:")
      sb.append(f"\nCalories: $totalCalories%.1f / ${g.targetCalories}%.1f")
      sb.append(f"\nProtein: $totalProtein%.1fg / ${g.targetProtein}%.1fg (${g.proteinProgress(totalProtein)}%.1f%%)")
      sb.append(f"\nCarbs: $totalCarbs%.1fg / ${g.targetCarbs}%.1fg (${g.carbsProgress(totalCarbs)}%.1f%%)")
      sb.append(f"\nFat: $totalFat%.1fg / ${g.targetFat}%.1fg (${g.fatProgress(totalFat)}%.1f%%)")
    }

    sb.toString
  }
}
