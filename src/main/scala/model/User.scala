package model

/**
 * Abstract base class representing a user in the system.
 * Demonstrates inheritance hierarchy for different user types.
 *
 * @param _id Unique user identifier
 * @param _username Username for login
 * @param _email User's email address
 * @param _password Hashed password
 */
abstract class User(
                     private val _id: Int,
                     private val _username: String,
                     private val _email: String,
                     private val _password: String
                   ) {

  // Getters following Scala convention
  def id: Int = _id
  def username: String = _username
  def email: String = _email
  def password: String = _password

  /**
   * Abstract method to get user type.
   * Must be implemented by concrete subclasses.
   */
  def userType: String

  /**
   * Authenticate user by comparing provided password.
   * Simple comparison; in production, use secure hashing.
   */
  def authenticate(providedPassword: String): Boolean = {
    _password == providedPassword
  }

  override def toString: String = s"$username ($email) - $userType"
}
