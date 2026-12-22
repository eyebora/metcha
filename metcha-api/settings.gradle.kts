plugins {
	// JDK 25가 없으면 Gradle toolchain이 자동으로 내려받는다.
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "metcha-api"
