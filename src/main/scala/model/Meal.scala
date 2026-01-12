package model

import scala.collection.mutable.ArrayBuffer

/**
 * Class representing a meal containing multiple food items.
 * Uses generics (parametric polymorphism) to work with any FoodItem subtype.
 *
 * @param _id Unique identifier for the meal
 * @param _name Name of the meal (e.g., "Breakfast", "Lunch")
 * @param _date Date when the meal was consumed
 * @tparam T Type of FoodItem (must be FoodItem or its subclass)
 */
class Meal[T <: FoodItem](
                           private val _id: Int,
                           private val _name: String,
                           private val _date: String
                         ) {

  // Mutable collection to store food items in this meal
  private val _items = ArrayBuffer[T]()

  // Accessor methods
  def id: Int = _id
  def name: String = _name
  def date: String = _date
  def items: List[T] = _items.toList

  /**
   * Add a food item to this meal.
   */
  def addItem(item: T): Unit = {
    _items += item
  }

  /**
   * Remove a food item from this meal.
   */
  def removeItem(item: T): Unit = {
    _items -= item
  }

  /**
   * Calculate total calories in this meal.
   */
  def totalCalories: Double = _items.map(_.calories).sum

  /**
   * Calculate total protein in this meal.
   */
  def totalProtein: Double = _items.map(_.protein).sum

  /**
   * Calculate total carbs in this meal.
   */
  def totalCarbs: Double = _items.map(_.carbs).sum

  /**
   * Calculate total fat in this meal.
   */
  def totalFat: Double = _items.map(_.fat).sum

  /**
   * Get macronutrient distribution as percentages.
   * Returns tuple of (protein%, carbs%, fat%)
   */
  def macroDistribution: (Double, Double, Double) = {
    val total = totalCalories
    if (total > 0) {
      val proteinPct = (totalProtein * 4 / total) * 100
      val carbsPct = (totalCarbs * 4 / total) * 100
      val fatPct = (totalFat * 9 / total) * 100
      (proteinPct, carbsPct, fatPct)
    } else {
      (0.0, 0.0, 0.0)
    }
  }

  /**
   * Check if meal is balanced (each macro between 20-40% of calories).
   */
  def isBalanced: Boolean = {
    val (p, c, f) = macroDistribution
    p >= 20 && p <= 40 && c >= 20 && c <= 40 && f >= 20 && f <= 40
  }

  /**
   * Returns a formatted string representation of the meal.
   */
  override def toString: String = {
    f"$name on $date - ${_items.size} items, $totalCalories%.1f kcal"
  }
}

/**
 * Companion object providing factory methods for Meal creation.
 */
object Meal {
  /**
   * Factory method to create a new Meal instance.
   */
  def apply[T <: FoodItem](id: Int, name: String, date: String): Meal[T] = {
    new Meal[T](id, name, date)
  }
}
