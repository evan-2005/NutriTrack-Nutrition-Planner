package controller

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.{Parent, Scene}
import javafx.scene.control.{TextField, PasswordField, Button, Label}
import javafx.stage.Stage
import dao.UserRepository
import model.NormalUser

/**
 * Controller for the login screen.
 * Handles user authentication and navigation to registration.
 */
class LoginController {

  // ================== FXML Fields ==================
  @FXML private var usernameField: TextField = _          // TextField for entering username
  @FXML private var passwordField: PasswordField = _      // PasswordField for entering password
  @FXML private var loginButton: Button = _               // Button to trigger login
  @FXML private var errorLabel: Label = _                 // Label to display error messages

  // Store authenticated user for access across app
  private var currentUser: Option[NormalUser] = None     // Holds the currently logged-in user

  /**
   * Handle login button click.
   * Validates credentials and navigates to dashboard on success.
   */
  @FXML
  def handleLogin(): Unit = {
    val username = usernameField.getText.trim             // Retrieve and trim username input
    val password = passwordField.getText                  // Retrieve password input

    // Validate input
    if (username.isEmpty || password.isEmpty) {
      showError("Please enter both username and password") // Show error if fields are empty
      return
    }

    // Attempt authentication
    UserRepository.authenticate(username, password) match {
      case Some(user) =>
        currentUser = Some(user)                          // Save authenticated user
        navigateToDashboard(user)                         // Navigate to dashboard
      case None =>
        showError("Invalid username or password")         // Show error if authentication fails
    }
  }

  /**
   * Handle register button click.
   * Navigates to registration screen.
   */
  @FXML
  def handleRegister(): Unit = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/register.fxml")) // Load FXML
      val root: Parent = loader.load()

      val stage = usernameField.getScene.getWindow.asInstanceOf[Stage]  // Get current stage
      stage.setScene(new Scene(root, 800, 600))                          // Set registration scene
      stage.setTitle("NutriTrack - Register")                            // Set window title
    } catch {
      case e: Exception =>
        e.printStackTrace()
        showError("Error loading registration screen")                   // Show error if FXML fails
    }
  }

  /**
   * Navigate to dashboard after successful login.
   */
  private def navigateToDashboard(user: NormalUser): Unit = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/dashboard.fxml")) // Load dashboard FXML
      val root: Parent = loader.load()

      // Pass user to dashboard controller
      val controller = loader.getController[DashboardController]
      controller.setUser(user)                                           // Set logged-in user in controller

      val stage = usernameField.getScene.getWindow.asInstanceOf[Stage]   // Get current stage
      stage.setScene(new Scene(root, 1200, 700))                          // Set dashboard scene
      stage.setTitle("NutriTrack - Dashboard")                            // Set window title
    } catch {
      case e: Exception =>
        e.printStackTrace()
        showError("Error loading dashboard")                               // Show error if FXML fails
    }
  }

  /**
   * Display error message to user.
   */
  private def showError(message: String): Unit = {
    errorLabel.setText(message)                                           // Set error text
    errorLabel.setStyle("-fx-text-fill: red;")                             // Style error text in red
  }
}
