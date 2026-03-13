plugins {
		id("io.papermc.paperweight.userdev") version "2.0.0-beta.19"
}

group = "xyz.al"
version = "nmsstudy"

repositories {
    mavenCentral()
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
	paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
}


java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(21))
	}
}

paperweight {
	javaLauncher = javaToolchains.launcherFor {
		// Example scenario:
		// Paper 1.17.1 was originally built with JDK 16 and the bundle
		// has not been updated to work with 21+ (but we want to compile with a 25 toolchain)
		languageVersion = JavaLanguageVersion.of(21)
	}
}
paperweight.reobfArtifactConfiguration = io.papermc.paperweight.userdev.ReobfArtifactConfiguration.MOJANG_PRODUCTION
tasks.assemble {
	dependsOn(tasks.reobfJar).finalizedBy("copyToServer")
	
}
tasks.register<Copy>("copyToServer"){
	from(tasks.reobfJar)
	into(file("/home/sanae/Desktop/server/plugins/"))
}
