name := "NutriTrack"
version := "1.0"
scalaVersion := "3.5.2"

// ================= Dependencies =================
libraryDependencies ++= Seq(
  // ScalaFX 21 (includes JavaFX underneath)
  "org.scalafx" %% "scalafx" % "21.0.0-R25",

  // SQLite JDBC driver for database operations
  "org.xerial" % "sqlite-jdbc" % "3.47.1.0"
)

// ================= JVM Options =================
// Fork a new JVM to properly load JavaFX (ScalaFX uses JavaFX under the hood)
fork := true

// If you want to specify module-path explicitly (optional)
javaOptions ++= Seq(
  "--add-modules", "javafx.controls,javafx.fxml,javafx.graphics"
)

// ================= Compiler Options =================
scalacOptions ++= Seq(
  "-deprecation",
  "-feature",
  "-unchecked",
  "-Xfatal-warnings"
)
