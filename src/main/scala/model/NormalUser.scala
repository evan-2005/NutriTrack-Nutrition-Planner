package model

import scala.collection.mutable.ArrayBuffer

/**
 * Concrete class representing a standard user with nutrition tracking capabilities.
 * Extends User to provide specific behavior for regular users.
 */
class NormalUser(
                  _id: Int,
                  _username: String,
                  _email: String,
                  _password: String,
                  private var _nutritionGoal: Option[NutritionGoal] = None
                ) extends User(_id, _username, _email, _password) {

  // Collection to store user's meals
  private val _meals = ArrayBuffer[Meal[FoodItem]]()

  // Returns the type of user
  override def userType: String = "Normal User"

  // Accessors
  def nutritionGoal: Option[NutritionGoal] = _nutritionGoal
  def meals: List[Meal[FoodItem]] = _meals.toList

  /**
   * Set or update the user's nutrition goal.
   */
  def setNutritionGoal(goal: NutritionGoal): Unit = {
    _nutritionGoal = Some(goal)
  }

  /**
   * Add a meal to the user's meal history.
   */
  def addMeal(meal: Meal[FoodItem]): Unit = {
    _meals += meal
  }

  /**
   * Get meals for a specific date.
   */
  def getMealsForDate(date: String): List[Meal[FoodItem]] = {
    _meals.filter(_.date == date).toList
  }

  /**
   * Calculate total calories consumed on a specific date.
   */
  def dailyCalories(date: String): Double = {
    getMealsForDate(date).map(_.totalCalories).sum
  }

  /**
   * Calculate total protein consumed on a specific date.
   */
  def dailyProtein(date: String): Double = {
    getMealsForDate(date).map(_.totalProtein).sum
  }

  /**
   * Calculate total carbs consumed on a specific date.
   */
  def dailyCarbs(date: String): Double = {
    getMealsForDate(date).map(_.totalCarbs).sum
  }

  /**
   * Calculate total fat consumed on a specific date.
   */
  def dailyFat(date: String): Double = {
    getMealsForDate(date).map(_.totalFat).sum
  }

  /**
   * Check if user met their nutrition goal on a specific date.
   */
  def goalMetOnDate(date: String): Boolean = {
    _nutritionGoal match {
      case Some(goal) =>
        val calories = dailyCalories(date)
        goal.calorieGoalMet(calories)
      case None => false
    }
  }

  /**
   * Get nutrition progress report for a specific date.
   */
  def progressReport(date: String): Option[String] = {
    _nutritionGoal.map { goal =>
      val cals = dailyCalories(date)
      val prot = dailyProtein(date)
      val carbs = dailyCarbs(date)
      val fat = dailyFat(date)

      f"""Progress Report for $date:
         |Calories: $cals%.1f / ${goal.targetCalories}%.1f (${goal.overallProgress(cals, prot, carbs, fat)}%.1f%%)
         |Protein: $prot%.1fg / ${goal.targetProtein}%.1fg
         |Carbs: $carbs%.1fg / ${goal.targetCarbs}%.1fg
         |Fat: $fat%.1fg / ${goal.targetFat}%.1fg""".stripMargin
    }
  }
}

/**
 * Companion object for NormalUser factory methods.
 */
object NormalUser {
  /**
   * Factory method to create a NormalUser instance.
   */
  def apply(id: Int, username: String, email: String, password: String): NormalUser = {
    new NormalUser(id, username, email, password)
  }
}
