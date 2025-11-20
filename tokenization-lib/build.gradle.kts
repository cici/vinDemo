plugins {
	`java-library`
	`maven-publish`
}

description = "VIN Tokenization Library - Standalone library for VIN tokenization"

dependencies {
	// No external dependencies - pure JDK implementation
	testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
	testImplementation("org.assertj:assertj-core:3.24.2")
}

publishing {
	publications {
		create<MavenPublication>("maven") {
			from(components["java"])
			groupId = "com.example"
			artifactId = "tokenization-lib"
			version = project.version.toString()
		}
	}
}
