package controller

import javafx.fxml.FXML
import model.NormalUser
import scala.compiletime.uninitialized

/**
 * Controller for the About page.
 * Displays application information, features, and credits.
 */
class AboutController {

  // Optional variable to store the currently logged-in user
  private var currentUser: Option[NormalUser] = None

  /**
   * Called automatically after the FXML is loaded.
   * Used to perform any initialization logic.
   */
  @FXML
  def initialize(): Unit = {
    println("AboutController initialized")  // Debug: confirm controller initialization
  }

  /**
   * Set the current user for this controller.
   * @param user The NormalUser instance representing the logged-in user.
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)  // Store the user in the optional variable
    println(s"AboutController: User set to ${user.username}")  // Debug: confirm user assignment
  }
}
