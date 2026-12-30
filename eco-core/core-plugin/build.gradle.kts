import wiki.ecohub.gradle.modules.EcoModulesExtension

apply(plugin = "wiki.ecohub.eco-modules")

group = "wiki.ecohub"
version = rootProject.version

dependencies {
    api(project(":eco-core:core-api"))

    compileOnly("io.papermc.paper:paper-api:26.3.build.278-stable")

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testImplementation("io.mockk:mockk:1.14.13")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.1.3")
}

configure<EcoModulesExtension> {
    use("menus", "effects-system")
}

configurations.testImplementation.get().extendsFrom(configurations.compileOnly.get())

tasks {
    test {
        useJUnitPlatform()
    }
}
