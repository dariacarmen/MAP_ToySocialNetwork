plugins {
    java
    application
    // pluginul JavaFX (cerinta B1 din laboratorul 7)
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "socialnetwork"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    // driverul JDBC pentru PostgreSQL (laboratorul 5)
    implementation("org.postgresql:postgresql:42.7.7")
}

// modulele JavaFX folosite: controale (TableView, Button...) si fisierele .fxml
javafx {
    version = "21.0.6"
    modules("javafx.controls", "javafx.fxml")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(21)
}

application {
    // modulul din module-info.java si clasa care porneste interfata grafica
    mainModule.set("socialnetwork")
    mainClass.set("socialnetwork.StartApplication")
}

// aplicatia foloseste cai relative la folderul proiectului (config.properties, data/)
tasks.named<JavaExec>("run") {
    workingDir = rootDir
}