package model

/**
 * Concrete class representing fat-rich foods.
 * Extends FoodItem to provide specific behavior for high-fat foods.
 */
class FatFood(
               _id: Int,
               _name: String,
               _calories: Double,
               _protein: Double,
               _carbs: Double,
               _fat: Double,
               val saturatedFat: Double = 0.0  // Additional field for fat quality
             ) extends FoodItem(_id, _name, _calories, _protein, _carbs, _fat) {

  /**
   * Category name for this food type.
   */
  override def category: String = "Fat"

  /**
   * Calculate unsaturated fat content (total fat minus saturated fat).
   * Useful for assessing healthiness of the fat source.
   */
  def unsaturatedFat: Double = math.max(0, fat - saturatedFat)

  /**
   * Check if this food is primarily a healthy fat source.
   * Returns true if at least 70% of the fat is unsaturated.
   */
  def isHealthyFat: Boolean = {
    if (fat > 0) (unsaturatedFat / fat) >= 0.7 else false
  }

  /**
   * Compute ratio of unsaturated fat to saturated fat.
   * Returns Double.PositiveInfinity if saturated fat is 0.
   */
  def fatQualityRatio: Double = {
    if (saturatedFat > 0) unsaturatedFat / saturatedFat else Double.PositiveInfinity
  }
}
