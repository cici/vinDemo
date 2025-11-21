plugins {
	id("org.springframework.boot")
	id("io.spring.dependency-management")
}

description = "Worker Service - Temporal workflow and activity workers"

dependencies {
	implementation(project(":tokenization-lib"))
	implementation("org.springframework.boot:spring-boot-starter")
	implementation("io.temporal:temporal-sdk:1.32.0")

	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("io.temporal:temporal-testing:1.32.0")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Configure the application plugin for running
springBoot {
	mainClass.set("com.example.demo.WorkerApplication")
}
