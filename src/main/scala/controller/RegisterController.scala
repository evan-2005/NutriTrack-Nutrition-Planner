package controller

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.{Parent, Scene}
import javafx.scene.control.{TextField, PasswordField, Label}
import javafx.stage.Stage
import dao.UserRepository

/**
 * Controller for the user registration screen.
 * Handles user input validation, account creation, and navigation back to login.
 */
class RegisterController {

  // ================== FXML Fields ==================
  @FXML private var usernameField: TextField = _         // Input for username
  @FXML private var emailField: TextField = _            // Input for email
  @FXML private var passwordField: PasswordField = _    // Input for password
  @FXML private var confirmPasswordField: PasswordField = _ // Input to confirm password
  @FXML private var messageLabel: Label = _             // Label to show success/error messages

  /**
   * Handles the register button click.
   * Validates inputs and registers a new user if valid.
   */
  @FXML
  def handleRegister(): Unit = {
    val username = usernameField.getText.trim
    val email = emailField.getText.trim
    val password = passwordField.getText
    val confirmPassword = confirmPasswordField.getText

    // ================== Validation ==================
    if (username.isEmpty || email.isEmpty || password.isEmpty) {
      showMessage("All fields are required", isError = true)
      return
    }

    if (!email.contains("@")) {
      showMessage("Invalid email format", isError = true)
      return
    }

    if (password != confirmPassword) {
      showMessage("Passwords do not match", isError = true)
      return
    }

    if (password.length < 6) {
      showMessage("Password must be at least 6 characters", isError = true)
      return
    }

    // ================== Registration ==================
    UserRepository.register(username, email, password) match {
      case Some(_) =>
        showMessage("Registration successful! Redirecting to login...", isError = false)
        // Delay and navigate back to login
        new Thread(() => {
          Thread.sleep(1500)
          javafx.application.Platform.runLater(() => handleBackToLogin())
        }).start()
      case None =>
        showMessage("Username or email already exists", isError = true)
    }
  }

  /**
   * Navigates back to the login screen.
   */
  @FXML
  def handleBackToLogin(): Unit = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/login.fxml"))
      val root: Parent = loader.load()
      val stage = usernameField.getScene.getWindow.asInstanceOf[Stage]
      stage.setScene(new Scene(root, 800, 600))
      stage.setTitle("NutriTrack - Login")
    } catch {
      case e: Exception => e.printStackTrace()
    }
  }

  /**
   * Displays a message in the messageLabel.
   * @param message The message text
   * @param isError Whether the message is an error (red) or success (green)
   */
  private def showMessage(message: String, isError: Boolean): Unit = {
    messageLabel.setText(message)
    messageLabel.setStyle(if (isError) "-fx-text-fill: red;" else "-fx-text-fill: green;")
  }
}
