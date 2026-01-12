package model

/**
 * Abstract base class representing a food item in the nutrition tracking system.
 * Uses abstract class to enforce common structure while allowing subclass customization.
 *
 * @param _id Unique identifier for the food item
 * @param _name Name of the food item
 * @param _calories Caloric content in kcal
 * @param _protein Protein content in grams
 * @param _carbs Carbohydrate content in grams
 * @param _fat Fat content in grams
 */
abstract class FoodItem(
                         private val _id: Int,
                         private val _name: String,
                         private val _calories: Double,
                         private val _protein: Double,
                         private val _carbs: Double,
                         private val _fat: Double
                       ) {

  // Getters following Scala convention
  def id: Int = _id
  def name: String = _name
  def calories: Double = _calories
  def protein: Double = _protein
  def carbs: Double = _carbs
  def fat: Double = _fat

  /**
   * Abstract method to get the primary macronutrient category.
   * Must be implemented by concrete subclasses.
   */
  def category: String

  /**
   * Calculate the dominant macronutrient as a percentage of total calories.
   * Uses polymorphism - behavior depends on subclass category.
   */
  def dominantMacroPercentage: Double = {
    category match {
      case "Protein" => if (calories > 0) (protein * 4 / calories) * 100 else 0.0
      case "Carbohydrate" => if (calories > 0) (carbs * 4 / calories) * 100 else 0.0
      case "Fat" => if (calories > 0) (fat * 9 / calories) * 100 else 0.0
      case _ => 0.0
    }
  }

  /**
   * Check if this food item is high in its primary category.
   * Demonstrates template method pattern.
   */
  def isHighInCategory: Boolean = dominantMacroPercentage >= 40

  /**
   * Returns a formatted string representation of the food item.
   */
  override def toString: String =
    f"$name ($calories%.1f kcal) - P:${protein}%.1fg C:${carbs}%.1fg F:${fat}%.1fg"
}
