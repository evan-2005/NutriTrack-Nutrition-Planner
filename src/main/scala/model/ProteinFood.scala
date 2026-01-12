package model

/**
 * Concrete class representing protein-rich foods.
 * Extends FoodItem to provide specific behavior for high-protein foods.
 */
class ProteinFood(
                   _id: Int,
                   _name: String,
                   _calories: Double,
                   _protein: Double,
                   _carbs: Double,
                   _fat: Double
                 ) extends FoodItem(_id, _name, _calories, _protein, _carbs, _fat) {

  // Define category as Protein for polymorphic behavior
  override def category: String = "Protein"

  /**
   * Calculate protein quality score based on protein density.
   * Higher score indicates better protein source.
   */
  def proteinQualityScore: Double = {
    (protein / calories) * 100
  }

  /**
   * Check if this is a lean protein source (low fat content relative to calories).
   */
  def isLean: Boolean = (fat * 9 / calories) < 30
}
