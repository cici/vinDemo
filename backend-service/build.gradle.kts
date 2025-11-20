plugins {
	id("org.springframework.boot")
	id("io.spring.dependency-management")
}

description = "Backend Service - REST API for VIN tokenization and workflow search"

dependencies {
	implementation(project(":tokenization-lib"))
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("io.temporal:temporal-sdk:1.25.2")

	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Configure the application plugin for running
springBoot {
	mainClass.set("com.example.demo.BackendServiceApplication")
}
