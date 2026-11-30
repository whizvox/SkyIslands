import java.util.Properties

plugins {
  id("java-library")
  id("xyz.jpenilla.run-paper") version "3.1.0"
}

repositories {
  mavenCentral()
  maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
  compileOnly("io.papermc.paper:paper-api:26.3.build.252-stable")
  testImplementation(platform("org.junit:junit-bom:6.1.3"))
  testImplementation("org.junit.jupiter:junit-jupiter")
  testImplementation("org.junit.platform:junit-platform-launcher")
  testImplementation("net.kyori:adventure-api:5.2.0")
  testImplementation("org.mockbukkit.mockbukkit:mockbukkit-v26.3:4.120.0")
  testImplementation("org.slf4j:slf4j-simple:2.0.20")
}

configurations {
  testImplementation {
    extendsFrom(configurations.compileOnly.get())
  }
}

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks.test {
  useJUnitPlatform()
}

tasks {
  runServer {
    // Configure the Minecraft version for our task.
    // This is the only required configuration besides applying the plugin.
    // Your plugin's jar (or shadowJar if present) will be used automatically.
    minecraftVersion("26.3")
    jvmArgs("-Xms2G", "-Xmx2G")
  }

  processResources {
    val props = mapOf("version" to version)
    filesMatching("plugin.yml") {
      expand(props)
    }
  }
}

tasks.register("incrementBuildNumber") {
  description = "Increments the build number located in the version property in the `gradle.properties` file"
  doFirst {
    // read from properties file
    val propsFile = file("gradle.properties")
    val props = Properties()
    propsFile.inputStream().use { props.load(it) }
    // version should be in this format: "version-build"
    val versionParts = version.toString().split('-')
    // set version to include incremented build number
    props.setProperty("version", versionParts[0] + "-" + (Integer.parseInt(versionParts[1]) + 1))
    propsFile.outputStream().use { props.store(it, null) }
    // re-write the properties file, skipping the first line which is a commented date
    val lines = propsFile.bufferedReader().lines().skip(1).toList()
    propsFile.bufferedWriter().use { writer ->
      lines.forEach { writer.write(it); writer.newLine() }
    }
  }
}