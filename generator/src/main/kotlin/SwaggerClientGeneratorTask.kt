import generator.*
import io.github.nomisrev.openapi.OpenAPI
import io.github.nomisrev.openapi.models
import io.github.nomisrev.openapi.routes
import io.github.nomisrev.openapi.Model
import io.github.nomisrev.openapi.NamingContext
import io.github.nomisrev.openapi.Route
import io.github.nomisrev.openapi.Parameter
import java.io.File
import java.nio.file.Path
import kotlin.io.path.*

/**
 * Gradle task implementation for generating API clients from OpenAPI YAML files
 * Usage: ./gradlew generateApiClient -Pyaml=path/to/api.yaml
 */
fun main(args: Array<String>) {
//    if (args.isEmpty()) {
//        println("❌ Error: YAML file path is required")
//        println("Usage: ./gradlew generateApiClient -Pyaml=path/to/api.yaml")
//        return
//    }
    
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
        val apiMetadata = extractApiMetadata(openApi, yamlPath)
        println("📦 API: ${apiMetadata.name} v${apiMetadata.version}")
        println("📝 Description: ${apiMetadata.description}")
        
        // Setup output directories
        val apiOutputDir = setupOutputDirectories(apiMetadata)
        
        // Generate Kotlin client
        generateKotlinClient(openApi, apiMetadata, apiOutputDir.resolve("kotlin"))
        
        // Generate Swift client
        println("🚀 About to call generateSwiftClient...")
        generateSwiftClient(openApi, apiMetadata, apiOutputDir.resolve("swift"))
        println("🚀 Completed generateSwiftClient call")
        
        println("")
        println("📁 Output structure:")
        showDirectoryTree(apiOutputDir)
    }
    
    private fun extractApiMetadata(openApi: OpenAPI, yamlPath: Path): ApiMetadata {
        val info = openApi.info
        
        // Try to extract API name from path pattern schemas/{name}/swagger.yaml
        val rawApiName = extractApiNameFromPath(yamlPath) ?: info.title.replace(" ", "")
        val apiName = toPascalCase(rawApiName)
        
        return ApiMetadata(
            name = apiName,
            version = info.version,
            description = info.description ?: "Generated API client",
            packageName = "${kotlinPackageBase}.${rawApiName.toCamelCase().lowercase()}"
        )
    }
    
    private fun extractApiNameFromPath(yamlPath: Path): String? {
        // Check if path matches schemas/{name}/swagger.yaml pattern
        val pathString = yamlPath.toString()
        val schemasPattern = Regex("""schemas[/\\]([^/\\]+)[/\\]swagger\.ya?ml$""")
        return schemasPattern.find(pathString)?.groupValues?.get(1)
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
        processTemplateFile(outputDir.resolve("settings.gradle.kts"), metadata)
        
        // Generate API interface and models using existing generators
        val retrofitGenerator = RetrofitGenerator()
        
        // Convert OpenAPI to our internal format
        val operations = convertOpenApiToOperations(openApi)
        val models = convertOpenApiToModels(openApi)

        println("   Generated ${models.size} Kotlin model files")
        
        // Generate Retrofit API
        val apiFile = retrofitGenerator.generateRetrofitApi(
            metadata.name,
            metadata.packageName,
            operations
        )
        
        // Generate data classes
        val dataClassFiles = retrofitGenerator.generateDataClasses(models, metadata.packageName)
        
        // Write generated files
        val srcDir = outputDir.resolve("src/main/kotlin")
        srcDir.createDirectories()
        
        // Write API interface file in main package
        srcDir.resolve("${apiFile.name}.kt").writeText(apiFile.toString())
        
        // Write model files in model subdirectory
        val modelDir = srcDir.resolve("model")
        modelDir.createDirectories()
        dataClassFiles.forEach { file ->
            modelDir.resolve("${file.name}.kt").writeText(file.toString())
        }
        
        println("   Generated ${dataClassFiles.size + 1} Kotlin files")
    }
    
    private fun generateSwiftClient(openApi: OpenAPI, metadata: ApiMetadata, outputDir: Path) {
        println("🔨 Generating Swift client...")
        
        // Copy and process Swift package template
        val templateDir = Path("templates/swift-package")
        println("🔍 Looking for template directory: $templateDir (absolute: ${templateDir.toAbsolutePath()})")
        println("   Template dir exists: ${templateDir.exists()}")
        if (!templateDir.exists()) {
            println("⚠️  Warning: Swift package template not found, skipping Swift generation")
            return
        }
        
        // Copy template files with placeholder processing
        copySwiftTemplate(templateDir, outputDir, metadata)
        
        // Convert OpenAPI to Swift format
        val operations = convertOpenApiToSwiftOperations(openApi)
        val models = convertOpenApiToSwiftModels(openApi)
        
        println("🔍 Debug: Found ${operations.size} operations and ${models.size} models")
        operations.forEach { op -> println("   Operation: ${op.functionName} -> ${op.returnType}") }
        models.forEach { model -> println("   Model: ${model.name} with ${model.properties.size} properties") }
        
        // Generate Swift code content
        println("🔨 Generating Swift methods and models...")
        val generatedMethods = generateSwiftMethods(operations, models, metadata)
        val generatedModels = generateSwiftModels(models)
        
        println("📝 Generated ${operations.size} Swift methods and ${models.size} models")
        println("   Methods length: ${generatedMethods.length}")
        println("   Models length: ${generatedModels.length}")
        if (generatedMethods.isNotEmpty()) println("   Methods preview: ${generatedMethods.take(200)}...")
        if (generatedModels.isNotEmpty()) println("   Models preview: ${generatedModels.take(200)}...")
        
        // Replace placeholders in template files
        replaceSwiftPlaceholders(outputDir, generatedMethods, generatedModels, metadata)
        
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
        val routes = openApi.routes()
        
        return routes.map { route ->
            // Extract path parameters from the route path
            val pathParams = route.input
                .filter { it.input == Parameter.Input.Path }
                .map { param ->
                    PathParameter(param.name, param.name)
                }
            
            // Extract request body type from route body
            val requestBodyType = route.body.jsonOrNull()?.type?.let { model ->
                extractModelName(model)
            }
            
            // Extract response type from route return type (success response)
            val responseType = route.returnType[io.ktor.http.HttpStatusCode.OK]?.type?.let { model ->
                extractModelName(model)
            }
            
            ApiOperation(
                functionName = route.operationId ?: "unknown",
                httpMethod = route.method.value,
                path = route.path,
                pathParameters = pathParams,
                requestBody = requestBodyType?.let { RequestBody(it) },
                responseType = responseType,
                documentation = route.summary
            )
        }
    }
    
    private fun extractNameFromContext(context: NamingContext): String {
        return when (context) {
            is NamingContext.Named -> toPascalCase(context.name)
            is NamingContext.Nested -> {
                // Combine inner and outer names for nested contexts
                val innerName = extractNameFromContext(context.inner)
                val outerName = extractNameFromContext(context.outer)
                "${outerName}${innerName}"
            }
            is NamingContext.RouteParam -> toPascalCase(context.operationId + context.postfix)
            is NamingContext.RouteBody -> toPascalCase(context.name + context.postfix)
        }
    }

    private fun extractModelName(model: Model): String? {
        return when (model) {
            is Model.Object -> {
                // Extract name from NamingContext and convert to PascalCase
                extractNameFromContext(model.context)
            }
            is Model.Enum.Closed -> {
                // Handle enum types - extract name from context
                extractNameFromContext(model.context)
            }
            is Model.Collection.List -> {
                val innerName = extractModelName(model.inner)
                if (innerName != null) "List<$innerName>" else "List<Any>"
            }
            is Model.Primitive -> {
                when (model) {
                    is Model.Primitive.String -> "String"
                    is Model.Primitive.Int -> "Int"
                    is Model.Primitive.Double -> "Double"
                    is Model.Primitive.Boolean -> "Boolean"
                    is Model.Primitive.Unit -> null
                }
            }
            else -> null
        }
    }
    
    private fun convertOpenApiToModels(openApi: OpenAPI): List<DataModel> {
        val models = openApi.models()

        // Recursively collect all models including nested ones
        fun collectAllModels(modelSet: Set<Model>): List<Model> {
            val result = mutableListOf<Model>()
            val visited = mutableSetOf<Model>()

            fun collect(model: Model) {
                if (model in visited) return
                visited.add(model)
                result.add(model)

                // Collect inline models from Object types
                if (model is Model.Object) {
                    model.inline.forEach { inlineModel -> collect(inlineModel) }
                }
            }

            modelSet.forEach { collect(it) }
            return result
        }

        val allModels = collectAllModels(models)

        return allModels.mapNotNull { model ->
            when (model) {
                is Model.Object -> {
                    val properties = model.properties.map { property ->
                        ModelProperty(
                            name = property.baseName.toCamelCase(),
                            type = extractModelName(property.model) ?: "Any",
                            required = property.isRequired,
                            description = property.description
                        )
                    }

                    val modelName = extractNameFromContext(model.context)

                    DataModel(
                        name = modelName,
                        properties = properties,
                        description = model.description
                    )
                }
                is Model.Enum.Closed -> {
                    val modelName = extractNameFromContext(model.context)

                    // Create a special enum model with enum values as a property
                    DataModel(
                        name = modelName,
                        properties = listOf(
                            ModelProperty(
                                name = "rawValue",
                                type = "String",
                                required = true,
                                description = "The raw string value of the enum"
                            )
                        ),
                        description = model.description,
                        isEnum = true,
                        enumValues = model.values
                    )
                }
                else -> null // Skip other model types for now
            }
        }
    }
    
    
    private fun convertOpenApiToSwiftOperations(openApi: OpenAPI): List<SwiftApiOperation> {
        val routes = openApi.routes()
        
        return routes.map { route ->
            // Extract path parameters from the route path
            val pathParams = route.input
                .filter { it.input == Parameter.Input.Path }
                .map { param ->
                    SwiftParameter(param.name.toCamelCase(), "String")
                }
            
            // Extract request body type from route body
            val requestBodyType = route.body.jsonOrNull()?.type?.let { model ->
                extractModelName(model)
            }
            
            // Extract response type from route return type (success response)
            val responseType = route.returnType[io.ktor.http.HttpStatusCode.OK]?.type?.let { model ->
                extractModelName(model)
            }
            
            SwiftApiOperation(
                functionName = (route.operationId ?: "unknown").toCamelCase(),
                className = "${toPascalCase(route.operationId ?: "unknown")}Request",
                httpMethod = route.method.value,
                path = route.path,
                mockPath = route.path.replace(Regex("\\{[^}]+\\}"), "123"),
                parameters = pathParams,
                queryParameter = null,
                requestBodyType = requestBodyType,
                returnType = responseType,
                responseType = responseType,
                documentation = route.summary
            )
        }
    }
    
    private fun convertOpenApiToSwiftModels(openApi: OpenAPI): List<SwiftDataModel> {
        val models = openApi.models()
        
        return models.mapNotNull { model ->
            when (model) {
                is Model.Object -> {
                    val properties = model.properties.map { property ->
                        SwiftProperty(
                            name = property.baseName.toCamelCase(),
                            type = convertModelTypeToSwiftType(property.model),
                            isOptional = !property.isRequired,
                            defaultValue = null
                        )
                    }
                    
                    val modelName = when (val context = model.context) {
                        is NamingContext.Named -> toPascalCase(context.name)
                        else -> "UnknownModel"
                    }
                    
                    SwiftDataModel(
                        name = modelName,
                        properties = properties,
                        documentation = model.description,
                        isDecodable = true
                    )
                }
                else -> null // Skip non-object models for now
            }
        }
    }
    
    private fun convertModelTypeToSwiftType(model: Model): String {
        return when (model) {
            is Model.Object -> {
                when (val context = model.context) {
                    is NamingContext.Named -> toPascalCase(context.name)
                    else -> "UnknownObject"
                }
            }
            is Model.Collection.List -> {
                val innerName = convertModelTypeToSwiftType(model.inner)
                "[$innerName]"
            }
            is Model.Primitive -> {
                when (model) {
                    is Model.Primitive.String -> "String"
                    is Model.Primitive.Int -> "Int"
                    is Model.Primitive.Double -> "Double"
                    is Model.Primitive.Boolean -> "Bool"
                    is Model.Primitive.Unit -> "Void"
                }
            }
            else -> "String" // Use String as fallback for Codable compliance
        }
    }
    
    private fun generateSwiftMethods(operations: List<SwiftApiOperation>, models: List<SwiftDataModel>, metadata: ApiMetadata): String {
        val apiName = metadata.name
        return operations.joinToString("\n\n") { operation ->
            val parameters = operation.parameters.joinToString(", ") { "${it.name}: ${it.type}" }
            val requestBodyParam = if (operation.requestBodyType != null) {
                if (parameters.isNotEmpty()) ", body: ${operation.requestBodyType}" else "body: ${operation.requestBodyType}"
            } else ""
            
            val allParameters = if (parameters.isNotEmpty() || requestBodyParam.isNotEmpty()) {
                parameters + requestBodyParam
            } else ""
            
            val returnType = operation.returnType ?: "Void"
            
            val pathWithReplacements = operation.path.replace(Regex("\\{([^}]+)\\}")) { match ->
                "\\(${match.groupValues[1].toCamelCase()})"
            }
            
            """    /// ${operation.documentation ?: operation.functionName}
    /// - Parameters:${operation.parameters.joinToString("") { "\n    ///   - ${it.name}: ${it.name} parameter" }}${if (operation.requestBodyType != null) "\n    ///   - body: Request body" else ""}
    /// - Returns: ${returnType}
    public func ${operation.functionName}(${allParameters}) async throws -> ${returnType} {
        let url = baseURL + "${pathWithReplacements}"
        
        guard let requestURL = URL(string: url) else {
            throw ${apiName}Error.invalidURL
        }
        
        var request = URLRequest(url: requestURL)
        request.httpMethod = "${operation.httpMethod}"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        
        ${if (operation.requestBodyType != null) {
            """
        let encoder = JSONEncoder()
        request.httpBody = try encoder.encode(body)
        """
        } else ""}
        
        let (data, response) = try await URLSession.shared.data(for: request)
        
        guard let httpResponse = response as? HTTPURLResponse else {
            throw ${apiName}Error.networkError(NSError(domain: "InvalidResponse", code: 0))
        }
        
        guard 200...299 ~= httpResponse.statusCode else {
            let errorMessage = String(data: data, encoding: .utf8) ?? "Unknown error"
            throw ${apiName}Error.serverError(httpResponse.statusCode, errorMessage)
        }
        
        ${if (returnType != "Void") {
            """
        guard !data.isEmpty else {
            throw ${apiName}Error.noData
        }
        
        let decoder = JSONDecoder()
        return try decoder.decode(${returnType}.self, from: data)
        """
        } else {
            "return"
        }}
    }"""
        }
    }
    
    private fun generateSwiftModels(models: List<SwiftDataModel>): String {
        return models.joinToString("\n\n") { model ->
            val properties = model.properties.joinToString("\n") { property ->
                val optionalSuffix = if (property.isOptional) "?" else ""
                "    /// ${property.name} property\n    public let ${property.name}: ${property.type}${optionalSuffix}"
            }
            
            val documentation = if (!model.documentation.isNullOrEmpty()) {
                // Replace any line breaks with spaces and create a single-line comment
                val singleLineDoc = model.documentation.replace("\n", " ").replace("\r", " ").trim()
                println("🔍 DEBUG: Model ${model.name} - Raw doc: '${model.documentation}' -> Single line: '$singleLineDoc'")
                "/// $singleLineDoc\n"
            } else ""
            
            """${documentation}public struct ${model.name}: Codable {
${properties}
}"""
        }
    }
    
    private fun replaceSwiftPlaceholders(outputDir: Path, generatedMethods: String, generatedModels: String, metadata: ApiMetadata) {
        println("🔧 Replacing Swift placeholders in: $outputDir")
        
        // Replace placeholders in the main Swift file
        val mainSwiftPath = outputDir.resolve("Sources").resolve(metadata.name).resolve("${metadata.name}.swift")
        println("   Looking for main Swift file: $mainSwiftPath (exists: ${mainSwiftPath.exists()})")
        if (mainSwiftPath.exists()) {
            val content = mainSwiftPath.readText()
                .replace("{{GENERATED_METHODS}}", generatedMethods)
            mainSwiftPath.writeText(content)
            println("   ✅ Replaced GENERATED_METHODS in main Swift file")
        }
        
        // Replace placeholders in the Models.swift file
        val modelsSwiftPath = outputDir.resolve("Sources").resolve(metadata.name).resolve("Models.swift")
        println("   Looking for Models.swift file: $modelsSwiftPath (exists: ${modelsSwiftPath.exists()})")
        if (modelsSwiftPath.exists()) {
            val content = modelsSwiftPath.readText()
                .replace("{{GENERATED_MODELS}}", generatedModels)
            modelsSwiftPath.writeText(content)
            println("   ✅ Replaced GENERATED_MODELS in Models.swift file")
        } else {
            // Try alternative path structure
            val altModelsPath = outputDir.resolve("Models.swift") 
            println("   Trying alternative path: $altModelsPath (exists: ${altModelsPath.exists()})")
            if (altModelsPath.exists()) {
                val content = altModelsPath.readText()
                    .replace("{{GENERATED_MODELS}}", generatedModels)
                altModelsPath.writeText(content)
                println("   ✅ Replaced GENERATED_MODELS in alternative path")
            }
        }
    }
}

data class ApiMetadata(
    val name: String,
    val version: String,
    val description: String,
    val packageName: String
)

// Naming utility functions
private fun String.toCamelCase(): String {
    // If the string doesn't contain separators and is already camelCase, preserve it
    if (!this.contains(Regex("[-_\\s]+"))) {
        // Check if it's already in camelCase (starts with lowercase, has uppercase letters)
        if (this.isNotEmpty() && this[0].isLowerCase() && this.any { it.isUpperCase() }) {
            return this
        }
        // If it's all lowercase, keep it as is
        if (this.all { it.isLowerCase() }) {
            return this
        }
    }
    
    // Convert separated words to camelCase
    return this.split(Regex("[-_\\s]+"))
        .mapIndexed { index, word ->
            if (index == 0) word.lowercase()
            else word.lowercase().replaceFirstChar { it.uppercase() }
        }
        .joinToString("")
}

private fun toPascalCase(input: String): String {
    // If the string doesn't contain separators and is already in proper case, handle it carefully
    if (!input.contains(Regex("[-_\\s]+"))) {
        // If it's already PascalCase (starts with uppercase), keep it as is
        if (input.isNotEmpty() && input[0].isUpperCase()) {
            return input
        }
        // If it's camelCase (starts with lowercase, has uppercase), convert to PascalCase
        if (input.isNotEmpty() && input[0].isLowerCase() && input.any { it.isUpperCase() }) {
            return input.replaceFirstChar { it.uppercase() }
        }
        // If it's all lowercase, capitalize first letter
        if (input.all { it.isLowerCase() }) {
            return input.replaceFirstChar { it.uppercase() }
        }
    }
    
    // Convert separated words to PascalCase, preserving internal capitalization when appropriate
    return input.split(Regex("[-_\\s]+"))
        .joinToString("") { word ->
            when {
                // If the word is already PascalCase or camelCase, preserve it
                word.isNotEmpty() && word.any { it.isUpperCase() } -> {
                    // Make sure first letter is uppercase
                    word.replaceFirstChar { it.uppercase() }
                }
                // If the word is all lowercase, capitalize first letter
                word.all { it.isLowerCase() } -> {
                    word.replaceFirstChar { it.uppercase() }
                }
                // Default case
                else -> word.lowercase().replaceFirstChar { it.uppercase() }
            }
        }
}