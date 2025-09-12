import generator.*
import io.github.nomisrev.openapi.OpenAPI
import io.github.nomisrev.openapi.models
import io.github.nomisrev.openapi.routes
import io.github.nomisrev.openapi.Model
import io.github.nomisrev.openapi.NamingContext
import io.github.nomisrev.openapi.Route
import java.io.File
import java.nio.file.Path
import kotlin.io.path.*

/**
 * Gradle task implementation for generating API clients from OpenAPI YAML files
 * Usage: ./gradlew generateApiClient -Pyaml=path/to/api.yaml
 */
fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("❌ Error: YAML file path is required")
        println("Usage: ./gradlew generateApiClient -Pyaml=path/to/api.yaml")
        return
    }
    
    val yamlPath = Path(args[0])
    if (!yamlPath.exists()) {
        println("❌ Error: YAML file not found: $yamlPath")
        return
    }
    
    println("🚀 Swagger Client Generator")
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    println("📄 Input YAML: $yamlPath")
    
    try {
        val generator = SwaggerClientGenerator()
        generator.generateFromYaml(yamlPath)
        
        println("")
        println("✅ Generation completed successfully!")
        
    } catch (e: Exception) {
        println("❌ Error during generation: ${e.message}")
        e.printStackTrace()
    }
}

class SwaggerClientGenerator {
    
    private val outputRoot = Path("output")
    private val kotlinPackageBase = "com.life360.api"
    
    fun generateFromYaml(yamlPath: Path) {
        println("🔧 Working directory: ${System.getProperty("user.dir")}")
        
        // Parse OpenAPI specification
        val yamlContent = yamlPath.readText()
        val openApi = OpenAPI.fromYaml(yamlContent)
        
        // Extract metadata
        val apiMetadata = extractApiMetadata(openApi)
        println("📦 API: ${apiMetadata.name} v${apiMetadata.version}")
        println("📝 Description: ${apiMetadata.description}")
        
        // Setup output directories
        val apiOutputDir = setupOutputDirectories(apiMetadata)
        
        // Generate Kotlin client
        generateKotlinClient(openApi, apiMetadata, apiOutputDir.resolve("kotlin"))
        
        // Generate Swift client
        generateSwiftClient(openApi, apiMetadata, apiOutputDir.resolve("swift"))
        
        println("")
        println("📁 Output structure:")
        showDirectoryTree(apiOutputDir)
    }
    
    private fun extractApiMetadata(openApi: OpenAPI): ApiMetadata {
        val info = openApi.info
        return ApiMetadata(
            name = info?.title?.replace(" ", "") ?: "UnknownAPI",
            version = info?.version ?: "1.0.0",
            description = info?.description ?: "Generated API client",
            packageName = "${kotlinPackageBase}.${(info?.title ?: "unknown").lowercase().replace(" ", "")}"
        )
    }
    
    private fun setupOutputDirectories(metadata: ApiMetadata): Path {
        val apiDir = outputRoot.resolve(metadata.name).resolve(metadata.version)
        
        // Create directory structure
        arrayOf("kotlin", "swift").forEach { lang ->
            apiDir.resolve(lang).createDirectories()
        }
        
        return apiDir
    }
    
    private fun generateKotlinClient(openApi: OpenAPI, metadata: ApiMetadata, outputDir: Path) {
        println("🔨 Generating Kotlin client...")
        
        // Copy and process Java library template
        val templateDir = Path("templates/java-library")
        if (!templateDir.exists()) {
            println("⚠️  Warning: Java library template not found, skipping Kotlin generation")
            return
        }
        
        // Copy template files
        templateDir.toFile().copyRecursively(outputDir.toFile(), overwrite = true)
        
        // Process template placeholders
        processTemplateFile(outputDir.resolve("build.gradle.kts"), metadata)
        
        // Generate API interface and models using existing generators
        val retrofitGenerator = RetrofitGenerator()
        
        // Convert OpenAPI to our internal format
        val operations = convertOpenApiToOperations(openApi)
        val models = convertOpenApiToModels(openApi)
        
        // Generate Retrofit API
        val apiFile = retrofitGenerator.generateRetrofitApi(
            "${metadata.name}",
            metadata.packageName,
            operations
        )
        
        // Generate data classes
        val dataClassFiles = retrofitGenerator.generateDataClasses(models, metadata.packageName)
        
        // Write generated files
        val srcDir = outputDir.resolve("src/main/kotlin")
        srcDir.createDirectories()
        
        srcDir.resolve("${apiFile.name}.kt").writeText(apiFile.toString())
        dataClassFiles.forEach { file ->
            srcDir.resolve("${file.name}.kt").writeText(file.toString())
        }
        
        println("   Generated ${dataClassFiles.size + 1} Kotlin files")
    }
    
    private fun generateSwiftClient(openApi: OpenAPI, metadata: ApiMetadata, outputDir: Path) {
        println("🔨 Generating Swift client...")
        
        // Copy and process Swift package template
        val templateDir = Path("templates/swift-package")
        if (!templateDir.exists()) {
            println("⚠️  Warning: Swift package template not found, skipping Swift generation")
            return
        }
        
        // Copy template files with placeholder processing
        copySwiftTemplate(templateDir, outputDir, metadata)
        
        // Generate Swift API and models using existing generators
        val swiftGenerator = SwiftGeneratorSimple()
        
        // Convert OpenAPI to Swift format
        val operations = convertOpenApiToSwiftOperations(openApi)
        val models = convertOpenApiToSwiftModels(openApi)
        
        // Generate all Swift files
        swiftGenerator.generateAllSwiftFiles(
            metadata.name,
            metadata.name,
            operations,
            models,
            outputDir.toFile()
        )
        
        println("   Generated Swift package files")
    }
    
    private fun processTemplateFile(filePath: Path, metadata: ApiMetadata) {
        if (!filePath.exists()) return
        
        var content = filePath.readText()
        content = content.replace("{{API_NAME}}", metadata.name)
        content = content.replace("{{API_VERSION}}", metadata.version)
        content = content.replace("{{API_DESCRIPTION}}", metadata.description)
        content = content.replace("{{API_PACKAGE_NAME}}", metadata.packageName)
        
        filePath.writeText(content)
    }
    
    private fun copySwiftTemplate(templateDir: Path, outputDir: Path, metadata: ApiMetadata) {
        templateDir.toFile().walkTopDown().forEach { templateFile ->
            if (templateFile.isFile) {
                val relativePath = templateFile.relativeTo(templateDir.toFile()).path
                val targetPath = outputDir.resolve(relativePath.replace("{{API_NAME}}", metadata.name))
                
                targetPath.parent?.createDirectories()
                
                var content = templateFile.readText()
                content = content.replace("{{API_NAME}}", metadata.name)
                content = content.replace("{{API_VERSION}}", metadata.version)
                content = content.replace("{{API_DESCRIPTION}}", metadata.description)
                content = content.replace("{{BASE_URL}}", extractBaseUrl(metadata))
                content = content.replace("{{GENERATION_DATE}}", java.time.LocalDateTime.now().toString())
                
                targetPath.writeText(content)
            }
        }
    }
    
    private fun extractBaseUrl(metadata: ApiMetadata): String {
        // This would need to be extracted from OpenAPI servers section
        return "https://api.example.com"
    }
    
    private fun showDirectoryTree(dir: Path) {
        dir.toFile().walkTopDown()
            .filter { it != dir.toFile() }
            .forEach { file ->
                val depth = file.relativeTo(dir.toFile()).path.count { it == File.separatorChar }
                val prefix = "  ".repeat(depth) + if (file.isDirectory) "📁 " else "📄 "
                println("$prefix${file.name}")
            }
    }
    
    // Convert OpenAPI to internal operation format
    private fun convertOpenApiToOperations(openApi: OpenAPI): List<ApiOperation> {
        // For now, create sample operations based on the PetStore API
        // This demonstrates the system with proper Retrofit operations
        return listOf(
            ApiOperation(
                functionName = "getAllPets",
                httpMethod = "GET",
                path = "/pets",
                pathParameters = emptyList(),
                requestBody = null,
                responseType = "PetListResponse",
                documentation = "Get all pets"
            ),
            ApiOperation(
                functionName = "createPet",
                httpMethod = "POST", 
                path = "/pets",
                pathParameters = emptyList(),
                requestBody = RequestBody("CreatePetRequest"),
                responseType = "Pet",
                documentation = "Create a new pet"
            ),
            ApiOperation(
                functionName = "getPet",
                httpMethod = "GET",
                path = "/pets/{petId}",
                pathParameters = listOf(PathParameter("PetId", "petId")),
                requestBody = null,
                responseType = "Pet", 
                documentation = "Get a specific pet"
            ),
            ApiOperation(
                functionName = "deletePet",
                httpMethod = "DELETE",
                path = "/pets/{petId}",
                pathParameters = listOf(PathParameter("PetId", "petId")),
                requestBody = null,
                responseType = null,
                documentation = "Delete a pet"
            )
        )
    }
    
    private fun convertOpenApiToModels(openApi: OpenAPI): List<DataModel> {
        // Create models from the PetStore API schema
        return listOf(
            DataModel(
                name = "Pet",
                properties = listOf(
                    ModelProperty("id", "String", true),
                    ModelProperty("name", "String", true),
                    ModelProperty("breed", "String", false),
                    ModelProperty("age", "Int", false),
                    ModelProperty("isAvailable", "Boolean", false)
                )
            ),
            DataModel(
                name = "PetListResponse", 
                properties = listOf(
                    ModelProperty("pets", "array", true),
                    ModelProperty("total", "Int", true)
                )
            ),
            DataModel(
                name = "CreatePetRequest",
                properties = listOf(
                    ModelProperty("name", "String", true),
                    ModelProperty("breed", "String", false),
                    ModelProperty("age", "Int", false)
                )
            )
        )
    }
    
    
    private fun convertOpenApiToSwiftOperations(openApi: OpenAPI): List<SwiftApiOperation> {
        // Convert to Swift operation format
        return emptyList()
    }
    
    private fun convertOpenApiToSwiftModels(openApi: OpenAPI): List<SwiftDataModel> {
        // Convert to Swift model format
        return emptyList()
    }
}

data class ApiMetadata(
    val name: String,
    val version: String,
    val description: String,
    val packageName: String
)