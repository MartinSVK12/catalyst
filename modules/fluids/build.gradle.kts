import com.smushytaco.lwjgl_gradle.Preset
import groovy.namespace.QName
import groovy.util.Node
import groovy.xml.XmlParser
import org.gradle.internal.declarativedsl.language.Literal
import java.io.FileNotFoundException
import java.io.IOException
import java.net.URI
import java.net.URL

plugins {
	alias(libs.plugins.loom)
	alias(libs.plugins.lwjgl)
    java
	`maven-publish`
}
val modVersion: String = project.properties["mod_version"] as String
val modGroup: String = project.properties["mod_group"] as String
val modName: String = project.properties["mod_name"] as String

val javaVersion: Provider<Int> = libs.versions.java.map { it.toInt() }

base.archivesName = modName
group = modGroup
version = modVersion

loom {
	customMinecraftMetadata.set("https://downloads.betterthanadventure.net/bta-client/${libs.versions.btaChannel.get()}/${libs.versions.bta.get()}/manifest.json")
}

lwjgl {
	version = libs.versions.lwjgl
	implementation(Preset.MINIMAL_OPENGL)
}

repositories {
	exclusiveContent {
		forRepository {
			maven {
				name = "Modrinth"
				url = URI("https://api.modrinth.com/maven")
			}
		}
		// forRepositories(fg.repository) // Uncomment when using ForgeGradle
		filter {
			includeGroup("maven.modrinth")
		}
	}
}

dependencies {
    minecraft("::${libs.versions.bta.get()}")
	include(libs.commonsLang3)
	/*if (findProject(":tmb") != null) {
		implementation(project(":tmb"))
	} else {
		implementation(files("../../libs/tmb-3.0.0.jar"))
	}*/
	implementation(project(":catalyst-core"))
	implementation("maven.modrinth:YgNyvOLo:XPIf9Vw9") //bemi
	//implementation(project(":bemi"))
	//compileOnly("org.luaj:luaj-jse:3.0.1")
	//implementation(files("../../libs/btatweaker-1.2.0+8.0.1.jar"))
	//implementation()
}

tasks {
	processResources {
		val resourceMap = mapOf(
			"version" to modVersion,
			"loader" to libs.versions.loader.get(),
			"halplibe" to libs.versions.halplibe.get(),
			"java" to libs.versions.java.get(),
			"modmenu" to libs.versions.modMenu.get(),
			"core" to project(":catalyst-core").properties["mod_version"] as String
		)
		inputs.properties(resourceMap)
		filesMatching("fabric.mod.json") { expand(resourceMap) }
		filesMatching("**/*.mixins.json") { expand(resourceMap.filterKeys { it == "java" }) }
	}
}

// Removes LWJGL2 dependencies
configurations.configureEach { exclude(group = "org.lwjgl.lwjgl") }

java {
	toolchain {
		languageVersion = javaVersion.map { JavaLanguageVersion.of(it) }
		vendor = JvmVendorSpec.ADOPTIUM
	}
	sourceCompatibility = JavaVersion.toVersion(javaVersion.get())
	targetCompatibility = JavaVersion.toVersion(javaVersion.get())
	withSourcesJar()
}

tasks {
	withType<JavaCompile>().configureEach {
		options.encoding = "UTF-8"
		sourceCompatibility = javaVersion.get().toString()
		targetCompatibility = javaVersion.get().toString()
		if (javaVersion.get() > 8) options.release = javaVersion
	}
}

publishing {
	if(checkVersion(modGroup, modName, modVersion)){
		repositories {
			maven {
				name = "signalumMaven"
				url = uri("https://maven.thesignalumproject.net/releases")
				credentials(PasswordCredentials::class)
				authentication {
					create<BasicAuthentication>("basic")
				}
			}

			publications {
				create<MavenPublication>("maven") {
					groupId = modGroup
					artifactId = modName
					version = modVersion
					from(components["java"])
				}
			}
		}
	}
}

fun checkVersion(group: String, name: String, version: String): Boolean {
	return !(rootProject.property("check_versions")  as String).toBoolean() || try {
		val xml = URL("https://maven.thesignalumproject.net/releases/$group/$name/maven-metadata.xml").readText()
		val metadata = XmlParser().parseText(xml)

		val versions = metadata.getAt(QName("versioning")).getAt("versions").getAt("version").map { (it as Node).text() }

		if (version in versions) {
			System.err.println("Version $version of $group.$name already exists!")
			false
		} else {
			System.out.println("Version $version of $group.$name ready to release!")
			true
		}
	} catch (e: IOException) {
		System.err.println("Failed to check version for $group.$name!")
		e.printStackTrace()
		true
	}
}
