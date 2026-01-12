package controller

import javafx.fxml.FXML
import model.NormalUser
import scala.compiletime.uninitialized

/**
 * Controller for the User Guide page.
 * Provides comprehensive instructions for using the application.
 */
class UserGuideController {

  // Holds the currently logged-in user
  private var currentUser: Option[NormalUser] = None

  /**
   * Initialization logic after FXML load.
   * Currently logs initialization to console.
   */
  @FXML
  def initialize(): Unit = {
    println("UserGuideController initialized")
  }

  /**
   * Sets the current user for the user guide context.
   * @param user The authenticated NormalUser
   */
  def setUser(user: NormalUser): Unit = {
    currentUser = Some(user)
    println(s"UserGuideController: User set to ${user.username}")
  }
}
