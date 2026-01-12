import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.{Parent, Scene}
import javafx.stage.Stage
import javafx.scene.image.Image
import util.DatabaseConnection
import java.io.FileInputStream
import java.nio.file.{Paths, Files}

/**
 * Main entry point for the NutriTrack application.
 * Uses JavaFX Application framework with Scala 3.
 * Initializes the database and launches the GUI.
 */
object MainApp {
  def main(args: Array[String]): Unit = {
    println("Starting NutriTrack Application...")

    try {
      // Initialize SQLite database and default food items
      DatabaseConnection.initializeDatabase()
      println("Database initialized successfully!")

      // Launch JavaFX application
      Application.launch(classOf[NutriTrackApp], args*)
      println("Application started successfully!")
    } catch {
      case e: Exception =>
        e.printStackTrace()
        println(s"Error starting application: ${e.getMessage}")
    }
  }
}

/**
 * JavaFX Application class for NutriTrack.
 * Extends javafx.application.Application to integrate with JavaFX lifecycle.
 */
class NutriTrackApp extends Application {

  /**
   * start() is called automatically when the JavaFX application launches.
   */
  override def start(primaryStage: Stage): Unit = {
    try {
      // Load FXML for login screen
      val loader = new FXMLLoader(getClass.getResource("/login.fxml"))
      val root: Parent = loader.load()

      // Set up the scene
      val scene = new Scene(root, 800, 600)

      // Load application icon for desktop taskbar/window
      try {
        // Attempt to load from resources first
        val iconUrl = getClass.getResource("/NutriTrack.png")

        if (iconUrl != null) {
          println(s"Icon URL found: $iconUrl")
          val icon = new Image(iconUrl.toExternalForm)
          primaryStage.getIcons.add(icon)
          println(s"✓ App icon loaded successfully! (${icon.getWidth}x${icon.getHeight})")
        } else {
          // Fallback: try loading from file system
          println("Icon not found in resources, trying file system...")
          val iconPath = Paths.get("src/main/resources/NutriTrack.png")
          if (Files.exists(iconPath)) {
            val icon = new Image(new FileInputStream(iconPath.toFile))
            primaryStage.getIcons.add(icon)
            println(s"✓ App icon loaded from file system! (${icon.getWidth}x${icon.getHeight})")
          } else {
            println("⚠ WARNING: App icon not found at /NutriTrack.png or in file system")
          }
        }
      } catch {
        case e: Exception =>
          e.printStackTrace()
          println(s"⚠ WARNING: Could not load app icon: ${e.getMessage}")
      }

      // Configure primary stage
      primaryStage.setTitle("NutriTrack - Nutrition Tracking Application")
      primaryStage.setScene(scene)
      primaryStage.setResizable(true)
      primaryStage.show()

      println("✓ Login screen loaded successfully")

    } catch {
      case e: Exception =>
        e.printStackTrace()
        println(s"✗ Error loading login screen: ${e.getMessage}")
    }
  }
}