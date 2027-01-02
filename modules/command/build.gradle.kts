plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("ru.astrainteractive.klibs.rules.gradle.linter")
    id("ru.astrainteractive.gradleplugin.java.version")
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.Context())
    rootPackage.set("ru.astrainteractive.soulkeeper.command")
}

dependencies {
    implementation(libs.klibs.kstorage)
    compileOnly(libs.kotlin.coroutines.core)

    implementation(libs.klibs.mikro.core)
    implementation(libs.kotlin.json.serialization)
    implementation(libs.minecraft.astralibs.command)
    implementation(libs.minecraft.astralibs.core)
    implementation(libs.minecraft.kyori.api)
    implementation(projects.modules.core.api)
    implementation(projects.modules.data.dao)
    implementation(projects.modules.service.api)

    testImplementation(libs.minecraft.astralibs.test.fixtures)
    testImplementation(libs.minecraft.brigadier)
    testImplementation(libs.minecraft.kyori.gson)
    testImplementation(libs.minecraft.kyori.legacy)
    testImplementation(libs.minecraft.kyori.minimessage)
    testImplementation(libs.minecraft.kyori.plain)
    testImplementation(libs.tests.kotlin.test)
}

dependencies {
    compileOnly(libs.joml)
    compileOnly(libs.minecraft.datafixerupper)
    compileOnly(libs.minecraft.brigadier)
}
