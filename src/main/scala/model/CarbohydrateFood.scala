package model

/**
 * Concrete class representing carbohydrate-rich foods.
 * Extends FoodItem to provide specific behavior for high-carb foods.
 */
class CarbohydrateFood(
                        _id: Int,
                        _name: String,
                        _calories: Double,
                        _protein: Double,
                        _carbs: Double,
                        _fat: Double,
                        val fiber: Double = 0.0  // Additional field specific to carbs
                      ) extends FoodItem(_id, _name, _calories, _protein, _carbs, _fat) {

  /**
   * Category of the food item.
   * Overrides base FoodItem property.
   */
  override def category: String = "Carbohydrate"

  /**
   * Calculate net carbs (total carbs minus fiber).
   * Useful for tracking glycemic impact.
   * @return net carbohydrate grams
   */
  def netCarbs: Double = math.max(0, carbs - fiber)

  /**
   * Check if this is a complex carbohydrate (high fiber content).
   * @return true if fiber >= 3g
   */
  def isComplex: Boolean = fiber >= 3.0

  /**
   * Calculate fiber percentage of total carbs.
   * @return fiber as percentage of total carbs
   */
  def fiberPercentage: Double = {
    if (carbs > 0) (fiber / carbs) * 100 else 0.0
  }
}
